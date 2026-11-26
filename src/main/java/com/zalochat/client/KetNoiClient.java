package com.zalochat.client;

import com.zalochat.model.GoiTin;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.function.Consumer;

/**
 * Quản lý kết nối Socket, gửi gói tin đồng bộ và luồng lắng nghe dữ liệu từ MayChuChat.
 */
public class KetNoiClient {
    private final Object khoaGhi = new Object();

    private Socket socket;
    private ObjectOutputStream luongGhi;
    private ObjectInputStream luongDoc;
    private volatile boolean dangKetNoi = false;
    private volatile Consumer<GoiTin> boLangNgheGoiTin;
    private volatile Runnable boLangNgheMatKetNoi;

    /**
     * Thiết lập kết nối TCP tới máy chủ và khởi chạy luồng nền đọc gói tin.
     */
    public void ketNoiMayChu(String diaChi, int cong) throws IOException {
        ngatKetNoi();
        socket = new Socket(diaChi, cong);
        luongGhi = new ObjectOutputStream(socket.getOutputStream());
        luongGhi.flush();
        luongDoc = new ObjectInputStream(socket.getInputStream());
        dangKetNoi = true;

        Thread luongLangNghe = new Thread(this::vongLapDocGoiTin, "ZaloClient-Reader");
        luongLangNghe.setDaemon(true);
        luongLangNghe.start();
    }

    /**
     * Đăng ký hàm xử lý mỗi khi nhận được gói tin từ Server.
     */
    public void datBoLangNgheGoiTin(Consumer<GoiTin> boLangNgheGoiTin) {
        this.boLangNgheGoiTin = boLangNgheGoiTin;
    }

    /**
     * Đăng ký hàm thông báo khi kết nối tới Server bị ngắt đột ngột.
     */
    public void datBoLangNgheMatKetNoi(Runnable boLangNgheMatKetNoi) {
        this.boLangNgheMatKetNoi = boLangNgheMatKetNoi;
    }

    /**
     * Gửi gói tin tới Server một cách an toàn đa luồng.
     */
    public void guiGoiTin(GoiTin goiTin) throws IOException {
        synchronized (khoaGhi) {
            if (!dangKetNoi || luongGhi == null) {
                throw new IOException("Chưa kết nối tới máy chủ!");
            }
            luongGhi.writeObject(goiTin);
            luongGhi.flush();
            luongGhi.reset();
        }
    }

    /**
     * Kiểm tra trạng thái kết nối hiện tại.
     */
    public boolean dangKetNoi() {
        return dangKetNoi && socket != null && !socket.isClosed();
    }

    /**
     * Đọc liên tục các gói tin gửi từ Server trên luồng nền.
     */
    private void vongLapDocGoiTin() {
        try {
            while (dangKetNoi) {
                Object duLieu = luongDoc.readObject();
                if (duLieu instanceof GoiTin goiTin) {
                    Consumer<GoiTin> langNghe = this.boLangNgheGoiTin;
                    if (langNghe != null) {
                        langNghe.accept(goiTin);
                    }
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            if (dangKetNoi) {
                dangKetNoi = false;
                Runnable matKetNoi = this.boLangNgheMatKetNoi;
                if (matKetNoi != null) {
                    matKetNoi.run();
                }
            }
        } finally {
            dongTaiNguyen();
        }
    }

    /**
     * Ngắt kết nối chủ động khi người dùng đăng xuất hoặc đóng ứng dụng.
     */
    public void ngatKetNoi() {
        dangKetNoi = false;
        boLangNgheMatKetNoi = null;
        dongTaiNguyen();
    }

    private void dongTaiNguyen() {
        try {
            if (luongDoc != null) {
                luongDoc.close();
            }
        } catch (IOException ignored) {
        }
        try {
            if (luongGhi != null) {
                luongGhi.close();
            }
        } catch (IOException ignored) {
        }
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
        luongDoc = null;
        luongGhi = null;
        socket = null;
    }
}
