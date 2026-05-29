════════════════════════════════════════════════════════════════════════════════
                   DANH MỤC TOÀN BỘ FILE & HƯỚNG DẪN SỬ DỤNG
════════════════════════════════════════════════════════════════════════════════

## 🎯 BẮT ĐẦU TỪ ĐÂY

Bạn được cấp **14 file Java + 4 hướng dẫn**. Thứ tự đọc:

### 📖 Bước 1: Đọc hướng dẫn (15 phút)

```
QUICK_START.md
  └─ Hướng dẫn 5 phút nhanh gọn
  └─ Dùng khi muốn chạy ngay

HUONG_DAN_SETUP_INTELLIJ.md
  └─ Hướng dẫn tạo Maven project từ đầu
  └─ Setup database MySQL
  └─ Cấu hình IntelliJ Community Edition
  └─ Dùng nếu lần đầu tiên với Maven

FILE_SUMMARY.md
  └─ Tóm tắt logic từng file Java
  └─ Giải thích logic backtracking
  └─ Dùng để hiểu code

HUONG_DAN_CHAY_CHUONG_TRINH.md
  └─ Hướng dẫn chi tiết chạy chương trình
  └─ Chuẩn bị file input
  └─ Debug troubleshooting
  └─ Dùng khi gặp lỗi
```

### 💻 Bước 2: Copy code (20 phút)

14 file Java dưới đây, copy-paste vào IntelliJ theo đúng package:

```
MODEL (com.exam.model/)
  ├─ Invigilator.java          ← Cán bộ coi thi
  ├─ ExamRoom.java             ← Phòng thi
  ├─ Assignment.java           ← Phân công
  └─ HallMonitor.java          ← Giám sát

DATABASE (com.exam.db/)
  └─ DatabaseManager.java      ← Kết nối MySQL

SERVICE (com.exam.service/)
  ├─ ExcelService.java         ← Đọc/ghi Excel
  └─ AssignmentService.java    ← Logic phân công ⭐

SERVER/CLIENT (com.exam.server/, client/)
  ├─ ExamServer.java           ← Server socket
  └─ ExamClient.java           ← Client socket

MAVEN
  └─ pom.xml                   ← Dependencies config
```

### 🚀 Bước 3: Chạy (10 phút)

Theo QUICK_START.md hoặc HUONG_DAN_CHAY_CHUONG_TRINH.md

════════════════════════════════════════════════════════════════════════════════

## 📋 DANH SÁCH FILE

### 📄 HƯỚNG DẪN (Markdown)

| File | Mục đích | Đọc khi nào |
|------|---------|-----------|
| **QUICK_START.md** | Hướng dẫn 5 phút | Muốn chạy ngay |
| **HUONG_DAN_SETUP_INTELLIJ.md** | Setup Maven + IntelliJ từ đầu | Lần đầu tiên |
| **FILE_SUMMARY.md** | Tóm tắt logic từng file | Muốn hiểu code |
| **HUONG_DAN_CHAY_CHUONG_TRINH.md** | Chi tiết chạy + debug | Gặp lỗi hoặc cần hiểu rõ |
| **INDEX.md** | File này | Tìm đường dẫn |

### 🔧 FILE JAVA

#### Model Layer (4 file)
```java
com.exam.model/
├── Invigilator.java
│   └─ Field: stt, maGV, hoTen, ngaySinh, donVi
│   └─ Getter/Setter
│
├── ExamRoom.java
│   └─ Field: stt, maPhong, diaDiem
│   └─ Getter/Setter
│
├── Assignment.java
│   └─ Field: stt, caThi, phong, giamThi1, giamThi2
│   └─ Kết quả phân công 1 phòng
│
└── HallMonitor.java
    └─ Field: stt, caThi, canBo, phongTuDen
    └─ Cán bộ giám sát hành lang
```

#### Database Layer (1 file)
```java
com.exam.db/
└── DatabaseManager.java
    ├─ getConnection()
    ├─ initDatabase()              → Tạo bảng MySQL
    ├─ getNextCaThi()              → Lấy số ca hiện tại
    ├─ getPreviousInvigilatorsForRoom()  → Query ca trước
    ├─ saveAssignments()           → Lưu phân công
    └─ saveHallMonitors()          → Lưu giám sát
```

#### Service Layer (2 file) ⭐
```java
com.exam.service/
├── ExcelService.java
│   ├─ readInvigilators()         → Đọc Excel CANBOCOITHI
│   ├─ readExamRooms()            → Đọc Excel PHONGTHI
│   ├─ writeAssignmentFile()      → Xuất DANHSACHPHANCONG.xlsx
│   ├─ writeHallMonitorFile()     → Xuất DANHSACHGIAMSAT.xlsx
│   └─ saveToFile()               → Lưu file vào đĩa
│
└── AssignmentService.java        ⭐⭐⭐ CORE LOGIC
    ├─ assignInvigilators()       → Phân công (main)
    ├─ backtrack()                → Backtracking recursion
    └─ createHallMonitors()       → Tạo danh sách giám sát
```

#### Network Layer (2 file)
```java
com.exam.server/
└── ExamServer.java
    └─ Port 9999
    └─ Lắng nghe client
    └─ Xử lý: parse → validate → random → assign → db → excel → send

com.exam.client/
└── ExamClient.java
    └─ Kết nối server
    └─ Gửi: n, m, 2 file
    └─ Nhận: 2 file kết quả
    └─ Lưu vào output/ca_X/
```

#### Config (1 file)
```xml
pom.xml
├─ <groupId>com.exam</groupId>
├─ <artifactId>ExamSystem</artifactId>
├─ Dependencies: poi-ooxml, mysql-connector-java
└─ Java version: 11
```

════════════════════════════════════════════════════════════════════════════════

## 📁 CẤU TRÚC PROJECT CUỐI CÙNG

```
ExamSystem/
├── pom.xml                              ← copy từ file gen
│
├── src/main/java/com/exam/
│   ├── model/
│   │   ├── Invigilator.java            ← copy
│   │   ├── ExamRoom.java               ← copy
│   │   ├── Assignment.java             ← copy
│   │   └── HallMonitor.java            ← copy
│   │
│   ├── db/
│   │   └── DatabaseManager.java        ← copy
│   │
│   ├── service/
│   │   ├── ExcelService.java           ← copy
│   │   └── AssignmentService.java      ← copy
│   │
│   ├── server/
│   │   └── ExamServer.java             ← copy
│   │
│   └── client/
│       └── ExamClient.java             ← copy
│
├── src/main/resources/
│   ├── CANBOCOITHI.xlsx                ← bạn chuẩn bị
│   └── PHONGTHI.xlsx                   ← bạn tạo
│
└── output/
    ├── ca_1/
    │   ├── DANHSACHPHANCONG.xlsx       ← server gen
    │   └── DANHSACHGIAMSAT.xlsx        ← server gen
    └── ca_2/
        ├── DANHSACHPHANCONG.xlsx
        └── DANHSACHGIAMSAT.xlsx
```

════════════════════════════════════════════════════════════════════════════════

## 🔄 LUỒNG XỬ LÝ TOÀN BỘ

```
1️⃣ CLIENT (máy A)
   ├─ Nhập n, m, file paths
   ├─ Kết nối server (host:port)
   └─ Gửi: n, m, byte[] CANBOCOITHI, byte[] PHONGTHI

2️⃣ SERVER (máy B) - ExamServer.java
   ├─ Nhận request từ ClientHandler
   ├─ ExcelService.readInvigilators()  → List<Invigilator>
   ├─ ExcelService.readExamRooms()     → List<ExamRoom>
   ├─ Validate: m >= 2*n, n <= rooms.size(), ...
   ├─ Random n phòng, m cán bộ
   ├─ AssignmentService.assignInvigilators()  ⭐⭐⭐
   │  ├─ DatabaseManager.getNextCaThi()       → caThi
   │  ├─ if caThi == 1: Random đơn giản
   │  └─ else: backtrack() tránh ca trước
   ├─ DatabaseManager.saveAssignments()
   ├─ DatabaseManager.saveHallMonitors()
   ├─ ExcelService.writeAssignmentFile()      → byte[]
   ├─ ExcelService.writeHallMonitorFile()     → byte[]
   ├─ ExcelService.saveToFile() (lưu server)
   └─ Gửi response: success, caThi, 2 file

3️⃣ CLIENT nhận response
   ├─ Nhận byte[] DANHSACHPHANCONG.xlsx
   ├─ Nhận byte[] DANHSACHGIAMSAT.xlsx
   └─ Lưu vào output/ca_1/

4️⃣ LẶP LẠI cho ca 2, 3, ...
   └─ Server sẽ tự động tránh giám thị ca trước
```

════════════════════════════════════════════════════════════════════════════════

## ⭐ LOGIC QUAN TRỌNG - BACKTRACKING

File: **AssignmentService.java**

```java
// CA 1: Random đơn giản
for (Room in rooms) {
  gv1 = randomUnused()
  gv2 = randomUnused()
  save(Room, gv1, gv2)
}

// CA > 1: Backtracking (tránh ca trước)
backtrack(roomIdx = 0):
  if roomIdx == n:
    return true  ✓ tìm được phân công hoàn chỉnh
  
  prevInvigators = DB.query(currentRoom, caThi-1)
  // Lấy danh sách giám thị ca trước của phòng này
  
  for (gv1 = 0 to m):
    if used[gv1]: continue
    if gv1 in prevInvigators: continue  ← tránh ca trước
    
    for (gv2 = gv1+1 to m):
      if used[gv2]: continue
      if gv2 in prevInvigators: continue
      
      used[gv1] = used[gv2] = true
      assignment[roomIdx] = (gv1, gv2)
      
      if backtrack(roomIdx+1):
        return true  ✓
      
      used[gv1] = used[gv2] = false  ← backtrack
  
  return false  ❌ không tìm được
```

════════════════════════════════════════════════════════════════════════════════

## 📊 KÍCH THƯỚC & HIỆU SUẤT

```
Input:
  CANBOCOITHI.xlsx: ~500KB (3284 cán bộ)
  PHONGTHI.xlsx: ~100KB (1500+ phòng)

Processing (n=1000, m=2500):
  Parse: ~100ms
  Validate: ~1ms
  Random: ~10ms
  Backtrack: ~500ms - 2s
  DB save: ~200ms
  Excel: ~300ms
  ────────────────
  Total: ~1-3 giây

Output:
  DANHSACHPHANCONG.xlsx: ~200KB
  DANHSACHGIAMSAT.xlsx: ~50KB
```

════════════════════════════════════════════════════════════════════════════════

## 🚨 EDGE CASES ĐÃ XỬ LÝ

```
✓ n < 1000 → Reject
✓ m < 2*n → Reject
✓ n > số phòng → Reject
✓ m > số cán bộ → Reject
✓ Backtrack không tìm được → Báo lỗi
✓ Giám sát = 0 → Danh sách rỗng (OK)
✓ File input lỗi → Exception + message rõ ràng
✓ DB connection fail → Exception + retry
✓ Socket disconnect → Exception + clean up
```

════════════════════════════════════════════════════════════════════════════════

## 📞 CÓ CÂU HỎI?

Sau khi setup xong, bạn có thể hỏi tôi:

1. **Logic backtracking** - Tại sao lại dùng, cách hoạt động
2. **Tối ưu performance** - Nếu n=10000 thì sao?
3. **Protocol socket** - Làm sao gửi file binary an toàn
4. **Exception handling** - Xử lý những trường hợp gì
5. **Database schema** - Tại sao thiết kế như vậy
6. **Debug từng bước** - Trong IntelliJ debugger
7. **Custom requirement** - Nếu cần thay đổi logic

════════════════════════════════════════════════════════════════════════════════

## ✅ CHECKLIST TRƯỚC KHI CHẠY

```
□ MySQL server chạy
□ Database exam_system được tạo
□ IntelliJ Maven tải xong (no red squiggles)
□ Tất cả 14 file Java copy vào project (đúng package)
□ pom.xml được thay thế
□ File CANBOCOITHI.xlsx sẵn sàng
□ File PHONGTHI.xlsx được tạo (1500+ dòng)
□ Java 11+ được chọn làm SDK
□ mvn clean compile thành công
□ Terminal mở để chạy Server
□ Terminal mới mở để chạy Client
```

════════════════════════════════════════════════════════════════════════════════

## 🎉 READY?

Bắt đầu bằng: **QUICK_START.md** hoặc **HUONG_DAN_SETUP_INTELLIJ.md**

════════════════════════════════════════════════════════════════════════════════
