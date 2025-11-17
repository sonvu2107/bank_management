@echo off
chcp 65001 >nul
title Debug - Bank Management System
color 0A

REM Chuyển đến thư mục chứa file bat này
cd /d "%~dp0"

cls
echo.
echo ================================================================
echo              DEBUG MODE - BANK MANAGEMENT SYSTEM
echo ================================================================
echo.
echo Đang kiểm tra hệ thống...
echo.
echo ----------------------------------------------------------------
echo 1. Thông tin thư mục
echo ----------------------------------------------------------------
echo Thư mục hiện tại: %CD%
echo.
dir /b *.bat
echo.

echo ----------------------------------------------------------------
echo 2. Kiểm tra Java
echo ----------------------------------------------------------------
java -version 2>&1
if errorlevel 1 (
    echo [X] Java KHÔNG được cài đặt hoặc không có trong PATH!
    echo.
    echo Hướng dẫn cài đặt Java:
    echo   1. Tải Java JDK 11+ từ: https://www.oracle.com/java/technologies/downloads/
    echo   2. Cài đặt Java
    echo   3. Thêm Java vào PATH (biến môi trường)
    echo   4. Khởi động lại Command Prompt và chạy lại file này
    echo.
    pause
    exit /b 1
) else (
    echo [OK] Java đã được cài đặt
    echo.
)

echo ----------------------------------------------------------------
echo 3. Kiểm tra Maven
echo ----------------------------------------------------------------
mvn -version 2>&1
if errorlevel 1 (
    echo [X] Maven KHÔNG được cài đặt (không bắt buộc nếu đã có JAR file)
    echo.
) else (
    echo [OK] Maven đã được cài đặt
    echo.
)

echo ----------------------------------------------------------------
echo 4. Kiểm tra JAR file
echo ----------------------------------------------------------------
if exist "target\bank-management-system-1.0.0.jar" (
    echo [OK] Tìm thấy: target\bank-management-system-1.0.0.jar
    dir "target\bank-management-system-1.0.0.jar"
    echo.
    set JAR_FILE=target\bank-management-system-1.0.0.jar
) else (
    echo [X] Không tìm thấy: target\bank-management-system-1.0.0.jar
    echo.
    
    echo Các file JAR trong thư mục target:
    if exist "target\" (
        dir /b target\*.jar 2>nul
        if errorlevel 1 (
            echo   (không có file JAR nào)
        )
    ) else (
        echo   (thư mục target không tồn tại)
    )
    echo.
    set JAR_FILE=
)

echo ----------------------------------------------------------------
echo 5. Kiểm tra database
echo ----------------------------------------------------------------
if exist "bank.db" (
    echo [OK] Tìm thấy: bank.db
    dir "bank.db"
    echo.
) else (
    echo [!] Cảnh báo: bank.db không tồn tại
    echo    Ứng dụng sẽ tạo database mới khi khởi động
    echo.
)

echo ----------------------------------------------------------------
echo 6. Kiểm tra quyền ghi
echo ----------------------------------------------------------------
echo test > test_write_permission.tmp 2>nul
if exist "test_write_permission.tmp" (
    echo [OK] Có quyền ghi trong thư mục này
    del test_write_permission.tmp >nul 2>&1
    echo.
) else (
    echo [X] KHÔNG có quyền ghi trong thư mục này!
    echo    Hãy chạy Command Prompt với quyền Administrator
    echo.
)

echo ================================================================
echo.

if "%JAR_FILE%"=="" (
    echo [KẾT LUẬN] Không thể chạy ứng dụng vì thiếu JAR file.
    echo.
    echo Giải pháp:
    echo   1. Nếu có Maven: Chạy "build.bat" hoặc "mvn clean package"
    echo   2. Nếu không có Maven: Build project bằng IDE (IntelliJ/Eclipse)
    echo   3. Hoặc copy file JAR từ nơi khác vào thư mục target\
    echo.
) else (
    echo [KẾT LUẬN] Hệ thống sẵn sàng để chạy ứng dụng.
    echo.
    echo Đang thử khởi động ứng dụng với chế độ debug...
    echo.
    echo ================================================================
    echo.
    
    REM Chạy với output chi tiết
    java -jar "%JAR_FILE%" 2>&1
    
    REM Lưu mã lỗi
    set EXIT_CODE=%errorlevel%
    
    echo.
    echo ================================================================
    echo.
    if %EXIT_CODE% NEQ 0 (
        echo [ERROR] Ứng dụng thoát với mã lỗi: %EXIT_CODE%
        echo.
        echo Các nguyên nhân có thể:
        echo   1. Lỗi kết nối database (kiểm tra file bank.db)
        echo   2. Thiếu thư viện dependencies trong JAR
        echo   3. Java version không tương thích (cần Java 11+)
        echo   4. File JAR bị lỗi (thử build lại)
        echo.
        echo Thông báo lỗi chi tiết đã được hiển thị phía trên.
        echo.
    ) else (
        echo [OK] Ứng dụng đã thoát bình thường (Exit code: 0)
        echo.
    )
)

echo Nhấn phím bất kỳ để thoát...
pause >nul

