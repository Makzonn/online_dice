@echo off
setlocal
chcp 65001 >nul

set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
set "ADB=%ANDROID_HOME%\platform-tools\adb.exe"
set "EMULATOR=%ANDROID_HOME%\emulator\emulator.exe"
set "AVD=Medium_Phone_API_37.0"
set "APK=app\build\outputs\apk\debug\app-debug.apk"

if not defined JAVA_HOME (
  if exist "%USERPROFILE%\.jdks\openjdk-21.0.2\bin\java.exe" (
    set "JAVA_HOME=%USERPROFILE%\.jdks\openjdk-21.0.2"
  )
)
if not defined JAVA_HOME (
  if exist "C:\Program Files\JetBrains\PyCharm 2025.3.2.1\jbr\bin\java.exe" (
    set "JAVA_HOME=C:\Program Files\JetBrains\PyCharm 2025.3.2.1\jbr"
  )
)
if not exist "%JAVA_HOME%\bin\java.exe" set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"

cd /d "%~dp0"

echo [1/4] Building debug APK...
call gradlew.bat --console=plain assembleDebug
if errorlevel 1 goto error

echo [2/4] Checking emulator...
"%ADB%" get-state >nul 2>&1
if errorlevel 1 (
  echo Starting emulator %AVD% ...
  start "" "%EMULATOR%" -avd %AVD% -no-snapshot-load
)
"%ADB%" wait-for-device

echo Waiting for Android to boot...
:waitboot
set "BOOT="
for /f "delims=" %%i in ('"%ADB%" shell getprop sys.boot_completed 2^>nul') do set "BOOT=%%i"
if not "%BOOT%"=="1" (
  timeout /t 3 /nobreak >nul
  goto waitboot
)

echo [3/4] Installing app...
"%ADB%" install -r "%APK%"
if errorlevel 1 goto error

echo [4/4] Launching app...
"%ADB%" shell am start -n com.example.megatron3000/.MainActivity
echo Done.
exit /b 0

:error
echo Build or launch failed.
exit /b 1
