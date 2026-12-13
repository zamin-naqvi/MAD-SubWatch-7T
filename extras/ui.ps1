param(
    [string]$Action = "dump",
    [string]$Arg = "",
    [string]$Arg2 = ""
)
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"

function Get-Nodes {
    for ($try = 0; $try -lt 5; $try++) {
        & $adb shell rm -f /sdcard/sw_ui.xml 2>$null | Out-Null
        & $adb shell uiautomator dump /sdcard/sw_ui.xml 2>$null | Out-Null
        $xml = (& $adb shell cat /sdcard/sw_ui.xml 2>$null) -join ""
        if ($xml -match "<hierarchy") {
            $doc = New-Object System.Xml.XmlDocument
            $doc.LoadXml($xml)
            return $doc.SelectNodes("//node")
        }
        Start-Sleep -Milliseconds 800
    }
    return @()
}

function Center($b) {
    $m = [regex]::Match($b, "\[(\d+),(\d+)\]\[(\d+),(\d+)\]")
    $x = ([int]$m.Groups[1].Value + [int]$m.Groups[3].Value) / 2
    $y = ([int]$m.Groups[2].Value + [int]$m.Groups[4].Value) / 2
    return @([int]$x, [int]$y)
}

function Find($q) {
    $nodes = Get-Nodes
    foreach ($n in $nodes) {
        $t = $n.GetAttribute("text"); $d = $n.GetAttribute("content-desc"); $r = $n.GetAttribute("resource-id")
        if ($t -eq $q -or $d -eq $q -or $r -eq "com.subwatch.app:id/$q") { return $n }
    }
    foreach ($n in $nodes) {
        $t = $n.GetAttribute("text"); $d = $n.GetAttribute("content-desc")
        if (($t -and $t.Contains($q)) -or ($d -and $d.Contains($q))) { return $n }
    }
    return $null
}

switch ($Action) {
    "dump" {
        foreach ($n in Get-Nodes) {
            $t = $n.GetAttribute("text"); $d = $n.GetAttribute("content-desc"); $r = $n.GetAttribute("resource-id").Replace("com.subwatch.app:id/", "")
            if ($t -or $d -or ($r -and $Arg -eq "all")) { "{0} | {1} | {2} | {3}" -f $r, $t, $d, $n.GetAttribute("bounds") }
        }
    }
    "tap" {
        $n = Find $Arg
        if ($n -eq $null) { "NOT FOUND: $Arg"; exit 1 }
        $c = Center $n.GetAttribute("bounds")
        & $adb shell input tap $c[0] $c[1]
        "TAPPED $Arg at $($c[0]),$($c[1])"
    }
    "type" {
        $n = Find $Arg
        if ($n -eq $null) { "NOT FOUND: $Arg"; exit 1 }
        $c = Center $n.GetAttribute("bounds")
        & $adb shell input tap $c[0] $c[1]
        Start-Sleep -Milliseconds 1500
        & $adb shell input keycombination 113 29
        Start-Sleep -Milliseconds 500
        $txt = $Arg2.Replace(" ", "%s")
        & $adb shell input text "$txt"
        "TYPED into $Arg"
    }
    "top" {
        (& $adb shell dumpsys activity activities | Select-String "topResumedActivity").ToString().Trim()
    }
    "shot" {
        $top = (& $adb shell dumpsys activity activities | Select-String "topResumedActivity").ToString()
        if ($top -notmatch "com.subwatch.app") { "SKIP: top is not SubWatch: $top"; exit 1 }
        & $adb shell screencap -p /sdcard/sw_shot.png
        & $adb pull /sdcard/sw_shot.png $Arg | Out-Null
        "SAVED $Arg"
    }
    "crash" {
        & $adb logcat -d -b crash | Select-Object -Last 60
    }
}
