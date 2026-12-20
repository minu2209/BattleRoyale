@echo off
rem Compiles the game and its checks and runs them (Windows).
cd /d "%~dp0"
if exist out_test rmdir /s /q out_test
mkdir out_test
javac -sourcepath src -cp lib\jna-5.19.1.jar -d out_test src\app\Main.java test\*.java
if errorlevel 1 exit /b 1
java -cp "out_test;lib\jna-5.19.1.jar" --enable-native-access=ALL-UNNAMED CombatCheck
java -cp "out_test;lib\jna-5.19.1.jar" --enable-native-access=ALL-UNNAMED EncounterCheck
