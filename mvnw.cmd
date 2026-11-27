@echo off
setlocal
set "DIR=%~dp0"
set "MVN_CMD=%DIR%tools\apache-maven-3.9.6\bin\mvn.cmd"
set "SETTINGS=%DIR%.mvn\settings.xml"

if exist "%MVN_CMD%" (
    call "%MVN_CMD%" -s "%SETTINGS%" %*
) else (
    mvn -s "%SETTINGS%" %*
)
