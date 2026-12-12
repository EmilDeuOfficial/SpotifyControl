# Builds every 26.x variant and packs them into versions/v<version>/SpotifyControl_<version>_26.x.jar.
if (-not $env:JAVA_HOME -or $env:JAVA_HOME -notmatch 'jdk-2[5-9]') {
    $env:JAVA_HOME = 'C:\Program Files\Java\jdk-26'
}
Set-Location $PSScriptRoot
foreach ($mc in @('26.1', '26.2', '26.3', '26.4')) {
    Write-Output "=== $mc"
    & .\gradlew.bat build "-Pmc=$mc" --console=plain -q
    if ($LASTEXITCODE -ne 0) { Write-Output "FAILED $mc"; exit 1 }
}
& .\gradlew.bat universalJar --console=plain -q
if ($LASTEXITCODE -ne 0) { Write-Output "FAILED bundle"; exit 1 }
