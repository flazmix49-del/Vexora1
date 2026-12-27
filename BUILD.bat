@echo off
setlocal EnableExtensions
title VEXORA - Build
cd /d "%~dp0"
echo ==========================================
echo              VEXORA BUILD
echo ==========================================
echo.
set "JAVA_EXE="
set "JAVA_FILE=%TEMP%\vexora_java_path.txt"
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0find-java.ps1" > "%JAVA_FILE%" 2>nul
if exist "%JAVA_FILE%" set /p JAVA_EXE=<"%JAVA_FILE%"
del "%JAVA_FILE%" >nul 2>nul
if not defined JAVA_EXE (
  echo [ERROR] Could not locate Java 21.
  echo If Java 21 is installed, set JAVA_HOME to its JDK installation folder.
  echo Example: setx JAVA_HOME "C:\Program Files\Eclipse Adoptium\jdk-21..."
  echo.
  pause
  exit /b 1
)
for %%J in ("%JAVA_EXE%") do set "JAVA_BIN=%%~dpJ"
for %%J in ("%JAVA_BIN%..") do set "JAVA_HOME=%%~fJ"
if not exist "%JAVA_HOME%\\bin\\java.exe" (
  echo [ERROR] Detected Java path is invalid: %JAVA_EXE%
  pause
  exit /b 1
)
set "PATH=%JAVA_BIN%;%PATH%"
echo [OK] Java 21 found:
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
