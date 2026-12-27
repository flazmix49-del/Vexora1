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
"%JAVA_EXE%" -version 2>&1 | findstr /R /C:"version \"21" /C:"openjdk 21" >nul
if errorlevel 1 (
  echo [ERROR] This is not Java 21, or the version could not be verified.
  "%JAVA_EXE%" -version
  pause
  exit /b 1
)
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
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-8.14.3-bin.zip' -OutFile '%GRADLE_ZIP%'"
  if errorlevel 1 (echo [ERROR] Gradle download failed.& pause& exit /b 1)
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
