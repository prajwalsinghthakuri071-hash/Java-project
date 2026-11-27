$ErrorActionPreference = "Stop"

Write-Host "=========================================="
Write-Host " Building Food Donation Platform (Java)  "
Write-Host "=========================================="

$projectDir = "d:\java main project"
$srcDir = Join-Path $projectDir "src\main\java"
$resDir = Join-Path $projectDir "src\main\resources"
$libDir = Join-Path $projectDir "lib"
$targetClasses = Join-Path $projectDir "target\classes"
$webInfClasses = Join-Path $projectDir "src\main\webapp\WEB-INF\classes"

# Ensure output directories exist
if (-not (Test-Path $targetClasses)) { New-Item -ItemType Directory -Path $targetClasses | Out-Null }
if (-not (Test-Path $webInfClasses)) { New-Item -ItemType Directory -Path $webInfClasses | Out-Null }

# Copy resources into classes directory (schema.sql etc.)
$resDb = Join-Path $targetClasses "db"
if (-not (Test-Path $resDb)) { New-Item -ItemType Directory -Path $resDb | Out-Null }
Copy-Item -Path (Join-Path $resDir "db\schema.sql") -Destination $resDb -Force

$webInfDb = Join-Path $webInfClasses "db"
if (-not (Test-Path $webInfDb)) { New-Item -ItemType Directory -Path $webInfDb | Out-Null }
Copy-Item -Path (Join-Path $resDir "db\schema.sql") -Destination $webInfDb -Force

# Build classpath
$jars = Get-ChildItem -Path $libDir -Filter *.jar | ForEach-Object { $_.FullName }
$classpath = ($jars -join ";") + ";" + $targetClasses

Write-Host "Classpath configured with $($jars.Count) JARs."

# Use the selected JDK while restricting compilation to the project's Java 25 API.
if (-not $env:JAVA_HOME -or -not (Test-Path (Join-Path $env:JAVA_HOME "bin\javac.exe"))) {
    throw "Set JAVA_HOME to a JDK installation (Java 25 is the target runtime)."
}
$jdkBin = Join-Path $env:JAVA_HOME "bin"
$javaVersion = & (Join-Path $jdkBin "java.exe") -XshowSettings:properties -version 2>&1
if ($javaVersion -notmatch 'java\.specification\.version\s*=\s*25') {
    throw "JAVA_HOME must point to Java 25 to run the build verification suite."
}

# Get all Java source files
$sources = Get-ChildItem -Path $srcDir -Recurse -Filter *.java | ForEach-Object { $_.FullName }
Write-Host "Found $($sources.Count) Java source files to compile."

# Write source list file with quotes around each path (since path has spaces)
$sourcesListFile = Join-Path $projectDir "sources_list.txt"
$sources | ForEach-Object { '"{0}"' -f ($_.Replace('\', '/')) } | Out-File -FilePath $sourcesListFile -Encoding ASCII

# Compile using JDK javac
$javac = Join-Path $jdkBin "javac.exe"
Write-Host "Compiling with javac..."

& $javac --release 25 -cp $classpath -d $targetClasses "@$sourcesListFile"

if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ Compilation successful to target\classes!"
    # Also sync classes to WEB-INF/classes for WAR packaging
    Copy-Item -Path (Join-Path $targetClasses "*") -Destination $webInfClasses -Recurse -Force
    Write-Host "✓ Synchronized classes to WEB-INF/classes!"

    # Ensure WEB-INF/lib exists and copy dependencies for self-contained WAR deployment
    $webInfLib = Join-Path $projectDir "src\main\webapp\WEB-INF\lib"
    if (-not (Test-Path $webInfLib)) { New-Item -ItemType Directory -Path $webInfLib | Out-Null }
    Copy-Item -Path (Join-Path $libDir "*.jar") -Destination $webInfLib -Force
    Write-Host "✓ Synchronized library JARs to WEB-INF/lib!"

    # Create deployable WAR file
    $jarExe = Join-Path $jdkBin "jar.exe"
    $targetDir = Join-Path $projectDir "target"
    $warFile = Join-Path $targetDir "food-donation-platform.war"
    $webappDir = Join-Path $projectDir "src\main\webapp"
    Push-Location $webappDir
    & $jarExe -cvf $warFile * | Out-Null
    Pop-Location
    Write-Host "✓ Packaged standard deployable WAR: $warFile"
} else {
    Write-Error "❌ Compilation failed!"
    exit 1
}

# Run the Verification Test Suite
Write-Host "`nRunning MainTest verification..."
$java = Join-Path $jdkBin "java.exe"
& $java -cp $classpath com.fooddonation.MainTest
