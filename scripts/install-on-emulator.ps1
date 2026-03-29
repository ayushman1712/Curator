$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$sdkRoot = Join-Path $projectRoot ".android-sdk"
$env:ANDROID_AVD_HOME = Join-Path $projectRoot ".android-avd"
$adb = Join-Path $sdkRoot "platform-tools\adb.exe"
$apk = Join-Path $projectRoot "app\build\outputs\apk\debug\app-debug.apk"

if (-not (Test-Path $adb)) {
    throw "adb was not found at $adb"
}
if (-not (Test-Path $apk)) {
    throw "Debug APK not found. Run scripts/build-debug.ps1 first."
}

& $adb start-server | Out-Null
Write-Host "Waiting for emulator device..."
& $adb wait-for-device

$maxChecks = 120
for ($i = 0; $i -lt $maxChecks; $i++) {
    $boot = (& $adb shell getprop sys.boot_completed).Trim()
    if ($boot -eq "1") { break }
    Start-Sleep -Seconds 2
}

Write-Host "Installing APK..."
& $adb install -r $apk
Write-Host "Install complete."
