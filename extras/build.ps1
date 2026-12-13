param([string]$Task = "assembleDebug")
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root
$log = Join-Path $PSScriptRoot "build.log"
& .\gradlew.bat $Task --console=plain *> $log
"EXIT $LASTEXITCODE" | Out-File -Append $log
