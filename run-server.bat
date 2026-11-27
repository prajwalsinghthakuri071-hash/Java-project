@echo off
setlocal
title Food Donation Platform - Server
set "PROJECT_DIR=%~dp0"
set "TOMCAT_DIR=%PROJECT_DIR%tools\apache-tomcat-9.0.86"
set "WAR_FILE=%PROJECT_DIR%target\food-donation-platform.war"
set "WEBAPPS_DIR=%TOMCAT_DIR%\webapps"
if not defined JAVA_HOME (
    if exist "C:\Program Files\Java\jdk-26.0.2\bin\java.exe" (
        set "JAVA_HOME=C:\Program Files\Java\jdk-26.0.2"
    ) else (
        echo JAVA_HOME is not set. Please set JAVA_HOME to your JDK directory.
        exit /b 1
    )
)

echo ==============================================================
echo    Food Donation Platform - Starting Embedded Tomcat Server   
echo ==============================================================

:: Check if WAR exists; if not, package it
if not exist "%WAR_FILE%" (
    echo Building WAR package first...
    call "%PROJECT_DIR%mvnw.cmd" package -DskipTests
)

:: Deploy WAR to Tomcat webapps
echo Deploying food-donation-platform.war to Tomcat...
copy /Y "%WAR_FILE%" "%WEBAPPS_DIR%\food-donation-platform.war" > nul

echo.
echo ==============================================================
echo  Server is launching on:
echo  URL: http://localhost:8080/food-donation-platform/
echo.
echo  Demo Credentials:
echo   - Admin:     admin   / admin123
echo   - Donor:     donor1  / donor123
echo   - Recipient: ngo1    / ngo123
echo.
echo  Press Ctrl+C to stop the server
echo ==============================================================
echo.

set "CATALINA_HOME=%TOMCAT_DIR%"
set "CATALINA_BASE=%TOMCAT_DIR%"

call "%TOMCAT_DIR%\bin\catalina.bat" run
