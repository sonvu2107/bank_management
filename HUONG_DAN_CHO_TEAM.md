# 👥 Hướng Dẫn Setup Cho Team Members

Hướng dẫn này dành cho các thành viên team muốn sử dụng chung ứng dụng Bank Management System.

---

## 📋 Yêu Cầu Hệ Thống

- ✅ Java 11 hoặc cao hơn
- ✅ Maven 3.6+ (chỉ cần khi build)
- ✅ Git
- ✅ Kết nối Internet (để connect MongoDB Atlas)

---

## 🚀 Bước 1: Clone Project Từ Git

```bash
# Clone repository
git clone <repository-url>

# Di chuyển vào thư mục project
cd Bank
```

---

## 🔧 Bước 2: Cấu Hình MongoDB Connection

### 2.1: Copy Template File
```bash
copy mongodb.config.properties.template mongodb.config.properties
```

### 2.2: Lấy Connection String
**Liên hệ team leader** để nhận connection string MongoDB Atlas.

Connection string sẽ có dạng:
```
mongodb+srv://username:password@cluster0.xxxxx.mongodb.net/bankdb?retryWrites=true&w=majority
```

### 2.3: Cập Nhật File Config
Mở file `mongodb.config.properties` và paste connection string:

```properties
mongodb.uri=<connection-string-từ-team-leader>
mongodb.database=bankdb
```

**⚠️ LƯU Ý:** 
- File này chứa thông tin nhạy cảm
- KHÔNG commit lên Git
- KHÔNG share công khai

---

## 🏗️ Bước 3: Build Project

### 3.1: Build Bằng Maven
```bash
mvn clean package
```

**Lần đầu tiên sẽ tải các dependencies, có thể mất vài phút.**

### 3.2: Kiểm Tra Build
Sau khi build xong, kiểm tra file JAR:
```bash
dir target\bank-management-system-1.0.0.jar
```

Nếu thấy file JAR → Build thành công! ✅

---

## ▶️ Bước 4: Chạy Ứng Dụng

### Cách 1: Double-click File BAT
```
START.bat
```

### Cách 2: Command Line
```bash
run.bat
```

### Cách 3: Chạy Trực Tiếp JAR
```bash
java -jar target\bank-management-system-1.0.0.jar
```

---

## ✅ Bước 5: Kiểm Tra Kết Nối

Khi ứng dụng khởi động, bạn sẽ thấy:

### Kết Nối Thành Công:
```
✅ Đã kết nối thành công đến MongoDB: bankdb
✅ Đã tạo collection: users
✅ Đã tạo collection: accounts
...
✅ Database đã được khởi tạo thành công
```

### Nếu Gặp Lỗi:
```
❌ Lỗi kết nối MongoDB: ...
```

**Giải pháp:**
1. Kiểm tra connection string trong `mongodb.config.properties`
2. Kiểm tra kết nối internet
3. Chạy `DEBUG.bat` để xem chi tiết
4. Liên hệ team leader

---

## 👤 Bước 6: Đăng Nhập

### Tài Khoản Mặc Định (Nếu Có):

**Admin:**
```
Username: admin
Password: admin123
```

**User:**
```
Username: user
Password: user123
```

### Hoặc Đăng Ký Tài Khoản Mới:
1. Click "Đăng ký"
2. Điền thông tin
3. Submit

**Lưu ý:** Dữ liệu sẽ được lưu trên database chung, tất cả members đều thấy!

---

## 🔄 Cập Nhật Code Mới

Khi team leader push code mới:

```bash
# Pull code mới
git pull origin main

# Rebuild
mvn clean package

# Chạy lại
START.bat
```

---

## 💡 Tính Năng Multi-User

### ✅ Điều Bạn Có Thể Làm:

1. **Tạo tài khoản riêng** - Mỗi người có user riêng
2. **Tạo account riêng** - Mỗi user có các tài khoản ngân hàng riêng
3. **Chuyển tiền cho nhau** - Chuyển tiền giữa các user khác nhau
4. **Xem lịch sử chung** - Admin có thể xem toàn bộ giao dịch
5. **Cập nhật real-time** - Thay đổi hiển thị ngay lập tức

### 💸 Ví Dụ: Chuyển Tiền Giữa 2 Người

**Người A (Máy 1):**
1. Đăng nhập user A
2. Chuyển tiền cho account của user B
3. Giao dịch được lưu vào database chung

**Người B (Máy 2):**
1. Đăng nhập user B
2. Xem balance → Đã nhận tiền từ A! ✅

**→ Hoạt động real-time!**

---

## 🔐 Best Practices

### DO ✅
- ✅ Tạo user riêng cho mình
- ✅ Đặt password mạnh
- ✅ Logout khi xong việc
- ✅ Pull code mới thường xuyên

### DON'T ❌
- ❌ Share tài khoản với người khác
- ❌ Commit file `mongodb.config.properties` lên Git
- ❌ Share connection string công khai
- ❌ Xóa dữ liệu của người khác (trừ khi là Admin)

---

## 🆘 Troubleshooting

### Lỗi: Không Kết Nối Được MongoDB
```
❌ Lỗi kết nối MongoDB: Timed out
```

**Giải pháp:**
1. Kiểm tra internet
2. Kiểm tra connection string
3. Liên hệ team leader để kiểm tra Network Access trên MongoDB Atlas

---

### Lỗi: Authentication Failed
```
❌ Authentication failed
```

**Giải pháp:**
1. Kiểm tra username/password trong connection string
2. Đảm bảo không có khoảng trắng thừa
3. Liên hệ team leader để verify credentials

---

### Lỗi: Build Failed
```
[ERROR] Failed to execute goal
```

**Giải pháp:**
1. Kiểm tra Java version: `java -version` (cần >= 11)
2. Kiểm tra Maven: `mvn -version`
3. Clean và build lại: `mvn clean package`
4. Xóa thư mục `target` và build lại

---

### Lỗi: JAR File Not Found
```
[ERROR] JAR file không tìm thấy
```

**Giải pháp:**
1. Build lại project: `mvn clean package`
2. Kiểm tra trong thư mục `target/`
3. File phải có: `bank-management-system-1.0.0.jar`

---

## 📊 Kiểm Tra Database

Nếu muốn xem dữ liệu trực tiếp trên MongoDB:

1. Đăng nhập vào MongoDB Atlas (cần tài khoản)
2. Click **"Browse Collections"**
3. Chọn database **"bankdb"**
4. Xem các collections:
   - `users` - Danh sách users
   - `accounts` - Danh sách accounts
   - `transactions` - Lịch sử giao dịch
   - etc.

---

## 🎓 Demo Video (Nếu Có)

[Link đến video hướng dẫn nếu có]

---

## 📞 Liên Hệ Hỗ Trợ

Nếu gặp vấn đề không giải quyết được:

1. **Chạy Debug Mode:**
   ```bash
   DEBUG.bat
   ```
   
2. **Screenshot thông báo lỗi**

3. **Liên hệ Team Leader:**
   - Email: [email]
   - Chat: [platform]

---

## 📚 Tài Liệu Bổ Sung

- **MONGODB_SETUP_GUIDE.md** - Chi tiết về MongoDB Atlas
- **MONGODB_MIGRATION_SUMMARY.md** - Tổng quan về migration
- **README.md** - Tài liệu dự án tổng quan

---

## ✅ Checklist Hoàn Thành

- [ ] Clone project từ Git
- [ ] Cài đặt Java 11+
- [ ] Cài đặt Maven (tùy chọn)
- [ ] Copy và cấu hình `mongodb.config.properties`
- [ ] Build project: `mvn clean package`
- [ ] Chạy ứng dụng: `START.bat`
- [ ] Đăng nhập thành công
- [ ] Tạo account và test chức năng
- [ ] Test chuyển tiền cho team member khác

---

**🎉 Chúc mừng! Bạn đã setup thành công và sẵn sàng sử dụng!**

---

*Last Updated: 2024*
*Version: 1.0*

