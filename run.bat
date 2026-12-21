@echo off
call mvn -q package
if errorlevel 1 exit /b %errorlevel%
java -cp target/classes com.careflow.Main
