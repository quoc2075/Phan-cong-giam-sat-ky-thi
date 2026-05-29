# Phân công giám sát kỳ thi

Hệ thống **phân công giám thị coi thi** và **giám sát hành lang** cho nhiều ca thi liên tiếp. Client gửi file Excel qua TCP; server xử lý bằng thuật toán backtracking, lưu lịch sử vào MySQL và trả lại file kết quả.

**Repository:** [https://github.com/quoc2075/Phan-cong-giam-sat-ky-thi](https://github.com/quoc2075/Phan-cong-giam-sat-ky-thi)

## Tính năng

- Phân **2 giám thị / phòng** mỗi ca; mỗi cán bộ chỉ coi **một phòng** trong cùng ca.
- **Ca 1:** phân công ngẫu nhiên; **ca 2 trở đi:** backtracking — giám thị không trùng với **ca trước của cùng phòng**.
- Phân **giám sát hành lang** cho cán bộ còn lại (tối đa 5 phòng liên tiếp / người).
- Giao diện Swing (`ServerGUI`, `ClientGUI`), giao tiếp TCP cổng **9999**.
- Đọc/ghi Excel (Apache POI), lưu lịch sử ca thi trên MySQL.

## Công nghệ

| Thành phần | Công nghệ |
|------------|-----------|
| Ngôn ngữ | Java 11+ (Maven) |
| Giao diện | Java Swing |
| Mạng | TCP Socket |
| Cơ sở dữ liệu | MySQL 8 |
| Excel | Apache POI 5.2.3 |

## Cấu trúc dự án

```
ExamSystem/
├── pom.xml
├── THUAT_TOAN.md              # Tài liệu thuật toán chi tiết
└── src/main/java/com/exam/
    ├── client/    ClientGUI, ExamClient
    ├── server/    ServerGUI, ExamServer
    ├── service/   AssignmentService, ExcelService
    ├── db/        DatabaseManager
    ├── model/     Invigilator, ExamRoom, Assignment, ...
    └── docs/      Hướng dẫn setup & chạy (tiếng Việt)
```

## Yêu cầu

- JDK 11 trở lên
- Maven 3.6+
- MySQL (database `exam_system`)
- IntelliJ IDEA (khuyến nghị) hoặc IDE hỗ trợ Maven

## Cài đặt

### 1. Clone repository

```bash
git clone https://github.com/quoc2075/Phan-cong-giam-sat-ky-thi.git
cd Phan-cong-giam-sat-ky-thi/ExamSystem
```

### 2. Tạo database

```sql
CREATE DATABASE IF NOT EXISTS exam_system
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Chỉnh thông tin kết nối trong `src/main/java/com/exam/db/DatabaseManager.java` nếu cần:

```java
private static final String URL = "jdbc:mysql://localhost:3306/exam_system";
private static final String USER = "root";
private static final String PASSWORD = "";
```

### 3. Build

```bash
mvn clean compile
```

## Chạy chương trình

**Bước 1 — Server:** chạy `com.exam.server.ServerGUI` (main), bấm **Bật server** (mặc định port `9999`).

**Bước 2 — Client:** chạy `com.exam.client.ClientGUI` (main), nhập host/port, số phòng `n`, số cán bộ `m`, chọn file Excel đầu vào, gửi yêu cầu.

Trong IntelliJ: Run → chọn `ServerGUI` và `ClientGUI`.

Hoặc từ thư mục `ExamSystem`:

```bash
mvn exec:java -Dexec.mainClass="com.exam.server.ServerGUI"
mvn exec:java -Dexec.mainClass="com.exam.client.ClientGUI"
```

## File Excel

**Đầu vào (1 file, 2 sheet):**

| Sheet | Nội dung |
|-------|----------|
| 0 | Cán bộ: STT, Mã GV, Họ tên, Ngày sinh, Đơn vị |
| 1 | Phòng thi: STT, Mã phòng, Địa điểm |

**Đầu ra:**

- `DANHSACHPHANCONG.xlsx` — danh sách giám thị theo phòng
- `DANHSACHGIAMSAT.xlsx` — danh sách giám sát hành lang

Client lưu kết quả theo thư mục `output/ca_<số_ca>/`.

## Kiến trúc

```
ClientGUI → ExamClient ──TCP:9999──► ExamServer → AssignmentService
                                      │              ↓
                                      ├─ ExcelService
                                      └─ DatabaseManager → MySQL
```

Chi tiết giao thức socket, backtracking và giám sát hành lang: xem [ExamSystem/THUAT_TOAN.md](ExamSystem/THUAT_TOAN.md).

## Tài liệu thêm

Trong `ExamSystem/src/main/java/com/exam/docs/`:

- `QUICK_START.md` — chạy nhanh trong ~5 phút
- `HUONG_DAN_SETUP_INTELLIJ.md` — cài đặt IntelliJ
- `HUONG_DAN_CHAY_CHUONG_TRINH.md` — chạy và xử lý lỗi
- `FILE_SUMMARY.md` — tóm tắt từng module

## Xử lý lỗi thường gặp

| Lỗi | Gợi ý |
|-----|--------|
| Connection refused | Chưa bật server hoặc sai host/port |
| Unknown database | Tạo database `exam_system` |
| Address already in use | Đổi port hoặc tắt process đang chiếm cổng 9999 |
| BUILD FAIL | `mvn clean install` và reload Maven trong IDE |

## Tác giả

**quoc2075** — [GitHub](https://github.com/quoc2075)

## Giấy phép

Dự án phục vụ mục đích học tập / đồ án. Liên hệ tác giả trước khi sử dụng thương mại.
