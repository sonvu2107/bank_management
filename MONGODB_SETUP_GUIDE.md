# 🗄️ Hướng Dẫn Cài Đặt MongoDB Atlas

Hướng dẫn chi tiết từng bước để setup MongoDB Atlas cho Bank Management System

---

## 📋 Mục Lục
1. [Tạo Tài Khoản MongoDB Atlas](#1-tạo-tài-khoản-mongodb-atlas)
2. [Tạo Database Cluster](#2-tạo-database-cluster)
3. [Cấu Hình Network Access](#3-cấu-hình-network-access)
4. [Tạo Database User](#4-tạo-database-user)
5. [Lấy Connection String](#5-lấy-connection-string)
6. [Cấu Hình Ứng Dụng](#6-cấu-hình-ứng-dụng)
7. [Test Kết Nối](#7-test-kết-nối)
8. [Khắc Phục Sự Cố](#8-khắc-phục-sự-cố)

---

## 1. Tạo Tài Khoản MongoDB Atlas

### Bước 1.1: Truy cập MongoDB Atlas
1. Mở trình duyệt và truy cập: **https://www.mongodb.com/cloud/atlas**
2. Click nút **"Start Free"** hoặc **"Try Free"**
3. Điền thông tin đăng ký:
   - Email
   - Mật khẩu (tối thiểu 8 ký tự)
   - Họ tên

### Bước 1.2: Xác Nhận Email
1. Check email để nhận link xác nhận
2. Click vào link trong email để kích hoạt tài khoản

---

## 2. Tạo Database Cluster

### Bước 2.1: Create New Cluster
1. Sau khi đăng nhập, click **"Build a Database"**
2. Chọn **"M0 FREE"** (512MB lưu trữ miễn phí)
3. Cấu hình cluster:
   - **Cloud Provider**: AWS (hoặc Google Cloud, Azure)
   - **Region**: Chọn vùng gần Việt Nam nhất (ví dụ: Singapore, Tokyo)
   - **Cluster Name**: `Cluster0` (hoặc tên bạn muốn)

### Bước 2.2: Create Cluster
1. Click **"Create"**
2. Đợi 3-5 phút để MongoDB tạo cluster

---

## 3. Cấu Hình Network Access

### Bước 3.1: Cho Phép Truy Cập Từ Mọi IP
1. Trong menu bên trái, click **"Network Access"**
2. Click nút **"Add IP Address"**
3. Chọn **"Allow Access From Anywhere"**
   - Hoặc nhập IP: `0.0.0.0/0`
4. Click **"Confirm"**

> ⚠️ **Lưu ý**: Trong môi trường production, hãy giới hạn IP cụ thể để bảo mật

---

## 4. Tạo Database User

### Bước 4.1: Tạo User Mới
1. Trong menu bên trái, click **"Database Access"**
2. Click nút **"Add New Database User"**
3. Điền thông tin:
   - **Authentication Method**: Password
   - **Username**: `bankadmin` (hoặc tên bạn muốn)
   - **Password**: Tạo mật khẩu mạnh (ví dụ: `Bank@2024!Secure`)
     - ✅ Lưu mật khẩu này lại, bạn sẽ cần nó!
   - **Database User Privileges**: Chọn **"Read and write to any database"**

### Bước 4.2: Create User
1. Click **"Add User"**
2. User sẽ được tạo trong vài giây

---

## 5. Lấy Connection String

### Bước 5.1: Get Connection String
1. Quay lại **"Database"** (menu bên trái)
2. Tìm cluster của bạn (`Cluster0`)
3. Click nút **"Connect"**

### Bước 5.2: Choose Connection Method
1. Chọn **"Connect your application"**
2. Driver: **Java**
3. Version: **4.3 or later**

### Bước 5.3: Copy Connection String
MongoDB sẽ hiển thị connection string như sau:

```
mongodb+srv://bankadmin:<password>@cluster0.xxxxx.mongodb.net/?retryWrites=true&w=majority
```

**Quan trọng**:
- Thay `<password>` bằng mật khẩu thực của user (không có dấu `<` `>`)
- Lưu connection string này lại!

**Ví dụ connection string hoàn chỉnh**:
```
mongodb+srv://bankadmin:Bank@2024!Secure@cluster0.abc123.mongodb.net/?retryWrites=true&w=majority
```

---

## 6. Cấu Hình Ứng Dụng

### Bước 6.1: Mở File Config
1. Mở file `mongodb.config.properties` trong thư mục gốc của project
2. Nếu không có file này, tạo file mới với nội dung sau

### Bước 6.2: Cập Nhật Connection String
```properties
# MongoDB Configuration
mongodb.uri=mongodb+srv://bankadmin:Bank@2024!Secure@cluster0.abc123.mongodb.net/?retryWrites=true&w=majority
mongodb.database=bankdb
mongodb.maxPoolSize=10
mongodb.minPoolSize=2
mongodb.maxIdleTimeMS=60000
mongodb.maxLifeTimeMS=300000
```

**Thay thế**:
- `bankadmin` → username của bạn
- `Bank@2024!Secure` → password của bạn
- `cluster0.abc123.mongodb.net` → cluster URL của bạn (copy từ MongoDB Atlas)

### Bước 6.3: Lưu File
Lưu file `mongodb.config.properties`

---

## 7. Test Kết Nối

### Bước 7.1: Build Project
```bash
mvn clean package
```

### Bước 7.2: Chạy Ứng Dụng
```bash
# Windows
START.bat

# hoặc
run.bat
```

### Bước 7.3: Kiểm Tra Log
Khi ứng dụng khởi động, bạn sẽ thấy:
```
✅ Đã kết nối thành công đến MongoDB: bankdb
✅ Đã tạo collection: users
✅ Đã tạo collection: accounts
✅ Đã tạo collection: transactions
...
✅ Đã tạo indexes thành công
✅ Database đã được khởi tạo thành công
```

Nếu thấy ✅ → **Kết nối thành công!**

---

## 8. Khắc Phục Sự Cố

### Lỗi 1: Không Kết Nối Được MongoDB

**Triệu chứng**:
```
❌ Lỗi kết nối MongoDB: Timed out after 30000 ms
```

**Giải pháp**:
1. ✅ Kiểm tra Network Access:
   - Đảm bảo đã add IP `0.0.0.0/0` trong MongoDB Atlas
2. ✅ Kiểm tra Internet:
   - MongoDB Atlas cần kết nối internet
3. ✅ Kiểm tra Firewall:
   - Một số firewall/antivirus có thể chặn kết nối
   - Thử tắt tạm thời để test

### Lỗi 2: Authentication Failed

**Triệu chứng**:
```
❌ Lỗi kết nối MongoDB: Authentication failed
```

**Giải pháp**:
1. ✅ Kiểm tra username/password trong `mongodb.config.properties`
2. ✅ Đảm bảo không có khoảng trắng thừa
3. ✅ Password có ký tự đặc biệt → cần encode:
   - `@` → `%40`
   - `!` → `%21`
   - `#` → `%23`
   
**Ví dụ**: Password `Bank@2024!` → `Bank%402024%21`

### Lỗi 3: File Config Không Tìm Thấy

**Triệu chứng**:
```
⚠️ Không tìm thấy file mongodb.config.properties
```

**Giải pháp**:
1. ✅ Đảm bảo file `mongodb.config.properties` ở thư mục gốc (cùng với `pom.xml`)
2. ✅ Hoặc copy file vào `src/main/resources/`

### Lỗi 4: Database Quá Chậm

**Giải pháp**:
1. ✅ Chọn region gần Việt Nam hơn (Singapore, Tokyo)
2. ✅ Kiểm tra tốc độ internet
3. ✅ Free tier có giới hạn, nâng cấp nếu cần

---

## 📊 So Sánh: SQLite vs MongoDB

| Tính Năng | SQLite (Cũ) | MongoDB Atlas (Mới) |
|-----------|-------------|---------------------|
| **Lưu trữ** | Local file | Cloud database |
| **Chia sẻ dữ liệu** | ❌ Không | ✅ Có |
| **Nhiều người dùng** | ❌ Không | ✅ Có |
| **Backup tự động** | ❌ Không | ✅ Có |
| **Chi phí** | Miễn phí | Miễn phí (512MB) |
| **Internet** | Không cần | Cần |

---

## 🎯 Tính Năng Mới Với MongoDB

### 1. Chuyển Khoản Thực Tế Giữa Người Dùng
- User A (máy 1) chuyển tiền cho User B (máy 2)
- Cập nhật real-time

### 2. Đăng Nhập Từ Mọi Nơi
- Đăng nhập cùng tài khoản từ nhiều máy khác nhau
- Dữ liệu luôn đồng bộ

### 3. Xem Giao Dịch Real-time
- Mọi giao dịch được cập nhật ngay lập tức
- Lịch sử giao dịch được lưu trên cloud

### 4. Backup Tự Động
- MongoDB Atlas tự động backup dữ liệu
- Không lo mất dữ liệu

---

## ⚙️ Cấu Hình Nâng Cao (Tùy Chọn)

### Tạo Database Riêng
Mặc định, ứng dụng dùng database `bankdb`. Để đổi:

1. Trong `mongodb.config.properties`:
```properties
mongodb.database=mybank
```

2. Trong MongoDB Atlas:
   - Click **"Browse Collections"**
   - Click **"Add My Own Data"**
   - Database Name: `mybank`
   - Collection Name: `users`

### Tạo Indexes Bổ Sung
Để tăng hiệu suất, tạo thêm indexes:

1. Vào **"Browse Collections"**
2. Chọn collection (ví dụ: `transactions`)
3. Tab **"Indexes"**
4. Click **"Create Index"**
5. Thêm index cho các fields hay query:
   - `{ "account_id": 1, "transaction_date": -1 }`
   - `{ "status": 1 }`

---

## 📚 Tài Liệu Tham Khảo

- **MongoDB Atlas Docs**: https://docs.atlas.mongodb.com/
- **MongoDB Java Driver**: https://mongodb.github.io/mongo-java-driver/
- **Connection String Format**: https://docs.mongodb.com/manual/reference/connection-string/

---

## 🆘 Hỗ Trợ

Nếu gặp vấn đề:
1. Chạy `DEBUG.bat` để xem log chi tiết
2. Check MongoDB Atlas Dashboard → **Metrics** tab
3. Check MongoDB Atlas Dashboard → **Logs** tab (Activity Feed)

---

## ✅ Checklist Hoàn Thành

- [ ] Tạo tài khoản MongoDB Atlas
- [ ] Tạo cluster miễn phí (M0)
- [ ] Cấu hình Network Access (0.0.0.0/0)
- [ ] Tạo database user
- [ ] Lấy connection string
- [ ] Cập nhật `mongodb.config.properties`
- [ ] Build project: `mvn clean package`
- [ ] Chạy ứng dụng và test kết nối
- [ ] Kiểm tra log thấy ✅ kết nối thành công
- [ ] Test chức năng chuyển khoản

---

**🎉 Chúc mừng! Bạn đã setup thành công MongoDB Atlas!**

Giờ đây 2 người có thể dùng chung database và chuyển khoản cho nhau! 🚀

