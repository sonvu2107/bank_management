#!/bin/bash

# Bank Management System - Linux/Mac Launcher

echo "========================================"
echo "    Bank Management System"
echo "========================================"
echo ""

# Kiểm tra Java
if ! command -v java &> /dev/null; then
    echo "[ERROR] Java không được tìm thấy!"
    echo ""
    echo "Vui lòng cài đặt Java 11 hoặc cao hơn."
    echo "Ubuntu/Debian: sudo apt-get install openjdk-11-jdk"
    echo "macOS: brew install openjdk@11"
    echo ""
    exit 1
fi

# Kiểm tra Java version
JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 11 ]; then
    echo "[ERROR] Java version phải >= 11!"
    echo "Java version hiện tại: $(java -version 2>&1 | head -n 1)"
    echo ""
    exit 1
fi

# Tìm file JAR
JAR_FILE=""
if [ -f "Bank-Management-System.jar" ]; then
    JAR_FILE="Bank-Management-System.jar"
elif [ -f "bank-management-system-1.0.0.jar" ]; then
    JAR_FILE="bank-management-system-1.0.0.jar"
else
    # Tìm file JAR đầu tiên
    JAR_FILE=$(ls *.jar 2>/dev/null | head -n 1)
fi

if [ -z "$JAR_FILE" ]; then
    echo "[ERROR] Không tìm thấy file JAR!"
    echo ""
    echo "Vui lòng đảm bảo file JAR có trong cùng thư mục với script này."
    echo ""
    exit 1
fi

echo "[OK] Tìm thấy: $JAR_FILE"
echo ""
echo "Đang khởi động ứng dụng..."
echo ""

# Chạy ứng dụng
java -jar "$JAR_FILE"

# Kiểm tra lỗi
if [ $? -ne 0 ]; then
    echo ""
    echo "[ERROR] Ứng dụng đã đóng với lỗi!"
    echo ""
    echo "Vui lòng kiểm tra:"
    echo "  1. Java version: java -version (phải >= 11)"
    echo "  2. File JAR có đầy đủ không"
    echo "  3. Quyền thực thi: chmod +x start.sh"
    echo ""
    read -p "Nhấn Enter để thoát..."
fi

