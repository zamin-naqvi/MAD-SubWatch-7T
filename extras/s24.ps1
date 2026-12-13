$s = "adb-RFCX11BB8HT-CmVz2A._adb-tls-connect._tcp"
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$apk = Join-Path $PSScriptRoot "..\app\build\outputs\apk\debug\app-debug.apk"
"model: " + (& $adb -s $s shell getprop ro.product.model)
"install: " + ((& $adb -s $s install -r $apk 2>&1 | ForEach-Object { "$_" }) -join " ")
& $adb -s $s logcat -c
& $adb -s $s shell am force-stop com.subwatch.app
& $adb -s $s shell monkey -p com.subwatch.app -c android.intent.category.LAUNCHER 1 2>&1 | Out-Null
Start-Sleep 6
"top: " + ((& $adb -s $s shell dumpsys activity activities | Select-String "topResumedActivity" | Select-Object -First 1).ToString().Trim())
"crash lines: " + ((& $adb -s $s logcat -d -b crash | Select-String "subwatch").Count)
