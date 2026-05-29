package com.exam.client;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ClientGUI extends JFrame {

    // ── Theme ────────────────────────────────────────────────────────────
    private static final Color PRIMARY   = new Color(33,  90, 160);
    private static final Color SUCCESS   = new Color(39, 174,  96);
    private static final Color DANGER    = new Color(192,  57,  43);
    private static final Color WARNING   = new Color(243, 156,  18);
    private static final Color BG        = new Color(245, 247, 250);
    private static final Color BG_CARD   = Color.WHITE;
    private static final Color TEXT_MAIN = new Color(44,  62,  80);
    private static final Color TEXT_DIM  = new Color(127, 140, 141);
    private static final Color BORDER_C  = new Color(220, 220, 230);

    // ── Components ───────────────────────────────────────────────────────
    private JTextField txtHost, txtPort, txtN, txtM;
    private JLabel     lblFile;
    private JButton    btnChooseFile, btnSend;
    private JProgressBar progressBar;
    private JLabel     lblProgress;
    private JTextArea  logArea;
    private JPanel     resultPanel;
    private DefaultTableModel assignTable, monitorTable;
    private byte[]     selectedFile;
    private JLabel     lblCaThi;

    public ClientGUI() {
        super("🎓 Hệ Thống Phân Công Giám Thị – CLIENT");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 750);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        buildUI();
        setVisible(true);
    }

    // ══════════════════════════════════════════════════════════════════════
    // BUILD UI
    // ══════════════════════════════════════════════════════════════════════
    private void buildUI() {
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(),       BorderLayout.NORTH);
        add(buildMainContent(),  BorderLayout.CENTER);
    }

    // ── Header ───────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(PRIMARY);
        bar.setBorder(new EmptyBorder(14, 24, 14, 24));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);

        JLabel icon = new JLabel("📝");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Phân Công Giám Thị Coi Thi");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Trường Đại Học Bách Khoa Đà Nẵng");
        subtitle.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        subtitle.setForeground(new Color(200, 220, 255));

        texts.add(title);
        texts.add(subtitle);
        left.add(icon);
        left.add(texts);

        lblCaThi = new JLabel();
        lblCaThi.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblCaThi.setForeground(new Color(255, 220, 100));

        bar.add(left,    BorderLayout.WEST);
        bar.add(lblCaThi, BorderLayout.EAST);
        return bar;
    }

    // ── Main content: left form + right result ───────────────────────────
    private JSplitPane buildMainContent() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildFormPanel(), buildResultPanel());
        split.setDividerLocation(380);
        split.setDividerSize(4);
        split.setBackground(BG);
        return split;
    }

    // ── Left: Form input ─────────────────────────────────────────────────
    private JPanel buildFormPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(16, 16, 16, 8));

        p.add(buildCard("🌐 Kết Nối Server", buildConnectionForm()));
        p.add(Box.createVerticalStrut(12));
        p.add(buildCard("⚙️ Tham Số", buildParamForm()));
        p.add(Box.createVerticalStrut(12));
        p.add(buildCard("📁 File Dữ Liệu", buildFileForm()));
        p.add(Box.createVerticalStrut(12));
        p.add(buildSendSection());
        p.add(Box.createVerticalStrut(12));
        p.add(buildCard("📋 Nhật Ký", buildLogPanel()));
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JPanel buildCard(String title, JComponent content) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(BG_CARD);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_C, 1, true),
                new EmptyBorder(12, 14, 12, 14)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height + 200));

        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(PRIMARY);
        lbl.setBorder(new MatteBorder(0, 0, 1, 0, BORDER_C));

        card.add(lbl,     BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildConnectionForm() {
        JPanel p = new JPanel(new GridLayout(2, 2, 8, 8));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(8, 0, 0, 0));

        txtHost = makeField("localhost");
        txtPort = makeField("9999");

        p.add(makeLabel("Server Host:"));
        p.add(txtHost);
        p.add(makeLabel("Port:"));
        p.add(txtPort);
        return p;
    }

    private JPanel buildParamForm() {
        JPanel p = new JPanel(new GridLayout(2, 2, 8, 8));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(8, 0, 0, 0));

        txtN = makeField("100");
        txtM = makeField("220");

        p.add(makeLabel("Số phòng thi (n):"));
        p.add(txtN);
        p.add(makeLabel("Số cán bộ (m):"));
        p.add(txtM);
        return p;
    }

    private JPanel buildFileForm() {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(8, 0, 0, 0));

        lblFile = new JLabel("Chưa chọn file...");
        lblFile.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblFile.setForeground(TEXT_DIM);
        lblFile.setBorder(new CompoundBorder(
                new LineBorder(BORDER_C, 1, true),
                new EmptyBorder(6, 10, 6, 10)));

        btnChooseFile = makeButton("📂 Chọn File", PRIMARY);
        btnChooseFile.addActionListener(e -> chooseFile());

        p.add(lblFile,        BorderLayout.CENTER);
        p.add(btnChooseFile,  BorderLayout.EAST);

        JLabel hint = new JLabel("  ✳ 1 file Excel gồm Sheet1: Cán bộ, Sheet2: Phòng thi");
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(TEXT_DIM);

        JPanel wrap = new JPanel(new BorderLayout(0, 6));
        wrap.setOpaque(false);
        wrap.add(p,    BorderLayout.CENTER);
        wrap.add(hint, BorderLayout.SOUTH);
        return wrap;
    }

    private JPanel buildSendSection() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        btnSend = makeButton("🚀  GỬI PHÂN CÔNG", SUCCESS);
        btnSend.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnSend.setPreferredSize(new Dimension(0, 48));
        btnSend.addActionListener(e -> sendRequest());

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setString("");
        progressBar.setForeground(SUCCESS);
        progressBar.setBackground(new Color(220, 240, 220));
        progressBar.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        progressBar.setPreferredSize(new Dimension(0, 18));

        lblProgress = new JLabel(" ", SwingConstants.CENTER);
        lblProgress.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblProgress.setForeground(TEXT_DIM);

        p.add(btnSend,    BorderLayout.NORTH);
        p.add(progressBar,BorderLayout.CENTER);
        p.add(lblProgress, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildLogPanel() {
        logArea = new JTextArea(4, 0);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        logArea.setBackground(new Color(245, 248, 250));
        logArea.setForeground(TEXT_MAIN);
        logArea.setMargin(new Insets(4, 6, 4, 6));

        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(new LineBorder(BORDER_C));
        scroll.setPreferredSize(new Dimension(0, 80));

        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(8, 0, 0, 0));
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    // ── Right: Tabs kết quả ──────────────────────────────────────────────
    private JPanel buildResultPanel() {
        resultPanel = new JPanel(new BorderLayout(0, 0));
        resultPanel.setBackground(BG);
        resultPanel.setBorder(new EmptyBorder(16, 8, 16, 16));

        // Placeholder
        JLabel placeholder = new JLabel(
                "<html><center><br><br><br>" +
                        "<span style='font-size:48px'>📊</span><br><br>" +
                        "<b style='font-size:16px;color:#2c3e50'>Kết Quả Phân Công</b><br><br>" +
                        "<span style='color:#95a5a6'>Nhập tham số và gửi yêu cầu<br>để xem kết quả tại đây</span>" +
                        "</center></html>", SwingConstants.CENTER);
        placeholder.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        resultPanel.add(placeholder, BorderLayout.CENTER);
        return resultPanel;
    }

    private void showResultTabs(int caThi, int nPhong, int nMonitor) {
        resultPanel.removeAll();

        // Header kết quả
        JPanel resHeader = new JPanel(new BorderLayout());
        resHeader.setBackground(new Color(39, 174, 96));
        resHeader.setBorder(new EmptyBorder(10, 16, 10, 16));

        JLabel resTitle = new JLabel("✅ Ca Thi #" + caThi + " – Phân Công Hoàn Tất");
        resTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        resTitle.setForeground(Color.WHITE);

        JLabel resStats = new JLabel(nPhong + " phòng   |   " + nMonitor + " giám sát");
        resStats.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        resStats.setForeground(new Color(200, 255, 200));

        resHeader.add(resTitle,  BorderLayout.WEST);
        resHeader.add(resStats,  BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.setBackground(BG_CARD);

        tabs.addTab("📋 Phân Công Giám Thị",    buildAssignTable());
        tabs.addTab("👁 Giám Sát Hành Lang", buildMonitorTable());
        tabs.addTab("💾 Lưu File",               buildSavePanel());

        resultPanel.add(resHeader, BorderLayout.NORTH);
        resultPanel.add(tabs,      BorderLayout.CENTER);
        resultPanel.revalidate();
        resultPanel.repaint();
    }

    private JScrollPane buildAssignTable() {
        String[] cols = {"STT", "Phòng Thi", "Mã GV", "Họ Tên", "Vai Trò"};
        assignTable = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable t = makeStyledTable(assignTable);
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createEmptyBorder());
        return sp;
    }

    private JScrollPane buildMonitorTable() {
        String[] cols = {"STT", "Mã GV", "Họ Tên", "Phòng Được Giám Sát"};
        monitorTable = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable t = makeStyledTable(monitorTable);
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createEmptyBorder());
        return sp;
    }

    private JTable makeStyledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(28);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 1));

        // Header – dùng renderer riêng để tránh bị Look&Feel ghi đè
        JTableHeader h = t.getTableHeader();
        h.setPreferredSize(new Dimension(0, 32));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object v, boolean sel, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tbl, v, sel, f, r, c);
                setText(v == null ? "" : v.toString());
                setBackground(PRIMARY);
                setForeground(Color.WHITE);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setHorizontalAlignment(CENTER);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        });

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object v, boolean sel, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tbl, v, sel, f, r, c);
                setHorizontalAlignment(CENTER);
                if (!sel) {
                    setBackground(r % 2 == 0 ? Color.WHITE : new Color(245, 248, 252));
                    setForeground(TEXT_MAIN);
                }
                return this;
            }
        });
        return t;
    }

    private JPanel buildSavePanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(BG_CARD);
        p.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel info = new JLabel("<html>" +
                "<b>2 file Excel đã sẵn sàng để tải về:</b><br><br>" +
                "📄 <b>DANHSACHPHANCONG.xlsx</b> – Danh sách giám thị phân công<br>" +
                "📄 <b>DANHSACHGIAMSAT.xlsx</b> – Danh sách giám sát hành lang<br><br>" +
                "<i>Chọn thư mục để lưu file:</i>" +
                "</html>");
        info.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        info.setAlignmentX(CENTER_ALIGNMENT);

        JButton btnSavePC = makeButton("💾 Lưu DANHSACHPHANCONG.xlsx", PRIMARY);
        JButton btnSaveGS = makeButton("💾 Lưu DANHSACHGIAMSAT.xlsx", new Color(142, 68, 173));
        JButton btnSaveBoth = makeButton("📦 Lưu Cả 2 File", SUCCESS);

        btnSavePC.setAlignmentX(CENTER_ALIGNMENT);
        btnSaveGS.setAlignmentX(CENTER_ALIGNMENT);
        btnSaveBoth.setAlignmentX(CENTER_ALIGNMENT);
        btnSaveBoth.setFont(new Font("Segoe UI", Font.BOLD, 14));

        btnSavePC.addActionListener(e  -> saveFile("DANHSACHPHANCONG.xlsx", lastPhancong));
        btnSaveGS.addActionListener(e  -> saveFile("DANHSACHGIAMSAT.xlsx",  lastGiamsat));
        btnSaveBoth.addActionListener(e -> saveBothFiles());

        p.add(info);
        p.add(Box.createVerticalStrut(20));
        p.add(btnSavePC);
        p.add(Box.createVerticalStrut(10));
        p.add(btnSaveGS);
        p.add(Box.createVerticalStrut(16));
        p.add(new JSeparator());
        p.add(Box.createVerticalStrut(16));
        p.add(btnSaveBoth);
        return p;
    }

    // ══════════════════════════════════════════════════════════════════════
    // ACTIONS
    // ══════════════════════════════════════════════════════════════════════
    private byte[] lastPhancong, lastGiamsat;

    private void chooseFile() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Excel Files (*.xlsx)", "xlsx"));
        fc.setDialogTitle("Chọn file Excel (2 sheet)");
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            try {
                selectedFile = Files.readAllBytes(f.toPath());
                lblFile.setText("✅ " + f.getName() + "  (" + selectedFile.length / 1024 + " KB)");
                lblFile.setForeground(new Color(39, 174, 96));
                log("Đã chọn file: " + f.getAbsolutePath());
            } catch (IOException ex) {
                showError("Không đọc được file: " + ex.getMessage());
            }
        }
    }

    private void sendRequest() {
        // Validate
        if (selectedFile == null) { showError("Vui lòng chọn file Excel!"); return; }
        String host = txtHost.getText().trim();
        int port, n, m;
        try {
            port = Integer.parseInt(txtPort.getText().trim());
            n    = Integer.parseInt(txtN.getText().trim());
            m    = Integer.parseInt(txtM.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Port, n, m phải là số nguyên!"); return;
        }
        if (m < 2 * n) {
            showError("m phải ≥ 2×n (cần ít nhất " + (2 * n) + " cán bộ cho " + n + " phòng)");
            return;
        }

        btnSend.setEnabled(false);
        progressBar.setValue(0);
        progressBar.setString("Đang gửi...");
        lblProgress.setText("Đang kết nối " + host + ":" + port + "...");
        log("Kết nối server " + host + ":" + port + "...");

        final int fN = n, fM = m;
        new SwingWorker<ExamClient.Result, Integer>() {
            @Override
            protected ExamClient.Result doInBackground() throws Exception {
                return new ExamClient().send(host, port, fN, fM, selectedFile,
                        pct -> publish(pct));
            }

            @Override protected void process(java.util.List<Integer> chunks) {
                int val = chunks.get(chunks.size() - 1);
                progressBar.setValue(val);
                progressBar.setString(val + "%");
            }

            @Override
            protected void done() {
                btnSend.setEnabled(true);
                try {
                    ExamClient.Result res = get();
                    if (res.success) {
                        lastPhancong = res.phancongBytes;
                        lastGiamsat  = res.giamsatBytes;
                        progressBar.setString("Hoàn tất ✅");
                        lblProgress.setText("Ca thi #" + res.caThi + " phân công xong!");
                        lblCaThi.setText("Ca Thi Hiện Tại: #" + res.caThi + "  ");
                        log("✅ Hoàn tất – Ca " + res.caThi);

                        // Tạo tabs (khởi tạo assignTable + monitorTable)
                        showResultTabs(res.caThi, fN, fM - 2 * fN);
                        // Populate data vào bảng sau khi bảng đã được tạo
                        populatePreview(res);

                    } else {
                        progressBar.setString("Lỗi ❌");
                        lblProgress.setText(res.message);
                        log("❌ Server: " + res.message);
                        showError("Server báo lỗi:\n" + res.message);
                    }
                } catch (Exception ex) {
                    progressBar.setString("Lỗi kết nối ❌");
                    lblProgress.setText(ex.getMessage());
                    log("❌ " + ex.getMessage());
                    showError("Lỗi kết nối:\n" + ex.getMessage());
                }
            }
        }.execute();
    }

    /**
     * Parse 2 file Excel nhận từ server rồi đổ vào bảng preview.
     * File PHANCONG: cột 0=STT, 1=MãGV, 2=HọTên, 3=GT1(X), 4=GT2(X), 5=Phòng
     * File GIAMSAT : cột 0=STT, 1=MãGV, 2=HọTên, 3=PhòngGiámSát
     * (bỏ qua các dòng header nhà nước ở đầu, chỉ lấy dòng có dữ liệu)
     */
    private void populatePreview(ExamClient.Result res) {
        try {
            // ── Bảng phân công ────────────────────────────────────────────
            if (assignTable != null && res.phancongBytes != null) {
                assignTable.setRowCount(0);
                org.apache.poi.ss.usermodel.Workbook wb =
                        new org.apache.poi.xssf.usermodel.XSSFWorkbook(
                                new java.io.ByteArrayInputStream(res.phancongBytes));
                org.apache.poi.ss.usermodel.Sheet sheet = wb.getSheetAt(0);
                for (org.apache.poi.ss.usermodel.Row row : sheet) {
                    org.apache.poi.ss.usermodel.Cell c0 = row.getCell(0);
                    if (c0 == null) continue;
                    // Chỉ lấy dòng có STT là số
                    String sttVal = cellStr(c0);
                    if (!sttVal.matches("\\d+")) continue;

                    String maGV  = cellStr(row.getCell(1));
                    String hoTen = cellStr(row.getCell(2));
                    String gt1   = cellStr(row.getCell(3));
                    String gt2   = cellStr(row.getCell(4));
                    String phong = cellStr(row.getCell(5));
                    String vaiTro = "X".equalsIgnoreCase(gt1) ? "Giám Thị 1" : "Giám Thị 2";
                    assignTable.addRow(new Object[]{sttVal, phong, maGV, hoTen, vaiTro});
                }
                wb.close();
            }

            // ── Bảng giám sát ─────────────────────────────────────────────
            if (monitorTable != null && res.giamsatBytes != null) {
                monitorTable.setRowCount(0);
                org.apache.poi.ss.usermodel.Workbook wb =
                        new org.apache.poi.xssf.usermodel.XSSFWorkbook(
                                new java.io.ByteArrayInputStream(res.giamsatBytes));
                org.apache.poi.ss.usermodel.Sheet sheet = wb.getSheetAt(0);
                for (org.apache.poi.ss.usermodel.Row row : sheet) {
                    org.apache.poi.ss.usermodel.Cell c0 = row.getCell(0);
                    if (c0 == null) continue;
                    String sttVal = cellStr(c0);
                    if (!sttVal.matches("\\d+")) continue;

                    String maGV    = cellStr(row.getCell(1));
                    String hoTen   = cellStr(row.getCell(2));
                    String khoang  = cellStr(row.getCell(3));
                    monitorTable.addRow(new Object[]{sttVal, maGV, hoTen, khoang});
                }
                wb.close();
            }
        } catch (Exception ex) {
            log("⚠ Không load được preview: " + ex.getMessage());
        }
    }

    /** Helper đọc giá trị cell thành String */
    private String cellStr(org.apache.poi.ss.usermodel.Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING  -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default      -> "";
        };
    }

    private void saveFile(String defaultName, byte[] data) {
        if (data == null) { showError("Chưa có dữ liệu để lưu!"); return; }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(defaultName));
        fc.setFileFilter(new FileNameExtensionFilter("Excel Files", "xlsx"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            if (!f.getName().endsWith(".xlsx"))
                f = new File(f.getAbsolutePath() + ".xlsx");
            try {
                Files.write(f.toPath(), data);
                log("💾 Đã lưu: " + f.getAbsolutePath());
                JOptionPane.showMessageDialog(this,
                        "✅ Đã lưu file thành công!\n" + f.getAbsolutePath(),
                        "Thành Công", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                showError("Không thể lưu file: " + ex.getMessage());
            }
        }
    }

    private void saveBothFiles() {
        if (lastPhancong == null || lastGiamsat == null) {
            showError("Chưa có dữ liệu để lưu!"); return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        fc.setDialogTitle("Chọn thư mục lưu file");
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File dir = fc.getSelectedFile();
            try {
                Files.write(new File(dir, "DANHSACHPHANCONG.xlsx").toPath(), lastPhancong);
                Files.write(new File(dir, "DANHSACHGIAMSAT.xlsx").toPath(),  lastGiamsat);
                log("💾 Đã lưu 2 file vào: " + dir.getAbsolutePath());
                JOptionPane.showMessageDialog(this,
                        "✅ Đã lưu 2 file vào:\n" + dir.getAbsolutePath(),
                        "Thành Công", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                showError("Lỗi lưu file: " + ex.getMessage());
            }
        }
    }

    // ── Helpers ─────────────────────────────────────────────────────────
    private JTextField makeField(String defaultVal) {
        JTextField f = new JTextField(defaultVal);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(new CompoundBorder(
                new LineBorder(BORDER_C, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        return f;
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(TEXT_MAIN);
        return l;
    }

    private JButton makeButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(bg.brighter()); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(bg); }
        });
        return btn;
    }

    private void log(String msg) {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        logArea.append("[" + time + "] " + msg + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    // ══════════════════════════════════════════════════════════════════════
    // MAIN
    // ══════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(ClientGUI::new);
    }
}