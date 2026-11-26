package com.zalochat.client.service;

import com.zalochat.client.KetNoiClient;
import com.zalochat.model.GoiTin;
import com.zalochat.model.LoaiGoiTin;

import java.io.IOException;

/**
 * Dịch vụ gửi yêu cầu đăng nhập, đăng ký và đăng xuất lên máy chủ.
 */
public class DichVuXacThuc {
    private final KetNoiClient ketNoiClient;

    public DichVuXacThuc(KetNoiClient ketNoiClient) {
        this.ketNoiClient = ketNoiClient;
    }

    /**
     * Gửi yêu cầu đăng nhập bằng tên đăng nhập và mật khẩu.
     */
    public void guiYeuCauDangNhap(String tenDangNhap, String matKhau) throws IOException {
        GoiTin goi = new GoiTin(LoaiGoiTin.YEU_CAU_DANG_NHAP);
        goi.datTenDangNhap(tenDangNhap);
        goi.datMatKhau(matKhau);
        ketNoiClient.guiGoiTin(goi);
    }

    /**
     * Gửi yêu cầu đăng ký tài khoản mới lên máy chủ.
     */
    public void guiYeuCauDangKy(String tenDangNhap, String tenHienThi, String matKhau) throws IOException {
        GoiTin goi = new GoiTin(LoaiGoiTin.YEU_CAU_DANG_KY);
        goi.datTenDangNhap(tenDangNhap);
        goi.datTenHienThi(tenHienThi);
        goi.datMatKhau(matKhau);
        ketNoiClient.guiGoiTin(goi);
    }

    /**
     * Gửi tín hiệu đăng xuất khỏi phiên hiện tại.
     */
    public void guiYeuCauDangXuat() {
        try {
            if (ketNoiClient.dangKetNoi()) {
                ketNoiClient.guiGoiTin(new GoiTin(LoaiGoiTin.DANG_XUAT));
            }
        } catch (IOException ignored) {
        }
    }
}
