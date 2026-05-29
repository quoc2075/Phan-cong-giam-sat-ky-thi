════════════════════════════════════════════════════════════════════════════════
                           QUICK START (5 PHÚT)
════════════════════════════════════════════════════════════════════════════════

## BƯỚC 1: SETUP DATABASE (1 phút)

```bash
mysql -u root -p
(nhập password: root)
```

```sql
CREATE DATABASE IF NOT EXISTS exam_system;
USE exam_system;
```

Xong, đóng MySQL.

════════════════════════════════════════════════════════════════════════════════

## BƯỚC 2: SETUP INTELLIJ (2 phút)

1. File → Open → chọn folder ExamSystem
2. Chờ Maven tải xong
3. Terminal → `mvn clean compile`
4. Chờ BUILD SUCCESS

════════════════════════════════════════════════════════════════════════════════

## BƯỚC 3: CHUẨN BỊ FILE INPUT (1 phút)

Tạo PHONGTHI.xlsx với 1500+ dòng:

```
STT | Phòng | Địa điểm
1   | 101   | Đà Nẵng
2   | 102   | Đà Nẵng
...
1500| 1600  | Hà Nội
```

(Bạn có sẵn CANBOCOITHI.xlsx)

════════════════════════════════════════════════════════════════════════════════

## BƯỚC 4: CHẠY SERVER (1 phút)

IntelliJ → Mở src/main/java/com/exam/server/ExamServer.java
→ Click chuột phải → Run 'ExamServer.main()'

Xem output:
```
[SERVER] ✓ Server đang lắng nghe...
```

**KHÔNG ĐÓNG TERMINAL NÀY!**

════════════════════════════════════════════════════════════════════════════════

## BƯỚC 5: CHẠY CLIENT (2 phút)

Terminal mới → cmd/terminal bên ngoài

```bash
cd /path/to/ExamSystem
mvn exec:java -Dexec.mainClass="com.exam.client.ExamClient"
```

Nhập input:
```
Server host: localhost
Server port: 9999
Số phòng: 1000
Số cán bộ: 2500
File CANBOCOITHI.xlsx: (nhập đường dẫn hoặc default)
File PHONGTHI.xlsx: (nhập đường dẫn hoặc default)
```

Chờ xong ✓

════════════════════════════════════════════════════════════════════════════════

## KẾT QUẢ

```
output/ca_1/DANHSACHPHANCONG.xlsx
output/ca_1/DANHSACHGIAMSAT.xlsx
```

Mở file Excel xem kết quả!

════════════════════════════════════════════════════════════════════════════════

## CHẠY CA 2 (TUỲ CHỌN)

Terminal client, chạy lại:
```bash
mvn exec:java -Dexec.mainClass="com.exam.client.ExamClient"
```

Kết quả sẽ vào `output/ca_2/`

Server sẽ **tự động tránh giám thị ca 1** ✓

════════════════════════════════════════════════════════════════════════════════

## TROUBLESHOOT NHANH

| Lỗi | Giải pháp |
|-----|----------|
| "Connection refused" | Server chưa chạy ở bước 4 |
| "Cannot find file" | Kiểm tra đường dẫn file input |
| "BUILD FAIL" | `mvn clean install` rồi thử lại |
| "Unknown database" | Chạy MySQL create database ở bước 1 |
| "Address in use" | Thay port 9999 thành khác |

════════════════════════════════════════════════════════════════════════════════

## FILE ĐƯỢC GEN TỪ CLAUDE

Tất cả file Java đã tạo, bạn chỉ cần copy-paste vào project:

✓ pom.xml
✓ Invigilator.java
✓ ExamRoom.java
✓ Assignment.java
✓ HallMonitor.java
✓ DatabaseManager.java
✓ ExcelService.java
✓ AssignmentService.java
✓ ExamServer.java
✓ ExamClient.java

════════════════════════════════════════════════════════════════════════════════

## HƯỚNG DẪN CHI TIẾT

Xem file: HUONG_DAN_CHAY_CHUONG_TRINH.md

════════════════════════════════════════════════════════════════════════════════
