Set-Location (Split-Path -Parent $PSScriptRoot)
$c = Join-Path $PSScriptRoot "commit.ps1"
& $c "Use real Button views for main actions" @("app/src/main/res/values/styles.xml", "app/src/main/res/layout/view_empty.xml", "app/src/main/res/layout/activity_onboarding.xml")
& $c "Add use case and architecture diagrams (draw.io)" @("docs/diagrams", "extras/diagrams.py")
& $c "Add README with features, lab coverage and screenshots" @("README.md", "docs/screens", "extras/frame_all.py")
& $c "Add screenshot capture and test scripts" @("extras")
git push origin main 2>&1 | Select-Object -Last 1 | ForEach-Object { "$_" }
git log --oneline | Measure-Object | ForEach-Object { "commits: " + $_.Count }
