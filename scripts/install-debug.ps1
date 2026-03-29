$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$sdkRoot = Join-Path $projectRoot ".android-sdk"
$adb = Join-Path $sdkRoot "platform-tools\adb.exe"
$apk = Join-Path $projectRoot "app\build\outputs\apk\debug\app-debug.apk"

if (-not (Test-Path $adb)) {
    throw "adb was not found at $adb"
}

if (-not (Test-Path $apk)) {
    throw "Debug APK not found. Run scripts/build-debug.ps1 first."
}

& $adb devices
& $adb install -r $apk
