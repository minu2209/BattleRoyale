@echo off
rem Compiles the game and starts it (Windows). Extra arguments go to the game:
rem   run.bat              menu
rem   run.bat dungeon      straight into the dungeon
rem   run.bat match        straight into the console match
rem   run.bat plain        no colours and no ANSI codes (add it to any of the above)
rem Use it from Windows Terminal or from cmd.exe, not from the Eclipse console.
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
javac -sourcepath src -cp lib\jna-5.19.1.jar -d out src\app\Main.java
if errorlevel 1 exit /b 1
rem The console match prints a symbol that needs UTF-8
chcp 65001 >nul
java -Dstdout.encoding=UTF-8 -cp "out;lib\jna-5.19.1.jar" --enable-native-access=ALL-UNNAMED app.Main %*
