package com.zalochat.model;

import java.io.Serializable;

/**
 * Lưu trữ toàn bộ dữ liệu của một tin nhắn văn bản hoặc đa phương tiện.
 */
public class TinNhan implements Serializable {
    private static final long serialVersionUID = 1L;

    private int maTinNhan;
    private int maNguoiGui;
    private String tenNguoiGui;
    private Integer maNguoiNhan;
    private Integer maNhom;
    private LoaiTinNhan loaiTinNhan;
    private String noiDung;
    private String tenTep;
    private long kichThuocTep;
    private byte[] duLieuTep;
    private int thoiLuongGiay;
    private String thoiGianGui;
    private TrangThaiTinNhan trangThai;

    public TinNhan() {
        this.loaiTinNhan = LoaiTinNhan.VAN_BAN;
        this.trangThai = TrangThaiTinNhan.DA_GUI;
    }

    public int layMaTinNhan() {
        return maTinNhan;
    }

    public void datMaTinNhan(int maTinNhan) {
        this.maTinNhan = maTinNhan;
    }

    public int layMaNguoiGui() {
        return maNguoiGui;
    }

    public void datMaNguoiGui(int maNguoiGui) {
        this.maNguoiGui = maNguoiGui;
    }

    public String layTenNguoiGui() {
        return tenNguoiGui;
    }

    public void datTenNguoiGui(String tenNguoiGui) {
        this.tenNguoiGui = tenNguoiGui;
    }

    public Integer layMaNguoiNhan() {
        return maNguoiNhan;
    }

    public void datMaNguoiNhan(Integer maNguoiNhan) {
        this.maNguoiNhan = maNguoiNhan;
    }

    public Integer layMaNhom() {
        return maNhom;
    }

    public void datMaNhom(Integer maNhom) {
        this.maNhom = maNhom;
    }

    public LoaiTinNhan layLoaiTinNhan() {
        return loaiTinNhan;
    }

    public void datLoaiTinNhan(LoaiTinNhan loaiTinNhan) {
        this.loaiTinNhan = loaiTinNhan;
    }

    public String layNoiDung() {
        return noiDung;
    }

    public void datNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }

    public String layTenTep() {
        return tenTep;
    }

    public void datTenTep(String tenTep) {
        this.tenTep = tenTep;
    }

    public long layKichThuocTep() {
        return kichThuocTep;
    }

    public void datKichThuocTep(long kichThuocTep) {
        this.kichThuocTep = kichThuocTep;
    }

    public byte[] layDuLieuTep() {
        return duLieuTep;
    }

    public void datDuLieuTep(byte[] duLieuTep) {
        this.duLieuTep = duLieuTep;
    }

    public int layThoiLuongGiay() {
        return thoiLuongGiay;
    }

    public void datThoiLuongGiay(int thoiLuongGiay) {
        this.thoiLuongGiay = thoiLuongGiay;
    }

    public String layThoiGianGui() {
        return thoiGianGui;
    }

    public void datThoiGianGui(String thoiGianGui) {
        this.thoiGianGui = thoiGianGui;
    }

    public TrangThaiTinNhan layTrangThai() {
        return trangThai;
    }

    public void datTrangThai(TrangThaiTinNhan trangThai) {
        this.trangThai = trangThai;
    }

    /**
     * Kiểm tra tin nhắn này thuộc cuộc trò chuyện nhóm hay cá nhân 1-1.
     */
    public boolean laTinNhanNhom() {
        return maNhom != null && maNhom > 0;
    }
}
