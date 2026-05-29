package com.exam.server;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ServerGUI extends JFrame {

    // ── Màu sắc theme ───────────────────────────────────────────────────
    private static final Color PRIMARY   = new Color(33,  90, 160);
    private static final Color SUCCESS   = new Color(39, 174,  96);
    private static final Color DANGER    = new Color(192,  57,  43);
    private static final Color BG_DARK   = new Color(30,  30,  45);
    private static final Color BG_PANEL  = new Color(40,  40,  58);
    private static final Color BG_CARD   = new Color(50,  50,  70);
    private static final Color TEXT_MAIN = new Color(236, 240, 241);
    private static final Color TEXT_DIM  = new Color(149, 165, 166);
    private static final Color ACCENT    = new Color(52, 152, 219);

    // ── Components ──────────────────────────────────────────────────────
    private final ExamServer server = new ExamServer();
    private JButton btnStartStop;
    private JTextField txtPort;
    private JLabel lblStatus;
    private JLabel lblStatusDot;
    private JTextArea logArea;
    private DefaultTableModel tableModel;
    private JLabel lblTotalCa, lblTotalPhong, lblTotalCB;

    public ServerGUI() {
        super("🎓 Hệ Thống Phân Công Giám Thị – SERVER");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        // Callback
        server.setLogCallback(msg -> SwingUtilities.invokeLater(() -> appendLog(msg)));
        server.setCaThiCallback(info -> SwingUtilities.invokeLater(() -> {
            addCaThiRow(info);
            updateStats(info);
        }));

        buildUI();
        setVisible(true);
    }

    // ══════════════════════════════════════════════════════════════════════
    // BUILD UI
    // ══════════════════════════════════════════════════════════════════════
    private void buildUI() {
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 0));

        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildCenter(),    BorderLayout.CENTER);
    }

    // ── Top bar ─────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(PRIMARY);
        bar.setBorder(new EmptyBorder(12, 20, 12, 20));

        // Left: title + status
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);

        JLabel icon = new JLabel("🖥");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

        JLabel title = new JLabel("Exam Invigilator Server");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        lblStatusDot = new JLabel("⬤");
        lblStatusDot.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        lblStatusDot.setForeground(DANGER);

        lblStatus = new JLabel("Chưa khởi động");
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblStatus.setForeground(new Color(220, 220, 220));

        left.add(icon);
        left.add(title);
        left.add(Box.createHorizontalStrut(20));
        left.add(lblStatusDot);
        left.add(lblStatus);

        // Right: port input + start/stop button
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        JLabel portLabel = new JLabel("Port:");
        portLabel.setForeground(Color.WHITE);
        portLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        txtPort = new JTextField("9999", 6);
        txtPort.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtPort.setHorizontalAlignment(JTextField.CENTER);

        btnStartStop = makeButton("▶  Khởi Động", SUCCESS);
        btnStartStop.addActionListener(e -> toggleServer());

        right.add(portLabel);
        right.add(txtPort);
        right.add(btnStartStop);

        bar.add(left,  BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ── Center ──────────────────────────────────────────────────────────
    private JSplitPane buildCenter() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildLeftPanel(), buildRightPanel());
        split.setDividerLocation(440);
        split.setDividerSize(4);
        split.setBackground(BG_DARK);
        return split;
    }

    // ── Left: Stats + Log ────────────────────────────────────────────────
    private JPanel buildLeftPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(BG_DARK);
        p.setBorder(new EmptyBorder(12, 12, 12, 6));

        p.add(buildStatsCards(), BorderLayout.NORTH);
        p.add(buildLogPanel(),   BorderLayout.CENTER);
        return p;
    }

    private JPanel buildStatsCards() {
        JPanel p = new JPanel(new GridLayout(1, 3, 10, 0));
        p.setOpaque(false);

        lblTotalCa    = makeStatCard(p, "CA THI",    "0", new Color(155,  89, 182));
        lblTotalPhong = makeStatCard(p, "PHÒNG THI", "0", new Color( 52, 152, 219));
        lblTotalCB    = makeStatCard(p, "CÁN BỘ",    "0", new Color( 26, 188, 156));
        return p;
    }

    /** Tạo 1 card stat, trả về label số để update sau */
    private JLabel makeStatCard(JPanel parent, String caption, String value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(BG_CARD);
        card.setBorder(new CompoundBorder(
                new LineBorder(accent, 2, true),
                new EmptyBorder(10, 14, 10, 14)));

        JLabel numLabel = new JLabel(value, SwingConstants.CENTER);
        numLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        numLabel.setForeground(accent);

        JLabel capLabel = new JLabel(caption, SwingConstants.CENTER);
        capLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        capLabel.setForeground(TEXT_DIM);

        card.add(numLabel, BorderLayout.CENTER);
        card.add(capLabel, BorderLayout.SOUTH);
        parent.add(card);
        return numLabel;
    }

    private JPanel buildLogPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);

        JLabel lbl = new JLabel("  📋 Server Log");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(TEXT_MAIN);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setBackground(BG_DARK);
        logArea.setForeground(new Color(80, 220, 140));
        logArea.setFont(new Font("JetBrains Mono", Font.PLAIN, 12));
        logArea.setMargin(new Insets(8, 10, 8, 10));
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(new LineBorder(new Color(70, 70, 90)));
        scroll.setBackground(BG_DARK);

        JButton btnClear = makeButton("🗑 Xóa Log", new Color(70, 70, 100));
        btnClear.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btnClear.addActionListener(e -> logArea.setText(""));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(lbl,      BorderLayout.WEST);
        top.add(btnClear, BorderLayout.EAST);

        p.add(top,    BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    // ── Right: Bảng lịch sử ca ─────────────────────────────────────────
    private JPanel buildRightPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(BG_DARK);
        p.setBorder(new EmptyBorder(12, 6, 12, 12));

        JLabel lbl = new JLabel("  📊 Lịch Sử Ca Thi");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(TEXT_MAIN);
        p.add(lbl, BorderLayout.NORTH);

        String[] cols = {"Ca", "Phòng", "Cán Bộ", "Phân Công", "Giám Sát", "Thời Gian"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(tableModel);
        styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(new Color(70, 70, 90)));
        scroll.setBackground(BG_PANEL);
        scroll.getViewport().setBackground(BG_PANEL);

        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private void styleTable(JTable table) {
        table.setBackground(BG_PANEL);
        table.setForeground(TEXT_MAIN);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(32);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(52, 152, 219, 80));
        table.setSelectionForeground(TEXT_MAIN);

        // Header – dùng renderer riêng để tránh bị Look&Feel ghi đè
        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, 36));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                setText(v == null ? "" : v.toString());
                setBackground(PRIMARY);
                setForeground(Color.WHITE);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setHorizontalAlignment(CENTER);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        });

        // Renderer xen kẽ màu
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                setHorizontalAlignment(CENTER);
                if (!sel) {
                    setBackground(row % 2 == 0 ? BG_PANEL : BG_CARD);
                    setForeground(TEXT_MAIN);
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
    }

    // ══════════════════════════════════════════════════════════════════════
    // ACTIONS
    // ══════════════════════════════════════════════════════════════════════
    private void toggleServer() {
        if (server.isRunning()) {
            server.stop();
            btnStartStop.setText("▶  Khởi Động");
            btnStartStop.setBackground(SUCCESS);
            lblStatus.setText("Đã dừng");
            lblStatusDot.setForeground(DANGER);
            txtPort.setEnabled(true);
        } else {
            int port;
            try {
                port = Integer.parseInt(txtPort.getText().trim());
            } catch (NumberFormatException ex) {
                showError("Port không hợp lệ!"); return;
            }
            try {
                server.start(port);
                btnStartStop.setText("⏹  Dừng Server");
                btnStartStop.setBackground(DANGER);
                lblStatus.setText("Đang chạy – Port " + port);
                lblStatusDot.setForeground(SUCCESS);
                txtPort.setEnabled(false);
            } catch (Exception ex) {
                showError("Không thể khởi động: " + ex.getMessage());
            }
        }
    }

    private int totalCa = 0, totalPhong = 0, totalCB = 0;

    private void addCaThiRow(ExamServer.CaThiInfo info) {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        tableModel.addRow(new Object[]{
                "Ca " + info.caThi, info.soPhong, info.soCB,
                info.soPhancong, info.soGiamSat, time
        });
    }

    private void updateStats(ExamServer.CaThiInfo info) {
        totalCa++;
        totalPhong += info.soPhong;
        totalCB    += info.soCB;
        lblTotalCa.setText(String.valueOf(totalCa));
        lblTotalPhong.setText(String.valueOf(totalPhong));
        lblTotalCB.setText(String.valueOf(totalCB));
    }

    private void appendLog(String msg) {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        logArea.append("[" + time + "] " + msg + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    // ── Helpers ─────────────────────────────────────────────────────────
    private JButton makeButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        // Hover effect
        btn.addMouseListener(new MouseAdapter() {
            final Color orig = bg;
            @Override public void mouseEntered(MouseEvent e) {
                btn.setBackground(orig.brighter());
            }
            @Override public void mouseExited(MouseEvent e) {
                btn.setBackground(orig);
            }
        });
        return btn;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    // ══════════════════════════════════════════════════════════════════════
    // MAIN
    // ══════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        // FlatLaf hoặc System Look & Feel cho đẹp
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(ServerGUI::new);
    }
}