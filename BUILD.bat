@echo off
setlocal EnableExtensions
title VEXORA - Build
cd /d "%~dp0"
echo ==========================================
echo              VEXORA BUILD
echo ==========================================
echo.
echo [INFO] Enter the full path to Java 21 java.exe.
echo Example: C:\Program Files\Java\jdk-21\bin\java.exe
echo You can find it by searching Windows for java.exe.
echo.
set "JAVA_EXE="
set /p "JAVA_EXE=Path to java.exe: "
if not defined JAVA_EXE (
  echo [ERROR] No Java path entered.
  pause
  exit /b 1
)
set "JAVA_EXE=%JAVA_EXE:"=%"
if exist "%JAVA_EXE%\bin\java.exe" set "JAVA_EXE=%JAVA_EXE%\bin\java.exe"
if not exist "%JAVA_EXE%" (
  echo [ERROR] File not found: %JAVA_EXE%
  pause
  exit /b 1
)
for %%J in ("%JAVA_EXE%") do set "JAVA_BIN=%%~dpJ"
for %%J in ("%JAVA_BIN%..") do set "JAVA_HOME=%%~fJ"
echo [INFO] Checking Java version...
"%JAVA_EXE%" -version
set "PATH=%JAVA_BIN%;%PATH%"
echo.
echo [OK] Java 21:
"%JAVA_EXE%" -version
echo.
set "TOOLS_DIR=%~dp0.gradle-local"
set "GRADLE_HOME=%TOOLS_DIR%\gradle-8.14.3"
set "GRADLE_EXE=%GRADLE_HOME%\bin\gradle.bat"
set "GRADLE_ZIP=%TOOLS_DIR%\gradle-8.14.3-bin.zip"
if not exist "%GRADLE_EXE%" (
  echo [INFO] Downloading Gradle 8.14.3...
  if not exist "%TOOLS_DIR%" mkdir "%TOOLS_DIR%"
  if exist "%GRADLE_ZIP%" del "%GRADLE_ZIP%" >nul 2>nul
  where curl.exe >nul 2>nul
  if not errorlevel 1 (
    echo [INFO] Trying official Gradle download mirror...
    curl.exe -fL --retry 3 --retry-delay 2 --connect-timeout 20 "https://downloads.gradle.org/distributions/gradle-8.14.3-bin.zip" -o "%GRADLE_ZIP%"
  ) else (
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest 'https://downloads.gradle.org/distributions/gradle-8.14.3-bin.zip' -OutFile '%GRADLE_ZIP%'"
  )
  if errorlevel 1 (
    echo [ERROR] Could not download Gradle.
    echo Check your internet connection, VPN, proxy or firewall and try again.
    if exist "%GRADLE_ZIP%" del "%GRADLE_ZIP%" >nul 2>nul
    pause
    exit /b 1
  )
  echo [INFO] Extracting Gradle...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -LiteralPath '%GRADLE_ZIP%' -DestinationPath '%TOOLS_DIR%' -Force"
  if errorlevel 1 (echo [ERROR] Gradle extraction failed.& pause& exit /b 1)
  del "%GRADLE_ZIP%" >nul 2>nul
)
echo.
echo [INFO] Building VEXORA...
call "%GRADLE_EXE%" --no-daemon clean build
if errorlevel 1 (echo.& echo [ERROR] Build failed. See the error above.& pause& exit /b 1)
echo.
echo [SUCCESS] Build finished.
echo JAR output:
dir /b "%~dp0build\libs\*.jar"
echo.
echo Folder: %~dp0build\libs
pause
