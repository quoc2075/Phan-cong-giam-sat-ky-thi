package com.exam.model;

public class ExamRoom {
    private int stt;
    private String maPhong;
    private String diaDiem;

    public ExamRoom() {}

    public ExamRoom(int stt, String maPhong, String diaDiem) {
        this.stt = stt;
        this.maPhong = maPhong;
        this.diaDiem = diaDiem;
    }

    public int getStt() { return stt; }
    public String getMaPhong() { return maPhong; }
    public String getDiaDiem() { return diaDiem; }

    public void setStt(int stt) { this.stt = stt; }
    public void setMaPhong(String maPhong) { this.maPhong = maPhong; }
    public void setDiaDiem(String diaDiem) { this.diaDiem = diaDiem; }

    @Override
    public String toString() { return maPhong + " - " + diaDiem; }
}