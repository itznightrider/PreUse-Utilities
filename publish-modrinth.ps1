# Publishes the jars in build/releases to Modrinth, one version per Minecraft version.
#
#   .\publish-modrinth.ps1            asks before uploading
#   .\publish-modrinth.ps1 -Yes       uploads without asking
#   .\publish-modrinth.ps1 -ResetToken  asks for a new token
#
# The Modrinth token (scopes: Read user data, Read projects, Create versions) is asked for once and stored
# encrypted with Windows DPAPI in %USERPROFILE%\.preuse-utilities\modrinth-token.xml. Only this Windows
# account can decrypt it. The token is never printed.
# Mod version comes from gradle.properties, Minecraft versions from gradle/versions/*.properties,
# the changelog from changelog/<version>.md.
param(
    [switch]$Yes,
    [switch]$ResetToken
)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Net.Http
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

$Root = $PSScriptRoot
$Api = 'https://api.modrinth.com/v2'
$FabricApiProjectId = 'P7dR8mSH'
$UserAgent = 'PreUse-Utilities-publisher/1.0'
$TokenDir = Join-Path $env:USERPROFILE '.preuse-utilities'
$TokenFile = Join-Path $TokenDir 'modrinth-token.xml'

$Version = ((Get-Content (Join-Path $Root 'gradle.properties')) | Where-Object { $_ -match '^mod_version=' }) -replace '^mod_version=', ''
$Version = $Version.Trim()
$GameVersions = Get-ChildItem (Join-Path $Root 'gradle\versions') -Filter '*.properties' |
    ForEach-Object { $_.BaseName } | Sort-Object { [version]($_ + ('.0' * (3 - $_.Split('.').Count))) }
$ChangelogFile = Join-Path $Root "changelog\$Version.md"
if (-not (Test-Path $ChangelogFile)) { throw "Changelog fehlt: $ChangelogFile" }
$Changelog = [IO.File]::ReadAllText($ChangelogFile)
$ReleaseDir = Join-Path $Root 'build\releases'

# --- Token ---
if ($ResetToken -and (Test-Path $TokenFile)) { Remove-Item $TokenFile }
if (Test-Path $TokenFile) {
    $secure = Import-Clixml $TokenFile
} else {
    $secure = Read-Host 'Modrinth Personal Access Token (wird verschluesselt gespeichert)' -AsSecureString
    New-Item -ItemType Directory -Force $TokenDir | Out-Null
    $secure | Export-Clixml $TokenFile
    Write-Host "Token verschluesselt gespeichert: $TokenFile"
}
$bstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
$token = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($bstr)
[Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr)
$headers = @{ Authorization = $token; 'User-Agent' = $UserAgent }

try {
    $user = Invoke-RestMethod -Uri "$Api/user" -Headers $headers
} catch {
    Write-Host 'Token ungueltig oder abgelaufen. Mit -ResetToken neu eingeben.'
    exit 1
}
Write-Host "Angemeldet als: $($user.username)"
$projects = @(Invoke-RestMethod -Uri "$Api/user/$($user.id)/projects" -Headers $headers)
$project = $projects | Where-Object { $_.title -like '*PreUse*' } | Select-Object -First 1
if (-not $project) {
    Write-Host 'Kein Projekt mit "PreUse" im Titel gefunden.'
    exit 1
}
Write-Host "Projekt: $($project.title) ($($project.slug)), Status: $($project.status)"

$known = @(Invoke-RestMethod -Uri "$Api/tag/game_version" -Headers @{ 'User-Agent' = $UserAgent }) | ForEach-Object { $_.version }
$existing = @(Invoke-RestMethod -Uri "$Api/project/$($project.id)/version" -Headers $headers) | ForEach-Object { $_.version_number }

$plan = @()
foreach ($mc in $GameVersions) {
    $versionNumber = "$Version+mc$mc"
    $jar = Join-Path $ReleaseDir "preuseutilities-$versionNumber.jar"
    if ($existing -contains $versionNumber) { Write-Host "Uebersprungen (existiert schon): $versionNumber"; continue }
    if ($known -notcontains $mc) { Write-Host "Uebersprungen (Modrinth kennt MC $mc nicht): $versionNumber"; continue }
    if (-not (Test-Path $jar)) { Write-Host "Uebersprungen (Jar fehlt, erst build-all.ps1): $jar"; continue }
    $plan += [pscustomobject]@{ Mc = $mc; VersionNumber = $versionNumber; Jar = $jar }
}
if ($plan.Count -eq 0) { Write-Host 'Nichts hochzuladen.'; exit 0 }

Write-Host ''
Write-Host 'Diese Versionen werden veroeffentlicht (Release, Fabric, braucht Fabric API):'
$plan | ForEach-Object { Write-Host " - $($_.VersionNumber)" }
if (-not $Yes) {
    $answer = Read-Host 'Jetzt veroeffentlichen? (j/n)'
    if (@('j', 'ja', 'y', 'yes') -notcontains $answer.Trim().ToLower()) { Write-Host 'Abgebrochen, nichts hochgeladen.'; exit 0 }
}

$client = New-Object System.Net.Http.HttpClient
$client.DefaultRequestHeaders.TryAddWithoutValidation('Authorization', $token) | Out-Null
$client.DefaultRequestHeaders.TryAddWithoutValidation('User-Agent', $UserAgent) | Out-Null

$failed = 0
foreach ($item in $plan) {
    $data = [ordered]@{
        name           = "PreUse Utilities $Version for MC $($item.Mc)"
        version_number = $item.VersionNumber
        changelog      = $Changelog
        dependencies   = @(@{ project_id = $FabricApiProjectId; dependency_type = 'required' })
        game_versions  = @($item.Mc)
        version_type   = 'release'
        loaders        = @('fabric')
        featured       = $true
        project_id     = $project.id
        file_parts     = @('file')
        primary_file   = 'file'
    } | ConvertTo-Json -Depth 5

    $form = New-Object System.Net.Http.MultipartFormDataContent
    $form.Add((New-Object System.Net.Http.StringContent($data, [Text.Encoding]::UTF8, 'application/json')), 'data')
    $bytes = [IO.File]::ReadAllBytes($item.Jar)
    $fileContent = New-Object System.Net.Http.ByteArrayContent(, $bytes)
    $fileContent.Headers.ContentType = [Net.Http.Headers.MediaTypeHeaderValue]::Parse('application/java-archive')
    $form.Add($fileContent, 'file', [IO.Path]::GetFileName($item.Jar))

    $response = $client.PostAsync("$Api/version", $form).Result
    $body = $response.Content.ReadAsStringAsync().Result
    if ($response.IsSuccessStatusCode) {
        Write-Host "OK: $($item.VersionNumber)"
    } else {
        $failed++
        Write-Host "FEHLER bei $($item.VersionNumber): $([int]$response.StatusCode) $body"
    }
}
$token = $null
if ($failed -gt 0) { Write-Host "Fertig mit $failed Fehler(n)."; exit 1 }
Write-Host 'Fertig.'
