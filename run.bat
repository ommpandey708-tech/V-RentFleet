@echo off
setlocal

set "JAVA_CMD=java"
if exist "C:\Program Files\Java\jdk-25.0.5.0.2\bin\java.exe" (
    set "JAVA_CMD=C:\Program Files\Java\jdk-25.0.5.0.2\bin\java.exe"
) else if defined JAVA_HOME (
    set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
)

if not exist out (
    echo [INFO] 'out' folder not found. Running build.bat first...
    call build.bat
    if %errorlevel% neq 0 exit /b 1
)

dir /b lib\*.jar >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] No MySQL Connector JAR found in 'lib\' folder!
    echo Please follow docs\MYSQL_WORKBENCH_SETUP.md to place mysql-connector-j-*.jar in lib\.
    pause
    exit /b 1
)

"%JAVA_CMD%" -cp "out;lib\*" com.vrentfleet.frontend.Main
