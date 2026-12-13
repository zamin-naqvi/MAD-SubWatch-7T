$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$running = (& $adb devices) -join " "
if ($running -notmatch "emulator-5554\s+device") {
    Start-Process "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe" -ArgumentList "-avd", "lb_tierb", "-skin", "1080x2340", "-no-snapshot-save", "-no-boot-anim", "-no-audio" -WindowStyle Minimized
}
for ($i = 0; $i -lt 60; $i++) {
    Start-Sleep 5
    $d = (& $adb devices) -join " "
    $b = & $adb -s emulator-5554 shell getprop sys.boot_completed 2>$null
    if ($b -match "1" -and $d -match "emulator-5554\s+device") { "ready after $($i * 5)s"; break }
}
Start-Sleep 10
$env:ANDROID_SERIAL = "emulator-5554"
& $adb shell settings put global sysui_demo_allowed 1
foreach ($c in @("-e command enter", "-e command clock -e hhmm 0941", "-e command battery -e level 100 -e plugged false", "-e command network -e wifi show -e level 4", "-e command network -e mobile show -e datatype none -e level 4", "-e command notifications -e visible false")) { & $adb shell "am broadcast -a com.android.systemui.demo $c" | Out-Null }
"install: " + ((& $adb install -r (Join-Path $PSScriptRoot "..\app\build\outputs\apk\debug\app-debug.apk") 2>&1 | ForEach-Object { "$_" }) -join " ")
