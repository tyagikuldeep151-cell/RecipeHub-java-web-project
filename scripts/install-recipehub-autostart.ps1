param(
  [string]$TomcatHome = $env:CATALINA_HOME
)

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
if ([string]::IsNullOrWhiteSpace($TomcatHome)) {
  $TomcatHome = Join-Path $env:USERPROFILE 'Documents\Codex\apache-tomcat-10.1.61'
}
if (-not (Test-Path -LiteralPath (Join-Path $TomcatHome 'bin\catalina.bat'))) {
  throw "Tomcat 10.1 was not found at '$TomcatHome'. Pass -TomcatHome with its installed path."
}
if (-not (Test-Path -LiteralPath (Join-Path $projectRoot 'target\recipehub.war'))) {
  throw 'RecipeHub WAR is missing. Build the project first with mvn package.'
}

$watchScript = Join-Path $PSScriptRoot 'watch-recipehub.ps1'
$startup = [Environment]::GetFolderPath('Startup')
$shortcutPath = Join-Path $startup 'RecipeHub-Watchdog.lnk'
$shell = New-Object -ComObject WScript.Shell
$shortcut = $shell.CreateShortcut($shortcutPath)
$shortcut.TargetPath = (Get-Command powershell.exe -ErrorAction Stop).Source
$shortcut.Arguments = '-NoProfile -WindowStyle Hidden -ExecutionPolicy Bypass -File "' + $watchScript + '" -TomcatHome "' + $TomcatHome + '"'
$shortcut.WorkingDirectory = $projectRoot
$shortcut.Description = 'Keeps the local RecipeHub application available'
$shortcut.Save()

$watcherProcess = Get-CimInstance Win32_Process -Filter "Name = 'powershell.exe'" -ErrorAction SilentlyContinue |
  Where-Object { $_.CommandLine -like "*$watchScript*" } |
  Select-Object -First 1
if (-not $watcherProcess) {
  Start-Process -FilePath $shortcut.TargetPath -ArgumentList $shortcut.Arguments `
    -WorkingDirectory $projectRoot -WindowStyle Hidden | Out-Null
}

$healthy = $false
for ($attempt = 0; $attempt -lt 75; $attempt++) {
  $homepage = 0
  $recipes = 0
  foreach ($check in @(
    @{ Url = 'http://localhost:8080/recipehub/'; Name = 'Homepage' },
    @{ Url = 'http://localhost:8080/recipehub/api/recipes'; Name = 'Recipes API' }
  )) {
    try {
      $request = [System.Net.HttpWebRequest]::Create($check.Url)
      $request.Timeout = 2000
      $response = $request.GetResponse()
      try {
        if ($check.Name -eq 'Homepage') { $homepage = [int]$response.StatusCode }
        else { $recipes = [int]$response.StatusCode }
      } finally {
        $response.Close()
      }
    } catch {
      if ($check.Name -eq 'Homepage') { $homepage = 0 }
      else { $recipes = 0 }
    }
  }
  if ($homepage -eq 200 -and $recipes -eq 200) {
    $healthy = $true
    break
  }
  Start-Sleep -Seconds 1
}

if (-not $healthy) {
  throw "RecipeHub autostart is installed, but the app did not become healthy. Check '$projectRoot\runtime\tomcat-base\logs' and run scripts\start-recipehub.ps1 -TomcatHome `"$TomcatHome`" for details."
}

Write-Host "RecipeHub auto-start and recovery are installed for Windows sign-in."
Write-Host 'The homepage and recipes API both returned HTTP 200.'
Write-Host "Open http://localhost:8080/recipehub/"
