$env:ANDROID_SERIAL = "emulator-5554"
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
function U($a, $b = "x", $c = "x") { & powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot "ui.ps1") -Action $a -Arg $b -Arg2 $c 2>&1 | ForEach-Object { "$_" } }
function Top { ((& $adb shell dumpsys activity activities | Select-String "topResumedActivity" | Select-Object -First 1).ToString().Trim()) -replace '.*com\.subwatch\.app/', '' }
function Anims($v) { foreach ($k in "animator_duration_scale", "transition_animation_scale", "window_animation_scale") { & $adb shell settings put global $k $v } }
function TapXY($x, $y) { & $adb shell input tap $x $y }

& $adb logcat -c
Anims 1
& $adb shell am force-stop com.subwatch.app
& $adb shell monkey -p com.subwatch.app -c android.intent.category.LAUNCHER 1 2>&1 | Out-Null
Start-Sleep 1
"t+1s: " + (Top)
Start-Sleep 4
"t+5s: " + (Top)
Anims 0
Start-Sleep 1
if ((Top) -match "Onboarding") {
    U tap haveAccount
    Start-Sleep 3
}
"login screen: " + (Top)
U type email "zaman.demo@subwatch.app"
U type password "Demo@1234"
& $adb shell input keyevent 66
Start-Sleep 8
"after login: " + (Top)
"--- nav bar"
U dump all | Select-String "tab_|bottomNav|navIndicator"
"--- home toasts / avatar"
U dump all | Select-String "avatarImg|greeting"
U tap tab_subs
Start-Sleep 2
"--- subs tab"
U dump | Select-String "countLabel|All |Active |Paused "
U tap "Paused"
Start-Sleep 3
U dump | Select-String "countLabel"
U tap "All"
Start-Sleep 2
"--- swipe delete"
$n = U dump | Select-String "name \| " | Select-Object -First 1
"first row: $n"
& $adb shell input swipe 900 1000 150 1000 250
Start-Sleep 2
U dump | Select-String "Delete|Cancel"
U tap "Cancel"
Start-Sleep 2
U dump | Select-String "countLabel"
"--- settings / activity log"
U tap tab_settings
Start-Sleep 2
U tap "Activity history"
Start-Sleep 4
"activity screen: " + (Top)
U dump | Select-String "actTitle|No activity" | Select-Object -First 5
& $adb shell input keyevent 4
Start-Sleep 2
U tap tab_home
Anims 1
"--- crashes"
& $adb logcat -d -b crash | Select-String "subwatch|FATAL" | Select-Object -First 8 | ForEach-Object { "$_" }
