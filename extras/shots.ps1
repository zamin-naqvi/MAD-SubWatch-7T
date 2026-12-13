$env:ANDROID_SERIAL = "emulator-5554"
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$shots = Join-Path $PSScriptRoot "mockup\shots"
function U($a, $b = "x") { & powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot "ui.ps1") -Action $a -Arg $b -Arg2 x 2>&1 | ForEach-Object { "$_" } }
foreach ($k in "animator_duration_scale", "transition_animation_scale", "window_animation_scale") { & $adb shell settings put global $k 0 }
& $adb shell "am broadcast -a com.android.systemui.demo -e command clock -e hhmm 0941" | Out-Null
U tap navHome; Start-Sleep 2
& $adb shell input swipe 540 700 540 1900 200; Start-Sleep 2
U shot (Join-Path $shots "home.png")
U tap navSubs; Start-Sleep 2
U tap "Netflix"; Start-Sleep 3
U top
U shot (Join-Path $shots "detail.png")
& $adb shell input keyevent 4; Start-Sleep 2
U tap navAnalytics; Start-Sleep 3
U shot (Join-Path $shots "analytics.png")
U tap navHome; Start-Sleep 1
foreach ($k in "animator_duration_scale", "transition_animation_scale", "window_animation_scale") { & $adb shell settings put global $k 1 }
Get-ChildItem $shots | ForEach-Object { "$($_.Name) $($_.Length) $($_.LastWriteTime)" }
