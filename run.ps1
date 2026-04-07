$ErrorActionPreference = "Stop"
$env:Path = "C:\Program Files\Microsoft\jdk-21.0.10.7-hotspot\bin;" + $env:Path
Write-Host "Creating bin directory..."
if (-not (Test-Path -Path "bin")) {
    New-Item -ItemType Directory -Force -Path "bin" | Out-Null
}

Write-Host "Generating sources list..."
Get-ChildItem -Path "src" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName | Out-File -FilePath sources.txt -Encoding utf8


Write-Host "Compiling Java files..."
$srcList = Get-Content "sources.txt"
javac -cp "lib/gson-2.10.1.jar" -d bin $srcList

if ($LASTEXITCODE -eq 0) {
    Write-Host "Compilation successful. Running application..."
    Write-Host "============================================="
    java -cp "bin;lib/gson-2.10.1.jar" main.App
} else {
    Write-Host "Compilation failed."
}
