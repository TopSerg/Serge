param([switch]$KeepAssets)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$jdk = Get-ChildItem tools\jdk -Directory | Select-Object -First 1
if (!$jdk) { throw 'Place a JDK 21 in tools/jdk first.' }
$bin = Join-Path $jdk.FullName 'bin'
function Run($exe, $arguments) { & (Join-Path $bin $exe) @arguments; if($LASTEXITCODE -ne 0){throw "$exe failed: $LASTEXITCODE"} }
New-Item -ItemType Directory -Force build\classes,build\package,dist | Out-Null
$sources = @(Get-ChildItem src -Recurse -Filter *.java | ForEach-Object FullName)
Run 'javac.exe' (@('-encoding','UTF-8','-d','build/classes') + $sources)
if (!$KeepAssets) { Run 'java.exe' @('-Djava.awt.headless=true','-cp','build/classes','com.company.Makaka','--art') }
Run 'java.exe' @('-Djava.awt.headless=true','-cp','build/classes','com.company.Makaka','--test')
Run 'java.exe' @('-Djava.awt.headless=true','-cp','build/classes','com.company.Makaka','--render')
Run 'jar.exe' @('--create','--file','build/package/Serge.jar','--main-class','com.company.Makaka','-C','build/classes','.')
if(Test-Path build\package\textures){Remove-Item build\package\textures -Recurse -Force}
if(Test-Path build\package\audio){Remove-Item build\package\audio -Recurse -Force}
Copy-Item textures build\package -Recurse -Force
Copy-Item audio build\package -Recurse -Force
if(Test-Path dist\Serge){Remove-Item dist\Serge -Recurse -Force}
Run 'jpackage.exe' @('--type','app-image','--name','Serge','--app-version','2.0','--input','build/package','--main-jar','Serge.jar','--main-class','com.company.Makaka','--dest','dist','--add-modules','java.desktop,java.prefs','--description','SERGE - The Last Signal')
Compress-Archive -Path textures\* -DestinationPath dist\Serge-textures.zip -Force
Compress-Archive -Path audio\* -DestinationPath dist\Serge-audio.zip -Force
Compress-Archive -Path dist\Serge -DestinationPath dist\Serge-Windows.zip -Force
Write-Host 'BUILD OK: dist\Serge\Serge.exe, Serge-Windows.zip, Serge-textures.zip, Serge-audio.zip'