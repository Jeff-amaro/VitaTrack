$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot

$gradle = Join-Path $projectRoot "gradlew.bat"

function Invoke-Verification {

    param(
        [string]$Title,
        [string]$Task
    )

    Write-Host ""
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host $Title -ForegroundColor Cyan
    Write-Host "========================================" -ForegroundColor Cyan

    & $gradle $Task "--console=plain"

    if ($LASTEXITCODE -ne 0) {

        throw "Verification failed: $Task"
    }

    Write-Host "[OK] $Title" -ForegroundColor Green
}

Push-Location $projectRoot

try {

    if (-not (Test-Path $gradle)) {

        throw "Gradle Wrapper not found."
    }

    Write-Host ""
    Write-Host "VITATRACK - PROJECT VERIFICATION" -ForegroundColor Cyan
    Write-Host "Version 1.0"

    $startTime = Get-Date

    Invoke-Verification `
        -Title "1. Unit tests" `
        -Task ":app:testDebugUnitTest"

    Invoke-Verification `
        -Title "2. Android Lint" `
        -Task ":app:lintDebug"

    Invoke-Verification `
        -Title "3. Debug compilation" `
        -Task ":app:assembleDebug"

    Invoke-Verification `
        -Title "4. Instrumented tests" `
        -Task ":app:connectedDebugAndroidTest"

    $elapsed = (Get-Date) - $startTime

    Write-Host ""
    Write-Host "========================================" -ForegroundColor Green
    Write-Host "ALL VERIFICATIONS COMPLETED" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green

    Write-Host "[OK] Unit tests"
    Write-Host "[OK] Android Lint"
    Write-Host "[OK] Debug compilation"
    Write-Host "[OK] Instrumented tests"

    Write-Host ""
    Write-Host "Elapsed: $($elapsed.ToString('hh\:mm\:ss'))"

    Write-Host ""
    Write-Host "Reports directory: app/build/reports/"
    Write-Host "Debug APK: app/build/outputs/apk/debug/"

} catch {

    Write-Host ""
    Write-Host "[ERROR] $($_.Exception.Message)" -ForegroundColor Red

    exit 1

} finally {

    Pop-Location
}