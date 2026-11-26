package com.zalochat.client.service;

import com.zalochat.client.KetNoiClient;
import com.zalochat.model.GoiTin;
import com.zalochat.model.LoaiGoiTin;
import com.zalochat.model.LoaiTinNhan;
import com.zalochat.model.NguoiDung;
import com.zalochat.model.TinNhan;

import java.io.IOException;

/**
 * Dịch vụ đóng gói và gửi tin nhắn cá nhân 1-1 (P2P) qua kết nối Socket.
 */
public class DichVuP2P {
    private final KetNoiClient ketNoiClient;

    public DichVuP2P(KetNoiClient ketNoiClient) {
        this.ketNoiClient = ketNoiClient;
    }

    /**
     * Gửi một tin nhắn bất kỳ (văn bản hoặc đa phương tiện) đến một người dùng cụ thể.
     */
    public void guiTinNhanCaNhan(NguoiDung nguoiGui, int maNguoiNhan, TinNhan tinNhan) throws IOException {
        tinNhan.datMaNguoiGui(nguoiGui.layMaNguoiDung());
        tinNhan.datTenNguoiGui(nguoiGui.layTenHienThi());
        tinNhan.datMaNguoiNhan(maNguoiNhan);
        tinNhan.datMaNhom(null);

        GoiTin goi = new GoiTin(LoaiGoiTin.GUI_TIN_NHAN_CA_NHAN);
        goi.datTinNhan(tinNhan);
        ketNoiClient.guiGoiTin(goi);
    }

    /**
     * Gửi nhanh một tin nhắn văn bản 1-1.
     */
    public void guiTinVanBanCaNhan(NguoiDung nguoiGui, int maNguoiNhan, String noiDung) throws IOException {
        TinNhan tn = new TinNhan();
        tn.datLoaiTinNhan(LoaiTinNhan.VAN_BAN);
        tn.datNoiDung(noiDung);
        guiTinNhanCaNhan(nguoiGui, maNguoiNhan, tn);
    }
}
