$env:ANDROID_SERIAL = "adb-RFCX11BB8HT-CmVz2A._adb-tls-connect._tcp"
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
function U($a, $b = "x") { & powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot "ui.ps1") -Action $a -Arg $b -Arg2 x 2>&1 | ForEach-Object { "$_" } }
& $adb install -r (Join-Path $PSScriptRoot "..\app\build\outputs\apk\debug\app-debug.apk") 2>&1 | Select-Object -Last 1 | ForEach-Object { "$_" }
& $adb logcat -c
& $adb shell am force-stop com.subwatch.app
& $adb shell monkey -p com.subwatch.app -c android.intent.category.LAUNCHER 1 2>&1 | Out-Null
Start-Sleep 5
U top
"--- crashes"
& $adb logcat -d -b crash | Select-String "subwatch" | Select-Object -First 5 | ForEach-Object { "$_" }
