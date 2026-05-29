════════════════════════════════════════════════════════════════════════════════
                      TÓMSẮT CÁC FILE JAVA TRONG PROJECT
════════════════════════════════════════════════════════════════════════════════

## PROJECT STRUCTURE

```
ExamSystem/
│
├── pom.xml                                   ← Maven dependencies config
│
├── src/main/java/com/exam/
│   ├── model/
│   │   ├── Invigilator.java                 ← Model cán bộ coi thi
│   │   ├── ExamRoom.java                    ← Model phòng thi
│   │   ├── Assignment.java                  ← Model phân công 1 phòng
│   │   └── HallMonitor.java                 ← Model giám sát hành lang
│   │
│   ├── db/
│   │   └── DatabaseManager.java             ← Kết nối & thao tác MySQL
│   │
│   ├── service/
│   │   ├── ExcelService.java                ← Đọc/ghi file Excel
│   │   └── AssignmentService.java           ← Logic phân công (CORE)
│   │
│   ├── server/
│   │   └── ExamServer.java                  ← Server TCP socket
│   │
│   └── client/
│       └── ExamClient.java                  ← Client TCP socket
│
├── src/main/resources/                      ← Chứa file input (tuỳ chọn)
│   ├── CANBOCOITHI.xlsx
│   └── PHONGTHI.xlsx
│
└── output/
    ├── ca_1/
    │   ├── DANHSACHPHANCONG.xlsx            ← Output ca 1
    │   └── DANHSACHGIAMSAT.xlsx
    ├── ca_2/
    │   ├── DANHSACHPHANCONG.xlsx            ← Output ca 2
    │   └── DANHSACHGIAMSAT.xlsx
    └── ...
```

════════════════════════════════════════════════════════════════════════════════

## MÔ PHỎNG LUỒNG HOẠT ĐỘNG

```
CLIENT (máy A)                         SERVER (máy B)
   │                                      │
   │─────── 1. TCP kết nối ─────────>│   │
   │                                 │   │
   │─────── 2. Gửi n, m ─────────>   │   │
   │─────── 3. Gửi file 1 ─────────> │   │
   │─────── 4. Gửi file 2 ─────────> │   │
   │                                 │   │
   │                            5. Parse files
   │                            6. Validate input
   │                            7. Random n phòng, m cán bộ
   │                            8. Phân công (backtrack)
   │                            9. Lưu DB
   │                           10. Xuất 2 file Excel
   │                                 │
   │<─────── 11. Gửi file 1 ──────── │
   │<─────── 12. Gửi file 2 ──────── │
   │                                 │
   13. Lưu file locally (output/ca_1/)
```

════════════════════════════════════════════════════════════════════════════════

## CHI TIẾT CÁC FILE

### 1. MODEL CLASSES (com.exam.model)

#### Invigilator.java
```
- Đại diện 1 cán bộ coi thi
- Field: stt, maGV, hoTen, ngaySinh, donVi
- Getter/Setter tiêu chuẩn
```

#### ExamRoom.java
```
- Đại diện 1 phòng thi
- Field: stt, maPhong (vd: "128", "C102"), diaDiem
- Getter/Setter
```

#### Assignment.java
```
- Kết quả phân công 1 phòng
- Field: stt, caThi, phong (ExamRoom), giamThi1, giamThi2 (Invigilator)
- Lưu vào DB sau khi phân công xong
```

#### HallMonitor.java
```
- Cán bộ giám sát hành lang
- Field: stt, caThi, canBo (Invigilator), phongTuDen (String)
- Lưu vào DB sau khi tính giám sát
```

════════════════════════════════════════════════════════════════════════════════

### 2. DATABASE LAYER (com.exam.db)

#### DatabaseManager.java
```
Chức năng:
  ✓ getConnection()                 → Kết nối MySQL
  ✓ initDatabase()                  → Tạo bảng (nếu chưa có)
  ✓ getNextCaThi()                  → Lấy số ca hiện tại
  ✓ getPreviousInvigilatorsForRoom()→ Query giám thị ca trước
  ✓ saveAssignments()               → Lưu phân công vào DB
  ✓ saveHallMonitors()              → Lưu giám sát vào DB

Database Schema:
  Table assignments
  ├─ ca_thi (INT)
  ├─ ma_phong (VARCHAR)
  ├─ ma_gv1, ho_ten_gv1
  ├─ ma_gv2, ho_ten_gv2
  └─ (unique key: ca_thi + ma_phong)

  Table hall_monitors
  ├─ ca_thi (INT)
  ├─ ma_gv (VARCHAR)
  ├─ ho_ten (VARCHAR)
  └─ phong_tu_den (VARCHAR)
```

════════════════════════════════════════════════════════════════════════════════

### 3. BUSINESS LOGIC (com.exam.service)

#### AssignmentService.java ⭐⭐⭐ (CÓ LOGIC PHỨC TẠP)
```
Chức năng chính:
  ✓ assignInvigilators()  → Phân công giám thị cho 1 ca
    - Kiểm tra điều kiện (m >= 2n)
    - Ca 1: Random đơn giản
    - Ca > 1: Backtracking (tránh ca trước)

  ✓ backtrack()           → Hàm đệ quy backtracking
    - Duyệt từng phòng
    - Thử gán 2 giám thị chưa dùng
    - Tránh giám thị trong ca (ca-1)
    - Nếu không tìm được → backtrack

  ✓ createHallMonitors()  → Tạo danh sách giám sát
    - Lấy giám thị chưa dùng
    - Chia đều khoảng phòng

Logic phân công CA 1:
  Input: m cán bộ, n phòng
  1. Random danh sách cán bộ
  2. Gán 2 cán bộ đầu tiên cho phòng 1
  3. Gán 2 cán bộ tiếp cho phòng 2, ...
  Output: n Assignment objects

Logic phân công CA > 1 (BACKTRACKING):
  Input: m cán bộ, n phòng, (lịch sử ca trước từ DB)
  
  Ràng buộc:
    - Mỗi phòng cần 2 giám thị khác nhau
    - Giám thị không được trùng với ca trước của phòng đó
    - Giám thị không được được dùng 2 lần trong cùng ca
  
  Thuật toán:
    backtrack(roomIdx = 0):
      if roomIdx == n: return true  (hoàn tất)
      
      for i = 0 to m-1:
        if used[i]: continue
        if inPreviousRoom(i): continue  (tránh ca trước)
        
        for j = i+1 to m-1:
          if used[j]: continue
          if inPreviousRoom(j): continue
          
          used[i] = true
          used[j] = true
          assignment[roomIdx] = (i, j)
          
          if backtrack(roomIdx+1):
            return true
          
          used[i] = false
          used[j] = false
      
      return false

Nếu không tìm được phân công: ❌ Báo lỗi

Output: n Assignment objects
```

#### ExcelService.java
```
Chức năng:
  ✓ readInvigilators()     → Đọc CANBOCOITHI.xlsx → List<Invigilator>
  ✓ readExamRooms()        → Đọc PHONGTHI.xlsx → List<ExamRoom>
  ✓ writeAssignmentFile()  → Xuất DANHSACHPHANCONG.xlsx
  ✓ writeHallMonitorFile() → Xuất DANHSACHGIAMSAT.xlsx
  ✓ saveToFile()           → Lưu byte[] ra đĩa

Định dạng Excel input:
  CANBOCOITHI.xlsx:
    Col A: TT
    Col B: Mã GV
    Col C: Họ Tên
    Col D: Ngày sinh
    Col E: Đơn vị

  PHONGTHI.xlsx:
    Col A: STT
    Col B: Phòng (vd: "128", "C102")
    Col C: Địa điểm

Định dạng Excel output:
  DANHSACHPHANCONG.xlsx:
    STT | Mã GV | Họ Tên | Giám Thị 1 | Giám Thị 2 | Phòng Thi
    (2 dòng / phòng: dòng 1 = GT1, dòng 2 = GT2)

  DANHSACHGIAMSAT.xlsx:
    STT | Mã GV | Họ Tên | Phòng thi được giám sát (vd: Từ 101 đến 150)
```

════════════════════════════════════════════════════════════════════════════════

### 4. NETWORK (Server/Client)

#### ExamServer.java (Máy B)
```
Port: 9999 (có thể thay đổi)

Luồng chính:
  1. initDatabase()                    → Tạo bảng MySQL
  2. Tạo ServerSocket lắng nghe
  3. Accept client kết nối
  4. Xử lý trong ClientHandler thread:
     - Đọc n, m từ stream
     - Đọc 2 file Excel từ stream
     - Validate input
     - Random n phòng, m cán bộ
     - Gọi AssignmentService.assignInvigilators()
     - Gửi response:
       * boolean success
       * int caThi
       * byte[] phancongBytes
       * byte[] giamsatBytes
     - Lưu bản sao vào output/ca_X/

Protocol (bytes):
  Request:
    [int: n] [int: m]
    [int: size1] [byte[]: CANBOCOITHI.xlsx]
    [int: size2] [byte[]: PHONGTHI.xlsx]
  
  Response:
    [boolean: success]
    [int: caThi]
    [int: size1] [byte[]: DANHSACHPHANCONG.xlsx]
    [int: size2] [byte[]: DANHSACHGIAMSAT.xlsx]
```

#### ExamClient.java (Máy A)
```
Luồng chính:
  1. Nhập thông tin kết nối (host, port)
  2. Nhập n, m
  3. Nhập đường dẫn 2 file input
  4. Validate file tồn tại
  5. Kết nối server (host:port)
  6. Gửi request:
     - writeInt(n)
     - writeInt(m)
     - sendFileToServer(canBoBytes)
     - sendFileToServer(phongThiBytes)
  7. Đọc response:
     - readBoolean() → success
     - readInt() → caThi
     - readFileFromServer() → phancongBytes
     - readFileFromServer() → giamsatBytes
  8. Lưu file vào output/ca_X/
  9. In thông báo hoàn tất

Yêu cầu input:
  - Host (default: localhost)
  - Port (default: 9999)
  - n (>= 1000, số phòng)
  - m (>= 2*n, số cán bộ)
  - Đường dẫn CANBOCOITHI.xlsx
  - Đường dẫn PHONGTHI.xlsx
```

════════════════════════════════════════════════════════════════════════════════

## KÍCH THƯỚC FILE & HIỆU SUẤT

### Ước tính:

```
Input file size:
  CANBOCOITHI.xlsx: ~500KB (3284 cán bộ)
  PHONGTHI.xlsx: ~100KB (1000+ phòng)

Processing time (n=1000, m=2500):
  - Parse: ~100ms
  - Validate: ~1ms
  - Random: ~10ms
  - Assign (backtrack): ~500ms - 2s (tùy độ phức tạp)
  - DB save: ~200ms
  - Excel write: ~300ms
  - Total: ~1-3 giây per request

Output file size:
  DANHSACHPHANCONG.xlsx: ~200KB (2000 dòng = 1000 phòng × 2)
  DANHSACHGIAMSAT.xlsx: ~50KB (200+ cán bộ giám sát)
```

### Bottleneck:
  - ⚠️ Backtracking có thể chậm nếu:
    * n rất lớn (>5000)
    * m chỉ vừa đủ (m ≈ 2*n)
  - ✓ Giải pháp: Tối ưu backtracking hoặc greedy algorithm (tùy yêu cầu)

════════════════════════════════════════════════════════════════════════════════

## DEPENDENCY (pom.xml)

```
poi-ooxml 5.2.3           → Đọc/ghi Excel XLSX
mysql-connector-java 8.0.33 → JDBC driver cho MySQL
```

════════════════════════════════════════════════════════════════════════════════

## ĐIỂM QUAN TRỌNG - EDGE CASES XỬ LÝ

### ✓ Kiểm tra nhập

```
❌ n < 1000             → Reject
❌ m < 2*n              → Reject
❌ n > số phòng có sẵn   → Reject
❌ m > số cán bộ có sẵn  → Reject
✓ Tất cả hợp lệ        → Tiếp tục
```

### ✓ Phân công

```
Ca 1:
  Random đơn giản ✓

Ca > 1:
  ❌ Không tìm được phân công → Báo lỗi
  (điều này hiếm, vì logic backtracking thường luôn tìm được)

✓ Tìm được → Lưu DB
```

### ✓ Giám sát

```
Số giám sát = m - 2*n

Nếu = 0:   Danh sách giám sát rỗng (OK)
Nếu > 0:   Chia đều khoảng phòng (OK)
```

════════════════════════════════════════════════════════════════════════════════

## CÓ THỂ HỎI TÔI TRONG BƯỚC KẾ TIẾP

1. Logic backtracking của AssignmentService.java
2. Cách tối ưu nếu n rất lớn (vd: n=10000)
3. Xử lý lỗi socket & retry logic
4. Làm sao gửi file binary an toàn qua socket
5. Cách debug từng bước trong IntelliJ

════════════════════════════════════════════════════════════════════════════════
