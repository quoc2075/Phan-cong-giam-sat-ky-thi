# Hệ Thống Phân Công Giám Thị (ExamSystem) — Tài liệu thuật toán

Tài liệu này mô tả toàn bộ kiến trúc dự án **ExamSystemV2** (Java 11+, Maven, Swing GUI, TCP socket, MySQL, Apache POI) và trình bày chi tiết các thuật toán xử lý nghiệp vụ.

---

## 1. Tổng quan hệ thống

### 1.1. Mục đích

Hệ thống hỗ trợ **phân công giám thị coi thi** và **giám sát hành lang** cho nhiều ca thi liên tiếp, với các ràng buộc:

- Mỗi phòng có **đúng 2 giám thị** trong một ca.
- Một cán bộ **không được coi hai phòng** trong cùng một ca.
- Giám thị của **ca hiện tại** không được trùng với giám thị **ca trước** của **cùng phòng** (tránh lặp liên ca).
- Phần cán bộ còn lại (sau khi chọn giám thị) được phân làm **giám sát hành lang**, mỗi người giám sát **tối đa 5 phòng liên tiếp** theo thứ tự danh sách phòng.

### 1.2. Kiến trúc Client–Server

```mermaid
flowchart LR
    subgraph Client
        CG[ClientGUI]
        EC[ExamClient]
        CG --> EC
    end
    subgraph Server
        SG[ServerGUI]
        ES[ExamServer]
        AS[AssignmentService]
        XL[ExcelService]
        DB[(MySQL)]
        SG --> ES
        ES --> XL
        ES --> AS
        AS --> DB
        ES --> DB
        ES --> XL
    end
    EC -->|TCP DataStream| ES
```

| Thành phần | Package | Vai trò |
|------------|---------|---------|
| `ClientGUI` | `com.exam.client` | Giao diện người dùng: chọn file Excel, nhập `n`, `m`, host/port, gửi yêu cầu, xem preview, lưu file kết quả |
| `ExamClient` | `com.exam.client` | Giao thức TCP: gửi/nhận dữ liệu nhị phân |
| `ServerGUI` | `com.exam.server` | Giao diện quản trị: bật/tắt server, xem log, thống kê ca thi |
| `ExamServer` | `com.exam.server` | Lắng nghe socket, điều phối pipeline xử lý |
| `AssignmentService` | `com.exam.service` | **Thuật toán phân công cốt lõi** |
| `ExcelService` | `com.exam.service` | Đọc/ghi file `.xlsx` |
| `DatabaseManager` | `com.exam.db` | Lưu lịch sử ca thi, tra cứu giám thị ca trước |
| Model | `com.exam.model` | `Invigilator`, `ExamRoom`, `Assignment`, `HallMonitor`, `AssignmentResult` |

### 1.3. Công nghệ

- **Giao tiếp:** TCP, `DataInputStream` / `DataOutputStream` (Java binary protocol).
- **Cổng mặc định:** `9999`.
- **Cơ sở dữ liệu:** MySQL `exam_system`, bảng `assignments`, `hall_monitors`.
- **File I/O:** Một file Excel đầu vào (2 sheet), hai file Excel đầu ra.

---

## 2. Mô hình dữ liệu

### 2.1. Đầu vào Excel (1 file, 2 sheet)

| Sheet | Cột (bỏ hàng header) | Model |
|-------|----------------------|-------|
| 0 – Cán bộ | STT, Mã GV, Họ tên, Ngày sinh, Đơn vị | `Invigilator` |
| 1 – Phòng thi | STT, Mã phòng, Địa điểm | `ExamRoom` |

Thuật toán đọc (`ExcelService.readInvigilators`, `readExamRooms`):

1. Mở workbook XSSF.
2. Bỏ qua **dòng đầu tiên** (header).
3. Bỏ qua dòng trống (`isRowEmpty`).
4. Bỏ dòng thiếu mã GV / họ tên (sheet 0) hoặc thiếu mã phòng (sheet 1).

### 2.2. Tham số người dùng

| Ký hiệu | Ý nghĩa |
|---------|---------|
| `n` | Số phòng thi được chọn cho ca này |
| `m` | Số cán bộ được chọn cho ca này |

**Ràng buộc bắt buộc:** `m ≥ 2n` (mỗi phòng 2 giám thị, mỗi người tối đa 1 phòng/ca).

Số giám sát hành lang tối đa: `m - 2n` (phần cán bộ không được gán làm giám thị).

### 2.3. Cơ sở dữ liệu

**Bảng `assignments`:** `(ca_thi, ma_phong)` unique — lưu cặp giám thị theo phòng.

**Bảng `hall_monitors`:** `(ca_thi, ma_gv)` unique — lưu khoảng phòng giám sát.

**Số ca thi:** `caThi = MAX(ca_thi) + 1` từ bảng `assignments` (nếu DB lỗi thì mặc định `1`).

---

## 3. Luồng xử lý end-to-end

### 3.1. Pipeline trên Server (`ExamServer.handleClient`)

```mermaid
sequenceDiagram
    participant C as Client
    participant S as ExamServer
    participant X as ExcelService
    participant A as AssignmentService
    participant D as DatabaseManager

    C->>S: n, m (2 int)
    C->>S: fileBytes (length + bytes)
    S->>X: readInvigilators + readExamRooms
    S->>S: Validate n, m
    S->>S: Chọn n phòng, m cán bộ
    S->>A: assign(invs, rooms)
    A->>D: getNextCaThi, getPreviousInvigilatorsForRoom
    S->>D: saveAssignments, saveHallMonitors
    S->>X: writeAssignmentFile, writeHallMonitorFile
    S->>C: ok, caThi, phancongBytes, giamsatBytes
```

**Các bước chi tiết:**

1. **Nhận** `n`, `m` và file Excel.
2. **Parse** thành `allInv`, `allRoom`.
3. **Validate:**
   - `n ≤ allRoom.size()`
   - `m ≤ allInv.size()`
   - `m ≥ 2n`
4. **Chọn tập con:**
   - Phòng: `rooms = allRoom[0 .. n-1]` (lấy **n phòng đầu** theo thứ tự trong file, **không shuffle**).
   - Cán bộ: `Collections.shuffle(allInv)` rồi lấy `m` người đầu — **ngẫu nhiên có kiểm soát**.
5. **Phân công:** `AssignmentService.assign(invs, rooms)`.
6. **Lưu DB** và **xuất Excel** vào `output/ca_{caThi}/`.
7. **Trả về client** hai file nhị phân.

### 3.2. Giao thức TCP

#### Client → Server

| Thứ tự | Kiểu | Nội dung |
|--------|------|----------|
| 1 | `int` | `n` |
| 2 | `int` | `m` |
| 3 | `int` | `len` — độ dài file |
| 4 | `byte[len]` | Nội dung file `.xlsx` |

#### Server → Client (thành công)

| Thứ tự | Kiểu | Nội dung |
|--------|------|----------|
| 1 | `boolean` | `true` |
| 2 | `int` | `caThi` |
| 3 | `int` + `byte[]` | File phân công |
| 4 | `int` + `byte[]` | File giám sát |

#### Server → Client (lỗi)

| Thứ tự | Kiểu | Nội dung |
|--------|------|----------|
| 1 | `boolean` | `false` |
| 2 | `UTF` | Thông báo lỗi |

Client báo tiến trình qua callback: 10% → 40% → 60% → 80% → 100%.

### 3.3. Server đa luồng

- Thread `server-accept`: vòng lặp `accept()`.
- Mỗi client: thread riêng `handleClient(socket)`.
- Không giới hạn hàng đợi — xử lý song song theo số kết nối.

---

## 4. Thuật toán phân công giám thị (cốt lõi)

**Lớp:** `AssignmentService`  
**Phương thức chính:** `assign(List<Invigilator> allInvigilators, List<ExamRoom> selectedRooms)`

### 4.1. Tổng quan thuật toán `assign`

```
INPUT:  allInvigilators (m người, đã shuffle), selectedRooms (n phòng)
OUTPUT: AssignmentResult(caThi, assignments, monitors)

1. IF m < 2n THEN THROW "Không đủ cán bộ"
2. caThi ← getNextCaThi()
3. assignments ← assignInvigilators(all, rooms, caThi)
4. monitors ← assignHallMonitors(all, assignments, rooms, caThi)
5. RETURN AssignmentResult(caThi, assignments, monitors)
```

Độ phức tạp tổng thể (ước lượng):

- `assignInvigilators`: **O(n × m)** — với mỗi phòng duyệt toàn bộ cán bộ.
- `assignHallMonitors`: **O(m + n)** — duyệt tuyến tính.
- Tra DB mỗi phòng: **O(n)** query (mỗi query O(1) với index `(ca_thi, ma_phong)`).

### 4.2. Thuật toán Greedy — `assignInvigilators`

**Loại:** Greedy (tham lam), **không đệ quy**, **không backtracking**.

**Ý tưởng:** Duyệt từng phòng theo thứ tự; với mỗi phòng, chọn 2 cán bộ đầu tiên trong danh sách ứng viên hợp lệ.

#### Ràng buộc (constraints)

Cho phòng `room` tại ca `caThi`:

| Ràng buộc | Ký hiệu trong code | Mô tả |
|-----------|-------------------|--------|
| C1 – Một người một phòng/ca | `usedThisCa` | Mã GV đã được gán ở phòng trước trong **cùng ca** thì bị loại |
| C2 – Không lặp ca trước | `banned` | Lấy từ DB: `ma_gv1`, `ma_gv2` của phòng đó ở ca `caThi - 1` |
| C3 – Đủ 2 người | `candidates.size() ≥ 2` | Nếu không đủ → `IllegalStateException` |

#### Pseudocode

```
usedThisCa ← ∅
prevCa ← caThi - 1
result ← []

FOR i = 0 TO rooms.size() - 1:
    room ← rooms[i]

    IF prevCa ≥ 1:
        banned ← DB.getPreviousInvigilatorsForRoom(room.maPhong, prevCa)
    ELSE:
        banned ← ∅

    candidates ← []
    FOR EACH inv IN all:
        IF inv.maGV ∉ usedThisCa AND inv.maGV ∉ banned:
            candidates.add(inv)

    IF |candidates| < 2:
        THROW "Không đủ giám thị hợp lệ"

    gv1 ← candidates[0]
    gv2 ← candidates[1]
    usedThisCa.add(gv1.maGV)
    usedThisCa.add(gv2.maGV)

    result.add(Assignment(i+1, caThi, room, gv1, gv2))

RETURN result
```

#### Tính chất thuật toán

| Thuộc tính | Giá trị |
|------------|---------|
| Deterministic? | **Không** hoàn toàn — phụ thuộc thứ tự sau `shuffle` và thứ tự phòng |
| Tối ưu toàn cục? | **Không** — greedy có thể fail sớm dù tồn tại phương án khác |
| Backtracking? | **Không** |
| Đảm bảo luôn thành công khi m ≥ 2n? | **Không** — vẫn có thể hết ứng viên do C1+C2 |

**Ví dụ minh họa C2:** Ca 1 phòng A có GV01, GV02. Ca 2 phòng A: GV01 và GV02 nằm trong `banned`, phải chọn từ các GV khác chưa dùng ca 2.

**Ví dụ minh họa C1:** Sau khi gán phòng 1, hai GV đó không thể xuất hiện ở phòng 2, 3, … trong cùng ca.

#### Sơ đồ quyết định cho một phòng

```mermaid
flowchart TD
    A[Bắt đầu phòng room_i] --> B[Lấy banned từ ca prevCa]
    B --> C[Lọc ứng viên: chưa usedThisCa và không banned]
    C --> D{|candidates| ≥ 2?}
    D -->|Không| E[Ném IllegalStateException]
    D -->|Có| F[Lấy candidates0 và candidates1]
    F --> G[Thêm vào usedThisCa]
    G --> H[Tạo Assignment]
    H --> I{i < n-1?}
    I -->|Có| A
    I -->|Không| J[Kết thúc]
```

### 4.3. Thuật toán phân giám sát hành lang — `assignHallMonitors`

**Hằng số:** `PHONG_PER_MONITOR = 5`

#### Bước 1 — Xác định tập giám sát

```
used ← { mã GV của tất cả giamThi1, giamThi2 trong assignments }
monitors ← allInvigilators \ used   (theo mã GV)
```

Nếu `monitors` rỗng → trả về danh sách rỗng.

#### Bước 2 — Chia khối phòng (chunking)

Duyệt `rooms` theo chỉ số `roomIdx`, gán lần lượt cho `monitors[monitorIdx]`:

```
stt ← 1
roomIdx ← 0
monitorIdx ← 0

WHILE roomIdx < totalRooms AND monitorIdx < monitors.size():
    from ← roomIdx
    to ← min(roomIdx + 5 - 1, totalRooms - 1)

  phongBatDau ← rooms[from].maPhong
  phongKetThuc ← rooms[to].maPhong

  result.add(HallMonitor(stt++, caThi, monitors[monitorIdx], phongBatDau, phongKetThuc))

  monitorIdx++
  roomIdx ← to + 1
```

**Ý nghĩa:** Mỗi giám sát phụ trách một **dải phòng liên tiếp** dài tối đa 5 phòng (phòng cuối có thể ít hơn 5 nếu hết danh sách).

#### Ví dụ

Giả sử `n = 12` phòng, `m - 2n = 3` giám sát:

| Giám sát | Phòng (theo thứ tự trong `rooms`) |
|----------|-----------------------------------|
| GS1 | Phòng 1 → 5 |
| GS2 | Phòng 6 → 10 |
| GS3 | Phòng 11 → 12 |

Nếu `n = 20` nhưng chỉ có `2` giám sát: người thứ hai nhận phòng 6–20 (chunk cuối gộp phần còn lại); **các phòng 11–20 không có giám sát riêng** — đây là hành vi thực tế của vòng `while` (giới hạn bởi số người giám sát, không phải số phòng).

#### Độ phức tạp

- Thời gian: **O(m + n)**
- Không gian: **O(m + n)** cho kết quả

---

## 5. Thuật toán chọn ngẫu nhiên (Server)

Trước khi gọi `AssignmentService.assign`:

```java
List<ExamRoom> rooms = new ArrayList<>(allRoom.subList(0, n));  // không shuffle
Collections.shuffle(allInv);
List<Invigilator> invs = new ArrayList<>(allInv.subList(0, m));
```

| Đối tượng | Cách chọn | Ghi chú |
|-----------|-----------|---------|
| Phòng | `n` phòng **đầu tiên** trong sheet 1 | Thứ tự cố định theo file Excel |
| Cán bộ | Shuffle toàn bộ rồi lấy `m` người đầu | Fisher–Yates qua `Collections.shuffle` |

**Hệ quả:** Tính ngẫu nhiên chủ yếu nằm ở **thứ tự cán bộ** khi greedy chọn `candidates[0]`, `candidates[1]`. Thứ tự phòng ảnh hưởng trực tiếp đến việc ai bị `usedThisCa` trước (greedy theo phòng).

---

## 6. Thuật toán tra cứu & lưu trữ (DatabaseManager)

### 6.1. `getNextCaThi`

```sql
SELECT COALESCE(MAX(ca_thi), 0) + 1 FROM assignments
```

Tăng số ca monotonic; ca mới không trùng ca cũ.

### 6.2. `getPreviousInvigilatorsForRoom(maPhong, prevCa)`

```sql
SELECT ma_gv1, ma_gv2 FROM assignments
WHERE ca_thi = ? AND ma_phong = ?
```

Trả về `Set<String>` tối đa 2 mã — phục vụ ràng buộc C2.

### 6.3. Lưu batch

- `saveAssignments` / `saveHallMonitors`: `PreparedStatement.addBatch()` + `executeBatch()` + `commit`.
- `ON DUPLICATE KEY UPDATE` — ghi đè nếu trùng `(ca_thi, ma_phong)` hoặc `(ca_thi, ma_gv)`.

---

## 7. Thuật toán xuất / nhập Excel

### 7.1. Đọc (`ExcelService`)

- Duyệt tuyến tính từng `Row` — **O(số dòng)** mỗi sheet.
- Chuẩn hóa cell: `str()`, `dateStr()` cho ngày sinh.

### 7.2. Ghi file phân công (`writeAssignmentFile`)

Mỗi `Assignment` tạo **2 dòng** Excel:

- Dòng 1: Giám thị 1 — cột "Giám Thị 1" = `"X"`.
- Dòng 2: Giám thị 2 — cột "Giám Thị 2" = `"X"`.

Cùng mã phòng, xen kẽ màu nền (`altStyle`).

### 7.3. Ghi file giám sát (`writeHallMonitorFile`)

Mỗi `HallMonitor` một dòng; cột phòng dùng `getRangeDisplay()`:

- Một phòng: `"Phòng 101"`
- Nhiều phòng: `"Từ phòng 101 đến phòng 105"`

### 7.4. Header văn bản hành chính (`writeStateHeader`)

Thuật toán bố cục cố định 6 dòng merge cell (logo trường, quốc hiệu, tiêu đề, ca thi + ngày) — không ảnh hưởng logic phân công.

---

## 8. Thuật toán phía Client (preview)

Sau khi nhận file từ server, `ClientGUI.populatePreview`:

1. Mở workbook từ `byte[]`.
2. Duyệt mọi dòng sheet 0.
3. **Lọc dòng dữ liệu:** cột STT (cột 0) phải khớp regex `^\d+$` — loại bỏ header nhà nước.
4. Đọc cột 1–5 (phân công) hoặc 1–3 (giám sát).
5. Suy vai trò: nếu cột GT1 = `"X"` → `"Giám Thị 1"`, ngược lại `"Giám Thị 2"`.

Độ phức tạp: **O(số dòng Excel)** cho mỗi file preview.

---

## 9. Sơ đồ ràng buộc tổng hợp

```mermaid
flowchart TB
    subgraph Input
        N[n phòng]
        M[m cán bộ]
        R[m ≥ 2n]
    end
    subgraph InvigilatorAssignment
        U[usedThisCa per ca]
        B[banned per room from prev ca]
        G[Greedy: 2 GV / phòng]
    end
    subgraph HallMonitor
        L[monitors = all - assigned]
        C[Chunk 5 phòng / người]
    end
    Input --> InvigilatorAssignment
    InvigilatorAssignment --> HallMonitor
```

---

## 10. Các trường hợp lỗi & thông báo

| Vị trí | Điều kiện | Thông báo / Hành vi |
|--------|-----------|---------------------|
| Client GUI | `m < 2n` | Cảnh báo trước khi gửi |
| Server | `n > số phòng` hoặc `m > số CB` hoặc `m < 2n` | `success=false`, UTF lỗi |
| `AssignmentService` | `m < 2n` | `IllegalArgumentException` |
| `assignInvigilators` | `< 2` ứng viên | `IllegalStateException` theo mã phòng |
| DB | Không kết nối được | `RuntimeException` khi init/lưu |
| Client | Mất kết nối | Exception trong `SwingWorker` |

---

## 11. Điểm mạnh & hạn chế thuật toán

### Điểm mạnh

- Đơn giản, dễ triển khai, chạy nhanh với quy mô điển hình (hàng trăm GV, hàng chục phòng).
- Ràng buộc **không trùng giám thị cùng ca** và **không lặp GV ở cùng phòng giữa hai ca liên tiếp** được enforce rõ ràng.
- Lịch sử lưu MySQL hỗ trợ nhiều ca thi liên tục.

### Hạn chế

1. **Greedy không backtrack:** Có thể fail dù tồn tại phương án hợp lệ nếu đổi thứ tự gán.
2. **Phòng không shuffle:** Luôn lấy `n` phòng đầu file — thiếu công bằng ngẫu nhiên cho phòng.
3. **Giám sát hành lang:** Nếu `m - 2n` nhỏ hơn số chunk cần thiết (`ceil(n/5)`), cuối danh sách phòng có thể **không được gán giám sát**.
4. **Không tối ưu cân bằng tải:** Không xét đơn vị, ngày sinh, số ca đã coi trong quá khứ (ngoài ca ngay trước cùng phòng).
5. **`getNextCaThi` chỉ đọc từ `assignments`:** Nếu chỉ có `hall_monitors` mà chưa có assignment, logic vẫn ổn vì mỗi ca đều tạo assignments.

---

## 12. Gợi ý cải tiến thuật toán (tham khảo)

| Hướng | Mô tả |
|-------|--------|
| Backtracking / CSP | Thử gán và quay lui khi hết ứng viên; đảm bảo tìm được nghiệm nếu có |
| Shuffle phòng | `Collections.shuffle(allRoom)` trước `subList(0, n)` |
| Hungarian / Maximum matching | Mô hình hóa gán 2 GV/phòng thành bài toán ghép cặp |
| Round-robin giám sát | Đảm bảo mọi phòng đều có giám sát khi đủ nhân sự |
| Heuristic scoring | Ưu tiên GV ít ca nhất, khác đơn vị với phòng, v.v. |

---

## 13. Cấu trúc thư mục mã nguồn

```
src/main/java/com/exam/
├── client/
│   ├── ClientGUI.java      # UI + preview + lưu file
│   └── ExamClient.java     # TCP client
├── server/
│   ├── ServerGUI.java      # UI server
│   └── ExamServer.java     # TCP server + pipeline
├── service/
│   ├── AssignmentService.java   # ★ Thuật toán phân công
│   └── ExcelService.java        # Đọc/ghi Excel
├── db/
│   └── DatabaseManager.java
└── model/
    ├── Invigilator.java
    ├── ExamRoom.java
    ├── Assignment.java
    ├── HallMonitor.java
    └── AssignmentResult.java
```

---

## 14. Tóm tắt một dòng

**ExamSystem** nhận file Excel 2 sheet và tham số `(n, m)`, chọn tập phòng/cán bộ, rồi dùng **greedy có ràng buộc lịch sử DB** để gán **2 giám thị/phòng** (không trùng người trong ca, không trùng GV ca trước cùng phòng), sau đó **chia khối 5 phòng** cho phần cán bộ còn lại làm giám sát hành lang, lưu MySQL và xuất hai file Excel chuẩn hành chính.

---

*Tài liệu được sinh từ mã nguồn dự án ExamSystemV2 — phiên bản phân tích: 2026.*
