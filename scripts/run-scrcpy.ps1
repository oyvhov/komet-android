[CmdletBinding()]
param(
  [ValidateSet('phone', 'tablet', 'landscape', 'tv', 'multi')]
  [string]$Profile = 'phone',
  [switch]$SkipBuild,
  [string]$Serial,
  [string]$ApplicationId
)
$ErrorActionPreference = 'Stop'
$repo = Split-Path $PSScriptRoot -Parent
$config = Get-Content -LiteralPath (Join-Path $PSScriptRoot 'scrcpy.json') -Raw | ConvertFrom-Json
$android = Join-Path $repo $config.androidDirectory
$appName = $config.name
if ($ApplicationId -and -not $SkipBuild) { throw '-ApplicationId kan berre brukast saman med -SkipBuild.' }

function Require-Command([string]$Name) {
  $command = Get-Command $Name -CommandType Application -ErrorAction SilentlyContinue | Select-Object -First 1
  if (-not $command) { throw "$Name manglar i PATH. Installer Android platform-tools og scrcpy 3.0 eller nyare, og opne PowerShell pa nytt." }
  return $command.Source
}

$adb = Require-Command 'adb'
$scrcpy = Require-Command 'scrcpy'
$versionText = (& $scrcpy --version 2>&1) -join "`n"
if ($LASTEXITCODE -ne 0 -or $versionText -notmatch '(?m)^scrcpy\s+(\d+)\.(\d+)') {
  throw 'Kunne ikkje lese scrcpy-versjonen.'
}
if ([int]$Matches[1] -lt 3) { throw 'Virtuelle skjermar krev scrcpy 3.0 eller nyare.' }

$devices = & $adb devices -l
if ($LASTEXITCODE -ne 0) { throw 'ADB svarar ikkje. Kontroller Android platform-tools og tilkoplinga.' }
$physical = @(
  foreach ($line in $devices) {
    if ($line -notmatch '^(\S+)\s+device(?:\s|$)') { continue }
    $candidate = $Matches[1]
    if ($candidate -like 'emulator-*') { continue }
    $qemu = (& $adb -s $candidate shell getprop ro.kernel.qemu) -join ''
    if ($LASTEXITCODE -ne 0 -or $qemu.Trim() -eq '1') { continue }
    $bootQemu = (& $adb -s $candidate shell getprop ro.boot.qemu) -join ''
    if ($LASTEXITCODE -eq 0 -and $bootQemu.Trim() -ne '1') { $candidate }
  }
)
if ($physical.Count -eq 0) {
  throw 'Ingen fysisk Android-eining er klar. Godkjenn USB-feilsoking, eller bruk adb pair IP:PARINGSPORT og adb connect IP:TILKOPLINGSPORT. Sja README.'
}
if ($Serial) {
  if ($physical -notcontains $Serial) { throw "Eininga '$Serial' er ikkje tilkopla og godkjend. Tilgjengelege: $($physical -join ', ')" }
} else {
  throw "Vel den para telefonen med -Serial. Tilgjengelege: $($physical -join ', ')"
}

if (-not $SkipBuild) {
  $previousEnvironment = @{}
  foreach ($key in @('ANDROID_SERIAL','GRADLE_USER_HOME','JAVA_HOME','ANDROID_HOME','TEMP','TMP')) {
    $previousEnvironment[$key] = [Environment]::GetEnvironmentVariable($key, 'Process')
  }
  if ($config.signing) {
    $keyDirectory = Join-Path $env:LOCALAPPDATA $config.signing.directory
    $keyFile = Join-Path $keyDirectory $config.signing.keystore
    $passwordFile = Join-Path $keyDirectory $config.signing.passwordFile
    if (-not (Test-Path $keyFile) -or -not (Test-Path $passwordFile)) {
      throw 'Den eksisterande lokale signeringsnokkelen eller passordfila manglar. Ingen ny nokkel blir laga.'
    }
    $secret = [Net.NetworkCredential]::new('', (Import-Clixml -LiteralPath $passwordFile)).Password
    $signingValues = @{ 'store.file'=$keyFile; 'store.password'=$secret; 'key.alias'=$config.signing.alias; 'key.password'=$secret }
    foreach ($key in $signingValues.Keys) {
      $environmentKey = 'ORG_GRADLE_PROJECT_android.injected.signing.' + $key
      $previousEnvironment[$environmentKey] = [Environment]::GetEnvironmentVariable($environmentKey, 'Process')
    }
  }
  Push-Location $repo
  try {
    $env:ANDROID_SERIAL = $Serial
    if ($config.signing) {
      foreach ($key in $signingValues.Keys) { [Environment]::SetEnvironmentVariable(('ORG_GRADLE_PROJECT_android.injected.signing.' + $key), $signingValues[$key], 'Process') }
    }
    if (-not $env:GRADLE_USER_HOME) { $env:GRADLE_USER_HOME = $config.gradleUserHome }
    if (-not $env:JAVA_HOME -and (Test-Path 'C:\Program Files\Android\Android Studio\jbr')) {
      $env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
    }
    if (-not $env:ANDROID_HOME -and (Test-Path 'C:\Android\Sdk')) { $env:ANDROID_HOME = 'C:\Android\Sdk' }
    $env:TEMP = $config.tempDirectory
    $env:TMP = $config.tempDirectory
    New-Item -ItemType Directory -Path $env:TEMP -Force | Out-Null
    # Keep generated version/manifest fields in sync without deleting the native project.
    if ($config.expoPrebuild) {
      $expo = Join-Path $repo 'node_modules/expo/bin/cli'
      if (-not (Test-Path -LiteralPath $expo)) { throw 'Expo manglar lokalt. Installer prosjektavhengigheitene fyrst.' }
      & node $expo prebuild --platform android --no-install --no-clean
      if ($LASTEXITCODE -ne 0) { throw 'Kunne ikkje oppdatere Android-prosjektet.' }
    }
    Push-Location $android
    try {
      $gradleArguments = @(':app:installDebug', "-Pandroid.injected.device.serial=$Serial", '--max-workers=2', '--console=plain') + @($config.gradleArguments)
      & .\gradlew.bat @gradleArguments
      if ($LASTEXITCODE -ne 0) { throw 'installDebug feila. Kontroller ADB-tilkoplinga, signeringa og versjonen. Ikkje avinstaller appen.' }
    } finally { Pop-Location }
  } finally {
    foreach ($key in $previousEnvironment.Keys) { [Environment]::SetEnvironmentVariable($key, $previousEnvironment[$key], 'Process') }
    Pop-Location
  }
}

# The built variant is authoritative, including any applicationIdSuffix.
$metadataPath = Join-Path $android 'app/build/outputs/apk/debug/output-metadata.json'
if (-not $SkipBuild -and (Test-Path $metadataPath)) {
  $applicationId = (Get-Content -LiteralPath $metadataPath -Raw | ConvertFrom-Json).applicationId
} elseif (-not $ApplicationId) {
  $gradlePath = Join-Path $android 'app/build.gradle'
  if (-not (Test-Path $gradlePath)) { $gradlePath += '.kts' }
  if (-not (Test-Path $gradlePath)) { throw 'Android-prosjektet manglar. Koyr ein gong utan -SkipBuild.' }
  $gradle = Get-Content -LiteralPath $gradlePath -Raw
  $idMatch = [regex]::Match($gradle, '(?m)^\s*applicationId\s*(?:=\s*)?["'']([^"'']+)["'']')
  if (-not $idMatch.Success) { throw 'Kunne ikkje lese applicationId fra Gradle. Koyr utan -SkipBuild.' }
  $applicationId = $idMatch.Groups[1].Value
  $debugBlock = [regex]::Match($gradle, '(?s)buildTypes\s*\{\s*debug\s*\{(.*?)\n\s*\}')
  $suffix = [regex]::Match($debugBlock.Groups[1].Value, 'applicationIdSuffix\s*(?:=\s*)?["'']([^"'']+)["'']')
  if ($suffix.Success) { $applicationId += $suffix.Groups[1].Value }
  elseif ($debugBlock.Groups[1].Value -match 'applicationIdSuffix') {
    # A computed suffix needs metadata from this project's explicit build, not a guess.
    if ($config.debugApplicationId) { $applicationId = $config.debugApplicationId }
    else { throw 'Debug-ID er dynamisk. Koyr utan -SkipBuild, eller oppgi -ApplicationId.' }
  }
}
if ($applicationId -notmatch '^[A-Za-z][A-Za-z0-9_]*(\.[A-Za-z][A-Za-z0-9_]*)+$') { throw 'Ugyldig applicationId.' }
$installed = & $adb -s $Serial shell pm path $applicationId
if ($LASTEXITCODE -ne 0 -or -not ($installed -match '^package:')) {
  throw "$applicationId er ikkje installert pa $Serial. Koyr utan -SkipBuild for a byggje og installere."
}

$profiles = @{
  phone = '1080x1920/420'
  tablet = '1920x1200/240'
  landscape = '1920x1080/240'
  tv = '1920x1080/240'
}
$windows = if ($Profile -eq 'multi') { @('phone', 'tablet') } else { @($Profile) }
$logDir = Join-Path ([IO.Path]::GetTempPath()) "android-scrcpy/$appName"
New-Item -ItemType Directory -Path $logDir -Force | Out-Null
$usedPorts = [Collections.Generic.HashSet[int]]::new()
foreach ($window in $windows) {
  do {
    $listener = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback, 0)
    try { $listener.Start(); $port = $listener.LocalEndpoint.Port }
    finally { $listener.Stop() }
  } while (-not $usedPorts.Add($port))
  $stamp = Get-Date -Format 'yyyyMMdd-HHmmss-fff'
  $arguments = @("--serial=$Serial", "--new-display=$($profiles[$window])", "--start-app=$applicationId", '--no-audio', "--window-title=$appName-$window", '--window-width=800', "--port=$port")
  $stdout = Join-Path $logDir "$stamp-$window.log"
  $stderr = Join-Path $logDir "$stamp-$window-error.log"
  # These are the interactive windows requested by the user, not background helpers.
  $process = Start-Process -FilePath $scrcpy -ArgumentList $arguments -WindowStyle Normal -PassThru -RedirectStandardOutput $stdout -RedirectStandardError $stderr
  # Wait only for startup, not for the window lifetime. Starting two tunnels at
  # once with the default port can make one client lose its server connection.
  $deadline = [DateTime]::UtcNow.AddSeconds(15)
  $ready = $false
  while ([DateTime]::UtcNow -lt $deadline) {
    if ($process.HasExited) {
      $details = (Get-Content -LiteralPath $stderr -Tail 8 -ErrorAction SilentlyContinue) -join "`n"
      throw "scrcpy $window stoppa under oppstart. $details"
    }
    if ((Get-Content -LiteralPath $stdout -Raw -ErrorAction SilentlyContinue) -match 'INFO: Renderer:') { $ready = $true; break }
    Start-Sleep -Milliseconds 150
  }
  if (-not $ready) { Write-Warning "scrcpy $window brukar lengre tid enn venta. Kontroller vindauget og $stderr" }
  Write-Output "$appName ${window}: $($profiles[$window]), $applicationId, $Serial (PID $($process.Id))."
}
Write-Output "Vindauga koyrer uavhengig av terminalen. Loggar: $logDir"
