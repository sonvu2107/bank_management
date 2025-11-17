# 📤 Hướng Dẫn Share Project Cho Team

Hướng dẫn này dành cho **Team Leader** muốn share project cho các thành viên.

---

## 🎯 Những Gì Cần Share

### 1. ✅ **Repository GitHub** (Public hoặc Private)
- Code ứng dụng
- File `mongodb.config.properties.template`
- File `HUONG_DAN_CHO_TEAM.md`

### 2. 🔐 **MongoDB Connection String** (Qua kênh riêng tư)
- **KHÔNG** share công khai
- Gửi qua email, chat riêng, hoặc password manager

### 3. 📚 **Tài Liệu**
- Link đến repository
- File `HUONG_DAN_CHO_TEAM.md`

---

## 📋 Bước 1: Push Code Lên GitHub

### 1.1: Tạo Repository (Nếu Chưa Có)

**Option A: GitHub Desktop**
1. Mở GitHub Desktop
2. File → New Repository
3. Điền thông tin:
   - Name: `Bank-Management-System`
   - Description: `Bank Management System with MongoDB`
   - Local Path: Chọn thư mục project
   - Initialize với README: ✅
4. Click "Create Repository"
5. Click "Publish repository"
   - Chọn Public hoặc Private
6. Click "Publish"

**Option B: Command Line**
```bash
# Initialize git (nếu chưa có)
git init

# Add remote repository
git remote add origin https://github.com/your-username/Bank-Management-System.git

# Add all files
git add .

# Commit
git commit -m "Initial commit with MongoDB integration"

# Push to GitHub
git push -u origin main
```

### 1.2: Verify .gitignore
Đảm bảo file `.gitignore` đã có:
```gitignore
# MongoDB Configuration (contains sensitive credentials)
mongodb.config.properties
```

### 1.3: Push Code
```bash
git add .
git commit -m "Add MongoDB support and team documentation"
git push origin main
```

---

## 🔐 Bước 2: Share MongoDB Connection String

### ⚠️ QUAN TRỌNG: Bảo Mật Connection String

**KHÔNG BAO GIỜ:**
- ❌ Commit vào Git
- ❌ Post công khai (Discord, Facebook, etc.)
- ❌ Screenshot và share công khai
- ❌ Gửi qua email không mã hóa

**NÊN:**
- ✅ Gửi qua chat riêng (1-1)
- ✅ Dùng password manager (1Password, LastPass)
- ✅ Gửi qua email encrypted
- ✅ Share trực tiếp khi gặp mặt

### Connection String Của Bạn:
```
mongodb+srv://2355010173_db_user:eDxMbW0wtByCxjcl@cluster0.dhgmqlz.mongodb.net/bankdb?retryWrites=true&w=majority&appName=Cluster0
```

### Template Message Để Share:

```
Hi [Tên],

Đây là thông tin để kết nối database chung cho project Bank Management System:

MongoDB Connection String:
mongodb+srv://2355010173_db_user:eDxMbW0wtByCxjcl@cluster0.dhgmqlz.mongodb.net/bankdb?retryWrites=true&w=majority&appName=Cluster0

Hướng dẫn setup:
1. Clone repo: [link GitHub]
2. Đọc file HUONG_DAN_CHO_TEAM.md
3. Copy mongodb.config.properties.template thành mongodb.config.properties
4. Paste connection string trên vào file config
5. Build và chạy

Lưu ý: Đừng share connection string này công khai!

Thanks!
```

---

## 📚 Bước 3: Share Tài Liệu

### Gửi Cho Team Members:

**Email Template:**
```
Subject: [Bank Project] Setup Instructions

Hi Team,

Project Bank Management System đã sẵn sàng để sử dụng chung!

📂 Repository:
https://github.com/your-username/Bank-Management-System

📖 Hướng dẫn:
1. Clone repository trên
2. Đọc file HUONG_DAN_CHO_TEAM.md trong project
3. Liên hệ tôi để nhận MongoDB connection string

🔐 Connection String:
Tôi sẽ gửi riêng qua chat để bảo mật.

💡 Features:
- Multi-user: Mỗi người có tài khoản riêng
- Shared database: Tất cả dùng chung 1 database
- Real-time transfer: Chuyển tiền cho nhau thời gian thực

❓ Có vấn đề gì liên hệ tôi nhé!

Best regards,
[Tên bạn]
```

---

## 👥 Bước 4: Quản Lý Team Members

### 4.1: Cấp Quyền Trên MongoDB Atlas (Tùy Chọn)

Nếu muốn members tự quản lý database:

1. Vào MongoDB Atlas Dashboard
2. Database Access → Add New Database User
3. Tạo user mới cho từng member
4. Cấp quyền: "Read and write to any database"
5. Gửi connection string riêng cho họ

**Connection string cho user mới:**
```
mongodb+srv://[new-username]:[new-password]@cluster0.dhgmqlz.mongodb.net/bankdb?retryWrites=true&w=majority
```

### 4.2: Quản Lý Quyền Trong App

**Roles trong ứng dụng:**
- **ADMIN** - Full quyền, xem tất cả
- **USER** - Chỉ xem dữ liệu của mình

Tạo tài khoản ADMIN cho team leader:
1. Chạy app
2. Đăng ký user mới
3. Vào MongoDB Atlas → Browse Collections → users
4. Tìm user vừa tạo, edit field `role` thành `"ADMIN"`

---

## 🔄 Bước 5: Cập Nhật Code

Khi có thay đổi code:

```bash
# Commit changes
git add .
git commit -m "Update: [mô tả thay đổi]"

# Push to GitHub
git push origin main
```

**Thông báo cho team:**
```
🔄 Code Update Available!

Có update mới, please pull:
git pull origin main

Changes:
- [Mô tả thay đổi 1]
- [Mô tả thay đổi 2]

After pull, rebuild:
mvn clean package
```

---

## 📊 Bước 6: Monitor Usage

### Kiểm Tra Trên MongoDB Atlas:

1. **Metrics Tab:**
   - Số lượng connections
   - Operations per second
   - Network usage

2. **Activity Feed:**
   - Ai đang connect
   - Thời gian connect
   - Operations được thực hiện

3. **Collections:**
   - Browse Collections để xem data
   - Số lượng users, accounts, transactions

---

## 🔐 Best Practices Bảo Mật

### 1. ✅ Rotate Password Định Kỳ
```bash
# Trên MongoDB Atlas:
# Database Access → Edit User → Reset Password
# Sau đó update connection string và share lại
```

### 2. ✅ Giới Hạn IP (Production)
```bash
# Network Access → Add IP Address
# Thêm chỉ IP của team members
# Xóa "0.0.0.0/0" nếu không cần public access
```

### 3. ✅ Enable Audit Logs
App đã có audit logs trong database:
- Collection: `audit_logs`
- Track: Login, Transfer, Create Account, etc.

### 4. ✅ Backup Định Kỳ
MongoDB Atlas tự động backup, nhưng nên:
- Vào Backup tab để xem restore points
- Test restore 1 lần để chắc chắn hoạt động

---

## 📞 Support Channels

### Tạo Kênh Hỗ Trợ:

**Discord/Slack:**
```
Channel: #bank-project-support
Purpose: Hỗ trợ setup và troubleshooting
```

**GitHub Issues:**
```
Enable Issues trên repository
Members có thể report bugs/problems
```

---

## ✅ Checklist Cho Team Leader

- [ ] Push code lên GitHub
- [ ] Verify `.gitignore` đã có `mongodb.config.properties`
- [ ] Tạo file `HUONG_DAN_CHO_TEAM.md`
- [ ] Share repository link
- [ ] Share MongoDB connection string (riêng tư)
- [ ] Test setup trên máy khác
- [ ] Tạo kênh support (Discord/Slack)
- [ ] Document các issues thường gặp
- [ ] Setup monitoring trên MongoDB Atlas
- [ ] Tạo admin account cho team leader

---

## 🎯 Expected Workflow

```
Team Leader          →  Push code to GitHub
                     →  Share connection string (private)
                     ↓
Team Members         →  Clone repository
                     →  Get connection string
                     →  Setup local environment
                     →  Build & Run
                     ↓
Everyone             →  Use shared database
                     →  Create own accounts
                     →  Transfer money between users
                     →  Real-time collaboration!
```

---

## 🎉 Done!

Sau khi hoàn thành các bước trên:
- ✅ Team có thể clone và chạy app
- ✅ Tất cả dùng chung 1 database
- ✅ Có thể chuyển tiền cho nhau
- ✅ Data sync real-time
- ✅ Secure và có backup

**Project sẵn sàng cho collaborative work! 🚀**

---

*Tips: Test setup process với 1 team member trước khi share rộng rãi!*

