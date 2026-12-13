param([switch]$NoLaunch)
$root = Split-Path -Parent $PSScriptRoot
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot "build.ps1")
$log = Get-Content (Join-Path $PSScriptRoot "build.log")
$errors = $log | Select-String -Pattern "error:|e: |What went wrong|FAILED" -Context 0,4
if (($log -join "`n") -notmatch "BUILD SUCCESSFUL") { $errors | Select-Object -First 40; "BUILD FAILED"; exit 1 }
"BUILD OK"
& $adb install -r (Join-Path $root "app\build\outputs\apk\debug\app-debug.apk") | Select-Object -Last 1
if (-not $NoLaunch) {
    & $adb logcat -c
    & $adb shell am force-stop com.subwatch.app
    & $adb shell monkey -p com.subwatch.app -c android.intent.category.LAUNCHER 1 | Out-Null
    Start-Sleep 4
    (& $adb shell dumpsys activity activities | Select-String "topResumedActivity").ToString().Trim()
    & $adb logcat -d -b crash | Select-Object -Last 30
}
