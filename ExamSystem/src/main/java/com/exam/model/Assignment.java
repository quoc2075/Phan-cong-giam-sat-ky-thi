package com.exam.model;

public class Assignment {
    private int stt;
    private int caThi;
    private ExamRoom phong;
    private Invigilator giamThi1;
    private Invigilator giamThi2;

    public Assignment() {}

    public Assignment(int stt, int caThi, ExamRoom phong,
                      Invigilator giamThi1, Invigilator giamThi2) {
        this.stt = stt;
        this.caThi = caThi;
        this.phong = phong;
        this.giamThi1 = giamThi1;
        this.giamThi2 = giamThi2;
    }

    public int getStt() { return stt; }
    public int getCaThi() { return caThi; }
    public ExamRoom getPhong() { return phong; }
    public Invigilator getGiamThi1() { return giamThi1; }
    public Invigilator getGiamThi2() { return giamThi2; }

    public void setStt(int stt) { this.stt = stt; }
    public void setCaThi(int caThi) { this.caThi = caThi; }
    public void setPhong(ExamRoom phong) { this.phong = phong; }
    public void setGiamThi1(Invigilator g) { this.giamThi1 = g; }
    public void setGiamThi2(Invigilator g) { this.giamThi2 = g; }
}