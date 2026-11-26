package com.zalochat.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Lưu trữ thông tin một nhóm trò chuyện và danh sách thành viên.
 */
public class NhomChat implements Serializable {
    private static final long serialVersionUID = 1L;

    private int maNhom;
    private String tenNhom;
    private int maNguoiTao;
    private List<Integer> danhSachMaThanhVien = new ArrayList<>();
    private List<String> danhSachTenThanhVien = new ArrayList<>();

    public NhomChat() {
    }

    public NhomChat(int maNhom, String tenNhom, int maNguoiTao,
                    List<Integer> danhSachMaThanhVien, List<String> danhSachTenThanhVien) {
        this.maNhom = maNhom;
        this.tenNhom = tenNhom;
        this.maNguoiTao = maNguoiTao;
        this.danhSachMaThanhVien = danhSachMaThanhVien != null ? danhSachMaThanhVien : new ArrayList<>();
        this.danhSachTenThanhVien = danhSachTenThanhVien != null ? danhSachTenThanhVien : new ArrayList<>();
    }

    public int layMaNhom() {
        return maNhom;
    }

    public void datMaNhom(int maNhom) {
        this.maNhom = maNhom;
    }

    public String layTenNhom() {
        return tenNhom;
    }

    public void datTenNhom(String tenNhom) {
        this.tenNhom = tenNhom;
    }

    public int layMaNguoiTao() {
        return maNguoiTao;
    }

    public void datMaNguoiTao(int maNguoiTao) {
        this.maNguoiTao = maNguoiTao;
    }

    public List<Integer> layDanhSachMaThanhVien() {
        return danhSachMaThanhVien;
    }

    public void datDanhSachMaThanhVien(List<Integer> danhSachMaThanhVien) {
        this.danhSachMaThanhVien = danhSachMaThanhVien != null ? danhSachMaThanhVien : new ArrayList<>();
    }

    public List<String> layDanhSachTenThanhVien() {
        return danhSachTenThanhVien;
    }

    public void datDanhSachTenThanhVien(List<String> danhSachTenThanhVien) {
        this.danhSachTenThanhVien = danhSachTenThanhVien != null ? danhSachTenThanhVien : new ArrayList<>();
    }

    /**
     * Trả về tổng số thành viên hiện có trong nhóm.
     */
    public int laySoLuongThanhVien() {
        return danhSachMaThanhVien != null ? danhSachMaThanhVien.size() : 0;
    }

    @Override
    public String toString() {
        return tenNhom != null ? tenNhom : "Nhóm #" + maNhom;
    }
}
