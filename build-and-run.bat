@echo off
chcp 65001 >nul
title Build and Run Bank Management System

REM Chuyển đến thư mục chứa file bat này
cd /d "%~dp0"

echo ========================================
echo    Build and Run Bank Management System
echo ========================================
echo.
echo Thư mục hiện tại: %CD%
echo.

REM Kiểm tra Maven có được cài đặt không
mvn -version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Maven không được tìm thấy!
    echo.
    echo Vui lòng cài đặt Maven 3.6+ và thêm vào PATH.
    echo Tải Maven tại: https://maven.apache.org/download.cgi
    echo.
    pause
    exit /b 1
)

REM Kiểm tra Java có được cài đặt không
java -version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Java không được tìm thấy!
    echo.
    echo Vui lòng cài đặt Java 11 hoặc cao hơn.
    echo Tải Java tại: https://www.oracle.com/java/technologies/downloads/
    echo.
    pause
    exit /b 1
)

echo Đang build project...
echo.

REM Build project với Maven
mvn clean package

if errorlevel 1 (
    echo.
    echo [ERROR] Build thất bại!
    echo.
    pause
    exit /b 1
)

echo.
echo ========================================
echo    Build thành công! Đang khởi động ứng dụng...
echo ========================================
echo.

REM Kiểm tra lại JAR file trước khi chạy
set JAR_FILE=
if exist "target\bank-management-system-1.0.0.jar" (
    set JAR_FILE=target\bank-management-system-1.0.0.jar
) else if exist "target\bank-management-system.jar" (
    set JAR_FILE=target\bank-management-system.jar
) else (
    REM Tìm bất kỳ JAR file nào trong target
    for %%f in (target\*.jar) do (
        set JAR_FILE=%%f
        goto :found_jar2
    )
    :found_jar2
)

if "%JAR_FILE%"=="" (
    echo [ERROR] JAR file không được tạo sau khi build!
    echo.
    echo Đang kiểm tra thư mục target...
    dir /b target\*.jar 2>nul || echo (không có file .jar nào)
    echo.
    pause
    exit /b 1
)

echo [OK] Sử dụng JAR file: %JAR_FILE%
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
) else (
    echo [OK] Ứng dụng đã đóng bình thường.
    echo.
)
pause
