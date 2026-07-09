param(
    [switch]$Force
)

$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
Push-Location $projectRoot

try {
    $gitDir = (& git rev-parse --git-dir 2>$null) -join ""
    if ($LASTEXITCODE -ne 0 -or [string]::IsNullOrWhiteSpace($gitDir)) {
        throw "This folder is not a Git repository. Initialize or clone it first, then rerun .github/scripts/install-doc-sync-hooks.ps1."
    }

    if (-not [System.IO.Path]::IsPathRooted($gitDir)) {
        $gitDir = Join-Path $projectRoot $gitDir
    }

    $hooksDir = Join-Path $gitDir "hooks"
    New-Item -ItemType Directory -Path $hooksDir -Force | Out-Null

    $hookDefinitions = @{
        "pre-commit" = @'
#!/bin/sh
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".github/scripts/run-doc-sync-check.ps1" -Hook pre-commit
'@
        "pre-push" = @'
#!/bin/sh
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".github/scripts/run-doc-sync-check.ps1" -Hook pre-push
'@
        "post-merge" = @'
#!/bin/sh
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".github/scripts/run-doc-sync-check.ps1" -Hook post-merge -NoFail
'@
    }

    foreach ($hookName in $hookDefinitions.Keys) {
        $hookPath = Join-Path $hooksDir $hookName

        if ((Test-Path -LiteralPath $hookPath) -and -not $Force) {
            Write-Host "Leaving existing hook unchanged: $hookPath"
            Write-Host "Use -Force to replace it."
            continue
        }

        Set-Content -LiteralPath $hookPath -Value $hookDefinitions[$hookName] -Encoding ascii -NoNewline
        Write-Host "Installed hook: $hookPath"
    }

    Write-Host "Doc sync hooks installed."
    Write-Host "Use the Copilot agent 'Documentation Sync' or the Claude '/doc-sync' skill when a hook reports documentation drift."
}
finally {
    Pop-Location
}