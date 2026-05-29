package com.exam.db;

import com.exam.model.Assignment;
import com.exam.model.HallMonitor;

import java.sql.*;
import java.util.*;

public class DatabaseManager {

    // ── Chỉnh URL/USER/PASSWORD cho phù hợp máy của bạn ──
    private static final String URL =
            "jdbc:mysql://localhost:3306/exam_system";
    private static final String USER     = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // ── Tạo bảng khi lần đầu chạy ────────────────────────────────────────
    public static void initDatabase() {
        String sql1 =
                "CREATE TABLE IF NOT EXISTS assignments (" +
                        "  id INT AUTO_INCREMENT PRIMARY KEY," +
                        "  ca_thi INT NOT NULL," +
                        "  ma_phong VARCHAR(50) NOT NULL," +
                        "  dia_diem VARCHAR(100)," +
                        "  ma_gv1 VARCHAR(50) NOT NULL," +
                        "  ho_ten_gv1 VARCHAR(100)," +
                        "  ma_gv2 VARCHAR(50) NOT NULL," +
                        "  ho_ten_gv2 VARCHAR(100)," +
                        "  UNIQUE KEY uq_ca_phong (ca_thi, ma_phong)" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        String sql2 =
                "CREATE TABLE IF NOT EXISTS hall_monitors (" +
                        "  id INT AUTO_INCREMENT PRIMARY KEY," +
                        "  ca_thi INT NOT NULL," +
                        "  ma_gv VARCHAR(50) NOT NULL," +
                        "  ho_ten VARCHAR(100)," +
                        "  phong_bat_dau VARCHAR(50)," +
                        "  phong_ket_thuc VARCHAR(50)," +
                        "  UNIQUE KEY uq_ca_gv (ca_thi, ma_gv)" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        try (Connection conn = getConnection();
             Statement st = conn.createStatement()) {
            st.execute(sql1);
            st.execute(sql2);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khởi tạo DB: " + e.getMessage(), e);
        }
    }

    // ── Lấy số ca tiếp theo ──────────────────────────────────────────────
    public static int getNextCaThi() {
        String sql = "SELECT COALESCE(MAX(ca_thi), 0) + 1 FROM assignments";
        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 1;
        } catch (SQLException e) {
            return 1;
        }
    }

    // ── Lấy giám thị ca trước của một phòng ──────────────────────────────
    public static Set<String> getPreviousInvigilatorsForRoom(String maPhong, int prevCa) {
        Set<String> result = new HashSet<>();
        if (prevCa < 1) return result;
        String sql = "SELECT ma_gv1, ma_gv2 FROM assignments WHERE ca_thi=? AND ma_phong=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, prevCa);
            ps.setString(2, maPhong);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                result.add(rs.getString("ma_gv1"));
                result.add(rs.getString("ma_gv2"));
            }
        } catch (SQLException ignored) {}
        return result;
    }

    // ── Lưu phân công ────────────────────────────────────────────────────
    public static void saveAssignments(List<Assignment> list) {
        String sql =
                "INSERT INTO assignments" +
                        "(ca_thi,ma_phong,dia_diem,ma_gv1,ho_ten_gv1,ma_gv2,ho_ten_gv2)" +
                        " VALUES(?,?,?,?,?,?,?)" +
                        " ON DUPLICATE KEY UPDATE" +
                        " ma_gv1=VALUES(ma_gv1),ho_ten_gv1=VALUES(ho_ten_gv1)," +
                        " ma_gv2=VALUES(ma_gv2),ho_ten_gv2=VALUES(ho_ten_gv2)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);
            for (Assignment a : list) {
                ps.setInt(1, a.getCaThi());
                ps.setString(2, a.getPhong().getMaPhong());
                ps.setString(3, a.getPhong().getDiaDiem());
                ps.setString(4, a.getGiamThi1().getMaGV());
                ps.setString(5, a.getGiamThi1().getHoTen());
                ps.setString(6, a.getGiamThi2().getMaGV());
                ps.setString(7, a.getGiamThi2().getHoTen());
                ps.addBatch();
            }
            ps.executeBatch();
            conn.commit();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lưu assignments: " + e.getMessage(), e);
        }
    }

    // ── Lưu giám sát hành lang ────────────────────────────────────────────
    public static void saveHallMonitors(List<HallMonitor> list) {
        String sql =
                "INSERT INTO hall_monitors(ca_thi,ma_gv,ho_ten,phong_bat_dau,phong_ket_thuc)" +
                        " VALUES(?,?,?,?,?)" +
                        " ON DUPLICATE KEY UPDATE" +
                        " phong_bat_dau=VALUES(phong_bat_dau),phong_ket_thuc=VALUES(phong_ket_thuc)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);
            for (HallMonitor hm : list) {
                ps.setInt(1, hm.getCaThi());
                ps.setString(2, hm.getCanBo().getMaGV());
                ps.setString(3, hm.getCanBo().getHoTen());
                ps.setString(4, hm.getPhongBatDau());
                ps.setString(5, hm.getPhongKetThuc());
                ps.addBatch();
            }
            ps.executeBatch();
            conn.commit();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lưu hall_monitors: " + e.getMessage(), e);
        }
    }
}