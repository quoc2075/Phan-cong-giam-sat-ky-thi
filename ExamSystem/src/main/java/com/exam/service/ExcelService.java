package com.exam.service;

import com.exam.model.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class ExcelService {

    // ══════════════════════════════════════════════════════════════════════
    // ĐỌC FILE INPUT (1 file, 2 sheet)
    // ══════════════════════════════════════════════════════════════════════

    /** Đọc sheet 0 → danh sách cán bộ */
    public List<Invigilator> readInvigilators(byte[] fileBytes) throws IOException {
        List<Invigilator> list = new ArrayList<>();
        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(fileBytes))) {
            Sheet sheet = wb.getSheetAt(0);
            int stt = 0;
            boolean firstRow = true;
            for (Row row : sheet) {
                if (firstRow) { firstRow = false; continue; }
                if (isRowEmpty(row)) continue;
                String maGV    = str(row.getCell(1));
                String hoTen   = str(row.getCell(2));
                String ngaySinh = dateStr(row.getCell(3));
                String donVi   = str(row.getCell(4));
                if (maGV.isEmpty() || hoTen.isEmpty()) continue;
                list.add(new Invigilator(++stt, maGV, hoTen, ngaySinh, donVi));
            }
        }
        return list;
    }

    /** Đọc sheet 1 → danh sách phòng thi */
    public List<ExamRoom> readExamRooms(byte[] fileBytes) throws IOException {
        List<ExamRoom> list = new ArrayList<>();
        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(fileBytes))) {
            Sheet sheet = wb.getSheetAt(1);
            int stt = 0;
            boolean firstRow = true;
            for (Row row : sheet) {
                if (firstRow) { firstRow = false; continue; }
                if (isRowEmpty(row)) continue;
                String maPhong = str(row.getCell(1));
                String diaDiem = str(row.getCell(2));
                if (maPhong.isEmpty()) continue;
                list.add(new ExamRoom(++stt, maPhong, diaDiem));
            }
        }
        return list;
    }

    // ══════════════════════════════════════════════════════════════════════
    // XUẤT FILE PHÂN CÔNG
    // ══════════════════════════════════════════════════════════════════════

    /**
     * DANHSACHPHANCONG.xlsx
     *
     * Header:
     *   Row 1: TRƯỜNG ĐẠI HỌC BÁCH KHOA ĐÀ NẴNG  |  CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM
     *   Row 2: PHÒNG ĐÀO TẠO                       |  Độc lập - Tự do - Hạnh phúc
     *   Row 3: (trống)
     *   Row 4: DANH SÁCH PHÂN CÔNG GIÁM THỊ CÔI THI (căn giữa, to, đậm)
     *   Row 5: Ca thi: X – Ngày ...
     *   Row 6: header bảng
     *   Row 7+: data
     */
    public byte[] writeAssignmentFile(List<Assignment> assignments, int caThi)
            throws IOException {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Phân Công Giám Thị");
            sheet.setColumnWidth(0, 1500);   // STT
            sheet.setColumnWidth(1, 4500);   // Mã GV
            sheet.setColumnWidth(2, 8000);   // Họ Tên
            sheet.setColumnWidth(3, 3000);   // GT1
            sheet.setColumnWidth(4, 3000);   // GT2
            sheet.setColumnWidth(5, 3500);   // Phòng

            int rowNum = 0;

            // ── Header nhà nước ──────────────────────────────────────────
            rowNum = writeStateHeader(wb, sheet, rowNum,
                    "DANH SÁCH PHÂN CÔNG GIÁM THỊ COI THI", caThi);

            // ── Header bảng ──────────────────────────────────────────────
            Row hdr = sheet.createRow(rowNum++);
            hdr.setHeightInPoints(22);
            String[] cols = {"STT", "Mã GV", "Họ và Tên", "Giám Thị 1", "Giám Thị 2", "Phòng Thi"};
            XSSFCellStyle tableHeader = makeTableHeader(wb);
            for (int c = 0; c < cols.length; c++) {
                Cell cell = hdr.createCell(c);
                cell.setCellValue(cols[c]);
                cell.setCellStyle(tableHeader);
            }

            // ── Data ─────────────────────────────────────────────────────
            XSSFCellStyle dataStyle = makeDataStyle(wb, false);
            XSSFCellStyle xStyle    = makeXStyle(wb);
            XSSFCellStyle altStyle  = makeDataStyle(wb, true);

            int stt = 1;
            for (int i = 0; i < assignments.size(); i++) {
                Assignment a = assignments.get(i);
                boolean alt = (i % 2 == 1);

                // Dòng Giám thị 1
                Row r1 = sheet.createRow(rowNum++);
                r1.setHeightInPoints(18);
                setCell(r1, 0, String.valueOf(stt++), alt ? altStyle : dataStyle);
                setCell(r1, 1, a.getGiamThi1().getMaGV(), alt ? altStyle : dataStyle);
                setCell(r1, 2, a.getGiamThi1().getHoTen(), alt ? altStyle : dataStyle);
                setCell(r1, 3, "X", xStyle);
                setCell(r1, 4, "",  alt ? altStyle : dataStyle);
                setCell(r1, 5, a.getPhong().getMaPhong(), alt ? altStyle : dataStyle);

                // Dòng Giám thị 2
                Row r2 = sheet.createRow(rowNum++);
                r2.setHeightInPoints(18);
                setCell(r2, 0, String.valueOf(stt++), alt ? altStyle : dataStyle);
                setCell(r2, 1, a.getGiamThi2().getMaGV(), alt ? altStyle : dataStyle);
                setCell(r2, 2, a.getGiamThi2().getHoTen(), alt ? altStyle : dataStyle);
                setCell(r2, 3, "",  alt ? altStyle : dataStyle);
                setCell(r2, 4, "X", xStyle);
                setCell(r2, 5, a.getPhong().getMaPhong(), alt ? altStyle : dataStyle);
            }

            // ── Ký tên ───────────────────────────────────────────────────
            rowNum = writeSignature(wb, sheet, rowNum);

            return toBytes(wb);
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // XUẤT FILE GIÁM SÁT
    // ══════════════════════════════════════════════════════════════════════

    public byte[] writeHallMonitorFile(List<HallMonitor> monitors, int caThi)
            throws IOException {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Giám Sát Hành Lang");
            sheet.setColumnWidth(0, 1500);
            sheet.setColumnWidth(1, 4500);
            sheet.setColumnWidth(2, 8000);
            sheet.setColumnWidth(3, 9000);

            int rowNum = 0;

            rowNum = writeStateHeader(wb, sheet, rowNum,
                    "DANH SÁCH CÁN BỘ GIÁM SÁT HÀNH LANG", caThi);

            // Header bảng
            Row hdr = sheet.createRow(rowNum++);
            hdr.setHeightInPoints(22);
            String[] cols = {"STT", "Mã GV", "Họ và Tên", "Phòng Thi Được Giám Sát"};
            XSSFCellStyle tableHeader = makeTableHeader(wb);
            for (int c = 0; c < cols.length; c++) {
                Cell cell = hdr.createCell(c);
                cell.setCellValue(cols[c]);
                cell.setCellStyle(tableHeader);
            }

            XSSFCellStyle dataStyle = makeDataStyle(wb, false);
            XSSFCellStyle altStyle  = makeDataStyle(wb, true);

            for (int i = 0; i < monitors.size(); i++) {
                HallMonitor hm = monitors.get(i);
                boolean alt = (i % 2 == 1);
                Row row = sheet.createRow(rowNum++);
                row.setHeightInPoints(18);
                XSSFCellStyle st = alt ? altStyle : dataStyle;
                setCell(row, 0, String.valueOf(hm.getStt()), st);
                setCell(row, 1, hm.getCanBo().getMaGV(), st);
                setCell(row, 2, hm.getCanBo().getHoTen(), st);
                setCell(row, 3, hm.getRangeDisplay(), st);
            }

            writeSignature(wb, sheet, rowNum);
            return toBytes(wb);
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // HELPER – State Header (CHXHCNVN)
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Vẽ header nhà nước (6 dòng), trả về rowNum sau header.
     *
     * Layout (merge A–F):
     *   Row 0: [TRƯỜNG ĐH BÁCH KHOA] (trái)  |  [CỘNG HÒA…] (phải)
     *   Row 1: [PHÒNG ĐÀO TẠO]       (trái)  |  [Độc lập…]  (phải)
     *   Row 2: (trống)
     *   Row 3: TIÊU ĐỀ VĂN BẢN (giữa, in hoa, đậm to)
     *   Row 4: Ca thi số: X – Ngày …
     *   Row 5: (trống, kẻ ngăn cách)
     */
    private int writeStateHeader(XSSFWorkbook wb, XSSFSheet sheet,
                                 int startRow, String title, int caThi) {
        int r = startRow;
        int TOTAL_COLS = 6;

        // Row 0: tổ chức trái | nhà nước phải
        Row row0 = sheet.createRow(r++);
        row0.setHeightInPoints(20);
        Cell orgLeft = row0.createCell(0);
        orgLeft.setCellValue("TRƯỜNG ĐẠI HỌC BÁCH KHOA ĐÀ NẴNG");
        orgLeft.setCellStyle(makeOrgStyle(wb, false));
        sheet.addMergedRegion(new CellRangeAddress(r - 1, r - 1, 0, 2));

        Cell stateRight = row0.createCell(3);
        stateRight.setCellValue("CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM");
        stateRight.setCellStyle(makeOrgStyle(wb, true));
        sheet.addMergedRegion(new CellRangeAddress(r - 1, r - 1, 3, TOTAL_COLS - 1));

        // Row 1: phòng ban trái | motto phải
        Row row1 = sheet.createRow(r++);
        row1.setHeightInPoints(18);
        Cell deptLeft = row1.createCell(0);
        deptLeft.setCellValue("PHÒNG ĐÀO TẠO");
        deptLeft.setCellStyle(makeSubOrgStyle(wb, false));
        sheet.addMergedRegion(new CellRangeAddress(r - 1, r - 1, 0, 2));

        Cell mottoRight = row1.createCell(3);
        mottoRight.setCellValue("Độc lập - Tự do - Hạnh phúc");
        mottoRight.setCellStyle(makeMottoStyle(wb));
        sheet.addMergedRegion(new CellRangeAddress(r - 1, r - 1, 3, TOTAL_COLS - 1));

        // Row 2: gạch dưới motto
        Row row2 = sheet.createRow(r++);
        row2.setHeightInPoints(10);
        Cell divider = row2.createCell(3);
        divider.setCellValue("────────────────────");
        divider.setCellStyle(makeDividerStyle(wb));
        sheet.addMergedRegion(new CellRangeAddress(r - 1, r - 1, 3, TOTAL_COLS - 1));

        // Row 3: Tiêu đề chính
        Row row3 = sheet.createRow(r++);
        row3.setHeightInPoints(30);
        Cell titleCell = row3.createCell(0);
        titleCell.setCellValue(title);
        titleCell.setCellStyle(makeTitleStyle(wb));
        sheet.addMergedRegion(new CellRangeAddress(r - 1, r - 1, 0, TOTAL_COLS - 1));

        // Row 4: Ca thi + ngày
        Row row4 = sheet.createRow(r++);
        row4.setHeightInPoints(18);
        Cell caCell = row4.createCell(0);
        String today = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
        caCell.setCellValue("Ca thi số: " + caThi + "          Đà Nẵng, ngày " + today);
        caCell.setCellStyle(makeSubTitleStyle(wb));
        sheet.addMergedRegion(new CellRangeAddress(r - 1, r - 1, 0, TOTAL_COLS - 1));

        // Row 5: spacer
        sheet.createRow(r++).setHeightInPoints(8);

        return r;
    }

    // ── Ký tên cuối trang ────────────────────────────────────────────────
    private int writeSignature(XSSFWorkbook wb, XSSFSheet sheet, int rowNum) {
        rowNum++; // spacer
        Row sigRow = sheet.createRow(rowNum++);
        sigRow.setHeightInPoints(18);
        XSSFCellStyle sigStyle = wb.createCellStyle();
        XSSFFont sigFont = wb.createFont();
        sigFont.setBold(true);
        sigFont.setFontName("Times New Roman");
        sigFont.setFontHeightInPoints((short) 12);
        sigStyle.setFont(sigFont);
        sigStyle.setAlignment(HorizontalAlignment.RIGHT);

        Cell c1 = sigRow.createCell(3);
        c1.setCellValue("TRƯỞNG PHÒNG ĐÀO TẠO");
        c1.setCellStyle(sigStyle);
        sheet.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 3, 5));

        // Dòng "Ký tên"
        Row noteRow = sheet.createRow(rowNum++);
        noteRow.setHeightInPoints(14);
        XSSFCellStyle noteStyle = wb.createCellStyle();
        XSSFFont noteFont = wb.createFont();
        noteFont.setItalic(true);
        noteFont.setFontName("Times New Roman");
        noteFont.setFontHeightInPoints((short) 11);
        noteStyle.setFont(noteFont);
        noteStyle.setAlignment(HorizontalAlignment.RIGHT);
        Cell c2 = noteRow.createCell(3);
        c2.setCellValue("(Ký tên và đóng dấu)");
        c2.setCellStyle(noteStyle);
        sheet.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 3, 5));

        // 3 dòng trống ký tên
        for (int i = 0; i < 3; i++) sheet.createRow(rowNum++).setHeightInPoints(18);

        return rowNum;
    }

    // ══════════════════════════════════════════════════════════════════════
    // STYLE FACTORY
    // ══════════════════════════════════════════════════════════════════════

    /** "CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM" / "TRƯỜNG ĐH BÁCH KHOA" */
    private XSSFCellStyle makeOrgStyle(XSSFWorkbook wb, boolean alignRight) {
        XSSFCellStyle s = wb.createCellStyle();
        XSSFFont f = wb.createFont();
        f.setBold(true);
        f.setFontName("Times New Roman");
        f.setFontHeightInPoints((short) 12);
        s.setFont(f);
        s.setAlignment(alignRight ? HorizontalAlignment.CENTER : HorizontalAlignment.CENTER);
        return s;
    }

    private XSSFCellStyle makeSubOrgStyle(XSSFWorkbook wb, boolean alignRight) {
        XSSFCellStyle s = wb.createCellStyle();
        XSSFFont f = wb.createFont();
        f.setFontName("Times New Roman");
        f.setFontHeightInPoints((short) 11);
        s.setFont(f);
        s.setAlignment(HorizontalAlignment.CENTER);
        return s;
    }

    /** "Độc lập - Tự do - Hạnh phúc" */
    private XSSFCellStyle makeMottoStyle(XSSFWorkbook wb) {
        XSSFCellStyle s = wb.createCellStyle();
        XSSFFont f = wb.createFont();
        f.setBold(true);
        f.setItalic(true);
        f.setFontName("Times New Roman");
        f.setFontHeightInPoints((short) 13);
        s.setFont(f);
        s.setAlignment(HorizontalAlignment.CENTER);
        return s;
    }

    private XSSFCellStyle makeDividerStyle(XSSFWorkbook wb) {
        XSSFCellStyle s = wb.createCellStyle();
        s.setAlignment(HorizontalAlignment.CENTER);
        return s;
    }

    /** Tiêu đề chính (to, đậm, gạch chân, chính giữa) */
    private XSSFCellStyle makeTitleStyle(XSSFWorkbook wb) {
        XSSFCellStyle s = wb.createCellStyle();
        XSSFFont f = wb.createFont();
        f.setBold(true);
        f.setUnderline(FontUnderline.SINGLE);
        f.setFontName("Times New Roman");
        f.setFontHeightInPoints((short) 16);
        s.setFont(f);
        s.setAlignment(HorizontalAlignment.CENTER);
        s.setVerticalAlignment(VerticalAlignment.CENTER);
        return s;
    }

    private XSSFCellStyle makeSubTitleStyle(XSSFWorkbook wb) {
        XSSFCellStyle s = wb.createCellStyle();
        XSSFFont f = wb.createFont();
        f.setItalic(true);
        f.setFontName("Times New Roman");
        f.setFontHeightInPoints((short) 11);
        s.setFont(f);
        s.setAlignment(HorizontalAlignment.CENTER);
        return s;
    }

    /** Header bảng: nền xanh đậm, chữ trắng đậm */
    private XSSFCellStyle makeTableHeader(XSSFWorkbook wb) {
        XSSFCellStyle s = wb.createCellStyle();
        XSSFFont f = wb.createFont();
        f.setBold(true);
        f.setColor(IndexedColors.WHITE.getIndex());
        f.setFontName("Arial");
        f.setFontHeightInPoints((short) 11);
        s.setFont(f);
        s.setFillForegroundColor(new XSSFColor(new byte[]{(byte)33,(byte)90,(byte)160}, null));
        s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        s.setAlignment(HorizontalAlignment.CENTER);
        s.setVerticalAlignment(VerticalAlignment.CENTER);
        setBorder(s);
        return s;
    }

    /** Dòng data thường / xen kẽ */
    private XSSFCellStyle makeDataStyle(XSSFWorkbook wb, boolean alt) {
        XSSFCellStyle s = wb.createCellStyle();
        XSSFFont f = wb.createFont();
        f.setFontName("Arial");
        f.setFontHeightInPoints((short) 10);
        s.setFont(f);
        if (alt) {
            // Màu xen kẽ nhẹ
            s.setFillForegroundColor(new XSSFColor(new byte[]{(byte)235,(byte)243,(byte)255}, null));
            s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        }
        s.setVerticalAlignment(VerticalAlignment.CENTER);
        setBorder(s);
        return s;
    }

    /** Ô "X" đánh dấu giám thị - đỏ đậm, căn giữa */
    private XSSFCellStyle makeXStyle(XSSFWorkbook wb) {
        XSSFCellStyle s = wb.createCellStyle();
        XSSFFont f = wb.createFont();
        f.setBold(true);
        f.setColor(IndexedColors.RED.getIndex());
        f.setFontName("Arial");
        f.setFontHeightInPoints((short) 12);
        s.setFont(f);
        s.setAlignment(HorizontalAlignment.CENTER);
        s.setVerticalAlignment(VerticalAlignment.CENTER);
        setBorder(s);
        return s;
    }

    private void setBorder(XSSFCellStyle s) {
        s.setBorderTop(BorderStyle.THIN);
        s.setBorderBottom(BorderStyle.THIN);
        s.setBorderLeft(BorderStyle.THIN);
        s.setBorderRight(BorderStyle.THIN);
    }

    // ══════════════════════════════════════════════════════════════════════
    // UTILITIES
    // ══════════════════════════════════════════════════════════════════════

    private void setCell(Row row, int col, String value, XSSFCellStyle style) {
        XSSFCell cell = (XSSFCell) row.createCell(col);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private String str(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING  -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            default      -> "";
        };
    }

    private String dateStr(Cell cell) {
        if (cell == null) return "";
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell))
            return new SimpleDateFormat("dd/MM/yyyy").format(cell.getDateCellValue());
        return str(cell);
    }

    private boolean isRowEmpty(Row row) {
        if (row == null) return true;
        for (Cell c : row)
            if (c != null && c.getCellType() != CellType.BLANK) return false;
        return true;
    }

    private byte[] toBytes(XSSFWorkbook wb) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        wb.write(bos);
        return bos.toByteArray();
    }

    public void saveToFile(byte[] data, String path) throws IOException {
        File f = new File(path);
        f.getParentFile().mkdirs();
        try (FileOutputStream fos = new FileOutputStream(f)) {
            fos.write(data);
        }
    }
}