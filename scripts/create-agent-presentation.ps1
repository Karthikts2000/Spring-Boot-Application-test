param(
    [string]$OutputPath = "docs/Documentation-Sync-Agent-Presentation.pptx"
)

$ErrorActionPreference = "Stop"

function Add-BulletsSlide {
    param(
        $Presentation,
        [string]$Title,
        [string[]]$Bullets
    )

    # 2 = ppLayoutText
    $slide = $Presentation.Slides.Add($Presentation.Slides.Count + 1, 2)
    $slide.Shapes.Title.TextFrame.TextRange.Text = $Title

    $body = $slide.Shapes.Item(2).TextFrame.TextRange
    $body.Text = ""

    for ($i = 0; $i -lt $Bullets.Count; $i++) {
        if ($i -eq 0) {
            $body.Text = $Bullets[$i]
        } else {
            $body.InsertAfter("`r`n" + $Bullets[$i]) | Out-Null
        }
    }
}

$resolvedOutput = Join-Path (Get-Location) $OutputPath
$outputDir = Split-Path -Path $resolvedOutput -Parent
if (-not (Test-Path -Path $outputDir)) {
    New-Item -ItemType Directory -Path $outputDir -Force | Out-Null
}

$powerPoint = $null
$presentation = $null

try {
    $powerPoint = New-Object -ComObject PowerPoint.Application
    $powerPoint.Visible = [Microsoft.Office.Core.MsoTriState]::msoTrue

    $presentation = $powerPoint.Presentations.Add()

    # Slide 1: Title
    # 1 = ppLayoutTitle
    $slide1 = $presentation.Slides.Add(1, 1)
    $slide1.Shapes.Title.TextFrame.TextRange.Text = "Documentation Sync Agent"
    $slide1.Shapes.Item(2).TextFrame.TextRange.Text = "What it is, why we implemented it, and how it works"

    # Slide 2: What is this agent?
    Add-BulletsSlide -Presentation $presentation -Title "What Is This Agent?" -Bullets @(
        "A custom Documentation Sync agent integrated with our SpringBootApp workflow",
        "Its job is to detect implementation changes and keep README/Javadocs aligned",
        "It is available in VS Code Copilot Chat as a manual fallback and validation path",
        "It focuses on minimal, accurate, behavior-driven documentation updates"
    )

    # Slide 3: Why we implemented it
    Add-BulletsSlide -Presentation $presentation -Title "Why We Implemented It" -Bullets @(
        "To stop documentation drift between code and README",
        "To make docs updates automatic during commit flow",
        "To keep code + docs atomic in the same commit",
        "To reduce review noise and onboarding confusion",
        "To enforce critical checks like services/ports consistency"
    )

    # Slide 4: Architecture flow
    Add-BulletsSlide -Presentation $presentation -Title "Architecture Flow" -Bullets @(
        "Developer changes code/config and runs git commit",
        "pre-commit hook triggers run-doc-sync-check.ps1",
        "Script identifies documentation-relevant changed files",
        "Context is generated in run-logs/doc-sync-context.md",
        "Copilot CLI/agent reviews diffs and decides if docs update is needed",
        "README updates are applied and auto-staged when required",
        "Commit completes with synchronized implementation and documentation"
    )

    # Slide 5: Main components
    Add-BulletsSlide -Presentation $presentation -Title "Main Components" -Bullets @(
        "Git hooks: pre-commit, pre-push, post-merge",
        "Orchestrator: .github/scripts/run-doc-sync-check.ps1",
        "Hook installer: .github/scripts/install-doc-sync-hooks.ps1",
        "Agent fallback: .github/agents/doc-sync.agent.md",
        "Evidence logs: run-logs/doc-sync-context.md and run-logs/doc-sync-report.md"
    )

    # Slide 6: Decision logic
    Add-BulletsSlide -Presentation $presentation -Title "Decision Logic (What Gets Synced)" -Bullets @(
        "Monitors docs-relevant changes: Java, YAML/properties, Docker, scripts, pom.xml",
        "Updates README sections affected by public behavior/configuration changes",
        "Refreshes Javadoc only when changed public Java APIs are stale or missing",
        "Skips full rewrites; keeps edits minimal and traceable"
    )

    # Slide 7: Outcomes and value
    Add-BulletsSlide -Presentation $presentation -Title "Outcomes and Team Value" -Bullets @(
        "Lower risk of stale runbooks and incorrect port/service references",
        "Faster PR reviews because docs are already aligned",
        "Better onboarding with trustworthy root README",
        "Repeatable, low-friction governance for documentation quality"
    )

    # Slide 8: How to use
    Add-BulletsSlide -Presentation $presentation -Title "How The Team Uses It" -Bullets @(
        "Normal path: commit as usual; hook handles sync automatically",
        "Manual fallback: open Copilot Chat and select Documentation Sync agent",
        "Prompt example: sync docs for run-logs/doc-sync-context.md",
        "Bypass option for emergencies: set DOC_SYNC_BYPASS=1 (use sparingly)"
    )

    # Slide 9: Next evolution
    Add-BulletsSlide -Presentation $presentation -Title "Next Evolution" -Bullets @(
        "Add service-level docs checks where useful",
        "Add CI validation to detect README drift on pull requests",
        "Track metrics: auto-updated commits, drift prevented, review time saved"
    )

    # Save as PPTX
    # 24 = ppSaveAsOpenXMLPresentation (.pptx)
    $presentation.SaveAs($resolvedOutput, 24)
    Write-Output "Presentation created: $resolvedOutput"
}
finally {
    if ($presentation -ne $null) {
        $presentation.Close()
        [System.Runtime.Interopservices.Marshal]::ReleaseComObject($presentation) | Out-Null
    }
    if ($powerPoint -ne $null) {
        $powerPoint.Quit() | Out-Null
        [System.Runtime.Interopservices.Marshal]::ReleaseComObject($powerPoint) | Out-Null
    }
    [GC]::Collect()
    [GC]::WaitForPendingFinalizers()
}
