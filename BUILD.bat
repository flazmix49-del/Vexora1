@echo off
setlocal
title VEXORA - Build
cd /d "%~dp0"

echo ==========================================
echo              VEXORA BUILD
echo ==========================================
echo.

where java >nul 2>nul
if errorlevel 1 (
  echo [ERROR] Java was not found in PATH.
  echo Install or configure JDK 21, then run this file again.
  echo.
  pause
  exit /b 1
)

for /f tokens^=2 delims^=.-" %%v in ('java -version 2^>^&1 ^| findstr /i "version"') do set JAVA_MAJOR=%%v
if not "%JAVA_MAJOR%"=="21" (
  echo [WARNING] This project targets Java 21. Detected Java version may differ.
  java -version
  echo.
)

set "TOOLS_DIR=%~dp0.gradle-local"
set "GRADLE_HOME=%TOOLS_DIR%\gradle-8.14.3"
set "GRADLE_EXE=%GRADLE_HOME%\bin\gradle.bat"
set "GRADLE_ZIP=%TOOLS_DIR%\gradle-8.14.3-bin.zip"

if not exist "%GRADLE_EXE%" (
  echo [INFO] Gradle is missing. Downloading Gradle 8.14.3...
  if not exist "%TOOLS_DIR%" mkdir "%TOOLS_DIR%"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-8.14.3-bin.zip' -OutFile '%GRADLE_ZIP%'"
  if errorlevel 1 (
    echo [ERROR] Could not download Gradle. Check your internet connection.
    pause
    exit /b 1
  )
  echo [INFO] Extracting Gradle...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -LiteralPath '%GRADLE_ZIP%' -DestinationPath '%TOOLS_DIR%' -Force"
  if errorlevel 1 (
    echo [ERROR] Could not extract Gradle.
    pause
    exit /b 1
  )
  del "%GRADLE_ZIP%" >nul 2>nul
)

echo.
echo [INFO] Building VEXORA...
call "%GRADLE_EXE%" --no-daemon clean build
if errorlevel 1 (
  echo.
  echo [ERROR] Build failed. The error is shown above.
  pause
  exit /b 1
)

echo.
echo [SUCCESS] Build finished.
echo JAR files:
dir /b "%~dp0build\libs\*.jar"
echo.
echo Output folder: %~dp0build\libs
pause
