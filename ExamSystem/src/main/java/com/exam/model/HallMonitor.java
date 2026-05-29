package com.exam.model;

public class HallMonitor {
    private int stt;
    private int caThi;
    private Invigilator canBo;
    private String phongBatDau;   // vd: "101"
    private String phongKetThuc;  // vd: "105"

    public HallMonitor() {}

    public HallMonitor(int stt, int caThi, Invigilator canBo,
                       String phongBatDau, String phongKetThuc) {
        this.stt = stt;
        this.caThi = caThi;
        this.canBo = canBo;
        this.phongBatDau = phongBatDau;
        this.phongKetThuc = phongKetThuc;
    }

    /** Trả về chuỗi hiển thị: "Từ phòng 101 đến phòng 105" */
    public String getRangeDisplay() {
        if (phongBatDau.equals(phongKetThuc))
            return "Phòng " + phongBatDau;
        return "Từ phòng " + phongBatDau + " đến phòng " + phongKetThuc;
    }

    public int getStt() { return stt; }
    public int getCaThi() { return caThi; }
    public Invigilator getCanBo() { return canBo; }
    public String getPhongBatDau() { return phongBatDau; }
    public String getPhongKetThuc() { return phongKetThuc; }

    public void setStt(int stt) { this.stt = stt; }
    public void setCaThi(int caThi) { this.caThi = caThi; }
    public void setCanBo(Invigilator canBo) { this.canBo = canBo; }
    public void setPhongBatDau(String p) { this.phongBatDau = p; }
    public void setPhongKetThuc(String p) { this.phongKetThuc = p; }
}