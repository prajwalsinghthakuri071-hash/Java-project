@echo off
setlocal
set "PROJECT_DIR=%~dp0"
set "TOMCAT_DIR=%PROJECT_DIR%tools\apache-tomcat-9.0.86"
if not defined JAVA_HOME (
    if exist "C:\Program Files\Java\jdk-26.0.2\bin\java.exe" (
        set "JAVA_HOME=C:\Program Files\Java\jdk-26.0.2"
    ) else (
        echo JAVA_HOME is not set. Please set JAVA_HOME to your JDK directory.
        exit /b 1
    )
)

echo Stopping Tomcat server...
call "%TOMCAT_DIR%\bin\shutdown.bat"
echo Tomcat stopped.
