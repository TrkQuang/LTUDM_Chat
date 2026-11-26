package com.zalochat.client.service;

import com.zalochat.client.KetNoiClient;
import com.zalochat.model.GoiTin;
import com.zalochat.model.LoaiGoiTin;

import java.io.IOException;

/**
 * Dịch vụ gửi tín hiệu cập nhật trạng thái Đã xem theo thời gian thực.
 */
public class DichVuTrangThai {
    private final KetNoiClient ketNoiClient;

    public DichVuTrangThai(KetNoiClient ketNoiClient) {
        this.ketNoiClient = ketNoiClient;
    }

    /**
     * Báo cho người gửi biết mình đã mở và xem tin nhắn cá nhân 1-1.
     */
    public void guiTinHieuDaXemCaNhan(int maNguoiGui) {
        guiTinHieuDaXem(false, maNguoiGui);
    }

    /**
     * Báo cho các thành viên trong nhóm biết mình đã xem tin nhắn nhóm.
     */
    public void guiTinHieuDaXemNhom(int maNhom) {
        guiTinHieuDaXem(true, maNhom);
    }

    private void guiTinHieuDaXem(boolean laNhom, int maDoiTuong) {
        GoiTin goi = new GoiTin(LoaiGoiTin.DANH_DAU_DA_XEM);
        goi.datLaNhom(laNhom);
        goi.datMaDoiTuong(maDoiTuong);
        try {
            ketNoiClient.guiGoiTin(goi);
        } catch (IOException ignored) {
        }
    }
}
