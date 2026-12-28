[CmdletBinding()]
param(
    [Parameter(Mandatory)] [uri] $FeedUrl,
    [Parameter(Mandatory)] [string] $JavaFxModulePath,
    [string] $JavaHome = $env:JAVA_HOME,
    [string] $OutputDirectory
)

$ErrorActionPreference = 'Stop'
if ($FeedUrl.Scheme -ne 'https' -or !$FeedUrl.Host -or $FeedUrl.UserInfo -or
    $FeedUrl.Query -or $FeedUrl.Fragment -or $FeedUrl.AbsolutePath -ne '/api/wazuh/alerts') {
    throw 'Use the HTTPS URL of the ADlyzis /api/wazuh/alerts endpoint.'
}
if (!$JavaHome) { throw 'Set JAVA_HOME to a Windows x64 JDK 21 or newer.' }

$project = Split-Path -Parent $PSScriptRoot
$jdk = (Resolve-Path -LiteralPath $JavaHome).Path
$javaFx = (Resolve-Path -LiteralPath $JavaFxModulePath).Path
$release = Join-Path $jdk 'release'
if (!(Select-String -LiteralPath $release -Pattern '^OS_ARCH="(?:amd64|x86_64)"$' -Quiet)) {
    throw 'Use a Windows x64 JDK for this archive.'
}

$target = Join-Path $project 'target'
$build = New-Item -ItemType Directory -Force (Join-Path $target ('adlyzis-desktop-' + [guid]::NewGuid()))
$classes = New-Item -ItemType Directory (Join-Path $build.FullName 'classes')
$modules = New-Item -ItemType Directory (Join-Path $build.FullName 'modules')
if (!$OutputDirectory) { $OutputDirectory = Join-Path $target 'desktop' }
$output = New-Item -ItemType Directory -Force $OutputDirectory
$archive = Join-Path $output.FullName 'ADlyzis-Desktop-Windows-x64.zip'
if (Test-Path -LiteralPath $archive) { throw "Archive already exists: $archive" }
$version = ([xml](Get-Content -LiteralPath (Join-Path $project 'pom.xml') -Raw)).project.version

# javac reads one quoted source path per line, so the build works from paths with spaces.
$sourceRoot = Join-Path $project 'src/main/java'
$inputs = Join-Path $build.FullName 'sources.txt'
$sources = @(Get-ChildItem -LiteralPath $sourceRoot -Recurse -Filter '*.java' -File |
    ForEach-Object { '"' + $_.FullName.Replace('\', '/') + '"' })
[IO.File]::WriteAllLines($inputs, [string[]] $sources, [Text.UTF8Encoding]::new($false))

& (Join-Path $jdk 'bin/javac.exe') --release 21 -encoding UTF-8 --module-path $javaFx -d $classes.FullName "@$inputs"
if ($LASTEXITCODE -ne 0) { throw 'Desktop compilation failed.' }
Copy-Item -Path (Join-Path $project 'src/main/resources/*') -Destination $classes.FullName -Recurse -Force
& (Join-Path $jdk 'bin/jar.exe') --create --file (Join-Path $modules.FullName 'adlyzis.jar') -C $classes.FullName .
if ($LASTEXITCODE -ne 0) { throw 'Desktop JAR creation failed.' }

& (Join-Path $jdk 'bin/jpackage.exe') --type app-image --name ADlyzis --app-version $version `
    --dest $build.FullName --module-path "$javaFx;$($modules.FullName)" `
    --module ad.sentinel/ad.sentinel.App --java-options '--enable-native-access=javafx.graphics' `
    --java-options "-Dadlyzis.wazuh.url=$($FeedUrl.AbsoluteUri)"
if ($LASTEXITCODE -ne 0) { throw 'Windows app image creation failed.' }

$image = Join-Path $build.FullName 'ADlyzis'
Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'Start-ADlyzis.cmd') -Destination $image
@'
ADlyzis Desktop - Windows 64 bits

1. Extraire le ZIP.
2. Ouvrir Start-ADlyzis.cmd et saisir son jeton individuel Infisical.
3. Laisser les champs vides et cliquer sur Sign in.
4. Choisir WS01, DC01 ou un groupe dans Live Threat Monitor.

Java est inclus. Le serveur HTTPS est preconfigure.
Votre IP publique doit etre autorisee sur le port 8443 du labo.
'@ | Set-Content -LiteralPath (Join-Path $image 'Lisez-moi.txt') -Encoding UTF8

Compress-Archive -LiteralPath $image -DestinationPath $archive
Get-Item -LiteralPath $archive
