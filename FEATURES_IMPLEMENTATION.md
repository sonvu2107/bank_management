# Tính năng đã triển khai và còn lại

## ĐÃ HOÀN THÀNH

### 1. Models & Enums
- Mở rộng `AccountType`: Thêm LOAN, FIXED_DEPOSIT, CREDIT, JOINT
- Mở rộng `TransactionType`: Thêm REVERSAL, LOAN_PAYMENT, CREDIT_PAYMENT, EARLY_WITHDRAWAL_PENALTY, etc.
- Mở rộng `Transaction`: Thêm fee, currency, exchangeRate, reversal support
- Tạo `Currency` enum: VND, USD, EUR với tỉ giá
- Tạo `UserRole` enum: ADMIN, USER, TELLER, AUDITOR, BRANCH_MANAGER
- Tạo `LoanAccount` model
- Tạo `FixedDepositAccount` model
- Tạo `CreditAccount` model
- Tạo `JointAccount` model
- Tạo `ScheduledTransfer` model
- Tạo `StandingOrder` model
- Tạo `KYCVerification` model
- Tạo `AuditLog` model

### 2. Database Schema
- Cập nhật bảng `transactions`: thêm fee, currency, exchange_rate, reversal fields
- Tạo bảng `loan_accounts`
- Tạo bảng `fixed_deposit_accounts`
- Tạo bảng `credit_accounts`
- Tạo bảng `joint_accounts`
- Tạo bảng `scheduled_transfers`
- Tạo bảng `standing_orders`
- Tạo bảng `kyc_verifications`
- Tạo bảng `audit_logs`
- Tạo bảng `user_daily_limits`
- Tạo indexes cho tất cả các bảng

### 3. DAOs
- Cập nhật `TransactionDAO`: hỗ trợ các field mới (fee, currency, reversal)
- Thêm method `findByStatus()` trong TransactionDAO

### 4. Utilities
- `CurrencyConverter`: Chuyển đổi tiền tệ, tính tỉ giá
- `FraudDetectionService`: Phát hiện giao dịch bất thường
  - Kiểm tra giao dịch lớn (>100 triệu VND)
  - Phát hiện giao dịch nhanh nhiều lần
  - Cảnh báo giao dịch giờ khuya
- `DailyLimitService`: Kiểm tra hạn mức giao dịch hàng ngày

### 5. Services
- `LoanService`: 
  - Tính lãi dư nợ giảm dần
  - Tính monthly payment (annuity formula)
  - Generate payment schedule
  - Tính outstanding balance

## MỚI HOÀN THÀNH

### 6. Event System & Caching
- Event System (Observer pattern):
  - `BankEvent` class với các event types
  - `EventPublisher` class (singleton)
  - `BankEventListener` interface
  - Events: TransactionCreated, AccountBalanceUpdated, UserLoggedIn, InterestCalculated, Notification
- Caching layer:
  - `AccountCache` class (singleton)
  - Cache accounts, users, account numbers
  - TTL-based cleanup
  - Cache statistics

### 7. Scheduler
- `BankScheduler` class:
  - Tính lãi hàng ngày (00:00)
  - Kiểm tra pending transactions mỗi phút
  - Execute scheduled transfers mỗi phút
  - Execute standing orders hàng ngày (02:00)
  - Generate monthly statements mỗi tháng (03:00 ngày 1)

### 8. Database Utilities
- `DatabaseBackup` class:
  - Backup database với timestamp
  - Restore từ backup
  - List available backups
  - Delete old backups

### 9. Service Enhancements
- Cập nhật `InterestService`: thêm `calculateDailyInterest()` và `applyInterest()`
- Cập nhật `BankApplication`: khởi động scheduler và cache

## CẦN HOÀN THÀNH

### 1. DAOs cho Models mới
- [ ] `LoanAccountDAO`
- [ ] `FixedDepositAccountDAO`
- [ ] `CreditAccountDAO`
- [ ] `JointAccountDAO`
- [ ] `ScheduledTransferDAO`
- [ ] `StandingOrderDAO`
- [ ] `KYCVerificationDAO`
- [ ] `AuditLogDAO`

### 2. Services
- [ ] `FixedDepositService`: Tính lãi suất cao, xử lý phạt rút trước hạn
- [ ] `CreditService`: Quản lý hạn mức tín dụng, tính lãi dư nợ, sao kê theo kỳ
- [ ] `JointAccountService`: Quản lý tài khoản đồng sở hữu
- [ ] `ScheduledTransferService`: Xử lý chuyển khoản đặt lịch
- [ ] `StandingOrderService`: Xử lý chuyển khoản định kỳ
- [ ] `KYCService`: Upload và mã hóa CMND/CCCD (AES encryption)
- [ ] Nâng cấp `TransactionService`:
  - [ ] Thêm transaction fee calculation
  - [ ] Currency conversion trong transfer
  - [ ] Daily limit checking
  - [ ] Fraud detection integration
  - [ ] Transaction reversal functionality
- [ ] `InterestService`: Tính lãi tự động cho tất cả loại tài khoản


### 5. UI Enhancements
- [ ] Dark mode support
- [ ] Charts dashboard:
  - [ ] Line chart: Tài sản tăng/giảm theo thời gian
  - [ ] Pie chart: Phân bổ tài khoản
  - [ ] Bar chart: Chi tiêu theo tháng
- [ ] Notification Center:
  - [ ] Thông báo giao dịch mới
  - [ ] Cảnh báo số dư thấp
  - [ ] Nhắc nhở thanh toán
- [ ] Multi-language (EN/VI)
- [ ] Undo/Redo functionality
- [ ] Drag & Drop upload (CMND/CCCD)

### 6. Admin Features
- [ ] System Health Dashboard:
  - [ ] Số giao dịch/phút
  - [ ] Số user đang online
  - [ ] Database stats
- [ ] Backup/Restore:
  - [ ] One-click backup
  - [ ] Restore từ backup
- [ ] Audit Log viewer:
  - [ ] Xem lịch sử thay đổi
  - [ ] Filter by user/action/date
  - [ ] Export logs

### 7. Reports & Export
- [ ] Nâng cấp `PDFReportGenerator`:
  - [ ] Thêm charts vào PDF (Pie, Line) - dùng JFreeChart + iText
  - [ ] Báo cáo theo tháng/quý/năm
  - [ ] Net Worth Overview
  - [ ] So sánh lãi suất theo thời gian
- [ ] CSV Export
- [ ] Excel Export (cần thêm Apache POI dependency)

### 8. User Role Enhancement
- [ ] Mở rộng `User` model: hỗ trợ UserRole enum
- [ ] Permission system cho từng role:
  - [ ] TELLER: Xử lý giao dịch, view account
  - [ ] AUDITOR: Xem audit logs, reports
  - [ ] BRANCH_MANAGER: Full access + manage users
- [ ] Role-based UI

### 9. Transaction Fee System
- [ ] Transaction fee calculation:
  - [ ] Transfer giữa ngân hàng khác
  - [ ] Over-the-counter fee
  - [ ] Credit card fee
- [ ] Fee configuration

### 10. KYC System
- AES encryption cho file (đã có trong KYCService)
- Verification workflow (đã có trong KYCService)
- [ ] File upload với drag & drop (cần UI)
- [ ] Document viewer (cần UI)

## GHI CHÚ

### Cách tiếp tục triển khai:

1. **DAO Layer**: Tạo DAO cho tất cả models mới (LoanAccountDAO, FixedDepositAccountDAO, etc.)

2. **Service Layer**: Hoàn thiện các service còn lại, đặc biệt là:
   - FixedDepositService
   - CreditService
   - Enhanced TransactionService với các tính năng mới

3. **Event System**: Triển khai Observer pattern để UI cập nhật real-time

4. **Scheduler**: Tạo scheduler để tự động:
   - Tính lãi hàng ngày
   - Execute scheduled transfers/standing orders
   - Generate statements

5. **UI Updates**: Nâng cấp UI với dark mode, charts, notifications

6. **Testing**: Test tất cả các tính năng mới

### Dependencies cần thêm:

Để hỗ trợ Excel export, cần thêm vào `pom.xml`:
```xml
<dependency>
    <groupId>org.apache.poi</groupId>
    <artifactId>poi-ooxml</artifactId>
    <version>5.2.3</version>
</dependency>
```

### Database Migration:

Nếu database cũ đã tồn tại, cần chạy migration script để thêm các cột/bảng mới. Có thể tạo migration utility để tự động thực hiện.

