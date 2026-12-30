@echo off
setlocal
set "ROOT=%~dp0"
set "TOOLS=%ROOT%tools"
set "GRADLE_HOME=%TOOLS%\gradle-9.2.1"
set "ZIP=%TOOLS%\gradle-9.2.1-bin.zip"

if not exist "%GRADLE_HOME%\bin\gradle.bat" (
  if not exist "%TOOLS%" mkdir "%TOOLS%"
  echo Lade Gradle 9.2.1 herunter. Dafuer ist eine Internetverbindung erforderlich.
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-9.2.1-bin.zip' -OutFile '%ZIP%'; Expand-Archive -LiteralPath '%ZIP%' -DestinationPath '%TOOLS%' -Force; Remove-Item '%ZIP%' -Force"
  if errorlevel 1 (
    echo Gradle konnte nicht heruntergeladen werden.
    exit /b 1
  )
)

call "%GRADLE_HOME%\bin\gradle.bat" -p "%ROOT%" build
if errorlevel 1 exit /b 1

echo.
echo Fertig! Die Mod liegt unter:
echo %ROOT%build\libs\localskinchanger-1.0.0.jar
pause
