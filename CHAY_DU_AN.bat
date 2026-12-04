@echo off
chcp 65001 >nul
title HE THONG QUAN LY KY TUC XA - NHOM 07
color 1F

echo ================================================================
echo    DO AN HOC PHAN CONG NGHE PHAN MEM - NHOM 07
echo    XAY DUNG HE THONG QUAN LY KY TUC XA SINH VIEN
echo    GVHD: TS. Cao Thanh Son - Truong Dai hoc Vinh
echo ================================================================
echo.
echo [1/3] Kiem tra va khoi dong SQL Server LocalDB...
sqllocaldb start mssqllocaldb >nul 2>&1

echo [2/3] Khoi chay ung dung Web (.NET Core)...
echo.
echo    Dia chi truy cap Web: http://localhost:5080
echo    Tai khoan Admin:      admin    /  Admin@123
echo    Tai khoan Quan ly:    qlktx01  /  Qlktx@123
echo    Tai khoan Ke toan:    ketoan01 /  Ketoan@123
echo    Tai khoan Ky thuat:   ktv01    /  Ktv@123
echo    Tai khoan Sinh vien:  sv001    /  Sinhvien@123
echo.
echo [3/3] Dang mo trinh duyet tu dong...
timeout /t 3 /nobreak >nul
start http://localhost:5080

echo ================================================================
echo  UNG DUNG DANG CHAY... HAY GIU NGUYEN CUA SO NAY KHI DUNG WEB!
echo  (Nhan Ctrl + C de dung he thong)
echo ================================================================
echo.

cd /d "d:\kehoacktx\ktx"
dotnet run --launch-profile http

pause
