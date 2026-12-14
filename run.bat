@echo off
setlocal
set "JAVAC=javac"
set "JAVA=java"
if exist "C:\Program Files\Java\jdk-25.0.5.0.2\bin\javac.exe" (
    set "JAVAC=C:\Program Files\Java\jdk-25.0.5.0.2\bin\javac.exe"
    set "JAVA=C:\Program Files\Java\jdk-25.0.5.0.2\bin\java.exe"
)

if not exist out mkdir out
"%JAVAC%" -d out src\*.java
if %errorlevel% neq 0 exit /b 1

"%JAVA%" -cp "out;lib\*" Main
