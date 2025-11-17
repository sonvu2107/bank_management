@echo off
chcp 65001 >nul
title Build Bank Management System

REM Chuyển đến thư mục chứa file bat này
cd /d "%~dp0"

echo ========================================
echo    Build Bank Management System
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
echo    Kiểm tra JAR file đã được tạo...
echo ========================================
echo.

REM Kiểm tra JAR file
set JAR_FOUND=0
if exist "target\bank-management-system-1.0.0.jar" (
    echo [OK] JAR file: target\bank-management-system-1.0.0.jar
    set JAR_FOUND=1
)
if exist "target\bank-management-system.jar" (
    echo [OK] JAR file: target\bank-management-system.jar
    set JAR_FOUND=1
)

REM Tìm tất cả JAR files
for %%f in (target\*.jar) do (
    echo [OK] JAR file: %%f
    set JAR_FOUND=1
)

if %JAR_FOUND%==0 (
    echo [WARNING] Không tìm thấy JAR file trong thư mục target!
    echo.
    echo Có thể build đã thất bại hoặc JAR file được tạo ở vị trí khác.
    echo Kiểm tra log phía trên để xem lỗi.
    echo.
) else (
    echo.
    echo ========================================
    echo    Build thành công!
    echo ========================================
    echo.
    echo Bạn có thể chạy ứng dụng bằng cách:
    echo   1. Double-click vào file run.bat
    echo   2. Hoặc chạy lệnh: java -jar target\bank-management-system-1.0.0.jar
    echo.
)

pause

