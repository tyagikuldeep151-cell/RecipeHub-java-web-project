param(
  [Parameter(Mandatory = $true)]
  [string]$TomcatHome
)

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$startScript = Join-Path $PSScriptRoot 'start-recipehub.ps1'
$runtimeBase = Join-Path $projectRoot 'runtime\tomcat-base'
$logPath = Join-Path $runtimeBase 'logs\watchdog.log'
$urls = @(
  'http://localhost:8080/recipehub/',
  'http://localhost:8080/recipehub/api/recipes'
)

New-Item -ItemType Directory -Path (Split-Path -Parent $logPath) -Force | Out-Null

function Test-RecipeHubHealth {
  foreach ($url in $urls) {
    try {
      $request = [System.Net.HttpWebRequest]::Create($url)
      $request.Timeout = 3000
      $response = $request.GetResponse()
      try {
        if ([int]$response.StatusCode -ne 200) {
          return $false
        }
      } finally {
        $response.Close()
      }
    } catch {
      return $false
    }
  }
  return $true
}

while ($true) {
  if (-not (Test-RecipeHubHealth)) {
    try {
      & $startScript -TomcatHome $TomcatHome *> $null
    } catch {
      Add-Content -LiteralPath $logPath -Value ("{0:u} RecipeHub recovery attempt failed: {1}" -f (Get-Date), $_.Exception.Message)
    }
  }
  Start-Sleep -Seconds 10
}
