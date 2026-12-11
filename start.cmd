@echo off
setlocal
chcp 65001 >nul
cd /d "%~dp0"
call "%~dp0mvnw.cmd" -q -DskipTests package
if errorlevel 1 (
  echo 编译失败，请检查上面的 Maven 提示。
  pause
  exit /b 1
)
echo 启动知序，请访问 http://127.0.0.1:8080
java -jar target\zhixu.jar
if errorlevel 1 pause