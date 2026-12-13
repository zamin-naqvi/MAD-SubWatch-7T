$env:ANDROID_SERIAL = "emulator-5554"
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
function U($a, $b = "x") { & powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot "ui.ps1") -Action $a -Arg $b -Arg2 x 2>&1 | ForEach-Object { "$_" } }
& $adb install -r (Join-Path $PSScriptRoot "..\app\build\outputs\apk\debug\app-debug.apk") 2>&1 | Select-Object -Last 1 | ForEach-Object { "$_" }
& $adb shell pm clear com.subwatch.app | Out-Null
foreach ($k in "animator_duration_scale", "transition_animation_scale", "window_animation_scale") { & $adb shell settings put global $k 0 }
& $adb logcat -c
& $adb shell monkey -p com.subwatch.app -c android.intent.category.LAUNCHER 1 2>&1 | Out-Null
Start-Sleep 5
"--- onboarding"
U dump | Select-String "phone|title|createAccount"
U tap "Create an account"; Start-Sleep 3
"--- signup"
U dump | Select-String "SubWatch|Create your account|back"
& $adb shell input keyevent 4; Start-Sleep 2
U tap "Have an account? Log in"; Start-Sleep 3
"--- login"
U dump | Select-String "SubWatch|Every subscription|Welcome back|back"
"--- crashes"
& $adb logcat -d -b crash | Select-String "subwatch" | Select-Object -First 5 | ForEach-Object { "$_" }
foreach ($k in "animator_duration_scale", "transition_animation_scale", "window_animation_scale") { & $adb shell settings put global $k 1 }
