param(
  [string]$TomcatHome = $env:CATALINA_HOME
)

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$runtimeBase = Join-Path $projectRoot 'runtime\tomcat-base'
$homepageUrl = 'http://localhost:8080/recipehub/'
$recipesApiUrl = 'http://localhost:8080/recipehub/api/recipes'

function Get-HttpStatusCode {
  param([Parameter(Mandatory = $true)][string]$Url)

  $request = [System.Net.HttpWebRequest]::Create($Url)
  $request.Timeout = 2000
  try {
    $response = $request.GetResponse()
    try {
      return [int]$response.StatusCode
    } finally {
      $response.Close()
    }
  } catch [System.Net.WebException] {
    if ($_.Exception.Response) {
      try {
        return [int]$_.Exception.Response.StatusCode
      } finally {
        $_.Exception.Response.Close()
      }
    }
    return 0
  }
}

$listeners = @(Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue)
if ($listeners.Count -gt 0) {
  $homepageStatus = Get-HttpStatusCode -Url $homepageUrl
  $recipesStatus = Get-HttpStatusCode -Url $recipesApiUrl
  if ($homepageStatus -eq 200 -and $recipesStatus -eq 200) {
    Write-Host "RecipeHub is already running and healthy at $homepageUrl"
    return
  }

  $ownerId = $listeners[0].OwningProcess
  $owner = Get-Process -Id $ownerId -ErrorAction SilentlyContinue
  $ownerName = if ($owner) { $owner.ProcessName } else { 'unknown process' }
  throw "Port 8080 is already in use by $ownerName (PID $ownerId), but RecipeHub is not healthy (homepage HTTP $homepageStatus, recipes API HTTP $recipesStatus). Stop the conflicting service or inspect its logs before retrying."
}

if ([string]::IsNullOrWhiteSpace($TomcatHome)) {
  throw 'Set CATALINA_HOME or pass -TomcatHome pointing to Apache Tomcat 10.1+.'
}

$catalina = Join-Path $TomcatHome 'bin\catalina.bat'
$war = Join-Path $projectRoot 'target\recipehub.war'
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
  if (-not $java) {
    throw 'Set JAVA_HOME to a Java 17+ installation, or put a working java.exe on PATH.'
  }
  $javaPath = $java.Source
} else {
  $javaPath = Join-Path $env:JAVA_HOME 'bin\java.exe'
}
if (-not (Test-Path -LiteralPath $javaPath)) {
  throw "Java executable was not found: $javaPath"
}

$javaCommand = '"' + $javaPath + '" -XshowSettings:properties -version 2>&1'
$javaDetails = & $env:ComSpec /d /s /c $javaCommand
if ($LASTEXITCODE -ne 0) {
  throw "Could not read the Java runtime version from $javaPath."
}
$javaHomeSetting = $javaDetails | Select-String '^\s*java\.home\s*=\s*(.+)$' | Select-Object -First 1
$javaSpecSetting = $javaDetails | Select-String '^\s*java\.specification\.version\s*=\s*(.+)$' | Select-Object -First 1
if (-not $javaHomeSetting -or -not $javaSpecSetting) {
  throw "Could not determine the Java home and version from $javaPath."
}
if ($javaSpecSetting.Matches[0].Groups[1].Value.Trim() -match '^1\.(\d+)$') {
  $javaMajorVersion = [int]$Matches[1]
} elseif ($javaSpecSetting.Matches[0].Groups[1].Value.Trim() -match '^(\d+)') {
  $javaMajorVersion = [int]$Matches[1]
} else {
  throw "Unrecognized Java version: $($javaSpecSetting.Matches[0].Groups[1].Value.Trim())"
}
if ($javaMajorVersion -lt 17) {
  throw "Java 17 or newer is required; found Java $javaMajorVersion at $javaPath."
}
if ([string]::IsNullOrWhiteSpace($env:JAVA_HOME)) {
  $env:JAVA_HOME = $javaHomeSetting.Matches[0].Groups[1].Value.Trim()
}

$env:CATALINA_HOME = $TomcatHome
$env:CATALINA_BASE = $runtimeBase
$cookieSecure = if ([string]::IsNullOrWhiteSpace($env:RECIPEHUB_COOKIE_SECURE)) { 'false' } else { $env:RECIPEHUB_COOKIE_SECURE }
if ($cookieSecure -notin @('true', 'false')) {
  throw 'RECIPEHUB_COOKIE_SECURE must be either true or false.'
}
$env:CATALINA_OPTS = "-Drecipehub.db=`"$databasePath`" -Drecipehub.cookie.secure=$cookieSecure"
if (-not [string]::IsNullOrWhiteSpace($env:RECIPEHUB_ADMIN_PASSWORD)) {
  if ($env:RECIPEHUB_ADMIN_PASSWORD.Length -lt 16 -or $env:RECIPEHUB_ADMIN_PASSWORD.Length -gt 128) {
    throw 'RECIPEHUB_ADMIN_PASSWORD must be between 16 and 128 characters.'
  }
}
Copy-Item -LiteralPath $war -Destination $deployTarget -Force
$stdoutLog = Join-Path $runtimeBase 'logs\launcher.stdout.log'
$stderrLog = Join-Path $runtimeBase 'logs\launcher.stderr.log'
$tomcatProcess = Start-Process -FilePath $env:ComSpec -ArgumentList '/d', '/c', 'call', "`"$catalina`"", 'run' `
  -WorkingDirectory (Join-Path $TomcatHome 'bin') -WindowStyle Hidden `
  -RedirectStandardOutput $stdoutLog -RedirectStandardError $stderrLog -PassThru

$ready = $false
$homepageStatus = 0
$recipesStatus = 0
for ($attempt = 0; $attempt -lt 60; $attempt++) {
  $tomcatProcess.Refresh()
  if ($tomcatProcess.HasExited) {
    break
  }

  $homepageStatus = Get-HttpStatusCode -Url $homepageUrl
  $recipesStatus = Get-HttpStatusCode -Url $recipesApiUrl
  if ($homepageStatus -eq 200 -and $recipesStatus -eq 200) {
    $ready = $true
    break
  }
  Start-Sleep -Seconds 1
}

if (-not $ready) {
  $tomcatProcess.Refresh()
  $processStatus = if ($tomcatProcess.HasExited) { "exited with code $($tomcatProcess.ExitCode)" } else { "is still running with PID $($tomcatProcess.Id)" }
  $stdoutTail = if (Test-Path -LiteralPath $stdoutLog) { (Get-Content -LiteralPath $stdoutLog -Tail 20) -join "`n" } else { '(no launcher stdout)' }
  $stderrTail = if (Test-Path -LiteralPath $stderrLog) { (Get-Content -LiteralPath $stderrLog -Tail 20) -join "`n" } else { '(no launcher stderr)' }
  throw "RecipeHub did not become healthy within 60 seconds; Tomcat $processStatus. Homepage HTTP $homepageStatus; recipes API HTTP $recipesStatus.`nTomcat logs: $($runtimeBase)\logs`nLauncher stdout:`n$stdoutTail`nLauncher stderr:`n$stderrTail"
}

Write-Host "RecipeHub is healthy at $homepageUrl (Tomcat PID $($tomcatProcess.Id))."
