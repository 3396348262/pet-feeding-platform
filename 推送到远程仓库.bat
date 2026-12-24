@echo off
chcp 936 >nul
setlocal
cd /d "%~dp0"
echo ============================================
echo   流浪动物投喂调度平台 - 推送源码到远程仓库
echo ============================================
echo.
set "GIT=C:\Program Files\Git\cmd\git.exe"
if not exist "%GIT%" set "GIT=git"
set "REMOTE=%~1"
if not "%REMOTE%"=="" goto run
echo 请先在 GitHub 或 Gitee 上新建一个空仓库（不要勾选初始化 README）。
echo 然后把仓库地址粘贴到这里，例如：
echo    https://github.com/yourname/pet-feeding-platform.git
echo.
set /p REMOTE=仓库地址:
:run
if "%REMOTE%"=="" goto fail
"%GIT%" rev-parse --is-inside-work-tree >nul 2>nul
if errorlevel 1 (
  echo [错误] 当前目录不是 Git 仓库。
  pause
  exit /b 1
)
"%GIT%" remote remove origin >nul 2>nul
"%GIT%" remote add origin "%REMOTE%"
"%GIT%" branch -M main
echo.
echo 正在推送...
"%GIT%" push -u origin main
if errorlevel 1 (
  echo.
  echo [失败] 推送未成功。常见原因：未登录、地址写错、仓库非空。
  echo 可先执行一次登录： "%GIT%" config --global credential.helper manager
  pause
  exit /b 1
)
echo.
echo [成功] 源码已推送到： %REMOTE%
pause
exit /b 0
:fail
echo [取消] 未填写仓库地址。
pause
exit /b 1