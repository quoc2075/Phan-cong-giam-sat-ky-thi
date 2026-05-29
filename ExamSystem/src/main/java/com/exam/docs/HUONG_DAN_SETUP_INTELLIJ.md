════════════════════════════════════════════════════════════════════════════════
   HƯỚNG DẪN SETUP PROJECT EXAMSYSTEM TRONG INTELLIJ COMMUNITY EDITION
════════════════════════════════════════════════════════════════════════════════

## BƯỚC 1: CHUẨN BỊ

1.1) Cài Maven (nếu chưa có)
   - Download: https://maven.apache.org/download.cgi
   - Extract vào: C:\Program Files\maven (Windows) hoặc ~/maven (Mac/Linux)
   - Thêm vào PATH

1.2) Xác nhận Maven
   Mở cmd/terminal, gõ:
   ```
   mvn --version
   ```
   Kết quả: Apache Maven 3.8.1+ ✓

════════════════════════════════════════════════════════════════════════════════

## BƯỚC 2: TẠO MAVEN PROJECT TRONG INTELLIJ

2.1) Mở IntelliJ Community Edition

2.2) Click: File → New → Project

2.3) Chọn: Maven
   - Nếu không thấy Maven mà chỉ thấy "Java", click "Create from archetype"
   - Chọn: org.apache.maven.archetypes:maven-archetype-quickstart

2.4) Điền thông tin:
   ┌─────────────────────────────────────────┐
   │ Name:              ExamSystem            │
   │ Location:          C:\workspace\(hoặc folder tuỳ thích)
   │ GroupId:           com.exam             │
   │ ArtifactId:        ExamSystem           │
   │ Version:           1.0-SNAPSHOT         │
   └─────────────────────────────────────────┘

2.5) Click "Create"
   → Chờ Maven tải dependencies

════════════════════════════════════════════════════════════════════════════════

## BƯỚC 3: KIỂM TRA CẤU TRÚC THƯHỤC

Sau khi tạo xong, project sẽ có cấu trúc:

ExamSystem/
├── pom.xml                          ← File này QUAN TRỌNG
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/exam/           ← Thư mục package
│   │   │       └── App.java        ← File mẫu (có thể xoá)
│   │   └── resources/
│   └── test/
│       └── java/
└── target/                          ← Thư mục build (tự tạo)

════════════════════════════════════════════════════════════════════════════════

## BƯỚC 4: THAY THẾ POM.XML

4.1) Mở file: ExamSystem/pom.xml

4.2) Xoá toàn bộ nội dung và PASTE code pom.xml dưới đây:

──────────────────────────────────────────────────────────────────────────────
[PASTE NỘI DUNG POM.XML TỪ FILE TÔI ĐÃ GEN]
──────────────────────────────────────────────────────────────────────────────

4.3) Sau khi paste, IntelliJ sẽ hiện thông báo:
   "Maven project needs to be imported"
   → Click "Load Maven Changes" (dấu vàng ở trên)

4.4) Chờ Maven tải dependencies (check Maven panel ở góc phải)

════════════════════════════════════════════════════════════════════════════════

## BƯỚC 5: TẠO CẤU TRÚC PACKAGE

5.1) Click chuột phải trên folder: src/main/java/com/exam
   → New → Package

5.2) Tạo lần lượt các package:
   - com.exam.model
   - com.exam.service
   - com.exam.server
   - com.exam.client
   - com.exam.db
   - com.exam.util

Kết quả:
src/main/java/com/exam/
├── model/
├── service/
├── server/
├── client/
├── db/
└── util/

════════════════════════════════════════════════════════════════════════════════

## BƯỚC 6: THÊM CÁC FILE JAVA

6.1) Tạo File: src/main/java/com/exam/model/Invigilator.java
   - Click phải trên folder model → New → Java Class
   - Nhập tên: Invigilator
   - PASTE code từ file tôi đã gen

6.2) Tương tự tạo:
   ✓ ExamRoom.java     (trong model/)
   ✓ Assignment.java   (trong model/)
   ✓ HallMonitor.java  (trong model/)

6.3) Tạo File: src/main/java/com/exam/db/DatabaseManager.java
   - Tương tự cách trên
   - PASTE code

6.4) Tạo File: src/main/java/com/exam/service/ExcelService.java
   - PASTE code

6.5) Các file còn lại (Server, Client, etc.) sẽ tôi gen tiếp...

════════════════════════════════════════════════════════════════════════════════

## BƯỚC 7: KIỂM TRA CONFIGURATION

7.1) Verify Project Structure:
   File → Project Structure (Ctrl+Alt+Shift+S)
   
   Kiểm tra:
   ┌──────────────────────────────────────┐
   │ Project:                              │
   │  • SDK: Java 11+ ✓                    │
   │  • Language level: 11 ✓               │
   │                                      │
   │ Modules:                              │
   │  • ExamSystem (tích chọn)            │
   │  • Sources: src/main/java ✓          │
   │  • Test sources: src/test/java ✓     │
   │  • Resources: src/main/resources ✓   │
   │                                      │
   │ Libraries:                            │
   │  • Maven: poi, mysql-connector ✓     │
   └──────────────────────────────────────┘

7.2) Nếu Maven libraries chưa tải:
   - Right-click pom.xml → Maven → Reload Projects
   - Hoặc: View → Tool Windows → Maven (bên phải) → Reload

════════════════════════════════════════════════════════════════════════════════

## BƯỚC 8: SETUP DATABASE MYSQL

8.1) Cài MySQL Server (nếu chưa có)
   - Windows: Download MySQL Community Edition
   - Mac: brew install mysql
   - Linux: sudo apt-get install mysql-server

8.2) Khởi động MySQL
   Windows: net start MySQL80
   Mac/Linux: brew services start mysql (hoặc mysql.server start)

8.3) Tạo Database
   Mở cmd/terminal MySQL, gõ:
   ```
   mysql -u root -p
   (nhập password: root)
   ```

   Rồi execute:
   ```sql
   CREATE DATABASE IF NOT EXISTS exam_system;
   USE exam_system;
   ```

8.4) Kiểm tra kết nối
   Trong IntelliJ, chuyển qua tab "Database" (bên phải)
   - Click "+" → MySQL
   - Nhập:
     Host: localhost
     Port: 3306
     User: root
     Password: root
     Database: exam_system
   - Click "Test Connection"
   - Kết quả: Connected ✓

════════════════════════════════════════════════════════════════════════════════

## BƯỚC 9: CHUẨN BỊ FILE INPUT

9.1) Copy 2 file Excel vào project:
   - CANBOCOITHI.XLSX
   - PHONGTHI.xlsx (hoặc tên khác, client sẽ gửi)

   Vị trí: ExamSystem/resources/ hoặc ExamSystem/input/

9.2) Nếu chưa có PHONGTHI.xlsx, tạo file mẫu:
   - Cột 1: STT (1, 2, 3, ...)
   - Cột 2: Phòng thi (128, 151, C102, ...)
   - Cột 3: Địa điểm (Đà Nẵng, Huế, ...)

════════════════════════════════════════════════════════════════════════════════

## BƯỚC 10: BUILD & RUN

10.1) Build project
   - Click: Build → Build Project (Ctrl+F9)
   - Hoặc chuột phải pom.xml → Run Maven → clean install

10.2) Xem Build output
   - View → Tool Windows → Build (tab dưới)
   - Tìm: "[INFO] BUILD SUCCESS"

════════════════════════════════════════════════════════════════════════════════

## CẤU TRÚC CUỐI CÙNG (SAU KHI LÀM XONG)

ExamSystem/
├── pom.xml                          ← Dependencies (POI, MySQL)
├── src/
│   ├── main/
│   │   ├── java/com/exam/
│   │   │   ├── model/
│   │   │   │   ├── Invigilator.java
│   │   │   │   ├── ExamRoom.java
│   │   │   │   ├── Assignment.java
│   │   │   │   └── HallMonitor.java
│   │   │   ├── service/
│   │   │   │   └── ExcelService.java
│   │   │   ├── db/
│   │   │   │   └── DatabaseManager.java
│   │   │   ├── server/
│   │   │   │   └── ExamServer.java        ← Server socket (còn gen)
│   │   │   ├── client/
│   │   │   │   └── ExamClient.java        ← Client socket (còn gen)
│   │   │   └── util/
│   │   │       └── InputReader.java       ← Đọc input từ bàn phím (còn gen)
│   │   └── resources/
│   │       ├── CANBOCOITHI.xlsx
│   │       └── PHONGTHI.xlsx
│   └── test/
├── output/
│   ├── ca_1/
│   │   ├── DANHSACHPHANCONG.xlsx
│   │   └── DANHSACHGIAMSAT.xlsx
│   ├── ca_2/
│   └── ...
└── target/                          ← Build output

════════════════════════════════════════════════════════════════════════════════

## BƯỚC 11: SỰ CỐ THƯỜNG GẶP

❌ "Cannot resolve symbol 'Workbook'"
   → Chưa tải POI. Right-click pom.xml → Maven → Reload Projects

❌ "Cannot resolve symbol 'mysql'"
   → Chưa tải MySQL JDBC. Chờ Maven hoàn thành, rebuild

❌ "Java 11 không tìm thấy"
   → File → Project Structure → Project SDK → Chọn Java 11+
   → Hoặc Download JDK 11+ từ Oracle/OpenJDK

❌ "Connection refused: 127.0.0.1:3306"
   → MySQL chưa chạy. Khởi động MySQL server

════════════════════════════════════════════════════════════════════════════════

## CÓ XONG HẾT? THÔNG BÁO LẠI!

Sau khi hoàn thành các bước trên, hãy:
1. Confirm project structure mở được trong IntelliJ ✓
2. Build & Compile thành công ✓
3. Maven dependencies tải xong ✓
4. Database kết nối được ✓

Rồi tôi sẽ gen tiếp:
→ AssignmentService.java (phân công logic)
→ ExamServer.java (server socket + xử lý request)
→ ExamClient.java (client socket + gửi file)
→ InputReader.java (đọc input từ bàn phím)

════════════════════════════════════════════════════════════════════════════════
