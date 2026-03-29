$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$env:GRADLE_USER_HOME = Join-Path $projectRoot ".gradle-user-home"
Push-Location $projectRoot
try {
    & .\gradlew.bat assembleDebug
}
finally {
    Pop-Location
}
