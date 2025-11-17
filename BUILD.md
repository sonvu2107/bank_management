# Hướng dẫn Build và Chạy Project

## Yêu cầu hệ thống

- Java 11 hoặc cao hơn
- Maven 3.6+
- SQLite JDBC Driver (tự động download qua Maven)

## Cài đặt

### 1. Clone repository
```bash
git clone <repository-url>
cd Bank
```

### 2. Build project với Maven
```bash
mvn clean install
```

Lệnh này sẽ:
- Download tất cả dependencies
- Compile source code
- Run tests (nếu có)
- Tạo JAR file trong thư mục `target/`

### 3. Chạy ứng dụng

#### Cách 1: Chạy trực tiếp với Maven (Sau khi build)
```bash
mvn exec:java
```

Hoặc nếu chưa build:
```bash
mvn compile exec:java
```

#### Cách 2: Build và chạy JAR file
```bash
# Build project
mvn clean package

# Chạy JAR file
java -jar target/bank-management-system-1.0.0.jar
```

#### Cách 3: Chạy từ IDE
- Mở project trong IntelliJ IDEA hoặc Eclipse
- Run class `com.bank.ui.BankApplication`

## Database

Database SQLite sẽ được tự động tạo khi chạy ứng dụng lần đầu tại file `bank.db` trong thư mục project root.

### Dữ liệu mẫu

Khi chạy lần đầu, ứng dụng sẽ tự động tạo:
- **Admin user**: username=`admin`, password=`admin123`
- **Test user**: username=`user`, password=`user123`
- **Sample accounts**: 2 tài khoản cho test user (Saving và Checking)

## Troubleshooting

### Lỗi: "Unknown lifecycle phase" hoặc "Could not find or load main class"
- Đảm bảo đã build project: `mvn clean install` hoặc `mvn clean package`
- Sử dụng lệnh: `mvn exec:java` (không cần thêm `-Dexec.mainClass`)
- Hoặc chạy: `mvn compile exec:java`
- Kiểm tra main class trong `pom.xml`: `com.bank.ui.BankApplication`

### Lỗi: "Database connection failed"
- Kiểm tra quyền ghi trong thư mục project
- Xóa file `bank.db` và chạy lại để tạo database mới
- Đảm bảo SQLite JDBC driver đã được download

### Lỗi: "Dependencies not found"
- Chạy `mvn clean install` để download dependencies
- Kiểm tra kết nối internet
- Kiểm tra file `pom.xml` có đúng không
- Xóa thư mục `.m2/repository` và build lại nếu cần

### Lỗi: "OTP not working"
- OTP được in ra console (giả lập)
- Kiểm tra console output khi request OTP
- Trong production, cần tích hợp SMS/Email service

### Lỗi khi chạy với Maven exec plugin
- Đảm bảo đã thêm `exec-maven-plugin` vào `pom.xml`
- Chạy: `mvn clean compile exec:java`
- Hoặc build JAR và chạy: `mvn clean package && java -jar target/bank-management-system-1.0.0.jar`

## Cấu trúc project

```
Bank/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/bank/
│   │   │       ├── model/          # Entity classes
│   │   │       ├── dao/            # Data Access Object
│   │   │       ├── service/        # Business logic
│   │   │       ├── security/       # Security utilities
│   │   │       ├── ui/             # User Interface
│   │   │       ├── util/           # Utilities
│   │   │       └── database/       # Database connection
│   │   └── resources/
│   └── test/
│       └── java/
├── target/                         # Build output
├── pom.xml                         # Maven configuration
├── README.md                       # Documentation
└── bank.db                         # SQLite database (auto-created)
```

## Phát triển thêm

### Thêm tính năng mới
1. Tạo model class trong `src/main/java/com/bank/model/`
2. Tạo DAO class trong `src/main/java/com/bank/dao/`
3. Tạo Service class trong `src/main/java/com/bank/service/`
4. Tạo UI component trong `src/main/java/com/bank/ui/`

### Testing
- Chạy tests: `mvn test`
- Tạo test class trong `src/test/java/`

### Packaging
- Tạo JAR file: `mvn package`
- JAR file sẽ được tạo tại: `target/bank-management-system-1.0.0.jar`

## Liên hệ

Nếu có vấn đề hoặc câu hỏi, vui lòng tạo issue trên GitHub repository.

