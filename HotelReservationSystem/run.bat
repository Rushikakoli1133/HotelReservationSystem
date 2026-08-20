@echo off
title Hotel Reservation System

if not exist out mkdir out

echo Compiling...
javac -d out src\*.java
if errorlevel 1 (
    echo.
    echo Compilation failed. Please check the errors above.
    pause
    exit /b
)

echo Starting...
echo.
java -cp out Main

echo.
pause
