@echo off
chcp 936 >nul
title 流浪动物投喂调度平台 - 停止
color 0F
echo.
echo   正在停止流浪动物投喂调度平台...
powershell -NoProfile -Command "$p=Get-CimInstance Win32_Process -Filter \"Name='java.exe'\" | Where-Object { $_.CommandLine -like '*pet-feeding-platform*' }; if($p){ $p | ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue; '  已停止进程 ' + $_.ProcessId } } else { '  当前没有正在运行的服务' }"
echo.
echo   完成。日志文件保留在工程目录 logs\app.log 中。
echo.
timeout /t 3 >nul
exit /b 0