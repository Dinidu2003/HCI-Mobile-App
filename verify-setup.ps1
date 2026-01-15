# 🚀 SmartExpense Pro - Quick Start Script
# Run this in PowerShell to verify your setup

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "   SmartExpense Pro - Setup Verification" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# Check if we're in the right directory
$currentDir = Get-Location
Write-Host "📁 Current directory: $currentDir" -ForegroundColor Yellow
Write-Host ""

# 1. Check for google-services.json
Write-Host "🔍 Checking Firebase configuration..." -ForegroundColor Yellow
$googleServicesPath = ".\app\google-services.json"
if (Test-Path $googleServicesPath) {
    Write-Host "   ✅ google-services.json found!" -ForegroundColor Green
    
    # Check if it's the template
    $content = Get-Content $googleServicesPath -Raw
    if ($content -match "REPLACE_WITH_YOUR") {
        Write-Host "   ⚠️  WARNING: This appears to be the template file!" -ForegroundColor Red
        Write-Host "   📝 Action: Replace with actual file from Firebase Console" -ForegroundColor Yellow
        $firebaseOk = $false
    } else {
        Write-Host "   ✅ Configuration file looks valid" -ForegroundColor Green
        $firebaseOk = $true
    }
} else {
    Write-Host "   ❌ google-services.json NOT found!" -ForegroundColor Red
    Write-Host "   📝 Action: Download from Firebase Console and place in app/ folder" -ForegroundColor Yellow
    $firebaseOk = $false
}
Write-Host ""

# 2. Check ApiService.java for NEWS_API_KEY
Write-Host "🔍 Checking NewsAPI configuration..." -ForegroundColor Yellow
$apiServicePath = ".\app\src\main\java\com\example\smartexpensepro\api\ApiService.java"
if (Test-Path $apiServicePath) {
    $apiContent = Get-Content $apiServicePath -Raw
    if ($apiContent -match 'NEWS_API_KEY = "YOUR_NEWS_API_KEY_HERE"') {
        Write-Host "   ⚠️  NewsAPI key is still placeholder!" -ForegroundColor Yellow
        Write-Host "   📝 Action: Get free key from newsapi.org and update ApiService.java" -ForegroundColor Yellow
        $newsApiOk = $false
    } elseif ($apiContent -match 'NEWS_API_KEY = "d4be590444f84b67813ed68e32612c5b"') {
        Write-Host "   ✅ Using demo NewsAPI key (limited usage)" -ForegroundColor Green
        Write-Host "   💡 Tip: Get your own free key for unlimited dev use" -ForegroundColor Cyan
        $newsApiOk = $true
    } else {
        Write-Host "   ✅ NewsAPI key is configured!" -ForegroundColor Green
        $newsApiOk = $true
    }
} else {
    Write-Host "   ❌ ApiService.java not found!" -ForegroundColor Red
    $newsApiOk = $false
}
Write-Host ""

# 3. Check for Gradle wrapper
Write-Host "🔍 Checking build system..." -ForegroundColor Yellow
if (Test-Path ".\gradlew.bat") {
    Write-Host "   ✅ Gradle wrapper found" -ForegroundColor Green
    $gradleOk = $true
} else {
    Write-Host "   ❌ Gradle wrapper not found!" -ForegroundColor Red
    $gradleOk = $false
}
Write-Host ""

# 4. Check for required source files
Write-Host "🔍 Checking source files..." -ForegroundColor Yellow
$requiredFiles = @(
    ".\app\src\main\java\com\example\myapplicationg29\MainActivity.java",
    ".\app\src\main\java\com\example\smartexpensepro\api\ApiService.java",
    ".\app\src\main\java\com\example\smartexpensepro\firebase\FirebaseService.java"
)

$filesOk = $true
foreach ($file in $requiredFiles) {
    if (Test-Path $file) {
        Write-Host "   ✅ $(Split-Path $file -Leaf)" -ForegroundColor Green
    } else {
        Write-Host "   ❌ $(Split-Path $file -Leaf) missing!" -ForegroundColor Red
        $filesOk = $false
    }
}
Write-Host ""

# Summary
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "   Configuration Summary" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

if ($firebaseOk) {
    Write-Host "   🔥 Firebase:        ✅ READY" -ForegroundColor Green
} else {
    Write-Host "   🔥 Firebase:        ❌ NEEDS SETUP" -ForegroundColor Red
}

if ($newsApiOk) {
    Write-Host "   📰 NewsAPI:         ✅ CONFIGURED" -ForegroundColor Green
} else {
    Write-Host "   📰 NewsAPI:         ⚠️  NEEDS API KEY" -ForegroundColor Yellow
}

Write-Host "   💱 Exchange Rate:   ✅ READY (no setup needed)" -ForegroundColor Green

if ($gradleOk -and $filesOk) {
    Write-Host "   🏗️  Build System:    ✅ READY" -ForegroundColor Green
} else {
    Write-Host "   🏗️  Build System:    ❌ INCOMPLETE" -ForegroundColor Red
}

Write-Host ""

# Next steps
if (-not $firebaseOk -or -not $newsApiOk) {
    Write-Host "================================================" -ForegroundColor Yellow
    Write-Host "   ⚠️  Next Steps Required" -ForegroundColor Yellow
    Write-Host "================================================" -ForegroundColor Yellow
    Write-Host ""
    
    if (-not $firebaseOk) {
        Write-Host "1️⃣  Setup Firebase:" -ForegroundColor Cyan
        Write-Host "   • Go to https://console.firebase.google.com/" -ForegroundColor White
        Write-Host "   • Create project: SmartExpensePro" -ForegroundColor White
        Write-Host "   • Add Android app: com.example.smartexpensepro" -ForegroundColor White
        Write-Host "   • Download google-services.json" -ForegroundColor White
        Write-Host "   • Place in: .\app\google-services.json" -ForegroundColor White
        Write-Host ""
    }
    
    if (-not $newsApiOk) {
        Write-Host "2️⃣  Setup NewsAPI:" -ForegroundColor Cyan
        Write-Host "   • Go to https://newsapi.org/register" -ForegroundColor White
        Write-Host "   • Register for free API key" -ForegroundColor White
        Write-Host "   • Update ApiService.java line 25" -ForegroundColor White
        Write-Host ""
    }
    
    Write-Host "📚 See API_SETUP_GUIDE.md for detailed instructions" -ForegroundColor Green
} else {
    Write-Host "================================================" -ForegroundColor Green
    Write-Host "   🎉 Setup Complete! Next Steps:" -ForegroundColor Green
    Write-Host "================================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "1️⃣  Open in Android Studio" -ForegroundColor Cyan
    Write-Host "   • File → Open → Select this folder" -ForegroundColor White
    Write-Host ""
    Write-Host "2️⃣  Sync Gradle" -ForegroundColor Cyan
    Write-Host "   • Click 'Sync Now' when prompted" -ForegroundColor White
    Write-Host ""
    Write-Host "3️⃣  Build Project" -ForegroundColor Cyan
    Write-Host "   • Build → Clean Project" -ForegroundColor White
    Write-Host "   • Build → Rebuild Project" -ForegroundColor White
    Write-Host ""
    Write-Host "4️⃣  Run on Emulator" -ForegroundColor Cyan
    Write-Host "   • Click Run button (green play icon)" -ForegroundColor White
    Write-Host ""
}

Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# Test internet connectivity
Write-Host "🌐 Testing internet connectivity..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "https://api.exchangerate-api.com/v4/latest/USD" -UseBasicParsing -TimeoutSec 5
    if ($response.StatusCode -eq 200) {
        Write-Host "   ✅ Internet connection OK" -ForegroundColor Green
        Write-Host "   ✅ Exchange Rate API is accessible" -ForegroundColor Green
    }
} catch {
    Write-Host "   ⚠️  Cannot reach Exchange Rate API" -ForegroundColor Yellow
    Write-Host "   Check your internet connection" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Script completed!" -ForegroundColor Cyan
Write-Host ""
