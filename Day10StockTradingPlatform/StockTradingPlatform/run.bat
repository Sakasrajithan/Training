@echo off
REM Compile and run (Windows). Requires JDK 17+.
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -cp lib\sqlite-jdbc.jar -d out @sources.txt
if errorlevel 1 exit /b 1
del sources.txt
java -cp "out;lib\sqlite-jdbc.jar" com.stocksim.Main
pause
