package com.exam.service;

import com.exam.db.DatabaseManager;
import com.exam.model.*;

import java.util.*;
import java.util.stream.Collectors;

public class AssignmentService {

    private static final int PHONG_PER_MONITOR = 5; // mỗi giám sát coi 5 phòng

    /**
     * Phân công chính.
     *
     * @param allInvigilators danh sách m cán bộ đã được random
     * @param selectedRooms   danh sách n phòng đã được random
     */
    public static AssignmentResult assign(List<Invigilator> allInvigilators,
                                          List<ExamRoom> selectedRooms) {
        int n = selectedRooms.size();
        int m = allInvigilators.size();

        // ── Validate ──────────────────────────────────────────────────────
        if (m < 2 * n)
            throw new IllegalArgumentException(
                    "Không đủ cán bộ! Cần ít nhất " + (2 * n) + ", có " + m);

        int caThi = DatabaseManager.getNextCaThi();

        // ── Phân công giám thị ────────────────────────────────────────────
        List<Assignment> assignments = assignInvigilators(
                allInvigilators, selectedRooms, caThi);

        // ── Phân công giám sát ────────────────────────────────────────────
        List<HallMonitor> monitors = assignHallMonitors(
                allInvigilators, assignments, selectedRooms, caThi);

        return new AssignmentResult(caThi, assignments, monitors);
    }

    // ─────────────────────────────────────────────────────────────────────
    // GREEDY ASSIGNMENT (không đệ quy)
    // ─────────────────────────────────────────────────────────────────────
    private static List<Assignment> assignInvigilators(
            List<Invigilator> all,
            List<ExamRoom> rooms,
            int caThi) {

        List<Assignment> result = new ArrayList<>();
        Set<String> usedThisCa = new LinkedHashSet<>(); // giám thị đã dùng ca này
        int prevCa = caThi - 1;

        for (int i = 0; i < rooms.size(); i++) {
            ExamRoom room = rooms.get(i);

            // Tập bị cấm: giám thị ca trước của phòng này
            Set<String> banned = (prevCa >= 1)
                    ? DatabaseManager.getPreviousInvigilatorsForRoom(room.getMaPhong(), prevCa)
                    : new HashSet<>();

            // Lọc ứng viên: chưa dùng ca này + không bị cấm
            List<Invigilator> candidates = new ArrayList<>();
            for (Invigilator inv : all) {
                if (!usedThisCa.contains(inv.getMaGV())
                        && !banned.contains(inv.getMaGV())) {
                    candidates.add(inv);
                }
            }

            if (candidates.size() < 2) {
                throw new IllegalStateException(
                        "Không đủ giám thị hợp lệ cho phòng " + room.getMaPhong() +
                                " (còn " + candidates.size() + " ứng viên)");
            }

            // Lấy 2 người đầu (list đã được shuffle trước khi gọi hàm này)
            Invigilator gv1 = candidates.get(0);
            Invigilator gv2 = candidates.get(1);

            usedThisCa.add(gv1.getMaGV());
            usedThisCa.add(gv2.getMaGV());

            result.add(new Assignment(i + 1, caThi, room, gv1, gv2));
        }

        return result;
    }

    // ─────────────────────────────────────────────────────────────────────
    // HALL MONITOR: mỗi người coi đúng 5 phòng
    // ─────────────────────────────────────────────────────────────────────
    private static List<HallMonitor> assignHallMonitors(
            List<Invigilator> all,
            List<Assignment> assignments,
            List<ExamRoom> rooms,
            int caThi) {

        // Tập giám thị đã dùng
        Set<String> used = new HashSet<>();
        for (Assignment a : assignments) {
            used.add(a.getGiamThi1().getMaGV());
            used.add(a.getGiamThi2().getMaGV());
        }

        // Danh sách giám sát = phần còn lại
        List<Invigilator> monitors = all.stream()
                .filter(inv -> !used.contains(inv.getMaGV()))
                .collect(Collectors.toList());

        if (monitors.isEmpty()) return new ArrayList<>();

        List<HallMonitor> result = new ArrayList<>();
        int totalRooms = rooms.size();
        int monitorIdx = 0;
        int roomIdx   = 0;
        int stt       = 1;

        // Chia đều: mỗi người 5 phòng
        while (roomIdx < totalRooms && monitorIdx < monitors.size()) {
            int from = roomIdx;
            int to   = Math.min(roomIdx + PHONG_PER_MONITOR - 1, totalRooms - 1);

            String phongFrom = rooms.get(from).getMaPhong();
            String phongTo   = rooms.get(to).getMaPhong();

            result.add(new HallMonitor(
                    stt++, caThi, monitors.get(monitorIdx), phongFrom, phongTo));

            monitorIdx++;
            roomIdx = to + 1;
        }

        return result;
    }
}