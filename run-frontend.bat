@echo off
chcp 65001 >nul
echo ===================================================
echo   KHOI DONG FRONTEND REACTJS (PORT 5173)
echo ===================================================

cd /d "C:\NguyenChiTho-microservices\frontend"
if not exist "node_modules" (
    echo Dang cai dat thu vien npm...
    call npm install
)
call npm run dev
pause
