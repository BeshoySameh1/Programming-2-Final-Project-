@echo off
rem Builds and runs the project with plain javac (no Maven needed). Requires JDK 8+ on PATH or JAVA_HOME set.
setlocal
cd /d "%~dp0"
if defined JAVA_HOME (set "JAVAC=%JAVA_HOME%\bin\javac" & set "JAVA=%JAVA_HOME%\bin\java") else (set "JAVAC=javac" & set "JAVA=java")
if exist target\classes rmdir /s /q target\classes
mkdir target\classes
dir /s /b src\main\java\*.java > target\sources.txt
"%JAVAC%" -encoding UTF-8 -d target\classes @target\sources.txt
if errorlevel 1 (echo Compile failed. & pause & exit /b 1)
xcopy src\main\resources target\classes /E /I /Y /Q >nul
"%JAVA%" -cp target\classes com.careflow.Main
pause
