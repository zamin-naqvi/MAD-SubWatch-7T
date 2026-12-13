param([string]$Message, [string[]]$Paths)
Set-Location (Split-Path -Parent $PSScriptRoot)
if (-not (Test-Path ".git")) {
    git init -b main | Out-Null
    git config user.name "Syed Zaman Abbas Naqvi"
    git config user.email "190617844+zamin-naqvi@users.noreply.github.com"
}
foreach ($p in $Paths) { git add -- $p }
$staged = git diff --cached --name-only
if ($staged) {
    git commit -q -m $Message
    "committed: $Message ($(@($staged).Count) files)"
} else {
    "nothing to commit for: $Message"
}
