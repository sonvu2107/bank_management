@echo off
chcp 65001 >nul
title Bank Management System

REM Chuyển đến thư mục chứa file bat này
cd /d "%~dp0"

echo ========================================
echo    Bank Management System
echo ========================================
echo.
echo Thư mục hiện tại: %CD%
echo.

REM Kiểm tra xem JAR file có tồn tại không (kiểm tra nhiều tên có thể)
set JAR_FILE=
if exist "target\bank-management-system-1.0.0.jar" (
    set JAR_FILE=target\bank-management-system-1.0.0.jar
) else if exist "target\bank-management-system.jar" (
    set JAR_FILE=target\bank-management-system.jar
) else (
    REM Tìm bất kỳ JAR file nào trong target
    for %%f in (target\*.jar) do (
        set JAR_FILE=%%f
        goto :found_jar
    )
    :found_jar
)

if "%JAR_FILE%"=="" (
    echo [ERROR] JAR file không tìm thấy trong thư mục target!
    echo.
    echo Đang kiểm tra thư mục target...
    if not exist "target" (
        echo   - Thư mục target không tồn tại
    ) else (
        echo   - Thư mục target tồn tại nhưng không có JAR file
        echo   - Các file trong target:
        dir /b target\*.jar 2>nul || echo     (không có file .jar nào)
    )
    echo.
    echo Vui lòng build project trước bằng cách:
    echo   1. Double-click vào file: build.bat
    echo   2. Hoặc chạy lệnh: mvn clean package
    echo   3. Hoặc sử dụng: QUICK_START.bat (tự động build và chạy)
    echo.
    echo Đảm bảo bạn đang ở đúng thư mục project (thư mục chứa pom.xml)
    echo.
    pause
    exit /b 1
)

echo [OK] Tìm thấy JAR file: %JAR_FILE%
echo.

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
    echo   1. Java version phải >= 11
    echo   2. File JAR có đầy đủ không
    echo   3. File bank.db phải có trong thư mục project
    echo.
) else (
    echo [OK] Ứng dụng đã đóng bình thường.
    echo.
)
pause
