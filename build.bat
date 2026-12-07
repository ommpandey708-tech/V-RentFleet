@echo off
setlocal
echo Compiling V-RentFleet Java Project...

set "JAVAC_CMD=javac"
if exist "C:\Program Files\Java\jdk-25.0.5.0.2\bin\javac.exe" (
    set "JAVAC_CMD=C:\Program Files\Java\jdk-25.0.5.0.2\bin\javac.exe"
) else if defined JAVA_HOME (
    set "JAVAC_CMD=%JAVA_HOME%\bin\javac.exe"
)

if exist out rmdir /s /q out
mkdir out
dir /s /B src\*.java > sources.txt
"%JAVAC_CMD%" -d out @sources.txt
if %errorlevel% neq 0 (
    echo [ERROR] Compilation failed!
    del sources.txt
    exit /b 1
)
del sources.txt
echo [OK] Compilation successful! Output saved to 'out\' folder.
