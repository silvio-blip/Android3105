# Download all Compose artifacts for offline build
# Run this script on a machine with UNRESTRICTED internet access
# Then copy the 'local-maven' folder back to the project

$artifacts = @(
    # Compose UI
    @{ group="androidx.compose.ui"; artifact="ui"; version="1.6.7"; ext="aar" }
    @{ group="androidx.compose.ui"; artifact="ui-graphics"; version="1.6.7"; ext="aar" }
    @{ group="androidx.compose.ui"; artifact="ui-text"; version="1.6.7"; ext="aar" }
    @{ group="androidx.compose.ui"; artifact="ui-unit"; version="1.6.7"; ext="aar" }
    @{ group="androidx.compose.ui"; artifact="ui-util"; version="1.6.7"; ext="aar" }
    @{ group="androidx.compose.ui"; artifact="ui-geometry"; version="1.6.7"; ext="aar" }
    @{ group="androidx.compose.ui"; artifact="ui-tooling-preview"; version="1.6.7"; ext="aar" }
    @{ group="androidx.compose.ui"; artifact="ui-tooling"; version="1.6.7"; ext="aar" }
    @{ group="androidx.compose.ui"; artifact="ui-test-manifest"; version="1.6.7"; ext="aar" }
    
    # Compose Foundation
    @{ group="androidx.compose.foundation"; artifact="foundation"; version="1.6.7"; ext="aar" }
    @{ group="androidx.compose.foundation"; artifact="foundation-layout"; version="1.6.7"; ext="aar" }
    
    # Compose Material
    @{ group="androidx.compose.material"; artifact="material"; version="1.6.7"; ext="aar" }
    @{ group="androidx.compose.material"; artifact="material-icons-core"; version="1.6.7"; ext="aar" }
    @{ group="androidx.compose.material"; artifact="material-icons-extended"; version="1.6.7"; ext="aar" }
    @{ group="androidx.compose.material"; artifact="material-ripple"; version="1.6.7"; ext="aar" }
    
    # Compose Material3
    @{ group="androidx.compose.material3"; artifact="material3"; version="1.2.1"; ext="aar" }
    @{ group="androidx.compose.material3"; artifact="material3-window-size-class"; version="1.2.1"; ext="aar" }
    
    # Compose Runtime
    @{ group="androidx.compose.runtime"; artifact="runtime"; version="1.6.7"; ext="aar" }
    @{ group="androidx.compose.runtime"; artifact="runtime-livedata"; version="1.6.7"; ext="aar" }
    @{ group="androidx.compose.runtime"; artifact="runtime-rxjava2"; version="1.6.7"; ext="aar" }
    @{ group="androidx.compose.runtime"; artifact="runtime-saveable"; version="1.6.7"; ext="aar" }
    
    # Compose Animation
    @{ group="androidx.compose.animation"; artifact="animation"; version="1.6.7"; ext="aar" }
    @{ group="androidx.compose.animation"; artifact="animation-core"; version="1.6.7"; ext="aar" }
    
    # Room
    @{ group="androidx.room"; artifact="room-runtime"; version="2.6.1"; ext="aar" }
    @{ group="androidx.room"; artifact="room-ktx"; version="2.6.1"; ext="aar" }
    @{ group="androidx.room"; artifact="room-compiler"; version="2.6.1"; ext="jar" }
    
    # Lifecycle
    @{ group="androidx.lifecycle"; artifact="lifecycle-runtime-compose"; version="2.7.0"; ext="aar" }
    @{ group="androidx.lifecycle"; artifact="lifecycle-runtime-ktx"; version="2.7.0"; ext="aar" }
    @{ group="androidx.lifecycle"; artifact="lifecycle-viewmodel-ktx"; version="2.7.0"; ext="aar" }
    @{ group="androidx.lifecycle"; artifact="lifecycle-livedata-ktx"; version="2.7.0"; ext="aar" }
    
    # Activity
    @{ group="androidx.activity"; artifact="activity-compose"; version="1.9.0"; ext="aar" }
    @{ group="androidx.activity"; artifact="activity-ktx"; version="1.9.0"; ext="aar" }
    
    # Core
    @{ group="androidx.core"; artifact="core-ktx"; version="1.13.1"; ext="aar" }
    
    # Kotlinx (from Maven Central)
    @{ group="org.jetbrains.kotlinx"; artifact="kotlinx-coroutines-android"; version="1.7.3"; ext="jar"; repo="central" }
    @{ group="org.jetbrains.kotlinx"; artifact="kotlinx-coroutines-core"; version="1.7.3"; ext="jar"; repo="central" }
    @{ group="org.jetbrains.kotlinx"; artifact="kotlinx-serialization-json"; version="1.6.3"; ext="jar"; repo="central" }
    
    # Material Design Components
    @{ group="com.google.android.material"; artifact="material"; version="1.12.0"; ext="aar" }
    
    # AppCompat
    @{ group="androidx.appcompat"; artifact="appcompat"; version="1.7.0"; ext="aar" }
)

$googleUrl = "https://dl.google.com/dl/android/maven2"
$centralUrl = "https://repo1.maven.org/maven2"
$localRepo = "C:\Users\User\Documents\Android3105\local-maven"

function Download-Artifact($a, $baseUrl, $label) {
    $groupPath = $a.group -replace '\.', '/'
    $url = "$baseUrl/$groupPath/$($a.artifact)/$($a.version)/$($a.artifact)-$($a.version).$($a.ext)"
    $destDir = "$localRepo/$groupPath/$($a.artifact)/$($a.version)"
    $destFile = "$destDir/$($a.artifact)-$($a.version).$($a.ext)"
    $pomFile = "$destDir/$($a.artifact)-$($a.version).pom"
    
    if (-not (Test-Path $destDir)) {
        New-Item -ItemType Directory -Path $destDir -Force | Out-Null
    }
    
    Write-Host "[$label] Downloading $url ..." -ForegroundColor Cyan
    try {
        Invoke-WebRequest -Uri $url -OutFile $destFile -ErrorAction Stop
        $size = (Get-Item $destFile).Length
        if ($size -lt 10000) {
            Write-Host "  WARNING: File only $size bytes - likely metadata only!" -ForegroundColor Yellow
            return $false
        } else {
            Write-Host "  OK: $size bytes" -ForegroundColor Green
        }
        
        # Also download POM
        $pomUrl = "$baseUrl/$groupPath/$($a.artifact)/$($a.version)/$($a.artifact)-$($a.version).pom"
        Invoke-WebRequest -Uri $pomUrl -OutFile $pomFile -ErrorAction SilentlyContinue
        return $true
    }
    catch {
        Write-Host "  FAILED: $($_.Exception.Message)" -ForegroundColor Red
        return $false
    }
}

foreach ($a in $artifacts) {
    $repo = if ($a.ContainsKey("repo")) { $a.repo } else { "google" }
    
    if ($repo -eq "central") {
        $success = Download-Artifact $a $centralUrl "CENTRAL"
    } else {
        $success = Download-Artifact $a $googleUrl "GOOGLE"
        
        # If Google fails or returns metadata-only, try Maven Central as fallback
        if (-not $success) {
            Write-Host "  Trying Maven Central fallback..." -ForegroundColor Yellow
            Download-Artifact $a $centralUrl "CENTRAL" | Out-Null
        }
    }
}

Write-Host "`nDone! Copy the 'local-maven' folder to the project on the build machine." -ForegroundColor Green