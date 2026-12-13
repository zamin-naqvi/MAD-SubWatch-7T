param([string]$Plan)
$env:ANDROID_SERIAL = "emulator-5554"
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
function U($a, $b = "x", $c = "x") { & powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot "ui.ps1") -Action $a -Arg $b -Arg2 $c 2>&1 | ForEach-Object { "$_" } }
foreach ($line in ($Plan -split ";")) {
    $p = $line.Trim()
    if (-not $p) { continue }
    $parts = $p -split "\|"
    $cmd = $parts[0]
    ">> $p"
    switch ($cmd) {
        "top" { ((& $adb shell dumpsys activity activities | Select-String "topResumedActivity" | Select-Object -First 1) | Out-String).Trim() }
        "dump" { U dump $(if ($parts.Count -gt 1) { $parts[1] } else { "x" }) }
        "grep" { U dump all | Select-String $parts[1] | ForEach-Object { "$_" } }
        "tap" { U tap $parts[1] }
        "type" { U type $parts[1] $parts[2] }
        "xy" { & $adb shell input tap $parts[1] $parts[2] }
        "key" { & $adb shell input keyevent $parts[1] }
        "swipe" { & $adb shell input swipe $parts[1] $parts[2] $parts[3] $parts[4] 250 }
        "sleep" { Start-Sleep -Milliseconds ([int]$parts[1]) }
        "anim" { foreach ($k in "animator_duration_scale", "transition_animation_scale", "window_animation_scale") { & $adb shell settings put global $k $parts[1] } }
        "launch" { & $adb shell am force-stop com.subwatch.app; & $adb shell monkey -p com.subwatch.app -c android.intent.category.LAUNCHER 1 2>&1 | Out-Null }
        "shot" { U shot (Join-Path $PSScriptRoot ("mockup\shots\" + $parts[1] + ".png")) }
        "crash" { & $adb logcat -d -b crash | Select-String "com.subwatch" | Select-Object -First 8 | ForEach-Object { "$_" } }
        "clearlog" { & $adb logcat -c }
        "app" { & $adb logcat -d | Select-String "AndroidRuntime: (FATAL|Caused|\s+at com.subwatch)|E SubWatch|W Firestore|E Firestore|FirebaseAuth" | Select-Object -Last 12 | ForEach-Object { "$_" } }
    }
}
