@echo off
chcp 65001 >nul
echo ===================================================
echo   KHOI DONG RABBITMQ SERVER (AMQP 5672 / UI 15672)
echo ===================================================

set "ERLANG_HOME=C:\Program Files\Erlang OTP"
set "RMQ_SBIN="
for /d %%D in ("C:\rabbitmq\rabbitmq_server-*") do set "RMQ_SBIN=%%D\sbin"

if "%RMQ_SBIN%"=="" (
    echo Khong tim thay thu muc C:\rabbitmq\rabbitmq_server-*
    pause
    exit /b 1
)

echo Management UI: http://localhost:15672  (guest / guest)
call "%RMQ_SBIN%\rabbitmq-server.bat"
pause
