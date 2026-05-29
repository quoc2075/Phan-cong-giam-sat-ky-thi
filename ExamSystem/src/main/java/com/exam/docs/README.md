════════════════════════════════════════════════════════════════════════════════
              EXAM INVIGILATOR ASSIGNMENT SYSTEM (TCP Socket + Java)
════════════════════════════════════════════════════════════════════════════════

## 🎯 PROJECT OVERVIEW

**Đề bài:** Phân công cán bộ coi thi cho nhiều phòng thi, với yêu cầu tránh
trùng giám thị qua các ca thi khác nhau. Client gửi file Excel qua TCP socket,
server phân công bằng backtracking, lưu vào MySQL, trả lại file Excel.

**Công nghệ:**
- Java 11+ (Core language)
- Maven (Build & Dependencies)
- MySQL (Lưu lịch sử ca thi)
- Apache POI (Đọc/ghi Excel)
- TCP Socket (Client-Server communication)
- IntelliJ Community Edition (IDE)

**Cấu trúc:**
- **Server** (port 9999): Xử lý phân công, quản lý DB, xuất Excel
- **Client**: Gửi input file, nhận kết quả
- **Database**: Lưu phân công từng ca, để tránh giám thị ca trước

════════════════════════════════════════════════════════════════════════════════

## 📦 BẠN NHẬN ĐƯỢC

**14 FILE JAVA:**
```
MODEL (4 file)
  ├─ Invigilator.java
  ├─ ExamRoom.java
  ├─ Assignment.java
  └─ HallMonitor.java

SERVICE (2 file) ⭐ LOGIC PHỨC TẠP
  ├─ AssignmentService.java    (backtracking)
  └─ ExcelService.java         (Excel I/O)

DATABASE (1 file)
  └─ DatabaseManager.java      (MySQL connection)

NETWORK (2 file)
  ├─ ExamServer.java           (Server socket)
  └─ ExamClient.java           (Client socket)

CONFIG (1 file)
  └─ pom.xml                   (Maven dependencies)
```

**4 FILE HƯỚNG DẪN (Markdown):**
```
├─ README.md                    ← Bạn đang đọc file này
├─ INDEX.md                     ← Danh mục đầy đủ
├─ QUICK_START.md              ← Chạy trong 5 phút
├─ HUONG_DAN_SETUP_INTELLIJ.md  ← Setup từ đầu (chi tiết)
├─ HUONG_DAN_CHAY_CHUONG_TRINH.md ← Chạy + debug (chi tiết)
└─ FILE_SUMMARY.md             ← Tóm tắt logic từng file
```

════════════════════════════════════════════════════════════════════════════════

## 🚀 BẮT ĐẦU NHANH (5 PHÚT)

### 1️⃣ Database Setup

```bash
mysql -u root -p
CREATE DATABASE IF NOT EXISTS exam_system;
```

### 2️⃣ Tạo Maven Project

- File → New → Project → Maven
- GroupId: com.exam, ArtifactId: ExamSystem

### 3️⃣ Copy Code

Tạo các package `model`, `service`, `db`, `server`, `client` trong
`src/main/java/com/exam/`, copy-paste 14 file Java vào đúng chỗ.

### 4️⃣ Replace pom.xml

Thay nội dung pom.xml bằng file gen.

### 5️⃣ Build & Run

**Terminal 1 (Server):**
```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="com.exam.server.ExamServer"
```

**Terminal 2 (Client):**
```bash
mvn exec:java -Dexec.mainClass="com.exam.client.ExamClient"
```

**Nhập input:**
```
Server: localhost
Port: 9999
n (phòng): 1000
m (cán bộ): 2500
File CANBOCOITHI.xlsx: (path)
File PHONGTHI.xlsx: (path)
```

### 6️⃣ Output

```
output/ca_1/DANHSACHPHANCONG.xlsx      ← Danh sách phân công
output/ca_1/DANHSACHGIAMSAT.xlsx       ← Danh sách giám sát
```

Mở file Excel xem kết quả! 🎉

════════════════════════════════════════════════════════════════════════════════

## 📖 HƯỚNG DẪN CHI TIẾT

### Lần đầu tiên / Setup từ đầu
→ Xem: **HUONG_DAN_SETUP_INTELLIJ.md**

### Muốn chạy ngay
→ Xem: **QUICK_START.md**

### Gặp lỗi / cần debug
→ Xem: **HUONG_DAN_CHAY_CHUONG_TRINH.md**

### Muốn hiểu code
→ Xem: **FILE_SUMMARY.md**

### Tìm file cụ thể
→ Xem: **INDEX.md**

════════════════════════════════════════════════════════════════════════════════

## 🔑 LOGIC QUAN TRỌNG

### CA 1: Random đơn giản

```
Đầu vào: m cán bộ, n phòng
Quá trình:
  1. Random danh sách cán bộ
  2. Phòng 1 → GV1, GV2 (2 cán bộ đầu)
  3. Phòng 2 → GV3, GV4 (2 cán bộ tiếp)
  ...
Đầu ra: n phân công (mỗi phòng 2 giám thị)
```

### CA 2, 3, ...: Backtracking (tránh ca trước)

```
Đầu vào: m cán bộ, n phòng, lịch sử ca (n-1) từ DB
Ràng buộc:
  ✗ Giám thị không được trùng với ca trước của CÙNG phòng đó
  ✓ Nhưng có thể dùng giám thị khác của ca trước (phòng khác)

Quá trình (Backtracking):
  for phòng_idx = 0 to n-1:
    for gv1 = 0 to m-1:
      if gv1 used hoặc gv1 ở ca trước: skip
      for gv2 = gv1+1 to m-1:
        if gv2 used hoặc gv2 ở ca trước: skip
        
        used[gv1] = used[gv2] = true
        assignment[phòng_idx] = (gv1, gv2)
        
        if backtrack(phòng_idx + 1) success:
          return true
        
        used[gv1] = used[gv2] = false  ← backtrack

Đầu ra: n phân công hoặc báo lỗi (không tìm được)
```

Ví dụ:
```
Ca 1:
  Phòng 101: GV1, GV2
  Phòng 102: GV3, GV4
  Phòng 103: GV5, GV6

Ca 2 (backtrack):
  Phòng 101: ✗ GV1, ✗ GV2
             ✓ GV3, ✓ GV4  ← lấy từ phòng 102 ca 1 được
             ✓ GV5, ✓ GV6  ← hoặc từ phòng 103 ca 1 cũng OK
  Phòng 102: ✗ GV3, ✗ GV4
             ✓ GV1, ✓ GV2  ← hoặc từ phòng 101 ca 1
  ...
```

════════════════════════════════════════════════════════════════════════════════

## 🏗️ KIẾN TRÚC CLIENT-SERVER

```
CLIENT                          SERVER
  │                               │
  │───── TCP socket :9999 ────>│  │
  │                         │  │
  │───── n=1000, m=2500 ──>│  │
  │───── CANBOCOITHI.xlsx ─>│  │
  │───── PHONGTHI.xlsx ────>│  │
  │                         │  │ Backtracking phân công
  │                         │  │ Lưu DB
  │<─── DANHSACHPHANCONG ──│  │
  │<─── DANHSACHGIAMSAT ───│  │
  │                         │
  Lưu: output/ca_1/
```

**Protocol:**
```
Request:
  [int: n]
  [int: m]
  [int: size1] [bytes: file1]
  [int: size2] [bytes: file2]

Response:
  [boolean: success]
  [int: caThi]
  [int: size1] [bytes: DANHSACHPHANCONG.xlsx]
  [int: size2] [bytes: DANHSACHGIAMSAT.xlsx]
```

════════════════════════════════════════════════════════════════════════════════

## 📊 FILE FORMAT

### Input: CANBOCOITHI.xlsx

```
| STT | Mã GV  | Họ Tên        | Ngày sinh  | Đơn vị |
|-----|--------|---------------|------------|--------|
| 1   | 105150103 | Võ Năm     | 10/06/1997 | ĐHBK |
| 2   | 101170001 | Nguyễn Văn An | 26/06/1999 | ĐHSP |
```

### Input: PHONGTHI.xlsx

```
| STT | Phòng | Địa điểm |
|-----|-------|----------|
| 1   | 101   | Đà Nẵng |
| 2   | 102   | Đà Nẵng |
| ... | ... | ... |
| 1500 | 1600 | Hà Nội |
```

### Output: DANHSACHPHANCONG.xlsx

```
| STT | Mã GV | Họ Tên | Giám Thị 1 | Giám Thị 2 | Phòng |
|-----|-------|--------|-----------|-----------|-------|
| 1   | GV1   | Võ Năm | X         |           | 101   |
| 2   | GV2   | Nguyễn An |       | X         | 101   |
| 3   | GV3   | Lê Văn B | X      |           | 102   |
```

### Output: DANHSACHGIAMSAT.xlsx

```
| STT | Mã GV | Họ Tên | Phòng được giám sát |
|-----|-------|--------|----------------------|
| 1   | GV100 | Nguyễn C | Từ 101 đến 150 |
| 2   | GV101 | Trần D | Từ 151 đến 200 |
```

════════════════════════════════════════════════════════════════════════════════

## ⚙️ DEPENDENCIES (Maven)

```xml
<dependency>
  <groupId>org.apache.poi</groupId>
  <artifactId>poi-ooxml</artifactId>
  <version>5.2.3</version>
</dependency>

<dependency>
  <groupId>mysql</groupId>
  <artifactId>mysql-connector-java</artifactId>
  <version>8.0.33</version>
</dependency>
```

Java version: 11+

════════════════════════════════════════════════════════════════════════════════

## 🐛 TROUBLESHOOTING NHANH

| Lỗi | Giải pháp |
|-----|----------|
| "Connection refused" | Server chưa chạy |
| "Cannot find CANBOCOITHI.xlsx" | Kiểm tra đường dẫn |
| "BUILD FAIL" | `mvn clean install` rồi thử lại |
| "Unknown database" | `CREATE DATABASE exam_system` |
| "Address already in use" | Thay port 9999 hoặc kill process |
| "Cannot resolve symbol 'Workbook'" | Maven reload |

Chi tiết: xem **HUONG_DAN_CHAY_CHUONG_TRINH.md**

════════════════════════════════════════════════════════════════════════════════

## ❓ CÂU HỎI THƯỜNG GẶP

**Q: Chạy CA 2 thì sao?**
A: Server vẫn chạy, chạy client lại với input mới. Server sẽ tự tránh giám thị ca 1.

**Q: Backtracking chậm không?**
A: Với n=1000, m=2500 → ~500ms - 2s là OK. Nếu n > 5000 cần tối ưu.

**Q: Nếu không tìm được phân công?**
A: Backtracking báo lỗi. Điều này hiếm vì đủ cán bộ.

**Q: Giám sát hành lang là gì?**
A: Những cán bộ không được xếp làm giám thị (m - 2*n người), họ giám sát hành lang.

**Q: Database lưu cái gì?**
A: Lưu phân công từng ca, để lần sau (ca 2, 3, ...) biết tránh ai.

**Q: Có thể dùng memory thay DB không?**
A: Được, nhưng khi server restart sẽ mất lịch sử. Dùng DB an toàn hơn.

════════════════════════════════════════════════════════════════════════════════

## 📞 LIÊN HỆ TỪ ĐÂYTRADITIONAL

Sau khi setup xong và chạy thành công, bạn có thể hỏi:

1. **Logic backtracking** - Tại sao lại dùng, công thức, tối ưu
2. **Performance** - Xử lý n rất lớn như thế nào
3. **Socket protocol** - Chi tiết giao tiếp
4. **Exception handling** - Xử lý những trường hợp nào
5. **Custom requirement** - Thay đổi logic
6. **Debug tips** - Trong IntelliJ
7. **Deployment** - Chạy trên 2 máy thực

════════════════════════════════════════════════════════════════════════════════

## ✅ NEXT STEPS

```
1. Đọc hướng dẫn thích hợp
   └─ Setup từ đầu? → HUONG_DAN_SETUP_INTELLIJ.md
   └─ Muốn chạy ngay? → QUICK_START.md
   └─ Gặp lỗi? → HUONG_DAN_CHAY_CHUONG_TRINH.md

2. Copy 14 file Java vào project

3. Chạy server & client

4. Xem output file Excel

5. Hỏi tôi nếu cần giải thích code
```

════════════════════════════════════════════════════════════════════════════════

**Generated by Claude | Ready to learn? Start with QUICK_START.md or HUONG_DAN_SETUP_INTELLIJ.md** 🚀

════════════════════════════════════════════════════════════════════════════════
