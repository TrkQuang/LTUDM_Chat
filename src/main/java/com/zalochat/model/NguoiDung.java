package com.zalochat.model;

import java.io.Serializable;

/**
 * Lưu trữ thông tin tài khoản người dùng, hồ sơ cá nhân (tiểu sử, avatar) và trạng thái trực tuyến.
 */
public class NguoiDung implements Serializable {
    private static final long serialVersionUID = 1L;

    private int maNguoiDung;
    private String tenDangNhap;
    private String tenHienThi;
    private String tieuSu;
    private byte[] duLieuAvatar;
    private boolean dangOnline;

    public NguoiDung() {
    }

    public NguoiDung(int maNguoiDung, String tenDangNhap, String tenHienThi, boolean dangOnline) {
        this.maNguoiDung = maNguoiDung;
        this.tenDangNhap = tenDangNhap;
        this.tenHienThi = tenHienThi;
        this.dangOnline = dangOnline;
    }

    public int layMaNguoiDung() {
        return maNguoiDung;
    }

    public void datMaNguoiDung(int maNguoiDung) {
        this.maNguoiDung = maNguoiDung;
    }

    public String layTenDangNhap() {
        return tenDangNhap;
    }

    public void datTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }

    public String layTenHienThi() {
        return tenHienThi;
    }

    public void datTenHienThi(String tenHienThi) {
        this.tenHienThi = tenHienThi;
    }

    public String layTieuSu() {
        return tieuSu;
    }

    public void datTieuSu(String tieuSu) {
        this.tieuSu = tieuSu;
    }

    public byte[] layDuLieuAvatar() {
        return duLieuAvatar;
    }

    public void datDuLieuAvatar(byte[] duLieuAvatar) {
        this.duLieuAvatar = duLieuAvatar;
    }

    public boolean dangOnline() {
        return dangOnline;
    }

    public void datDangOnline(boolean dangOnline) {
        this.dangOnline = dangOnline;
    }

    /**
     * Lấy chữ cái đầu tiên của từ cuối trong tên để vẽ avatar hình tròn.
     */
    public String layChuCaiDau() {
        if (tenHienThi == null || tenHienThi.trim().isEmpty()) {
            return "?";
        }
        String[] cacTu = tenHienThi.trim().split("\\s+");
        String tuCuoi = cacTu[cacTu.length - 1];
        return tuCuoi.substring(0, 1).toUpperCase();
    }

    /**
     * Lấy 2 chữ cái đại diện (chữ cái đầu của 2 từ cuối, ví dụ "Lê Minh Cường" -> "MC").
     */
    public String layHaiChuCaiDau() {
        if (tenHienThi == null || tenHienThi.trim().isEmpty()) {
            return "?";
        }
        String[] cacTu = tenHienThi.trim().split("\\s+");
        if (cacTu.length == 1) {
            String tu = cacTu[0].toUpperCase();
            return tu.length() >= 2 ? tu.substring(0, 2) : tu;
        }
        String tuApCuoi = cacTu[cacTu.length - 2];
        String tuCuoi = cacTu[cacTu.length - 1];
        return (tuApCuoi.substring(0, 1) + tuCuoi.substring(0, 1)).toUpperCase();
    }

    @Override
    public String toString() {
        return tenHienThi != null ? tenHienThi : tenDangNhap;
    }
}
