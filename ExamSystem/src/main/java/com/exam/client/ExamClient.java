package com.exam.client;

import java.io.*;
import java.net.Socket;
import java.nio.file.*;
import java.util.function.Consumer;

public class ExamClient {

    /** Kết quả trả về sau khi gửi request */
    public static class Result {
        public final boolean success;
        public final String  message;
        public final int     caThi;
        public final byte[]  phancongBytes;
        public final byte[]  giamsatBytes;

        Result(boolean ok, String msg, int ca, byte[] pc, byte[] gs) {
            success = ok; message = msg; caThi = ca;
            phancongBytes = pc; giamsatBytes = gs;
        }
    }

    /**
     * Gửi request lên server.
     *
     * @param host         địa chỉ server
     * @param port         cổng server
     * @param n            số phòng cần random
     * @param m            số cán bộ cần random
     * @param inputFile    file Excel (1 file, 2 sheet)
     * @param progressCb   callback báo tiến trình (0-100)
     */
    public Result send(String host, int port, int n, int m,
                       byte[] inputFile,
                       Consumer<Integer> progressCb) throws IOException {

        try (Socket socket = new Socket(host, port);
             DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
             DataInputStream  dis = new DataInputStream(socket.getInputStream())) {

            progress(progressCb, 10);

            // Gửi n, m
            dos.writeInt(n);
            dos.writeInt(m);

            // Gửi file
            dos.writeInt(inputFile.length);
            dos.write(inputFile);
            dos.flush();
            progress(progressCb, 40);

            // Đợi response
            boolean ok = dis.readBoolean();
            progress(progressCb, 60);

            if (!ok) {
                String err = dis.readUTF();
                return new Result(false, err, 0, null, null);
            }

            int caThi = dis.readInt();

            byte[] phancong = readBytes(dis);
            progress(progressCb, 80);

            byte[] giamsat = readBytes(dis);
            progress(progressCb, 100);

            return new Result(true, "OK", caThi, phancong, giamsat);
        }
    }

    private byte[] readBytes(DataInputStream dis) throws IOException {
        int len = dis.readInt();
        byte[] buf = new byte[len];
        dis.readFully(buf);
        return buf;
    }

    private void progress(Consumer<Integer> cb, int val) {
        if (cb != null) cb.accept(val);
    }
}