$env:ANDROID_SERIAL = "emulator-5554"
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
function Top { ((& $adb shell dumpsys activity activities | Select-String "topResumedActivity").ToString().Trim()) -replace '.*com\.subwatch\.app/', '' }
function Dump {
    foreach ($k in "animator_duration_scale") { & $adb shell settings put global $k 0 }
    Start-Sleep 1
    & powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot "ui.ps1") -Action dump -Arg x -Arg2 x 2>&1 | Select-String "Add subscription|Switch view|Back" | ForEach-Object { "   $_" }
    & $adb shell settings put global animator_duration_scale 1
}
& $adb logcat -c
& $adb shell input tap 460 2150; Start-Sleep 2
"tab: " + (Top)
& $adb shell input tap 970 226; Start-Sleep 3
"after add tap: " + (Top)
& $adb shell input tap 110 226; Start-Sleep 2
"after close X: " + (Top)
Dump
& $adb shell input tap 970 226; Start-Sleep 3
"after add tap: " + (Top)
& $adb shell input keyevent 4; Start-Sleep 2
"after back key: " + (Top)
Dump
"crashes:"
& $adb logcat -d -b crash | Select-String "subwatch" | Select-Object -First 5 | ForEach-Object { "$_" }
