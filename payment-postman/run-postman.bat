@echo off
setlocal
set "ROOT=%~dp0"
set "COLLECTION=%ROOT%collection.json"
set "ENVIRONMENT=%ROOT%local.postman_environment.json"
where postman >nul 2>nul
if errorlevel 1 (
  echo Postman CLI was not found in PATH.
  echo Install or configure Postman CLI, then open a new terminal.
  exit /b 1
)
if "%~1"=="" goto usage
if /I "%~1"=="all" (
  postman collection run "%COLLECTION%" -e "%ENVIRONMENT%"
  exit /b %errorlevel%
)
if /I "%~1"=="order" goto runfolder
if /I "%~1"=="acquirer" goto runfolder
if /I "%~1"=="payment" goto runfolder
if /I "%~1"=="network" goto runfolder
if /I "%~1"=="issuer-a" goto runfolder
if /I "%~1"=="issuer-b" goto runfolder
if /I "%~1"=="notification" goto runfolder
if /I "%~1"=="inventory" goto runfolder
if /I "%~1"=="flow" goto flow

echo Unknown option: %~1
goto usage

:runfolder
postman collection run "%COLLECTION%" -e "%ENVIRONMENT%" --folder "%~1"
exit /b %errorlevel%

:flow
rem Full happy-path: create issuer account, create order, then initiate payment and inspect payment.
postman collection run "%COLLECTION%" -e "%ENVIRONMENT%" --folder "05 - Issuer Bank A (8085)" --item "Create Bank A account"
if errorlevel 1 exit /b %errorlevel%
postman collection run "%COLLECTION%" -e "%ENVIRONMENT%" --folder "01 - Merchant Order Service (8081)" --item "Create order"
if errorlevel 1 exit /b %errorlevel%
postman collection run "%COLLECTION%" -e "%ENVIRONMENT%" --folder "03 - Merchant Payment Service (8083)" --item "Initiate payment for order"
if errorlevel 1 exit /b %errorlevel%
postman collection run "%COLLECTION%" -e "%ENVIRONMENT%" --folder "03 - Merchant Payment Service (8083)" --item "Get payment by ID"
exit /b %errorlevel%

:usage
echo Usage: run-postman.bat [all^|flow^|order^|acquirer^|payment^|network^|issuer-a^|issuer-b^|notification^|inventory]
echo.
echo Examples:
echo   run-postman.bat flow       Run Bank A account -^> create order -^> pay -^> read payment
echo   run-postman.bat order      Run all Merchant Order requests
echo   run-postman.bat inventory  Run all Inventory requests
echo   run-postman.bat all        Run every request in the collection
exit /b 2
