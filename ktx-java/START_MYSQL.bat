@echo off
title MySQL 8.0 Server (QLKTX Java) - Port 3306
echo Dang khoi dong MySQL 8.0 cho QLKTX Java (localhost:3306)...
echo User: root / Pass: 123456 / DB: qlktx
echo Giu cua so nay mo khi chay web hoac ket noi MySQL Workbench.
echo.
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqld.exe" --no-defaults --basedir="C:/Program Files/MySQL/MySQL Server 8.0" --datadir="D:/ktxjava/ktx-java/mysql_data" --port=3306 --console
pause
