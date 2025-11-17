@echo off
chcp 65001 >nul
title Hướng dẫn chạy ứng dụng
cls
echo.
echo ================================================================
echo           HƯỚNG DẪN CHẠY ỨNG DỤNG BANK MANAGEMENT SYSTEM
echo ================================================================
echo.
echo.
echo [1] CÁCH 1: Chạy trực tiếp (Nếu đã build)
echo     - Double-click vào file: run.bat
echo     - Hoặc chạy lệnh: java -jar target\bank-management-system-1.0.0.jar
echo.
echo.
echo [2] CÁCH 2: Build và chạy
echo     - Double-click vào file: build-and-run.bat
echo     - File này sẽ tự động build và chạy ứng dụng
echo.
echo.
echo [3] CÁCH 3: Quick Start (Tự động)
echo     - Double-click vào file: QUICK_START.bat
echo     - File này sẽ tự động kiểm tra và build nếu cần
echo.
echo.
echo [4] CÁCH 4: Debug (Nếu gặp lỗi)
echo     - Double-click vào file: DEBUG.bat
echo     - File này sẽ hiển thị thông tin chi tiết về lỗi
echo.
echo.
echo ================================================================
echo                        YÊU CẦU HỆ THỐNG
echo ================================================================
echo.
echo - Java 11 hoặc cao hơn (bắt buộc)
echo - Maven 3.6+ (chỉ cần khi build)
echo.
echo ================================================================
echo                        TÀI KHOẢN MẶC ĐỊNH
echo ================================================================
echo.
echo Admin:
echo   Username: admin
echo   Password: admin123
echo.
echo User:
echo   Username: user
echo   Password: user123
echo.
echo ================================================================
echo.
pause

