@echo off
chcp 65001 >nul
title Kiểm tra Build Status

REM Chuyển đến thư mục chứa file bat này
cd /d "%~dp0"

echo ========================================
echo    Kiểm tra Build Status
echo ========================================
echo.
echo Thư mục hiện tại: %CD%
echo.

REM Kiểm tra pom.xml
if not exist "pom.xml" (
    echo [ERROR] Không tìm thấy pom.xml!
    echo Đảm bảo bạn đang ở đúng thư mục project.
    echo.
    pause
    exit /b 1
) else (
    echo [OK] Tìm thấy pom.xml
)

REM Kiểm tra thư mục target
if not exist "target" (
    echo [X] Thư mục target không tồn tại (chưa build)
) else (
    echo [OK] Thư mục target tồn tại
    echo.
    echo Đang kiểm tra JAR files...
    echo.
    
    set JAR_COUNT=0
    for %%f in (target\*.jar) do (
        echo   [OK] %%f
        set /a JAR_COUNT+=1
    )
    
    if %JAR_COUNT%==0 (
        echo   [X] Không có JAR file nào trong target
        echo.
        echo Cần build project bằng cách:
        echo   1. Chạy: build.bat
        echo   2. Hoặc: mvn clean package
    ) else (
        echo.
        echo [OK] Tìm thấy %JAR_COUNT% JAR file(s)
    )
)

echo.
echo ========================================
echo    Kiểm tra Java
echo ========================================
echo.

java -version >nul 2>&1
if errorlevel 1 (
    echo [X] Java chưa được cài đặt hoặc không có trong PATH
) else (
    echo [OK] Java đã được cài đặt
    java -version
)

echo.
echo ========================================
echo    Kiểm tra Maven
echo ========================================
echo.

mvn -version >nul 2>&1
if errorlevel 1 (
    echo [X] Maven chưa được cài đặt hoặc không có trong PATH
    echo     (Chỉ cần khi build project)
) else (
    echo [OK] Maven đã được cài đặt
    mvn -version
)

echo.
pause

