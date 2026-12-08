@echo off
chcp 65001 >nul
title HE THONG QUAN LY KY TUC XA - JAVA SPRING BOOT
color 1F

echo ================================================================
echo    HE THONG QUAN LY KY TUC XA (JAVA SPRING BOOT + MYSQL 8)
echo ================================================================
echo.

set "MYSQLD=C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqld.exe"
set "MYSQL_BASE=C:/Program Files/MySQL/MySQL Server 8.0"
set "MYSQL_DATA=D:/ktxjava/ktx-java/mysql_data"
set "JAVA_HOME=C:\Users\namde\.p2\pool\plugins\org.eclipse.justj.openjdk.hotspot.jre.full.win32.x86_64_25.0.4.v20260826-0822\jre"

echo [1/3] Kiem tra va khoi dong MySQL 8.0 (cong 3306)...
netstat -ano | findstr ":3306 " | findstr "LISTENING" >nul
if errorlevel 1 (
    start "MySQL 8.0 QLKTX" /min "%MYSQLD%" --no-defaults "--basedir=%MYSQL_BASE%" "--datadir=%MYSQL_DATA%" --port=3306
    echo     Dang cho MySQL san sang...
    timeout /t 4 /nobreak >nul
) else (
    echo     MySQL 8.0 da san sang tren cong 3306.
)

echo [2/3] Dang mo trinh duyet sau khi ung dung san sang...
start "" cmd /c "timeout /t 6 /nobreak >nul & start http://localhost:8080"

echo [3/3] Khoi chay ung dung Web Java (http://localhost:8080)...
echo.
echo    Tai khoan Admin:      admin / Demo@123
echo    Tai khoan Sinh vien:  sv001 / Demo@123
echo    (Nhan Ctrl + C de dung ung dung)
echo ================================================================
echo.

cd /d "%~dp0ktx-java"
call .\mvnw.cmd spring-boot:run
pause
