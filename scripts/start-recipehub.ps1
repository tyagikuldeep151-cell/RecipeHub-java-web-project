param(
  [string]$TomcatHome = $env:CATALINA_HOME
)

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot

if ([string]::IsNullOrWhiteSpace($TomcatHome)) {
  throw 'Set CATALINA_HOME or pass -TomcatHome pointing to Apache Tomcat 10.1+.'
}

$catalina = Join-Path $TomcatHome 'bin\catalina.bat'
$war = Join-Path $projectRoot 'target\recipehub.war'
$runtimeBase = Join-Path $projectRoot 'runtime\tomcat-base'
$deployTarget = Join-Path $runtimeBase 'webapps\recipehub.war'
$databasePath = Join-Path $projectRoot 'data\recipehub'

if (-not (Test-Path -LiteralPath $catalina)) {
  throw "Tomcat Catalina script was not found: $catalina"
}
if (-not (Test-Path -LiteralPath $war)) {
  throw "WAR file was not found. Run 'mvn package' first: $war"
}

if (-not (Test-Path -LiteralPath $runtimeBase)) {
  New-Item -ItemType Directory -Path $runtimeBase | Out-Null
}
foreach ($directory in @('logs', 'temp', 'webapps', 'work')) {
  $path = Join-Path $runtimeBase $directory
  if (-not (Test-Path -LiteralPath $path)) {
    New-Item -ItemType Directory -Path $path | Out-Null
  }
}
$runtimeConf = Join-Path $runtimeBase 'conf'
if (-not (Test-Path -LiteralPath $runtimeConf)) {
  Copy-Item -LiteralPath (Join-Path $TomcatHome 'conf') -Destination $runtimeConf -Recurse
}

if ([string]::IsNullOrWhiteSpace($env:JAVA_HOME)) {
  $java = Get-Command java.exe -ErrorAction SilentlyContinue
  if ($java) {
    $env:JAVA_HOME = Split-Path (Split-Path $java.Source -Parent) -Parent
  }
}
if ([string]::IsNullOrWhiteSpace($env:JAVA_HOME)) {
  throw 'JAVA_HOME is not set and Java could not be located.'
}

$env:CATALINA_HOME = $TomcatHome
$env:CATALINA_BASE = $runtimeBase
$env:CATALINA_OPTS = "-Drecipehub.db=$databasePath"
Copy-Item -LiteralPath $war -Destination $deployTarget -Force
Start-Process -FilePath 'cmd.exe' -ArgumentList '/c', 'call', "`"$catalina`"", 'run' `
  -WorkingDirectory (Join-Path $TomcatHome 'bin') -WindowStyle Hidden

Write-Host "RecipeHub deployed. Open http://localhost:8080/recipehub/ after Tomcat finishes starting."
