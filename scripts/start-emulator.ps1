$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$sdkRoot = Join-Path $projectRoot ".android-sdk"
$emulator = Join-Path $sdkRoot "emulator\emulator.exe"
$env:ANDROID_AVD_HOME = Join-Path $projectRoot ".android-avd"
$avdName = "CuratorAVDLocal"

if (-not (Test-Path $emulator)) {
    throw "Emulator binary not found at $emulator"
}

Start-Process -FilePath $emulator -ArgumentList "-avd $avdName -no-snapshot -gpu swiftshader_indirect"
Write-Host "Started emulator: $avdName"
