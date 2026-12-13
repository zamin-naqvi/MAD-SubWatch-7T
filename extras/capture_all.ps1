$env:ANDROID_SERIAL = "emulator-5554"
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$out = Join-Path $PSScriptRoot "screens"
New-Item -ItemType Directory -Force $out | Out-Null
function U($a, $b = "x", $c = "x") { & powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot "ui.ps1") -Action $a -Arg $b -Arg2 $c 2>&1 | ForEach-Object { "$_" } }
function Anims($v) { foreach ($k in "animator_duration_scale", "transition_animation_scale", "window_animation_scale") { & $adb shell settings put global $k $v } }
function Shot($name) {
    & $adb shell screencap -p /sdcard/cap.png
    & $adb pull /sdcard/cap.png (Join-Path $out "$name.png") 2>&1 | Out-Null
    "shot $name  top=" + (((& $adb shell dumpsys activity activities | Select-String "topResumedActivity" | Select-Object -First 1) | Out-String).Trim() -replace '.*com\.subwatch\.app/', '')
}
function Launch { & $adb shell am force-stop com.subwatch.app; & $adb shell monkey -p com.subwatch.app -c android.intent.category.LAUNCHER 1 2>&1 | Out-Null }
& $adb shell "am broadcast -a com.android.systemui.demo -e command clock -e hhmm 0941" | Out-Null

Anims 0
Launch; Start-Sleep 7
U tap tab_home; Start-Sleep 2
& $adb shell input swipe 540 700 540 1900 200; Start-Sleep 2
Shot "07_home"
U tap bell; Start-Sleep 2
Shot "08_notifications"
& $adb shell input keyevent 4; Start-Sleep 2
U tap tab_subs; Start-Sleep 3
Shot "09_subscriptions"
U tap modeBtn; Start-Sleep 3
Shot "10_wallet"
U tap modeBtn; Start-Sleep 2
U tap "Netflix"; Start-Sleep 3
Shot "11_detail"
U tap editBtn; Start-Sleep 3
Shot "13_edit"
& $adb shell input keyevent 4; Start-Sleep 2
U tap moreBtn; Start-Sleep 2
Shot "14_more_sheet"
U tap "Delete"; Start-Sleep 2
Shot "15_delete_dialog"
U tap "Cancel"; Start-Sleep 1
& $adb shell input keyevent 4; Start-Sleep 2
U tap addBtn; Start-Sleep 3
Shot "12_add"
& $adb shell input keyevent 4; Start-Sleep 2
U tap tab_analytics; Start-Sleep 4
Shot "16_analytics"
U tap tab_settings; Start-Sleep 3
Shot "17_settings"
U tap "Activity history"; Start-Sleep 4
Shot "18_activity"
& $adb shell input keyevent 4; Start-Sleep 2
U tap tab_home; Start-Sleep 1
