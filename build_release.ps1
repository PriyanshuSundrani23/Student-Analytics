$ErrorActionPreference = "Stop"

$jdkPath = "C:\Program Files\Microsoft\jdk-21.0.10.7-hotspot\bin"
$env:Path = "$jdkPath;" + $env:Path

Write-Host "1. Cleaning previous builds..."
if (Test-Path "bin") { Remove-Item -Recurse -Force "bin" }
if (Test-Path "release") { Remove-Item -Recurse -Force "release" }
if (Test-Path "SmartStudentAnalytics.jar") { Remove-Item -Force "SmartStudentAnalytics.jar" }
if (Test-Path "jpackage_input") { Remove-Item -Recurse -Force "jpackage_input" }

New-Item -ItemType Directory -Force -Path "bin" | Out-Null
New-Item -ItemType Directory -Force -Path "release" | Out-Null

Write-Host "2. Compiling Java sources natively..."
Get-ChildItem -Path "src" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName | Out-File -FilePath sources.txt -Encoding utf8
$srcList = Get-Content "sources.txt"
& "$jdkPath\javac" -cp "lib/gson-2.10.1.jar" -d bin $srcList

Write-Host "3. Creating Fat Jar (embedding Gson engine)..."
Push-Location bin
& "$jdkPath\jar" xf ..\lib\gson-2.10.1.jar
if (Test-Path "META-INF") { Remove-Item -Recurse -Force "META-INF" }
Pop-Location

Write-Host "4. Establishing unified bootable JAR..."
& "$jdkPath\jar" cfe SmartStudentAnalytics.jar main.App -C bin .

Write-Host "5. Generating Native Windows .exe executable (This bundles JRE so users don't need Java installed!)..."
New-Item -ItemType Directory -Force -Path "jpackage_input" | Out-Null
Copy-Item "SmartStudentAnalytics.jar" -Destination "jpackage_input\"
& "$jdkPath\jpackage" --type app-image --name SmartStudentAnalytics --input jpackage_input --main-jar SmartStudentAnalytics.jar --main-class main.App --dest release

Write-Host "6. Zipping finalized package for GitHub distribution..."
Compress-Archive -Path "release\SmartStudentAnalytics" -DestinationPath "SmartStudentAnalytics-Windows-Release.zip" -Force

Write-Host "7. Cleaning up temporary artifacts..."
Remove-Item -Recurse -Force "jpackage_input"
Remove-Item -Force "SmartStudentAnalytics.jar"

Write-Host "==========================="
Write-Host "SUCCESS! Your native .exe application is completely bundled and zipped inside SmartStudentAnalytics-Windows-Release.zip"
