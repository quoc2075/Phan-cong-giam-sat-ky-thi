════════════════════════════════════════════════════════════════════════════════
         HƯỚNG DẪN CHI TIẾT: CÀI ĐẶT VÀ CHẠY HỆ THỐNG EXAM ASSIGNMENT
════════════════════════════════════════════════════════════════════════════════

## BƯỚC 1: CẤU HÌNH INTELLIJ & DATABASE

### 1.1 Mở Project trong IntelliJ

1. File → Open → Chọn folder ExamSystem
2. Chọn "Trust Project" nếu được hỏi
3. Chờ Maven tải xong dependencies (khoảng 1-2 phút)
4. Xem Maven progress: View → Tool Windows → Maven (tab bên phải)

### 1.2 Kiểm tra Database

1. Mở MySQL Command Line Client (hoặc Terminal)
   ```
   mysql -u root -p
   (nhập password: root)
   ```

2. Tạo database
   ```sql
   CREATE DATABASE IF NOT EXISTS exam_system;
   USE exam_system;
   ```

3. Verify (optional)
   ```sql
   SHOW DATABASES;
   ```
   → Kết quả phải có `exam_system`

4. Nếu dùng tool Database trong IntelliJ:
   View → Tool Windows → Database
   → Click "+" → MySQL
   → Host: localhost, Port: 3306, User: root, Password: root
   → Test Connection → phải được "Connected" ✓

════════════════════════════════════════════════════════════════════════════════

## BƯỚC 2: CHUẨN BỊ FILE INPUT

### 2.1 File CANBOCOITHI.xlsx

Bạn đã có sẵn file này từ bài thực hành:
```
Danh_sach_can_bo_coi_thi.xlsx
```

Copy vào folder project để dễ truy cập:
```
ExamSystem/
  └── resources/
      └── CANBOCOITHI.xlsx
```

Hoặc dùng đường dẫn tuyệt đối khi chạy client.

### 2.2 File PHONGTHI.xlsx

Tạo file Excel với cấu trúc:
```
Cột A: STT      (1, 2, 3, ...)
Cột B: Phòng    (128, 151, C102, C103, ...)
Cột C: Địa điểm (Đà Nẵng, Huế, Hà Nội, ...)
```

**Ví dụ tối thiểu (100+ dòng, vì n >= 1000 là yêu cầu để test):**

| STT | Phòng | Địa điểm      |
|-----|-------|---------------|
| 1   | 101   | Đà Nẵng        |
| 2   | 102   | Đà Nẵng        |
| 3   | 103   | Đà Nẵng        |
| ... | ...   | ...           |
| 1500| 1600  | Hà Nội        |

**Cách tạo nhanh (Excel/Google Sheets):**
- Cột A: =ROW()-1
- Cột B: Gõ dạng "101" rồi drag fill
- Cột C: Chọn địa điểm ngẫu nhiên (Đà Nẵng, Huế, Hà Nội, TPHCM, ...)

**Save as:** PHONGTHI.xlsx

════════════════════════════════════════════════════════════════════════════════

## BƯỚC 3: COMPILE PROJECT

### 3.1 Build Maven

1. Mở Terminal IntelliJ
   ```
   View → Tool Windows → Terminal
   ```

2. Chạy lệnh:
   ```bash
   mvn clean install
   ```

3. Ngoài cùng, chúng ta chỉ cần compile, cũng có thể:
   ```bash
   mvn clean compile
   ```

4. Kết quả: phải có dòng
   ```
   [INFO] BUILD SUCCESS
   ```

### 3.2 Nếu lỗi

❌ "Cannot resolve symbol 'Workbook'"
→ Right-click pom.xml → Maven → Reload Projects

❌ "Java compiler error"
→ File → Project Structure → Project SDK → Chọn Java 11+

════════════════════════════════════════════════════════════════════════════════

## BƯỚC 4: CHẠY SERVER

### 4.1 Cách 1: Chạy từ IntelliJ

1. Mở file: src/main/java/com/exam/server/ExamServer.java

2. Click chuột phải lên tên class → Run 'ExamServer.main()'
   (hoặc Ctrl+Shift+F10)

3. Output in ra:
   ```
   ╔════════════════════════════════════════╗
   ║   EXAM INVIGILATOR ASSIGNMENT SERVER   ║
   ╚════════════════════════════════════════╝

   [SERVER] 1. Khởi tạo database...
   [DB] Database khởi tạo thành công.
   [SERVER] 2. Khởi động server trên cổng 9999...
   [SERVER] ✓ Server đang lắng nghe...
   ```

4. **KHÔNG ĐÓNG TERMINAL NÀY** – để server chạy liên tục

### 4.2 Cách 2: Build JAR và chạy (nâng cao)

```bash
mvn clean package
java -jar target/ExamSystem-1.0-SNAPSHOT.jar
```

### 4.3 Kiểm tra Server chạy

Mở cmd/terminal riêng, chạy:
```bash
netstat -an | findstr 9999    # Windows
lsof -i :9999                 # Mac/Linux
```

→ Phải thấy LISTENING trên port 9999

════════════════════════════════════════════════════════════════════════════════

## BƯỚC 5: CHẠY CLIENT

⚠️ **QUAN TRỌNG:** Server phải đang chạy (Bước 4) trước khi chạy client!

### 5.1 Mở terminal mới

1. View → Tool Windows → Terminal
   → Click "+" ở góc phải để mở terminal tab mới
   (hoặc mở cmd/terminal riêng)

2. Chạy client:
   ```bash
   mvn exec:java -Dexec.mainClass="com.exam.client.ExamClient"
   ```

### 5.2 Nhập input khi chạy

```
╔════════════════════════════════════════╗
║  EXAM INVIGILATOR ASSIGNMENT CLIENT    ║
╚════════════════════════════════════════╝

[INPUT] Nhập thông tin server:
  Server host (default: localhost): localhost
  Server port (default: 9999): 9999

[INPUT] Nhập số lượng:
  Số phòng (n >= 1000): 1000
  Số cán bộ (m > 2*n): 2500

[INPUT] Nhập đường dẫn file:
  File CANBOCOITHI.xlsx: CANBOCOITHI.xlsx
  File PHONGTHI.xlsx: PHONGTHI.xlsx
```

### 5.3 Output khi thành công

```
[VALIDATE] ✓ CANBOCOITHI.xlsx (...)
[VALIDATE] ✓ PHONGTHI.xlsx (...)

[CONNECT] Kết nối localhost:9999...
[CONNECT] ✓ Kết nối thành công

[REQUEST] Gửi request...
  ✓ n=1000, m=2500
  ✓ CANBOCOITHI.xlsx (...)
  ✓ PHONGTHI.xlsx (...)

[RESPONSE] ✓ Server phân công CA THI #1
[RESPONSE] Nhận DANHSACHPHANCONG.xlsx...
  ✓ Kích thước: ... bytes
[RESPONSE] Nhận DANHSACHGIAMSAT.xlsx...
  ✓ Kích thước: ... bytes

[SAVE] Lưu file kết quả...
  ✓ output/ca_1/DANHSACHPHANCONG.xlsx
  ✓ output/ca_1/DANHSACHGIAMSAT.xlsx

═══════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════
✓ HOÀN TẤT CA THI #1
═══════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════
```

════════════════════════════════════════════════════════════════════════════════

## BƯỚC 6: KIỂM TRA OUTPUT

### 6.1 File kết quả

Folder: `ExamSystem/output/ca_1/`

```
output/
├── ca_1/
│   ├── DANHSACHPHANCONG.xlsx      ← Danh sách phân công giám thị
│   └── DANHSACHGIAMSAT.xlsx       ← Danh sách giám sát hành lang
├── ca_2/                          ← (nếu chạy lần 2)
└── ...
```

### 6.2 Mở file Excel để kiểm tra

#### DANHSACHPHANCONG.xlsx

| STT | Mã GV  | Họ và Tên        | Giám Thị 1 | Giám Thị 2 | Phòng Thi |
|-----|--------|------------------|-----------|-----------|-----------|
| 1   | GV001  | Nguyễn Văn A     | X         |           | 101       |
| 2   | GV002  | Trần Thị B       |           | X         | 101       |
| 3   | GV003  | Phạm Văn C       | X         |           | 102       |
| ... | ...    | ...              | ...       | ...       | ...       |

#### DANHSACHGIAMSAT.xlsx

| STT | Mã GV  | Họ và Tên        | Phòng Thi Được Giám Sát |
|-----|--------|------------------|-------------------------|
| 1   | GV1001 | Lê Văn D         | Từ 101 đến 150          |
| 2   | GV1002 | Hoàng Thị E      | Từ 151 đến 200          |
| ... | ...    | ...              | ...                     |

════════════════════════════════════════════════════════════════════════════════

## BƯỚC 7: CHẠY CA THI TIẾP THEO (CA 2, 3, ...)

### 7.1 Server vẫn chạy, Client chạy lại

1. Terminal client, chạy lại:
   ```bash
   mvn exec:java -Dexec.mainClass="com.exam.client.ExamClient"
   ```

2. Nhập input tương tự (hoặc khác n, m)

3. Kết quả: tạo folder `output/ca_2/`

### 7.2 Kiểm tra Database

Server đã tự động lưu giám thị ca 1, nên ca 2 sẽ **tự động tránh giám thị ca 1**
(logic backtracking trong AssignmentService.java)

════════════════════════════════════════════════════════════════════════════════

## CÁC ĐIỂM LƯU Ý

### ✓ Thiết lập Default

Nếu bạn muốn **không nhập mỗi lần**, sửa code ExamClient.java:
```java
// Dòng: String host = sc.nextLine().trim();
// Sửa thành:
String host = "localhost";  // không cần nhập
```

### ✓ Thay đổi database

Nếu MySQL chạy trên host/port khác, sửa DatabaseManager.java:
```java
private static final String URL = "jdbc:mysql://YOUR_HOST:YOUR_PORT/exam_system...";
private static final String USER = "YOUR_USER";
private static final String PASSWORD = "YOUR_PASSWORD";
```

### ✓ Thay cổng socket

Nếu cổng 9999 bị chiếm, sửa cả Server và Client:
```java
// ExamServer.java
private static final int PORT = 8888;  // từ 9999 → 8888

// ExamClient.java
System.out.print("  Server port (default: 8888): ");
```

### ✗ Nếu "Address already in use"

Server chưa tắt lẫn. Chạy:
```bash
# Windows
netstat -ano | findstr 9999
taskkill /PID <PID> /F

# Mac/Linux
lsof -i :9999
kill -9 <PID>
```

════════════════════════════════════════════════════════════════════════════════

## FLOW ĐẦY ĐỦ (TÓNG TẮT)

```
┌─────────────────────────────────────────────────────────────────┐
│ TERMINAL 1: SERVER                  │ TERMINAL 2: CLIENT        │
├─────────────────────────────────────┼───────────────────────────┤
│ $ java ExamServer                   │                           │
│ ✓ Listening on :9999                │                           │
│                                     │                           │
│                                     │ $ java ExamClient         │
│                                     │ ? nhập n, m, file path    │
│                                     │ ✓ kết nối server          │
│ [ACCEPTconnection]                  │                           │
│ [READ] n=1000, m=2500               │                           │
│ [READ] CANBOCOITHI.xlsx             │                           │
│ [READ] PHONGTHI.xlsx                │                           │
│ [PARSE] ...                         │                           │
│ [VALIDATE] ...                      │                           │
│ [RANDOM] ...                        │                           │
│ [ASSIGN] Phân công (backtrack)      │                           │
│ [DB] Lưu database                   │                           │
│ [EXCEL] Tạo file                    │                           │
│ [SEND] Gửi file ...                 │                           │
│                                     │ [RECEIVE] File 1, 2       │
│                                     │ [SAVE] output/ca_1/       │
│                                     │ ✓ Hoàn tất ca 1           │
│                                     │                           │
│ Chờ lần sau...                      │ (Có thể chạy lại → ca 2)  │
└─────────────────────────────────────┴───────────────────────────┘
```

════════════════════════════════════════════════════════════════════════════════

## TROUBLESHOOTING

| Vấn đề | Nguyên nhân | Giải pháp |
|--------|-----------|----------|
| "Connection refused" | Server không chạy | Kiểm tra Terminal 1 có ExamServer |
| "Address already in use" | Cổng 9999 bị chiếm | Thay port hoặc kill process cũ |
| "Cannot find CANBOCOITHI.xlsx" | Đường dẫn sai | Dùng đường dẫn tuyệt đối |
| "Unknown database" | MySQL chưa tạo | `CREATE DATABASE exam_system` |
| "SQL exception" | Bảng chưa tạo | Server sẽ tự tạo khi khởi động |
| "Backtracking fail" | Không đủ giám thị | Tăng m (số cán bộ) |
| "No such file" trong Excel | File input lỗi | Kiểm tra cấu trúc Excel |

════════════════════════════════════════════════════════════════════════════════

## TIẾP THEO: CODE REVIEW

Sau khi chạy thành công, có thể hỏi tôi:
1. Logic backtracking ở AssignmentService.java
2. Protocol giao tiếp giữa Server/Client
3. Xử lý Exception edge cases
4. Tối ưu performance khi n rất lớn (vd: n=10000)

════════════════════════════════════════════════════════════════════════════════
