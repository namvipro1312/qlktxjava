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
powershell -NoProfile -Command "if (-not (Test-NetConnection -ComputerName localhost -Port 3306 -InformationLevel Quiet -WarningAction SilentlyContinue)) { Start-Process -FilePath '%MYSQLD%' -ArgumentList '--no-defaults','--basedir=%MYSQL_BASE%','--datadir=%MYSQL_DATA%','--port=3306' -WindowStyle Minimized; Start-Sleep -Seconds 3 }"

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
