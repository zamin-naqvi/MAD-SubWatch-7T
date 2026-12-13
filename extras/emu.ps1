param([string]$Step = "install")
$env:ANDROID_SERIAL = "emulator-5554"
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$here = $PSScriptRoot
function U($a, $b = "x", $c = "x") { & powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $here "ui.ps1") -Action $a -Arg $b -Arg2 $c 2>&1 | ForEach-Object { "$_" } }
function Top { (& $adb shell dumpsys activity activities | Select-String "topResumedActivity").ToString().Trim() }

switch ($Step) {
    "install" {
        & $adb install -r (Join-Path $here "..\app\build\outputs\apk\debug\app-debug.apk") 2>&1 | Select-Object -Last 1 | ForEach-Object { "$_" }
        & $adb logcat -c
        & $adb shell am force-stop com.subwatch.app
        & $adb shell monkey -p com.subwatch.app -c android.intent.category.LAUNCHER 1 2>&1 | Out-Null
        Start-Sleep 6
        Top
    }
    "closetest" {
        U tap navSubs; Start-Sleep 2
        U tap addBtn; Start-Sleep 3
        Top
        U tap closeBtn; Start-Sleep 2
        Top
        U tap addBtn; Start-Sleep 3
        & $adb shell input keyevent 4; Start-Sleep 2
        Top
        U dump | Select-String "addBtn|modeBtn"
        & $adb logcat -d -b crash | Select-Object -Last 20 | ForEach-Object { "$_" }
    }
    "shots" {
        $shots = Join-Path $here "mockup\shots"
        U tap navHome; Start-Sleep 2
        & $adb shell input swipe 540 700 540 1900 250; Start-Sleep 2
        U shot (Join-Path $shots "home.png")
        U tap navSubs; Start-Sleep 2
        U tap "Netflix"; Start-Sleep 4
        Top
        U shot (Join-Path $shots "detail.png")
        & $adb shell input keyevent 4; Start-Sleep 2
        U tap navAnalytics; Start-Sleep 4
        U shot (Join-Path $shots "analytics.png")
        U tap navHome; Start-Sleep 1
    }
}
