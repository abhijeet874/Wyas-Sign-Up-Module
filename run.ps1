param(
    [string]$Tags = "@signup",
    [string]$Udid = ""
)

$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

if (-not $env:ANDROID_HOME) { $env:ANDROID_HOME = "D:\Android\Sdk" }
$env:Path = "$env:ANDROID_HOME\platform-tools;" + $env:Path

$appiumUrl = "http://127.0.0.1:4723"

function Test-Appium {
    try { Invoke-RestMethod -Uri "$appiumUrl/status" -TimeoutSec 3 | Out-Null; return $true } catch { return $false }
}

if (-not (adb devices | Select-String "\sdevice$")) {
    Write-Host "No phone found: plug it in, unlock it and allow USB debugging." -ForegroundColor Red
    exit 1
}

if (-not (Test-Appium)) {
    $appium = Join-Path $PSScriptRoot "node_modules\.bin\appium.cmd"
    if (-not (Test-Path $appium)) { $appium = "appium.cmd" }
    Write-Host "Starting Appium (log: target\appium.log)"
    New-Item -ItemType Directory -Force target | Out-Null
    Start-Process -FilePath $appium -RedirectStandardOutput "target\appium.log" -RedirectStandardError "target\appium-error.log" -WindowStyle Hidden
    for ($i = 0; $i -lt 40 -and -not (Test-Appium); $i++) { Start-Sleep -Seconds 1 }
    if (-not (Test-Appium)) { Write-Host "Appium did not start, see target\appium.log" -ForegroundColor Red; exit 1 }
}

$mvnArgs = @("clean", "test", "-Dcucumber.filter.tags=$Tags")
if ($Udid) { $mvnArgs += "-Ddevice.udid=$Udid" }
$ErrorActionPreference = "Continue"
& mvn.cmd @mvnArgs
exit $LASTEXITCODE
