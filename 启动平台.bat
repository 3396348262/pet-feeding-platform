@echo off
chcp 936 >nul
setlocal EnableDelayedExpansion
title 流浪动物投喂调度平台 - 启动器
color 0F
cd /d "%~dp0"

rem ---------- 定位工程目录 ----------
set "APP_DIR=%~dp0"
if exist "%APP_DIR%src\main\java" goto dirlock
set "CAND=%~dp0241411040107_李森航_流浪动物饲养平台_轨道B\源码文件夹\流浪动物饲养平台"
if exist "%CAND%\src\main\java" set "APP_DIR=%CAND%\"
if not exist "%APP_DIR%src\main\java" goto nodir

:dirlock
set "JAR=%APP_DIR%target\pet-feeding-platform.jar"
set "SQL=%APP_DIR%db\init.sql"
set "LOG=%APP_DIR%logs\app.log"

rem ---------- 解析参数 ----------
set "MODE="
set "NOBROWSER="
:parse
if "%~1"=="" goto menu
if /i "%~1"=="mysql" set "MODE=mysql"
if /i "%~1"=="demo" set "MODE=demo"
if /i "%~1"=="init" set "MODE=init"
if /i "%~1"=="stop" set "MODE=stop"
if /i "%~1"=="nobrowser" set "NOBROWSER=1"
if /i "%~1"=="quiet" set "QUIET=1"
shift
goto parse

:menu
if defined MODE goto dispatch
echo.
echo   ==================================================
echo      流浪动物投喂调度平台   启动器
echo   ==================================================
echo.
echo     [1] 启动系统（MySQL 正式模式）
echo     [2] 启动系统（演示模式，内置数据库，无需 MySQL）
echo     [3] 初始化 / 重置数据库（导入 init.sql）
echo     [4] 停止正在运行的系统
echo     [0] 退出
echo.
choice /c 12340 /n /m "   请输入序号 [1-4, 0 退出]: "
if errorlevel 5 exit /b 0
if errorlevel 4 set "MODE=stop"
if errorlevel 3 set "MODE=init"
if errorlevel 2 set "MODE=demo"
if not defined MODE set "MODE=mysql"
goto dispatch

:dispatch
if /i "%MODE%"=="stop" goto do_stop
if /i "%MODE%"=="init" goto do_init
goto check_java

rem ---------- 停止 ----------
:do_stop
echo.
echo   正在停止平台进程...
powershell -NoProfile -Command "Get-CimInstance Win32_Process -Filter \"Name='java.exe'\" | Where-Object { $_.CommandLine -like '*pet-feeding-platform*' } | ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue; '已停止进程 ' + $_.ProcessId }"
echo   完成。若端口仍被占用，可在任务管理器中结束 java.exe。
echo.
if not defined QUIET pause
exit /b 0

rem ---------- 初始化数据库 ----------
:do_init
echo.
if not exist "%SQL%" goto nosql
set "MYSQL_EXE="
for /f "delims=" %%i in ('where mysql 2^>nul') do if not defined MYSQL_EXE set "MYSQL_EXE=%%i"
if not defined MYSQL_EXE for /d %%d in ("C:\Program Files\MySQL\MySQL Server *") do if exist "%%d\bin\mysql.exe" set "MYSQL_EXE=%%d\bin\mysql.exe"
if not defined MYSQL_EXE goto nomysql
echo   将执行：%SQL%
echo   这会删除并重建数据库 pet_feeding（原有数据会清空）。
echo.
set "DB_PWD="
set /p DB_PWD=  请输入 MySQL root 密码（直接回车用 123456）:
if "%DB_PWD%"=="" set "DB_PWD=123456"
powershell -NoProfile -Command "$ErrorActionPreference='Stop'; $OutputEncoding=[Text.Encoding]::UTF8; Get-Content -LiteralPath '%SQL%' -Raw -Encoding UTF8 | & '%MYSQL_EXE%' -u root -p%DB_PWD% --default-character-set=utf8mb4" 2>nul
if errorlevel 1 goto initfail
echo.
echo   数据库初始化完成。可直接选择 [1] 启动系统。
echo.
if not defined QUIET pause
exit /b 0

:initfail
echo.
echo   [错误] 导入失败：密码不正确、MySQL 未启动，或客户端版本不匹配。
echo          请在命令行手动执行：mysql -u root -p ^< "%SQL%"
echo.
if not defined QUIET pause
exit /b 1

:nosql
echo   [错误] 找不到数据库脚本：%SQL%
echo.
if not defined QUIET pause
exit /b 1

:nomysql
echo   [错误] 未找到 mysql 客户端（mysql.exe）。
echo          请确认已安装 MySQL，或把 MySQL 的 bin 目录加入 PATH 后重试。
echo.
if not defined QUIET pause
exit /b 1

rem ---------- 检查 Java ----------
:check_java
set "JAVA_EXE="
for /f "delims=" %%i in ('where java 2^>nul') do if not defined JAVA_EXE set "JAVA_EXE=%%i"
if not defined JAVA_EXE goto nojava
echo.
echo   Java：%JAVA_EXE%

rem ---------- 检查 jar，缺失则尝试构建 ----------
if exist "%JAR%" goto havejar
echo   未找到可执行包，尝试用 Maven 构建...
call :find_mvn
if not defined MVN_EXE goto nojar
pushd "%APP_DIR%"
call "%MVN_EXE%" -B -DskipTests package
set "MVN_RC=%errorlevel%"
popd
if not "%MVN_RC%"=="0" goto buildfail
if not exist "%JAR%" goto buildfail
echo   构建完成。

:havejar
if not exist "%APP_DIR%logs" mkdir "%APP_DIR%logs"

rem ---------- 选择端口 ----------
set "PORT=8080"
call :busy %PORT%
if "%BUSY%"=="1" set "PORT=8081"
call :busy %PORT%
if "%BUSY%"=="1" set "PORT=8082"
call :busy %PORT%
if "%BUSY%"=="1" set "PORT=8090"

rem ---------- 启动 ----------
if /i "%MODE%"=="demo" (
    set "PROFILE=--spring.profiles.active=h2"
    echo.
    echo   模式：演示模式（H2 内存库，重启后数据恢复初始状态）
) else (
    set "PROFILE="
    echo.
    echo   模式：MySQL 正式模式（连接 application.yml 中配置的数据库）
)
echo   端口：%PORT%
echo   日志：%LOG%
echo.
echo   正在启动，请稍候...
start "pet-feeding-platform" /min cmd /c ""%JAVA_EXE%" -jar "%JAR%" --server.port=%PORT% %PROFILE% > "%LOG%" 2>&1"

powershell -NoProfile -Command "$ok=$false; for($i=0;$i -lt 90;$i++){ try { $c=New-Object Net.Sockets.TcpClient; $c.Connect('127.0.0.1',%PORT%); $c.Close(); $ok=$true; break } catch { Start-Sleep -Milliseconds 800 } }; if($ok){exit 0}else{exit 1}"
if errorlevel 1 goto startfail

echo.
echo   ==================================================
echo     启动成功
echo     访问地址：http://localhost:%PORT%
echo     演示账号：admin / 123456   （志愿者 volunteer / 123456）
echo     关闭服务：双击「停止平台.bat」或本程序选 [4]
echo   ==================================================
echo.
if not defined NOBROWSER start "" "http://localhost:%PORT%"
echo   浏览器已打开，本窗口可直接关闭。
if not defined QUIET pause
exit /b 0

:startfail
echo.
echo   [错误] 服务未能在 70 秒内启动，请查看日志：
echo          %LOG%
echo.
echo   常见原因：
echo     1. MySQL 未启动或 application.yml 中的账号密码不正确；
echo     2. 想跳过数据库，请重新选择 [2] 演示模式。
echo.
findstr /i /c:"ERROR" /c:"Exception" "%LOG%" 2>nul | more +0
if not defined QUIET pause
exit /b 1

rem ---------- 子过程 ----------
:busy
set "BUSY=0"
for /f "tokens=*" %%a in ('netstat -ano ^| findstr /r /c:"LISTENING" ^| findstr ":%1 "') do set "BUSY=1"
goto :eof

:find_mvn
set "MVN_EXE="
for /f "delims=" %%i in ('where mvn 2^>nul') do if not defined MVN_EXE set "MVN_EXE=%%i"
goto :eof

:nodir
echo.
echo   [错误] 没有找到工程目录。
echo          请把本程序放在工程根目录（含 pom.xml 的文件夹）或提交包根目录下运行。
echo.
if not defined QUIET pause
exit /b 1

:nojava
echo.
echo   [错误] 未检测到 Java。
echo          请安装 JDK 11 或更高版本，并把 bin 目录加入 PATH（或设置 JAVA_HOME）。
echo.
if not defined QUIET pause
exit /b 1

:nojar
echo.
echo   [错误] 缺少 target\pet-feeding-platform.jar，且未找到 Maven。
echo          解决办法（任选其一）：
echo            1. 用 IDEA 打开工程，运行 PetFeedingApplication；
echo            2. 安装 Maven 后重新运行本程序，会自动构建；
echo            3. 在工程目录执行 mvn package -DskipTests 后再运行本程序。
echo.
if not defined QUIET pause
exit /b 1

:buildfail
echo.
echo   [错误] 构建失败，请查看上方 Maven 输出。常见原因是依赖未下载完成或 JDK 版本过低。
echo.
if not defined QUIET pause
exit /b 1