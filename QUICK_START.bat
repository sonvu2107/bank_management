@echo off
chcp 65001 >nul
title Quick Start - Bank Management System

REM Chuyển đến thư mục chứa file bat này
cd /d "%~dp0"

cls
echo.
echo ================================================================
echo           QUICK START - BANK MANAGEMENT SYSTEM
echo ================================================================
echo.
echo Đang kiểm tra...
echo.

REM Kiểm tra Java
java -version >nul 2>&1
if errorlevel 1 (
    echo [X] Java chưa được cài đặt hoặc không có trong PATH
    echo.
    echo Vui lòng cài đặt Java 11+ từ:
    echo https://www.oracle.com/java/technologies/downloads/
    echo.
    pause
    exit /b 1
) else (
    echo [OK] Java đã được cài đặt
)

REM Kiểm tra JAR file (kiểm tra nhiều tên có thể)
set JAR_FILE=
if exist "target\bank-management-system-1.0.0.jar" (
    set JAR_FILE=target\bank-management-system-1.0.0.jar
) else if exist "target\bank-management-system.jar" (
    set JAR_FILE=target\bank-management-system.jar
) else (
    REM Tìm bất kỳ JAR file nào trong target
    for %%f in (target\*.jar) do (
        set JAR_FILE=%%f
        goto :found_jar3
    )
    :found_jar3
)

if not "%JAR_FILE%"=="" (
    echo [OK] JAR file đã được build: %JAR_FILE%
    echo.
    echo Đang khởi động ứng dụng...
    echo.
    java -jar "%JAR_FILE%"
) else (
    echo [X] JAR file chưa được build
    echo.
    echo Đang build project...
    echo.
    
    REM Kiểm tra Maven
    mvn -version >nul 2>&1
    if errorlevel 1 (
        echo [X] Maven chưa được cài đặt
        echo.
        echo Vui lòng cài đặt Maven 3.6+ từ:
        echo https://maven.apache.org/download.cgi
        echo.
        echo Hoặc build bằng IDE (IntelliJ IDEA, Eclipse) và chạy lại file này
        echo.
        pause
        exit /b 1
    )
    
    echo [OK] Maven đã được cài đặt
    echo.
    echo Đang build project (có thể mất vài phút lần đầu)...
    echo.
    
    mvn clean package -q
    
    if errorlevel 1 (
        echo.
        echo [ERROR] Build thất bại!
        echo.
        pause
        exit /b 1
    )
    
    echo.
    echo [OK] Build thành công!
    echo.
    
    REM Tìm JAR file sau khi build
    set JAR_FILE=
    if exist "target\bank-management-system-1.0.0.jar" (
        set JAR_FILE=target\bank-management-system-1.0.0.jar
    ) else if exist "target\bank-management-system.jar" (
        set JAR_FILE=target\bank-management-system.jar
    ) else (
        for %%f in (target\*.jar) do (
            set JAR_FILE=%%f
            goto :found_jar4
        )
        :found_jar4
    )
    
    if "%JAR_FILE%"=="" (
        echo [ERROR] Không tìm thấy JAR file sau khi build!
        echo.
        echo Kiểm tra log phía trên để xem lỗi.
        echo.
        pause
        exit /b 1
    )
    
    echo [OK] Sử dụng JAR file: %JAR_FILE%
    echo.
    echo Đang khởi động ứng dụng...
    echo.
    java -jar "%JAR_FILE%"
)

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
