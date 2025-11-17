@echo off
chcp 65001 >nul
title Bank Management System

REM Chuyển đến thư mục chứa file bat này
cd /d "%~dp0"

echo ========================================
echo    Bank Management System
echo ========================================
echo.

REM Kiểm tra Java
java -version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Java không được tìm thấy!
    echo.
    echo Vui lòng cài đặt Java 11 hoặc cao hơn.
    echo Tải Java tại: https://www.oracle.com/java/technologies/downloads/
    echo.
    echo Sau khi cài đặt Java, hãy chạy lại file này.
    echo.
    pause
    exit /b 1
)

REM Tìm file JAR
set JAR_FILE=
if exist "Bank-Management-System.jar" (
    set JAR_FILE=Bank-Management-System.jar
) else if exist "bank-management-system-1.0.0.jar" (
    set JAR_FILE=bank-management-system-1.0.0.jar
) else (
    for %%f in (*.jar) do (
        set JAR_FILE=%%f
        goto :found_jar
    )
    :found_jar
)

if "%JAR_FILE%"=="" (
    echo [ERROR] Không tìm thấy file JAR!
    echo.
    echo Vui lòng đảm bảo file JAR có trong cùng thư mục với file này.
    echo.
    pause
    exit /b 1
)

echo [OK] Tìm thấy: %JAR_FILE%
echo.
echo Đang khởi động ứng dụng...
echo.

REM Chạy ứng dụng
java -jar "%JAR_FILE%"

REM Lưu mã lỗi
set EXIT_CODE=%errorlevel%

REM Luôn giữ cửa sổ mở để xem thông báo
echo.
if %EXIT_CODE% NEQ 0 (
    echo [ERROR] Ứng dụng đã đóng với lỗi (Exit code: %EXIT_CODE%)
    echo.
    echo Vui lòng kiểm tra:
    echo   1. Java version: java -version (phải >= 11)
    echo   2. File JAR có đầy đủ không
    echo   3. Quyền ghi file trong thư mục này
    echo   4. File bank.db phải có trong cùng thư mục
    echo.
) else (
    echo [OK] Ứng dụng đã đóng bình thường.
    echo.
)
pause
