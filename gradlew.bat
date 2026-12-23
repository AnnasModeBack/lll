@echo off
where gradle >nul 2>nul
if %errorlevel% equ 0 (
  gradle %*
  exit /b %errorlevel%
)
echo Gradle not found in PATH.
exit /b 1
