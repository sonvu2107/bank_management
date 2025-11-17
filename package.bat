@echo off
chcp 65001 >nul
title Đóng gói Bank Management System

REM Chuyển đến thư mục chứa file bat này
cd /d "%~dp0"

echo ========================================
echo    Đóng gói Bank Management System
echo ========================================
echo.

REM Kiểm tra Maven
mvn -version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Maven không được tìm thấy!
    echo Vui lòng cài đặt Maven 3.6+ trước khi đóng gói.
    pause
    exit /b 1
)

REM Kiểm tra Java
java -version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Java không được tìm thấy!
    echo Vui lòng cài đặt Java 11+ trước khi đóng gói.
    pause
    exit /b 1
)

echo [1/4] Đang build project...
echo.
mvn clean package -DskipTests

if errorlevel 1 (
    echo.
    echo [ERROR] Build thất bại!
    pause
    exit /b 1
)

echo.
echo [2/4] Đang tạo thư mục phân phối...
echo.

REM Tạo thư mục phân phối
set DIST_DIR=Bank-Management-System-v1.0.0
if exist "%DIST_DIR%" (
    echo Xóa thư mục cũ...
    rmdir /s /q "%DIST_DIR%"
)

mkdir "%DIST_DIR%"
mkdir "%DIST_DIR%\lib"

echo [3/4] Đang sao chép files...
echo.

REM Copy JAR file
if exist "target\bank-management-system-1.0.0.jar" (
    copy "target\bank-management-system-1.0.0.jar" "%DIST_DIR%\Bank-Management-System.jar" >nul
    echo [OK] Đã sao chép JAR file
) else (
    echo [ERROR] Không tìm thấy JAR file!
    pause
    exit /b 1
)

REM Copy README và hướng dẫn
if exist "HUONG_DAN_CAI_DAT.txt" (
    copy "HUONG_DAN_CAI_DAT.txt" "%DIST_DIR%\" >nul
)
if exist "README.md" (
    copy "README.md" "%DIST_DIR%\" >nul
)

REM Copy script chạy
if exist "START.bat" (
    copy "START.bat" "%DIST_DIR%\" >nul
    echo [OK] Đã sao chép START.bat
)
if exist "start.sh" (
    copy "start.sh" "%DIST_DIR%\" >nul
    echo [OK] Đã sao chép start.sh
)

echo.
echo [4/4] Đang tạo file ZIP...
echo.

REM Tạo ZIP file (sử dụng PowerShell nếu có)
powershell -Command "Compress-Archive -Path '%DIST_DIR%' -DestinationPath '%DIST_DIR%.zip' -Force" 2>nul
if exist "%DIST_DIR%.zip" (
    echo [OK] Đã tạo file ZIP: %DIST_DIR%.zip
) else (
    echo [WARNING] Không thể tạo file ZIP tự động.
    echo Bạn có thể tự tạo ZIP bằng cách nén thư mục: %DIST_DIR%
)

echo.
echo ========================================
echo    Đóng gói thành công!
echo ========================================
echo.
echo Thư mục phân phối: %DIST_DIR%
echo File ZIP: %DIST_DIR%.zip
echo.
echo Bạn có thể:
echo   1. Chia sẻ thư mục: %DIST_DIR%
echo   2. Hoặc chia sẻ file ZIP: %DIST_DIR%.zip
echo.
echo Người dùng chỉ cần:
echo   - Giải nén (nếu là ZIP)
echo   - Double-click vào START.bat (Windows)
echo   - Hoặc chạy: java -jar Bank-Management-System.jar
echo.
pause

