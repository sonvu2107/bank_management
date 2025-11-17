# Bank Management System

Hệ thống quản lý ngân hàng nâng cao với Java Desktop Application, bao gồm các tính năng bảo mật, đa tài khoản, quản lý vay, tiết kiệm có kỳ hạn, và xuất báo cáo PDF với biểu đồ.

## Tính năng chính

### Bảo mật
- OTP (One-Time Password) - giả lập gửi OTP
- Mã hóa mật khẩu bằng BCrypt
- Phân quyền (Admin - User)
- AES Encryption cho dữ liệu nhạy cảm (KYC documents)
- Audit logging cho tất cả thay đổi quan trọng
- Fraud detection - Phát hiện giao dịch đáng ngờ
- Daily transaction limits - Hạn mức giao dịch hàng ngày

### Quản lý tài khoản
- **Saving Account**: Lãi suất 5%/năm
- **Checking Account**: Lãi suất 1%/năm
- **Loan Account**: Quản lý vay với tính lãi dư nợ giảm dần, lịch trả nợ
- **Fixed Deposit Account**: Tiết kiệm có kỳ hạn với lãi suất cao, phạt rút trước hạn
- **Credit Account**: Tài khoản tín dụng với hạn mức, tính lãi dư nợ
- **Joint Account**: Tài khoản đồng sở hữu
- Quản lý nhiều tài khoản cho mỗi user
- Tính lãi tự động hàng ngày
- Lịch sử giao dịch theo thời gian

### Giao dịch
- Deposit (Nạp tiền)
- Withdrawal (Rút tiền)
- Transfer (Chuyển khoản)
- Multi-currency support (VND, USD, EUR) với chuyển đổi tự động
- Transaction fees cho các loại giao dịch
- Scheduled Transfers - Chuyển khoản đặt lịch
- Standing Orders - Ủy nhiệm chi định kỳ
- Transaction reversal (Admin only)
- Pending transaction queue
- Multi-threading xử lý giao dịch song song
- Transaction history với đầy đủ thông tin

### Báo cáo và Xuất dữ liệu
- **PDF Reports với Charts**:
  - Account statements với Balance Over Time (Line Chart)
  - Transaction Type Distribution (Pie Chart)
  - Monthly Spending (Bar Chart)
- **CSV Export**: Transactions và Accounts
- **Financial Charts Dashboard**:
  - Balance Over Time: Biểu đồ đường thể hiện số dư theo thời gian
  - Account Distribution: Phân bổ tài khoản (Pie Chart)
  - Transaction Type Distribution: Phân bố số lượng giao dịch theo loại
  - Monthly Spending: Chi tiêu theo tháng (Bar Chart)
- Thống kê giao dịch chi tiết

### Quản trị
- **Admin Dashboard**:
  - Users Management: Quản lý users (tạo, xem, kích hoạt/vô hiệu hóa)
  - Accounts Management: Xem tất cả tài khoản
  - Transactions Management: Xem tất cả giao dịch, reverse transactions
  - Export Reports: Xuất báo cáo PDF/CSV
  - System Health Dashboard: Monitor system status, statistics
  - Audit Log Viewer: Xem lịch sử thay đổi với filter và export
  - Database Backup/Restore: Sao lưu và khôi phục database
- **User Dashboard**:
  - Quản lý tài khoản cá nhân
  - Financial Charts Dashboard
  - Notification Center với real-time updates
  - Đổi mật khẩu
  - View Transactions: Xem lịch sử giao dịch

### Tính năng nâng cao
- **KYC Verification**: Upload và mã hóa CMND/CCCD (AES encryption)
- **Event System**: Observer pattern cho real-time updates
- **Caching Layer**: AccountCache với TTL để tối ưu performance
- **Advanced Scheduler**: 
  - Tính lãi hàng ngày tự động
  - Xử lý pending transactions
  - Thực thi scheduled transfers
  - Thực thi standing orders
  - Generate monthly statements
- **Dark Mode**: Chuyển đổi theme Dark/Light
- **Multi-language**: Hỗ trợ tiếng Việt và tiếng Anh (I18n ready)
- **Notification System**: Real-time notifications từ events

## Công nghệ

- **Java 11**
- **SQLite Database**
- **Java Swing** - Desktop UI
- **BCrypt** - Password hashing
- **iText7** - PDF generation với charts
- **JFreeChart** - Financial charts and visualization
- **Multi-threading** - Xử lý giao dịch song song
- **Layered Architecture** - DAO - Service - UI
- **Observer Pattern** - Event system
- **Singleton Pattern** - Caching và Event Publisher

## Cấu trúc Project

```
src/main/java/com/bank/
├── model/          # Entity classes (User, Account, Transaction, LoanAccount, etc.)
├── dao/            # Data Access Object layer
├── service/        # Business logic layer
├── security/       # Security utilities (OTP, Password hashing, Encryption)
├── ui/             # User Interface layer (Java Swing)
├── util/           # Utilities (PDF generation, Charts, Database, Cache, etc.)
├── database/       # Database connection
└── event/          # Event system (Observer pattern)
```

## Yêu cầu

### Để phát triển
- Java 11 hoặc cao hơn (JDK)
- Maven 3.6+
- SQLite JDBC Driver (tự động download qua Maven)

### Để chạy ứng dụng (người dùng cuối)
- Java 11+ (JRE) - Chỉ cần JRE, không cần JDK hoặc Maven

## Cài đặt và chạy

### 1. Clone repository
```bash
git clone <repository-url>
cd Bank
```

### 2. Build project
```bash
mvn clean install
```

### 3. Chạy ứng dụng

#### Cách 1: Sử dụng file .bat (Khuyến nghị cho Windows)
- **Chạy trực tiếp**: Double-click vào `run.bat` (nếu đã build)
- **Build và chạy**: Double-click vào `build-and-run.bat`
- **Chỉ build**: Double-click vào `build.bat`, sau đó chạy `run.bat`

#### Cách 2: Chạy với Maven
```bash
mvn exec:java -Dexec.mainClass="com.bank.ui.BankApplication"
```

#### Cách 3: Chạy JAR file
```bash
# Build project trước (nếu chưa build)
mvn clean package

# Chạy JAR file
java -jar target/bank-management-system-1.0.0.jar
```

**Lưu ý**: JAR file được tạo bởi `maven-shade-plugin` là "fat JAR" chứa tất cả dependencies, có thể chạy độc lập mà không cần Maven.

## Đóng gói và phân phối

### Đóng gói ứng dụng cho người khác sử dụng

#### Cách 1: Sử dụng script tự động (Khuyến nghị)
```bash
# Windows
package.bat
```

Script `package.bat` sẽ:
1. Build project và tạo fat JAR
2. Tạo thư mục phân phối với tất cả files cần thiết
3. Tạo file ZIP để dễ dàng chia sẻ

#### Cách 2: Đóng gói thủ công
1. Build project: `mvn clean package`
2. Tạo thư mục phân phối và copy các files:
   - `target/bank-management-system-1.0.0.jar` → `Bank-Management-System.jar`
   - `START.bat` (script chạy cho Windows)
   - `start.sh` (script chạy cho Linux/Mac)
   - `HUONG_DAN_CAI_DAT.txt` (hướng dẫn cài đặt)

#### Cấu trúc thư mục phân phối
```
Bank-Management-System-v1.0.0/
├── Bank-Management-System.jar    # File JAR chính (đã bao gồm dependencies)
├── START.bat                     # Script chạy cho Windows
├── start.sh                      # Script chạy cho Linux/Mac
├── HUONG_DAN_CAI_DAT.txt        # Hướng dẫn cài đặt cho người dùng
└── README.md                     # Tài liệu kỹ thuật
```

### Yêu cầu cho người dùng cuối
- **Chỉ cần Java 11+ (JRE)** - Không cần Maven, không cần JDK
- Chạy bằng cách double-click `START.bat` (Windows) hoặc `./start.sh` (Linux/Mac)
- Hoặc chạy trực tiếp: `java -jar Bank-Management-System.jar`

### Chi tiết hướng dẫn
- Xem file `HUONG_DAN_PHAN_PHOI.txt` để biết cách đóng gói chi tiết
- Xem file `HUONG_DAN_CAI_DAT.txt` để biết hướng dẫn cài đặt cho người dùng

## Tài khoản mặc định

### Admin
- Username: `admin`
- Password: `admin123`
- Role: ADMIN

### User
- Username: `user`
- Password: `user123`
- Role: USER

**Lưu ý bảo mật**: Đây là tài khoản mẫu cho mục đích demo. Vui lòng đổi mật khẩu ngay sau lần đăng nhập đầu tiên.

## Cách sử dụng

### Đăng nhập
1. Mở ứng dụng
2. Nhập username và password
3. (Tùy chọn) Click "Request OTP" để yêu cầu OTP code (kiểm tra console để xem OTP)
4. Nhập OTP nếu đã yêu cầu
5. Click "Login"

### User Dashboard
- **Create Account**: Tạo tài khoản mới (Saving, Checking, Loan, Fixed Deposit, Credit, Joint)
- **Deposit**: Nạp tiền vào tài khoản
- **Withdraw**: Rút tiền từ tài khoản
- **Transfer**: Chuyển khoản giữa các tài khoản (hỗ trợ multi-currency)
- **Scheduled Transfer**: Tạo chuyển khoản đặt lịch
- **Standing Order**: Tạo ủy nhiệm chi định kỳ
- **Export Statement**: Xuất báo cáo PDF cho tài khoản (có charts)
- **Financial Charts**: Xem biểu đồ theo dõi tài chính
- **Notifications**: Xem thông báo real-time
- **Change Password**: Đổi mật khẩu
- **View Transactions**: Xem lịch sử giao dịch
- **Toggle Dark Mode**: Chuyển đổi theme Dark/Light

### Admin Dashboard
- **Users Management**: Quản lý users (tạo, xem, kích hoạt/vô hiệu hóa)
- **Accounts Management**: Xem tất cả tài khoản
- **Transactions Management**: Xem tất cả giao dịch, reverse transactions
- **Export Reports**: Xuất báo cáo PDF/CSV cho tất cả giao dịch
- **System Health**: Monitor system status, statistics
- **Audit Logs**: Xem lịch sử thay đổi với filter và export CSV
- **Database Backup/Restore**: Sao lưu và khôi phục database
- **Notifications**: Xem thông báo hệ thống
- **Change Password**: Đổi mật khẩu
- **Toggle Dark Mode**: Chuyển đổi theme Dark/Light

## Database

Database được tự động tạo khi chạy ứng dụng lần đầu. File database: `bank.db` (SQLite)

### Schema chính
- **users**: Thông tin người dùng
- **accounts**: Thông tin tài khoản cơ bản
- **loan_accounts**: Tài khoản vay
- **fixed_deposit_accounts**: Tài khoản tiết kiệm có kỳ hạn
- **credit_accounts**: Tài khoản tín dụng
- **joint_accounts**: Tài khoản đồng sở hữu
- **transactions**: Lịch sử giao dịch
- **scheduled_transfers**: Chuyển khoản đặt lịch
- **standing_orders**: Ủy nhiệm chi định kỳ
- **otps**: OTP codes
- **kyc_verifications**: KYC verification documents
- **audit_logs**: Audit logs cho tất cả thay đổi
- **user_daily_limits**: Hạn mức giao dịch hàng ngày

## Tính năng kỹ thuật

### Multi-threading
- TransactionService sử dụng ExecutorService với thread pool để xử lý giao dịch song song
- InterestService sử dụng ScheduledExecutorService để tính lãi tự động hàng ngày
- BankScheduler chạy các background tasks (tính lãi, scheduled transfers, standing orders)

### Security
- Password được hash bằng BCrypt với 10 rounds
- OTP được tạo và lưu trữ trong database, tự động expire sau 5 phút
- AES encryption cho KYC documents và dữ liệu nhạy cảm
- Fraud detection: Phát hiện giao dịch đáng ngờ (giao dịch lớn, nhiều giao dịch nhanh, giao dịch giờ khuya)
- Daily transaction limits: Kiểm tra hạn mức giao dịch hàng ngày
- Audit logging: Ghi lại tất cả thay đổi quan trọng

### PDF Export
- Sử dụng iText7 để tạo PDF reports
- Charts được render từ JFreeChart và embed vào PDF
- Bao gồm thông tin tài khoản, lịch sử giao dịch, thống kê, và biểu đồ

### Event System
- Observer pattern để decouple components
- Real-time notifications từ events
- UI components có thể subscribe để nhận updates

### Caching
- AccountCache với TTL để giảm database queries
- Cache invalidation tự động
- Cache statistics

## Lưu ý

- OTP được in ra console (giả lập). Trong production, cần tích hợp SMS/Email service
- Database được tạo tự động khi chạy lần đầu
- Lãi suất được tính tự động hàng ngày (scheduler chạy mỗi ngày)
- Interest calculation dựa trên số ngày từ lần tính lãi cuối
- Scheduled transfers và standing orders được thực thi tự động bởi scheduler
- Database backup được lưu trong thư mục `backups/` với timestamp

## Phát triển thêm

- [ ] Tích hợp SMS/Email service cho OTP
- [ ] Web interface
- [ ] API REST
- [ ] Mobile app
- [ ] Advanced reporting và analytics
- [ ] Real-time collaboration features
- [ ] Advanced role-based access control (TELLER, AUDITOR, BRANCH_MANAGER)

## License

MIT License

## Tác giả

Bank Management System - Advanced Java Project
