package com.zalochat.client.service;

import com.zalochat.client.KetNoiClient;
import com.zalochat.model.GoiTin;
import com.zalochat.model.LoaiGoiTin;

import java.io.IOException;

/**
 * Dịch vụ yêu cầu tải lại hoặc xóa lịch sử trò chuyện 1-1, nhóm và tải thông báo hệ thống.
 */
public class DichVuLichSu {
    private final KetNoiClient ketNoiClient;

    public DichVuLichSu(KetNoiClient ketNoiClient) {
        this.ketNoiClient = ketNoiClient;
    }

    /**
     * Yêu cầu Server trả về toàn bộ lịch sử tin nhắn giữa mình và một người dùng khác.
     */
    public void taiLichSuCaNhan(int maNguoiDungKhac) throws IOException {
        GoiTin goi = new GoiTin(LoaiGoiTin.YEU_CAU_LICH_SU);
        goi.datLaNhom(false);
        goi.datMaDoiTuong(maNguoiDungKhac);
        ketNoiClient.guiGoiTin(goi);
    }

    /**
     * Yêu cầu Server trả về toàn bộ lịch sử tin nhắn của một nhóm chat.
     */
    public void taiLichSuNhom(int maNhom) throws IOException {
        GoiTin goi = new GoiTin(LoaiGoiTin.YEU_CAU_LICH_SU);
        goi.datLaNhom(true);
        goi.datMaDoiTuong(maNhom);
        ketNoiClient.guiGoiTin(goi);
    }

    /**
     * Yêu cầu Server xóa toàn bộ lịch sử trò chuyện 1-1 với một người dùng.
     */
    public void xoaLichSuCaNhan(int maNguoiDungKhac) throws IOException {
        GoiTin goi = new GoiTin(LoaiGoiTin.XOA_LICH_SU_TRO_CHUYEN);
        goi.datLaNhom(false);
        goi.datMaDoiTuong(maNguoiDungKhac);
        ketNoiClient.guiGoiTin(goi);
    }

    /**
     * Yêu cầu Server xóa toàn bộ lịch sử trò chuyện của một nhóm.
     */
    public void xoaLichSuNhom(int maNhom) throws IOException {
        GoiTin goi = new GoiTin(LoaiGoiTin.XOA_LICH_SU_TRO_CHUYEN);
        goi.datLaNhom(true);
        goi.datMaDoiTuong(maNhom);
        ketNoiClient.guiGoiTin(goi);
    }

    /**
     * Yêu cầu tải toàn bộ thông báo Broadcast của hệ thống từ Admin.
     */
    public void taiThongBaoHeThong() throws IOException {
        ketNoiClient.guiGoiTin(new GoiTin(LoaiGoiTin.YEU_CAU_THONG_BAO_HE_THONG));
    }
}
