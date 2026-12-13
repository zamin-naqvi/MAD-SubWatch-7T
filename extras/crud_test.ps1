$env:ANDROID_SERIAL = "emulator-5554"
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$out = Join-Path $PSScriptRoot "screens"
function U($a, $b = "x", $c = "x") { & powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot "ui.ps1") -Action $a -Arg $b -Arg2 $c 2>&1 | ForEach-Object { "$_" } }
function Top { (((& $adb shell dumpsys activity activities | Select-String "topResumedActivity" | Select-Object -First 1) | Out-String).Trim() -replace '.*com\.subwatch\.app/', '') }
function Shot($name) { & $adb shell screencap -p /sdcard/cap.png; & $adb pull /sdcard/cap.png (Join-Path $out "$name.png") 2>&1 | Out-Null; "shot $name top=" + (Top) }
function Toasts { & $adb logcat -d | Select-String "Toast|SHOW_TOAST|showToast" | Select-Object -Last 3 | ForEach-Object { "   " + $_.Line.Substring([Math]::Min(31, $_.Line.Length)) } }
foreach ($k in "animator_duration_scale", "transition_animation_scale", "window_animation_scale") { & $adb shell settings put global $k 0 }
"start: " + (Top)
U grep email
$n = U dump | Select-String "^email \|"
"email field: $n"
& $adb shell input tap 540 1702; Start-Sleep 2
& $adb shell input text "Demo@1234"; Start-Sleep 1
& $adb shell input keyevent 66; Start-Sleep 9
"after login: " + (Top)
& $adb logcat -c
U tap tab_subs; Start-Sleep 2
U tap addBtn; Start-Sleep 3
"editor: " + (Top)
U tap "Disney+"; Start-Sleep 1
U dump | Select-String "pName|pPrice"
U tap saveBtn; Start-Sleep 4
"after save: " + (Top)
U dump | Select-String "Disney"
U dump all | Select-String "toggle" | Select-Object -First 2
$t = U dump all | Select-String "^toggle" | Select-Object -First 1
"first toggle: $t"
if ($t -match "\[(\d+),(\d+)\]\[(\d+),(\d+)\]") {
    $x = ([int]$Matches[1] + [int]$Matches[3]) / 2; $y = ([int]$Matches[2] + [int]$Matches[4]) / 2
    & $adb shell input tap $x $y; Start-Sleep 3
    & $adb shell input tap $x $y; Start-Sleep 3
}
U tap "Disney+"; Start-Sleep 3
"detail: " + (Top)
U tap moreBtn; Start-Sleep 2
U tap "Delete"; Start-Sleep 2
U tap "Delete"; Start-Sleep 4
"after delete: " + (Top)
U dump | Select-String "Disney"
U tap tab_settings; Start-Sleep 2
U tap "Activity history"; Start-Sleep 5
U dump | Select-String "actTitle|No activity" | Select-Object -First 6
Shot "18_activity"
& $adb shell input keyevent 4; Start-Sleep 2
U tap tab_home; Start-Sleep 1
"--- crashes"
& $adb logcat -d -b crash | Select-String "com.subwatch" | Select-Object -First 5 | ForEach-Object { "$_" }
