@echo off & setlocal enabledelayedexpansion
title asd-project
cd %~dp0
set LIB_JARS=""

cd ..\lib
for %%i in (*) do set LIB_JARS=!LIB_JARS!;..\lib\%%i
cd ..\bin
::%1 mshta vbscript:CreateObject("WScript.Shell").Run("%~s0 ::",0,FALSE)(window.close)&&exit
java -Dapp.home=../ -Xms256m -Xmx2048m -classpath ..\conf;%LIB_JARS% com.asd.queue.Application
goto end
