param(
  [Parameter(Mandatory = $true)]
  [string]$TomcatHome,
  [Parameter(Mandatory = $true)]
  [string]$KeystorePath,
  [Parameter(Mandatory = $true)]
  [string]$KeystorePassword,
  [string]$Alias = 'recipehub',
  [int]$HttpsPort = 8443
)

$ErrorActionPreference = 'Stop'

if (-not (Test-Path -LiteralPath $TomcatHome)) {
  throw "Tomcat directory does not exist: $TomcatHome"
}
if (-not (Test-Path -LiteralPath $KeystorePath)) {
  throw "PKCS#12 keystore does not exist: $KeystorePath"
}
$serverXml = Join-Path $TomcatHome 'conf\server.xml'
if (-not (Test-Path -LiteralPath $serverXml)) {
  throw "Tomcat server.xml does not exist: $serverXml"
}
if ($KeystorePassword.Length -lt 6) {
  throw 'The PKCS#12 keystore password must be at least 6 characters.'
}

Copy-Item -LiteralPath $serverXml -Destination ($serverXml + '.recipehub-backup') -Force
$xml = Get-Content -LiteralPath $serverXml -Raw
$existing = [regex]::Match($xml, '(?s)<Connector[^>]*port="' + $HttpsPort + '"[^>]*/>')
if ($existing.Success) {
  $xml = $xml.Replace($existing.Value, '')
}
$connector = @"
    <Connector port="$HttpsPort" protocol="org.apache.coyote.http11.Http11NioProtocol"
               maxThreads="150" SSLEnabled="true" scheme="https" secure="true">
      <SSLHostConfig>
        <Certificate certificateKeystoreFile="$($KeystorePath.Replace('\','/'))"
                     certificateKeystorePassword="$KeystorePassword"
                     certificateKeystoreType="PKCS12"
                     certificateKeyAlias="$Alias"/>
      </SSLHostConfig>
    </Connector>
"@
$xml = $xml.Replace('    <Engine name="Catalina"', $connector + "`r`n    <Engine name=`"Catalina`"")
Set-Content -LiteralPath $serverXml -Value $xml -Encoding UTF8

$env:RECIPEHUB_COOKIE_SECURE = 'true'
Write-Host "RecipeHub HTTPS connector configured on port $HttpsPort."
Write-Host "Set CATALINA_OPTS with -Drecipehub.cookie.secure=true and restart Tomcat."
