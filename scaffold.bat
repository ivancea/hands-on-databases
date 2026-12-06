@echo off
setlocal

pushd "%~dp0" || exit /b 1
call gradlew.bat --quiet --console=plain --no-configuration-cache scaffoldTask
set "RESULT=%ERRORLEVEL%"
popd
exit /b %RESULT%
