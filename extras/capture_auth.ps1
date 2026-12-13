$env:ANDROID_SERIAL = "emulator-5554"
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$out = Join-Path $PSScriptRoot "screens"
function U($a, $b = "x", $c = "x") { & powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot "ui.ps1") -Action $a -Arg $b -Arg2 $c 2>&1 | ForEach-Object { "$_" } }
function Anims($v) { foreach ($k in "animator_duration_scale", "transition_animation_scale", "window_animation_scale") { & $adb shell settings put global $k $v } }
function Shot($name) {
    & $adb shell screencap -p /sdcard/cap.png
    & $adb pull /sdcard/cap.png (Join-Path $out "$name.png") 2>&1 | Out-Null
    "shot $name  top=" + (((& $adb shell dumpsys activity activities | Select-String "topResumedActivity" | Select-Object -First 1) | Out-String).Trim() -replace '.*com\.subwatch\.app/', '')
}
& $adb shell "am broadcast -a com.android.systemui.demo -e command clock -e hhmm 0941" | Out-Null

Anims 1
& $adb shell am force-stop com.subwatch.app
& $adb shell monkey -p com.subwatch.app -c android.intent.category.LAUNCHER 1 2>&1 | Out-Null
Start-Sleep -Milliseconds 2900
Shot "01_splash"
Start-Sleep 4
Anims 0
U tap tab_settings; Start-Sleep 2
U tap "Log out"; Start-Sleep 2
U tap "Log out"; Start-Sleep 4
Anims 1
Start-Sleep 3
Shot "02_onboarding_1"
& $adb shell input swipe 900 1100 150 1100 220; Start-Sleep 3
Shot "03_onboarding_2"
& $adb shell input swipe 900 1100 150 1100 220; Start-Sleep 3
Shot "04_onboarding_3"
Anims 0
U tap "Create an account"; Start-Sleep 3
Shot "06_signup"
& $adb shell input keyevent 4; Start-Sleep 2
U tap haveAccount; Start-Sleep 3
Shot "05_login"
