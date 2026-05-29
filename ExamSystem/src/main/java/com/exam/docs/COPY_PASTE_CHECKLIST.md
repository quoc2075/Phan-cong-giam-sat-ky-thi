════════════════════════════════════════════════════════════════════════════════
                    COPY-PASTE CHECKLIST (KHÔNG QUÊN GÌ)
════════════════════════════════════════════════════════════════════════════════

## 🎯 BƯỚC 1: TẠO PROJECT MAVEN

```
□ File → New → Project
□ Chọn Maven
□ Name: ExamSystem
□ GroupId: com.exam
□ ArtifactId: ExamSystem
□ Click "Create"
□ Chờ Maven tải xong
```

════════════════════════════════════════════════════════════════════════════════

## 🎯 BƯỚC 2: TẠO PACKAGE

Trong IntelliJ, right-click `src/main/java/com/exam/`, New → Package:

```
□ com.exam.model
□ com.exam.db
□ com.exam.service
□ com.exam.server
□ com.exam.client
```

════════════════════════════════════════════════════════════════════════════════

## 🎯 BƯỚC 3: COPY-PASTE FILE pom.xml

```
□ Mở ExamSystem/pom.xml
□ CHỌN TẤT CẢ (Ctrl+A)
□ XOÁ (Delete)
□ PASTE nội dung từ: pom.xml (file gen)
□ File → Save (Ctrl+S)
□ Maven reload
```

════════════════════════════════════════════════════════════════════════════════

## 🎯 BƯỚC 4: COPY MODEL FILES

Right-click `src/main/java/com/exam/model/`, New → Java Class:

### Model 4.1: Invigilator.java

```
□ Tên: Invigilator
□ PASTE nội dung từ file gen: Invigilator.java
□ Ctrl+S lưu
```

### Model 4.2: ExamRoom.java

```
□ Tên: ExamRoom
□ PASTE nội dung từ file gen
□ Ctrl+S
```

### Model 4.3: Assignment.java

```
□ Tên: Assignment
□ PASTE nội dung từ file gen
□ Ctrl+S
```

### Model 4.4: HallMonitor.java

```
□ Tên: HallMonitor
□ PASTE nội dung từ file gen
□ Ctrl+S
```

✓ Check: IntelliJ không báo red squiggles (lỗi)

════════════════════════════════════════════════════════════════════════════════

## 🎯 BƯỚC 5: COPY DATABASE FILE

Right-click `src/main/java/com/exam/db/`, New → Java Class:

```
□ Tên: DatabaseManager
□ PASTE nội dung từ file gen
□ Ctrl+S
```

⚠️ CHECK: Đúng cấu hình MySQL?
```java
private static final String URL = "jdbc:mysql://localhost:3306/exam_system...";
private static final String USER = "root";
private static final String PASSWORD = "root";
```

════════════════════════════════════════════════════════════════════════════════

## 🎯 BƯỚC 6: COPY SERVICE FILES

Right-click `src/main/java/com/exam/service/`, New → Java Class:

### Service 6.1: ExcelService.java

```
□ Tên: ExcelService
□ PASTE nội dung từ file gen
□ Ctrl+S
```

### Service 6.2: AssignmentService.java

```
□ Tên: AssignmentService
□ PASTE nội dung từ file gen
□ Ctrl+S
```

⚠️ LƯU Ý: File này chứa class bên trong `AssignmentResult`

════════════════════════════════════════════════════════════════════════════════

## 🎯 BƯỚC 7: COPY SERVER FILE

Right-click `src/main/java/com/exam/server/`, New → Java Class:

```
□ Tên: ExamServer
□ PASTE nội dung từ file gen
□ Ctrl+S
```

⚠️ CHECK: Port 9999 được đặt?
```java
private static final int PORT = 9999;
```

════════════════════════════════════════════════════════════════════════════════

## 🎯 BƯỚC 8: COPY CLIENT FILE

Right-click `src/main/java/com/exam/client/`, New → Java Class:

```
□ Tên: ExamClient
□ PASTE nội dung từ file gen
□ Ctrl+S
```

════════════════════════════════════════════════════════════════════════════════

## 🎯 BƯỚC 9: VERIFY BUILD

Terminal (View → Tool Windows → Terminal):

```bash
□ mvn clean compile
□ Chờ [INFO] BUILD SUCCESS
□ Nếu BUILD FAIL → xem error message
```

Những lỗi thường gặp:

```
❌ Cannot resolve symbol 'Workbook'
   → Right-click pom.xml → Maven → Reload Projects

❌ Cannot resolve symbol 'mysql'
   → Maven reload

❌ Syntax error
   → Check lại code copy-paste (có dòng nào bị xoá?)
```

════════════════════════════════════════════════════════════════════════════════

## 🎯 BƯỚC 10: CHUẨN BỊ FILE INPUT

### 10.1 File CANBOCOITHI.xlsx

```
□ Bạn đã có từ bài thực hành
□ Copy vào: ExamSystem/resources/ hoặc folder khác
□ Nhớ đường dẫn file
```

### 10.2 File PHONGTHI.xlsx

```
□ Tạo file Excel mới với cấu trúc:
   Col A: STT (1, 2, 3, ...)
   Col B: Phòng (101, 102, 103, ... 1600)
   Col C: Địa điểm (Đà Nẵng, Huế, Hà Nội, ...)
□ Phải có ≥ 1500 dòng (vì n >= 1000)
□ Save as: PHONGTHI.xlsx
□ Nhớ đường dẫn file
```

════════════════════════════════════════════════════════════════════════════════

## 🎯 BƯỚC 11: SETUP DATABASE

Terminal:

```bash
□ mysql -u root -p
  (nhập password)

□ Rồi gõ:
   CREATE DATABASE IF NOT EXISTS exam_system;

□ (hoặc dùng MySQL Workbench để tạo)

□ Xong, đóng MySQL
```

Hoặc dùng IntelliJ Database tool:
```
□ View → Tool Windows → Database (tab bên phải)
□ Click "+"
□ MySQL
□ Host: localhost, Port: 3306, User: root, Password: root
□ Database: exam_system
□ Test Connection → phải "Connected" ✓
```

════════════════════════════════════════════════════════════════════════════════

## 🎯 BƯỚC 12: READY TO RUN!

Final check:

```
□ Tất cả 14 file Java compile OK (no red)
□ pom.xml maven reload OK
□ 5 package tạo đúng (model, db, service, server, client)
□ MySQL database `exam_system` tạo xong
□ 2 file input (CANBOCOITHI.xlsx, PHONGTHI.xlsx) sẵn sàng
□ Java SDK là 11+ trong Project Structure
```

Nếu tất cả ✓, bạn có thể:

**Terminal 1 (Server):**
```bash
mvn exec:java -Dexec.mainClass="com.exam.server.ExamServer"
```

**Terminal 2 (Client):**
```bash
mvn exec:java -Dexec.mainClass="com.exam.client.ExamClient"
```

════════════════════════════════════════════════════════════════════════════════

## ⚠️ CÁC CHỖ DỄ QUÊN

❌ Quên copy pom.xml
   → File vẫn chạy nhưng thiếu dependencies

❌ Quên tạo package
   → File Java compile fail (package mismatch)

❌ Copy sai package
   → Vd: copy ExcelService vào model/ thay service/
   → Lỗi import

❌ Quên create database
   → Server crash khi khởi động

❌ Quên file PHONGTHI.xlsx
   → Client không tìm được khi nhập

❌ Copy sai cấu trúc Excel
   → Parser không đọc được, exception

════════════════════════════════════════════════════════════════════════════════

## ✅ CHECKLIST CUỐI CÙNG

Trước khi chạy, check:

```
JAVA FILES (14)
□ model/Invigilator.java
□ model/ExamRoom.java
□ model/Assignment.java
□ model/HallMonitor.java
□ db/DatabaseManager.java
□ service/ExcelService.java
□ service/AssignmentService.java (+ class AssignmentResult bên trong)
□ server/ExamServer.java
□ client/ExamClient.java
□ pom.xml (thay toàn bộ)

BUILD
□ mvn clean compile → BUILD SUCCESS

DATABASE
□ MySQL running
□ Database exam_system created

FILES
□ CANBOCOITHI.xlsx (3284 dòng)
□ PHONGTHI.xlsx (1500+ dòng)

IDE
□ No red squiggles
□ Java 11+ SDK
□ Maven reload OK
```

════════════════════════════════════════════════════════════════════════════════

## 🚀 XỊ THÀNH!

Tất cả checkmark? Vậy bạn đã sẵn sàng chạy!

Theo hướng dẫn trong: **QUICK_START.md**

════════════════════════════════════════════════════════════════════════════════
