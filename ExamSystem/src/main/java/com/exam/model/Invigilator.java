package com.exam.model;

public class Invigilator {
    private int stt;
    private String maGV;
    private String hoTen;
    private String ngaySinh;
    private String donVi;

    public Invigilator() {}

    public Invigilator(int stt, String maGV, String hoTen, String ngaySinh, String donVi) {
        this.stt = stt;
        this.maGV = maGV;
        this.hoTen = hoTen;
        this.ngaySinh = ngaySinh;
        this.donVi = donVi;
    }

    public int getStt() { return stt; }
    public String getMaGV() { return maGV; }
    public String getHoTen() { return hoTen; }
    public String getNgaySinh() { return ngaySinh; }
    public String getDonVi() { return donVi; }

    public void setStt(int stt) { this.stt = stt; }
    public void setMaGV(String maGV) { this.maGV = maGV; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public void setNgaySinh(String ngaySinh) { this.ngaySinh = ngaySinh; }
    public void setDonVi(String donVi) { this.donVi = donVi; }

    @Override
    public String toString() { return hoTen + " (" + maGV + ")"; }
}