$ErrorActionPreference = 'Stop'
$toolsDir = Join-Path $env:LOCALAPPDATA 'IHM-MPU6050\tools'
$jdk = Get-ChildItem -LiteralPath $toolsDir -Directory -Filter 'jdk-*' -ErrorAction SilentlyContinue | Sort-Object Name -Descending | Select-Object -First 1
if ($jdk) {
    $env:JAVA_HOME = $jdk.FullName
    $env:Path = (Join-Path $env:JAVA_HOME 'bin') + ';' + $env:Path
}
$maven = Get-Command mvn.cmd -ErrorAction SilentlyContinue | Select-Object -ExpandProperty Source
if (!$maven) {
    $maven = Join-Path $toolsDir 'apache-maven-3.9.11\bin\mvn.cmd'
    if (!(Test-Path -LiteralPath $maven)) { throw 'Configure o Maven e um JDK 17 ou superior.' }
}
Push-Location -LiteralPath $PSScriptRoot
try {
    & $maven --batch-mode clean verify
    if ($LASTEXITCODE -ne 0) { throw "Maven encerrou com codigo $LASTEXITCODE." }
    New-Item -ItemType Directory -Path dist -Force | Out-Null
    Copy-Item -LiteralPath 'target/pato-interativo-1.0.0.jar' -Destination 'dist/pato-interativo.jar' -Force
} finally {
    Pop-Location
}
