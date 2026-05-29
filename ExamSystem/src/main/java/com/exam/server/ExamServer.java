package com.exam.server;

import com.exam.db.DatabaseManager;
import com.exam.model.*;
import com.exam.service.*;

import javax.swing.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.function.Consumer;

/**
 * ExamServer: logic TCP, được gọi từ ServerGUI.
 * Không có main() ở đây – main() nằm trong ServerGUI.
 */
public class ExamServer {

    private static final int DEFAULT_PORT = 9999;
    private ServerSocket serverSocket;
    private boolean running = false;
    private final ExcelService excelService = new ExcelService();

    // Callback để đẩy log lên GUI
    private Consumer<String> logCallback;
    // Callback khi có ca thi mới
    private Consumer<CaThiInfo> caThiCallback;

    public void setLogCallback(Consumer<String> cb) { this.logCallback = cb; }
    public void setCaThiCallback(Consumer<CaThiInfo> cb) { this.caThiCallback = cb; }

    private void log(String msg) {
        if (logCallback != null) logCallback.accept(msg);
        else System.out.println(msg);
    }

    // ── Khởi động server ────────────────────────────────────────────────
    public void start(int port) throws IOException {
        DatabaseManager.initDatabase();
        serverSocket = new ServerSocket(port);
        running = true;
        log("✅ Server khởi động trên cổng " + port);

        new Thread(() -> {
            while (running) {
                try {
                    Socket client = serverSocket.accept();
                    log("🔗 Client kết nối: " + client.getInetAddress().getHostAddress());
                    new Thread(() -> handleClient(client)).start();
                } catch (IOException e) {
                    if (running) log("❌ Lỗi accept: " + e.getMessage());
                }
            }
        }, "server-accept").start();
    }

    public void stop() {
        running = false;
        try { if (serverSocket != null) serverSocket.close(); } catch (IOException ignored) {}
        log("🔴 Server dừng.");
    }

    public boolean isRunning() { return running; }

    // ── Xử lý 1 client ──────────────────────────────────────────────────
    private void handleClient(Socket socket) {
        try (DataInputStream dis = new DataInputStream(socket.getInputStream());
             DataOutputStream dos = new DataOutputStream(socket.getOutputStream())) {

            // Nhận n, m
            int n = dis.readInt();
            int m = dis.readInt();
            log("📥 Nhận: n=" + n + " phòng, m=" + m + " cán bộ");

            // Nhận 1 file Excel (2 sheet)
            byte[] fileBytes = readBytes(dis);
            log("📄 File nhận: " + fileBytes.length + " bytes");

            // Parse
            List<Invigilator> allInv  = excelService.readInvigilators(fileBytes);
            List<ExamRoom>    allRoom = excelService.readExamRooms(fileBytes);
            log("📋 Đọc được " + allInv.size() + " cán bộ, " + allRoom.size() + " phòng");

            // Validate
            if (n > allRoom.size() || m > allInv.size() || m < 2 * n) {
                String err = "Dữ liệu không hợp lệ: n=" + n + ", m=" + m +
                        ", phòng có=" + allRoom.size() + ", CB có=" + allInv.size();
                log("❌ " + err);
                dos.writeBoolean(false);
                dos.writeUTF(err);
                dos.flush();
                return;
            }

            // Random n phòng, m cán bộ
            List<ExamRoom>    rooms = new ArrayList<>(allRoom.subList(0, n));
            Collections.shuffle(allInv);
            List<Invigilator> invs  = new ArrayList<>(allInv.subList(0, m));

            // Phân công
            AssignmentResult result = AssignmentService.assign(invs, rooms);
            log("✅ Phân công xong Ca " + result.caThi +
                    ": " + result.assignments.size() + " phòng, " +
                    result.monitors.size() + " giám sát");

            // Lưu DB
            DatabaseManager.saveAssignments(result.assignments);
            DatabaseManager.saveHallMonitors(result.monitors);
            log("💾 Đã lưu vào DB");

            // Xuất Excel
            byte[] phancong = excelService.writeAssignmentFile(result.assignments, result.caThi);
            byte[] giamsat  = excelService.writeHallMonitorFile(result.monitors, result.caThi);

            // Lưu bản sao server
            String dir = "output/ca_" + result.caThi;
            excelService.saveToFile(phancong, dir + "/DANHSACHPHANCONG.xlsx");
            excelService.saveToFile(giamsat,  dir + "/DANHSACHGIAMSAT.xlsx");
            log("📁 Lưu output/" + "ca_" + result.caThi);

            // Gửi về client
            dos.writeBoolean(true);
            dos.writeInt(result.caThi);
            sendBytes(dos, phancong);
            sendBytes(dos, giamsat);
            dos.flush();
            log("📤 Gửi kết quả Ca " + result.caThi + " về client");

            // Thông báo GUI
            if (caThiCallback != null)
                caThiCallback.accept(new CaThiInfo(result.caThi, n, m,
                        result.assignments.size(), result.monitors.size()));

        } catch (Exception e) {
            log("❌ Lỗi xử lý client: " + e.getMessage());
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    private byte[] readBytes(DataInputStream dis) throws IOException {
        int len = dis.readInt();
        byte[] buf = new byte[len];
        dis.readFully(buf);
        return buf;
    }

    private void sendBytes(DataOutputStream dos, byte[] data) throws IOException {
        dos.writeInt(data.length);
        dos.write(data);
    }

    // ── DTO gửi lên GUI ─────────────────────────────────────────────────
    public static class CaThiInfo {
        public final int caThi, soPhong, soCB, soPhancong, soGiamSat;
        public CaThiInfo(int c, int p, int cb, int pc, int gs) {
            caThi = c; soPhong = p; soCB = cb; soPhancong = pc; soGiamSat = gs;
        }
    }
}