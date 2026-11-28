@echo off
chcp 65001 >nul
echo ===================================================
echo   KHOI DONG MENU-SERVICE (PORT 8081 - MYSQL)
echo ===================================================

set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
set "MAVEN_BIN=C:\Users\ADMIN\.m2\wrapper\dists\apache-maven-3.9.16\0daed3be3ebd1c706f0e69e8b07c6b73f5cc4ea3dfce72a8d0ec2e849ca2ddb0\bin"
set "PATH=%JAVA_HOME%\bin;%MAVEN_BIN%;%PATH%"

cd /d "C:\NguyenChiTho-microservices\backend\menu-service"
call mvn spring-boot:run
pause
