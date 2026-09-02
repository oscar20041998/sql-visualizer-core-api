@echo off
REM Deploy script for Jenkins environments (Windows)

setlocal enabledelayedexpansion

set ENV=%1
set ACTION=%2

if "%ENV%"=="" (
    echo Usage: deploy.bat {dev^|stg^|prd} {up^|down^|logs^|ps^|clean}
    exit /b 1
)

if "%ACTION%"=="" (
    echo Usage: deploy.bat {dev^|stg^|prd} {up^|down^|logs^|ps^|clean}
    exit /b 1
)

set COMPOSE_FILE=docker-compose.%ENV%.yml

if not exist "%COMPOSE_FILE%" (
    echo Error: %COMPOSE_FILE% not found in current directory
    exit /b 1
)

if "%ACTION%"=="up" (
    echo Starting Jenkins %ENV% environment...
    docker-compose -f "%COMPOSE_FILE%" up -d
    echo ✓ %ENV% environment is running
    if "%ENV%"=="dev" (
        echo Access Jenkins at http://localhost:8080
    ) else if "%ENV%"=="stg" (
        echo Access Jenkins at http://localhost:8081
    ) else if "%ENV%"=="prd" (
        echo Access Jenkins at http://localhost:8082
    )
) else if "%ACTION%"=="down" (
    echo Stopping Jenkins %ENV% environment...
    docker-compose -f "%COMPOSE_FILE%" down
    echo ✓ %ENV% environment stopped
) else if "%ACTION%"=="logs" (
    docker-compose -f "%COMPOSE_FILE%" logs -f
) else if "%ACTION%"=="ps" (
    docker-compose -f "%COMPOSE_FILE%" ps
) else if "%ACTION%"=="clean" (
    echo WARNING: Removing %ENV% environment and volumes...
    set /p CONFIRM="Continue? (y/n): "
    if /i "%CONFIRM%"=="y" (
        docker-compose -f "%COMPOSE_FILE%" down -v
        echo ✓ %ENV% environment cleaned
    ) else (
        echo Cancelled
    )
) else (
    echo Invalid action: %ACTION%
    echo Usage: deploy.bat {dev^|stg^|prd} {up^|down^|logs^|ps^|clean}
    exit /b 1
)

endlocal
