package com.zalochat.model;

import java.io.Serializable;
import java.util.List;

/**
 * Gói tin thống nhất truyền qua ObjectOutputStream/ObjectInputStream giữa Client và Server.
 */
public class GoiTin implements Serializable {
    private static final long serialVersionUID = 1L;

    private LoaiGoiTin loaiGoiTin;
    private boolean thanhCong;
    private String thongBao;

    private String tenDangNhap;
    private String matKhau;
    private String matKhauMoi;
    private String tenHienThi;

    private NguoiDung nguoiDung;
    private NhomChat nhomChat;
    private TinNhan tinNhan;

    private List<NguoiDung> danhSachNguoiDung;
    private List<NhomChat> danhSachNhom;
    private List<TinNhan> danhSachTinNhan;
    private List<TinNhan> danhSachThongBao;
    private List<Integer> danhSachMaTinNhan;
    private List<Integer> danhSachMaBiChan;
    private List<Integer> danhSachMaDaTroChuyen;

    private boolean laNhom;
    private boolean chan;
    private int maDoiTuong;
    private TrangThaiTinNhan trangThaiMoi;

    public GoiTin() {
    }

    public GoiTin(LoaiGoiTin loaiGoiTin) {
        this.loaiGoiTin = loaiGoiTin;
    }

    public LoaiGoiTin layLoaiGoiTin() {
        return loaiGoiTin;
    }

    public void datLoaiGoiTin(LoaiGoiTin loaiGoiTin) {
        this.loaiGoiTin = loaiGoiTin;
    }

    public boolean thanhCong() {
        return thanhCong;
    }

    public void datThanhCong(boolean thanhCong) {
        this.thanhCong = thanhCong;
    }

    public String layThongBao() {
        return thongBao;
    }

    public void datThongBao(String thongBao) {
        this.thongBao = thongBao;
    }

    public String layTenDangNhap() {
        return tenDangNhap;
    }

    public void datTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }

    public String layMatKhau() {
        return matKhau;
    }

    public void datMatKhau(String matKhau) {
        this.matKhau = matKhau;
    }

    public String layMatKhauMoi() {
        return matKhauMoi;
    }

    public void datMatKhauMoi(String matKhauMoi) {
        this.matKhauMoi = matKhauMoi;
    }

    public String layTenHienThi() {
        return tenHienThi;
    }

    public void datTenHienThi(String tenHienThi) {
        this.tenHienThi = tenHienThi;
    }

    public NguoiDung layNguoiDung() {
        return nguoiDung;
    }

    public void datNguoiDung(NguoiDung nguoiDung) {
        this.nguoiDung = nguoiDung;
    }

    public NhomChat layNhomChat() {
        return nhomChat;
    }

    public void datNhomChat(NhomChat nhomChat) {
        this.nhomChat = nhomChat;
    }

    public TinNhan layTinNhan() {
        return tinNhan;
    }

    public void datTinNhan(TinNhan tinNhan) {
        this.tinNhan = tinNhan;
    }

    public List<NguoiDung> layDanhSachNguoiDung() {
        return danhSachNguoiDung;
    }

    public void datDanhSachNguoiDung(List<NguoiDung> danhSachNguoiDung) {
        this.danhSachNguoiDung = danhSachNguoiDung;
    }

    public List<NhomChat> layDanhSachNhom() {
        return danhSachNhom;
    }

    public void datDanhSachNhom(List<NhomChat> danhSachNhom) {
        this.danhSachNhom = danhSachNhom;
    }

    public List<TinNhan> layDanhSachTinNhan() {
        return danhSachTinNhan;
    }

    public void datDanhSachTinNhan(List<TinNhan> danhSachTinNhan) {
        this.danhSachTinNhan = danhSachTinNhan;
    }

    public List<TinNhan> layDanhSachThongBao() {
        return danhSachThongBao;
    }

    public void datDanhSachThongBao(List<TinNhan> danhSachThongBao) {
        this.danhSachThongBao = danhSachThongBao;
    }

    public List<Integer> layDanhSachMaTinNhan() {
        return danhSachMaTinNhan;
    }

    public void datDanhSachMaTinNhan(List<Integer> danhSachMaTinNhan) {
        this.danhSachMaTinNhan = danhSachMaTinNhan;
    }

    public List<Integer> layDanhSachMaBiChan() {
        return danhSachMaBiChan;
    }

    public void datDanhSachMaBiChan(List<Integer> danhSachMaBiChan) {
        this.danhSachMaBiChan = danhSachMaBiChan;
    }

    public List<Integer> layDanhSachMaDaTroChuyen() {
        return danhSachMaDaTroChuyen;
    }

    public void datDanhSachMaDaTroChuyen(List<Integer> danhSachMaDaTroChuyen) {
        this.danhSachMaDaTroChuyen = danhSachMaDaTroChuyen;
    }

    public boolean laNhom() {
        return laNhom;
    }

    public void datLaNhom(boolean laNhom) {
        this.laNhom = laNhom;
    }

    public boolean chan() {
        return chan;
    }

    public void datChan(boolean chan) {
        this.chan = chan;
    }

    public int layMaDoiTuong() {
        return maDoiTuong;
    }

    public void datMaDoiTuong(int maDoiTuong) {
        this.maDoiTuong = maDoiTuong;
    }

    public TrangThaiTinNhan layTrangThaiMoi() {
        return trangThaiMoi;
    }

    public void datTrangThaiMoi(TrangThaiTinNhan trangThaiMoi) {
        this.trangThaiMoi = trangThaiMoi;
    }
}
