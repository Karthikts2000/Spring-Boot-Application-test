param(
    [ValidateSet("manual", "pre-commit", "pre-push", "post-merge")]
    [string]$Hook = "manual",
    [switch]$NoFail 
)

$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
$runLogDir = Join-Path $projectRoot "run-logs"
$contextPath = Join-Path $runLogDir "doc-sync-context.md"
$reportPath = Join-Path $runLogDir "doc-sync-report.md"
$promptPath = Join-Path $PSScriptRoot "doc-sync-agent-prompt.md"
$readmePath = Join-Path $projectRoot "README.md"

function Invoke-GitText {
    param([string[]]$Arguments)

    $escapedArguments = foreach ($argument in $Arguments) {
        if ($argument -match '[\s"]') {
            '"' + ($argument -replace '"', '\"') + '"'
        }
        else {
            $argument
        }
    }

    $commandLine = "git " + (($escapedArguments | Where-Object { $_ -ne $null }) -join " ") + " 2>nul"
    $output = & cmd.exe /d /c $commandLine
    if ($LASTEXITCODE -ne 0) {
        return ""
    }

    return ($output -join "`n")
}

function Invoke-GitLines {
    param([string[]]$Arguments)

    $text = Invoke-GitText -Arguments $Arguments
    if ([string]::IsNullOrWhiteSpace($text)) {
        return @()
    }

    return $text -split "`r?`n"
}

function Normalize-RepoPath {
    param([string]$Path)

    return ($Path.Trim() -replace '\\', '/')
}

function Test-IgnoredPath {
    param([string]$Path)

    if ([string]::IsNullOrWhiteSpace($Path)) {
        return $true
    }

    return $Path -match '(^|/)(target|build|out|logs|run-logs)/|\.(class|jar|log)$'
}

function Test-DocFile {
    param([string]$Path)

    return $Path -eq "README.md" -or $Path -like "docs/*" -or $Path -like "*.md"
}

function Test-ImplementationRelevantPath {
    param([string]$Path)

    if (Test-IgnoredPath -Path $Path) {
        return $false
    }

    if ($Path -eq "docker-compose.yml") {
        return $true
    }

    if ($Path -like "*/pom.xml") {
        return $true
    }

    if ($Path -like "*/Dockerfile") {
        return $true
    }

    if ($Path -like ".github/scripts/*.ps1") {
        return $true
    }

    if ($Path -match '^.+/src/main/java/.+\.java$') {
        return $true
    }

    if ($Path -match '^.+/src/main/resources/.+\.(yml|yaml|properties)$') {
        return $true
    }

    return $false
}

function Get-ChangedFiles {
    switch ($Hook) {
        "pre-commit" {
            return Invoke-GitLines -Arguments @("diff", "--cached", "--name-only", "--diff-filter=ACMR")
        }
        "pre-push" {
            $upstream = Invoke-GitText -Arguments @("rev-parse", "--abbrev-ref", "--symbolic-full-name", "@{upstream}")
            if (-not [string]::IsNullOrWhiteSpace($upstream)) {
                return Invoke-GitLines -Arguments @("diff", "--name-only", "--diff-filter=ACMR", "$upstream...HEAD")
            }

            return Invoke-GitLines -Arguments @("diff-tree", "--no-commit-id", "--name-only", "-r", "HEAD")
        }
        "post-merge" {
            $origHead = Invoke-GitText -Arguments @("rev-parse", "--verify", "ORIG_HEAD")
            if (-not [string]::IsNullOrWhiteSpace($origHead)) {
                return Invoke-GitLines -Arguments @("diff", "--name-only", "--diff-filter=ACMR", "ORIG_HEAD", "HEAD")
            }

            return Invoke-GitLines -Arguments @("diff-tree", "--no-commit-id", "--name-only", "-r", "HEAD")
        }
        default {
            return Invoke-GitLines -Arguments @("diff", "--name-only", "--diff-filter=ACMR", "HEAD")
        }
    }
}

function Test-HasJavadocBefore {
    param(
        [string[]]$Lines,
        [int]$Index
    )

    $cursor = $Index - 1
    while ($cursor -ge 0) {
        $line = $Lines[$cursor].Trim()
        if ($line.Length -eq 0) {
            $cursor--
            continue
        }

        if ($line.StartsWith("@")) {
            $cursor--
            continue
        }

        return $line.EndsWith("*/")
    }

    return $false
}

function Get-MissingJavadocs {
    param([string[]]$Paths)

    $findings = New-Object System.Collections.Generic.List[object]
    $typePattern = '^\s*public\s+(?:abstract\s+|final\s+)?(?:class|interface|enum|record|@interface)\s+[A-Za-z_][A-Za-z0-9_]*'
    $methodPattern = '^\s*public\s+(?!class\b|interface\b|enum\b|record\b|@interface\b)(?:static\s+)?[A-Za-z0-9_<>,\[\]? ]+\s+[A-Za-z_][A-Za-z0-9_]*\s*\('

    foreach ($relativePath in $Paths) {
        if ($relativePath -notlike "*.java") {
            continue
        }

        $fullPath = Join-Path $projectRoot ($relativePath -replace '/', '\\')
        if (-not (Test-Path -LiteralPath $fullPath)) {
            continue
        }

        $lines = Get-Content -LiteralPath $fullPath
        for ($index = 0; $index -lt $lines.Count; $index++) {
            $line = $lines[$index]
            $trimmed = $line.Trim()
            if ($trimmed -match '^public\s+static\s+void\s+main\s*\(') {
                continue
            }

            if ($line -match $typePattern -or $line -match $methodPattern) {
                if (-not (Test-HasJavadocBefore -Lines $lines -Index $index)) {
                    $findings.Add([pscustomobject]@{
                        Path = $relativePath
                        Line = $index + 1
                        Signature = $trimmed
                    })
                }
            }
        }
    }

    return $findings
}

function Get-ChangeSummary {
    param([string[]]$Paths)

    if ($Paths.Count -eq 0) {
        return ""
    }

    $diffText = Invoke-GitText -Arguments (@("diff", "--cached", "--unified=0", "--") + $Paths)
    if ([string]::IsNullOrWhiteSpace($diffText)) {
        if ($Hook -eq "manual") {
            $diffText = Invoke-GitText -Arguments (@("diff", "--unified=0", "--") + $Paths)
        }
    }

    if ([string]::IsNullOrWhiteSpace($diffText)) {
        return ""
    }

    return $diffText
}

function Write-ContextFile {
    param(
        [string[]]$ChangedFiles,
        [string[]]$RelevantFiles,
        [bool]$ReadmeTouched,
        [System.Collections.Generic.List[object]]$JavadocFindings,
        [string]$ChangeSummary
    )

    New-Item -ItemType Directory -Path $runLogDir -Force | Out-Null

    $promptText = ""
    if (Test-Path -LiteralPath $promptPath) {
        $promptText = Get-Content -Raw -LiteralPath $promptPath
    }

    $builder = New-Object System.Text.StringBuilder
    [void]$builder.AppendLine("# Doc Sync Context")
    [void]$builder.AppendLine()
    [void]$builder.AppendLine("Generated: $(Get-Date -Format s)")
    [void]$builder.AppendLine("Hook: $Hook")
    [void]$builder.AppendLine("README.md touched in this change set: $ReadmeTouched")
    [void]$builder.AppendLine()
    [void]$builder.AppendLine("## Changed Files")
    [void]$builder.AppendLine()

    if ($ChangedFiles.Count -eq 0) {
        [void]$builder.AppendLine("- No changed files detected.")
    }
    else {
        foreach ($path in $ChangedFiles) {
            [void]$builder.AppendLine("- $path")
        }
    }

    [void]$builder.AppendLine()
    [void]$builder.AppendLine("## Documentation-Relevant Files")
    [void]$builder.AppendLine()
    if ($RelevantFiles.Count -eq 0) {
        [void]$builder.AppendLine("- None")
    }
    else {
        foreach ($path in $RelevantFiles) {
            [void]$builder.AppendLine("- $path")
        }
    }

    [void]$builder.AppendLine()
    [void]$builder.AppendLine("## Missing Javadoc Candidates")
    [void]$builder.AppendLine()
    if ($JavadocFindings.Count -eq 0) {
        [void]$builder.AppendLine("No missing Javadoc candidates were detected in changed Java files.")
    }
    else {
        [void]$builder.AppendLine("| File | Line | Signature |")
        [void]$builder.AppendLine("|---|---:|---|")
        foreach ($finding in $JavadocFindings) {
            $signature = $finding.Signature.Replace("|", "\\|")
            [void]$builder.AppendLine("| $($finding.Path) | $($finding.Line) | $signature |")
        }
    }

    [void]$builder.AppendLine()
    [void]$builder.AppendLine("## Relevant Diff")
    [void]$builder.AppendLine()
    if ([string]::IsNullOrWhiteSpace($ChangeSummary)) {
        [void]$builder.AppendLine("No diff summary was captured.")
    }
    else {
        [void]$builder.AppendLine('```diff')
        [void]$builder.AppendLine($ChangeSummary.TrimEnd())
        [void]$builder.AppendLine('```')
    }

    [void]$builder.AppendLine()
    [void]$builder.AppendLine("## Suggested Agent Invocation")
    [void]$builder.AppendLine()
    [void]$builder.AppendLine('Copilot: select the `Documentation Sync` custom agent and say `sync docs for run-logs/doc-sync-context.md`.')
    [void]$builder.AppendLine('Claude: run `/doc-sync` and point it at `run-logs/doc-sync-context.md`.')

    if (-not [string]::IsNullOrWhiteSpace($promptText)) {
        [void]$builder.AppendLine()
        [void]$builder.AppendLine("## Prompt")
        [void]$builder.AppendLine()
        [void]$builder.AppendLine($promptText.Trim())
    }

    $content = $builder.ToString()
    Set-Content -LiteralPath $contextPath -Value $content -Encoding utf8 -NoNewline
    Set-Content -LiteralPath $reportPath -Value $content -Encoding utf8 -NoNewline
}

function Get-FileHashSafe {
    param([string]$Path)

    if (-not (Test-Path -LiteralPath $Path)) {
        return ""
    }

    return (Get-FileHash -Algorithm SHA256 -LiteralPath $Path).Hash
}

function Invoke-CopilotReadmeSync {
    param([string]$ContextFile)

    if ($env:DOC_SYNC_DISABLE_AUTOFIX -eq "1") {
        Write-Host "Doc sync check: auto README update disabled by DOC_SYNC_DISABLE_AUTOFIX=1."
        return $false
    }

    $copilotCommand = Get-Command copilot -ErrorAction SilentlyContinue
    if ($null -eq $copilotCommand) {
        Write-Host "Doc sync check: Copilot CLI was not found on PATH."
        Write-Host "Install it with: winget install GitHub.Copilot"
        return $false
    }

    $unstagedReadme = Invoke-GitText -Arguments @("diff", "--name-only", "--", "README.md")
    if (-not [string]::IsNullOrWhiteSpace($unstagedReadme)) {
        Write-Host "Doc sync check: README.md has unstaged local edits. Auto-sync skipped to avoid staging unrelated content."
        return $false
    }

    $prompt = @(
        "You are running in a git pre-commit hook.",
        "Read run-logs/doc-sync-context.md and the current repository state.",
        "Update README.md only if implementation changes require documentation updates.",
        "Do not edit any file other than README.md.",
        "If README.md is already accurate, make no file changes.",
        "Do not run destructive commands."
    ) -join " "

    if (Test-Path -LiteralPath $ContextFile) {
        $prompt += " Use the context from run-logs/doc-sync-context.md as the primary source for what changed."
    }

    $beforeHash = Get-FileHashSafe -Path $readmePath

    & copilot -C $projectRoot -p $prompt --allow-tool='write' --silent | Out-Null
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Doc sync check: Copilot CLI returned a non-zero exit code."
        return $false
    }

    $afterHash = Get-FileHashSafe -Path $readmePath
    if ($beforeHash -eq $afterHash) {
        Write-Host "Doc sync check: Copilot reviewed docs and left README.md unchanged (already up-to-date)."
        return $true
    }

    & git add -- README.md
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Doc sync check: README.md changed but could not be staged automatically."
        return $false
    }

    Write-Host "Doc sync check: README.md was auto-updated and staged by Copilot CLI."
    return $true
}

Push-Location $projectRoot

try {
    $changedFiles = Get-ChangedFiles |
        ForEach-Object { Normalize-RepoPath -Path $_ } |
        Where-Object { -not [string]::IsNullOrWhiteSpace($_) } |
        Select-Object -Unique

    $relevantFiles = $changedFiles |
        Where-Object { Test-ImplementationRelevantPath -Path $_ }

    $readmeTouched = $changedFiles -contains "README.md"
    $javadocFindings = Get-MissingJavadocs -Paths $relevantFiles
    $changeSummary = Get-ChangeSummary -Paths $relevantFiles

    Write-ContextFile -ChangedFiles $changedFiles -RelevantFiles $relevantFiles -ReadmeTouched $readmeTouched -JavadocFindings $javadocFindings -ChangeSummary $changeSummary

    if ($relevantFiles.Count -eq 0) {
        Write-Host "Doc sync check: no documentation-relevant implementation changes detected."
        exit 0
    }

    if ($readmeTouched) {
        Write-Host "Doc sync check: documentation-relevant changes detected and README.md is part of the same change set."
        if ($javadocFindings.Count -gt 0) {
            Write-Host "Doc sync check: review run-logs/doc-sync-context.md for missing Javadoc candidates."
        }
        exit 0
    }

    Write-Host "Doc sync check: implementation changes may require README.md or Javadoc updates."
    Write-Host "Context written to: $contextPath"

    if ($Hook -eq "pre-commit") {
        $autoSynced = Invoke-CopilotReadmeSync -ContextFile $contextPath
        if ($autoSynced) {
            exit 0
        }

        Write-Host "Run the Copilot 'Documentation Sync' agent or the Claude '/doc-sync' skill, then stage the documentation changes."
    }
    else {
        Write-Host "Run the Copilot 'Documentation Sync' agent or the Claude '/doc-sync' skill, then stage the documentation changes."
    }

    if ($env:DOC_SYNC_BYPASS -eq "1") {
        Write-Host "Doc sync check: bypassed because DOC_SYNC_BYPASS=1."
        exit 0
    }

    if (-not $NoFail -and ($Hook -eq "pre-commit" -or $Hook -eq "pre-push")) {
        exit 1
    }
}
finally {
    Pop-Location
}