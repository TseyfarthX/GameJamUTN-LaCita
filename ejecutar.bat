@echo off
if "%~1"=="" (
    java -Dfile.encoding=UTF-8 -cp out juego.Main
) else (
    java -Dfile.encoding=UTF-8 -cp out %1
)
