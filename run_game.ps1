$ErrorActionPreference = "Stop"

# Use TLS 1.2
[Net.ServicePointManager]::SecurityProtocol = [Net.ServicePointManager]::SecurityProtocol -bor [Net.SecurityProtocolType]::Tls12

Write-Host "Kawaii Memory Game Launcher" -ForegroundColor Magenta

$ScriptDir = $PSScriptRoot
if (-not $ScriptDir) { $ScriptDir = (Get-Location).Path }
Set-Location $ScriptDir

# --- JAVA SETUP ---
$javaCmd = "java"
$javaFound = $false

Write-Host "Checking for Java..." -ForegroundColor Cyan
try {
    $null = & $javaCmd -version 2>&1
    if ($LASTEXITCODE -eq 0) { 
        $javaFound = $true 
        Write-Host "Java found in PATH" -ForegroundColor Green
    }
}
catch {}

if (-not $javaFound) {
    # Fallback path
    $knownPath = "C:\Program Files\ojdkbuild\java-17-openjdk-17.0.3.0.6-1\bin\java.exe"
    if (Test-Path $knownPath) {
        $javaCmd = $knownPath
        $env:JAVA_HOME = "C:\Program Files\ojdkbuild\java-17-openjdk-17.0.3.0.6-1"
        $javaFound = $true
        Write-Host "Found Java at fallback: $knownPath" -ForegroundColor Green
    }
}

if (-not $javaFound) {
    Write-Host "Java not found. Please reinstall OpenJDK 17." -ForegroundColor Red
    exit 1
}

# --- MAVEN SETUP ---
$mvnCmd = "mvn"
$mvnFound = $false

Write-Host "Checking for Maven..." -ForegroundColor Cyan
try {
    $null = & $mvnCmd -version 2>&1
    if ($LASTEXITCODE -eq 0) { 
        $mvnFound = $true
        Write-Host "Maven found in PATH" -ForegroundColor Green
    }
}
catch {}

if (-not $mvnFound) {
    Write-Host "System Maven missing. Checking portable..." -ForegroundColor Yellow
    $mavenVer = "3.9.6"
    $installDir = Join-Path $ScriptDir ".mvn_portable"
    $mvnBin = Join-Path $installDir "apache-maven-$mavenVer\bin\mvn.cmd"
    
    if (-not (Test-Path $mvnBin)) {
        Write-Host "Installing Portable Maven..." -ForegroundColor Cyan
        
        # Clean up
        if (Test-Path $installDir) { Remove-Item -Force -Recurse $installDir }
        New-Item -ItemType Directory -Path $installDir | Out-Null
        
        $zipUrl = "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$mavenVer/apache-maven-$mavenVer-bin.zip"
        $zipPath = Join-Path $installDir "maven.zip"
        
        Write-Host "   Downloading $zipUrl..."
        try {
            Invoke-WebRequest -Uri $zipUrl -OutFile $zipPath -UseBasicParsing
        }
        catch {
            Write-Host "Download failed: $_" -ForegroundColor Red
            exit 1
        }
        
        Write-Host "   Extracting..."
        try {
            Expand-Archive -Path $zipPath -DestinationPath $installDir -Force
        }
        catch {
            Write-Host "Extraction failed: $_" -ForegroundColor Red
            exit 1
        }
        
        Remove-Item $zipPath
        
        # Verify
        if (Test-Path $mvnBin) {
            Write-Host "Installed Maven to $mvnBin" -ForegroundColor Green
        }
        else {
            Write-Host "Installation failed. File not found: $mvnBin" -ForegroundColor Red
            Get-ChildItem $installDir -Recurse | Select-Object FullName | Write-Host
            exit 1
        }
    }
    $mvnCmd = $mvnBin
}

# --- RUN ---
Write-Host "Launching Game..." -ForegroundColor Cyan
& $mvnCmd javafx:run
