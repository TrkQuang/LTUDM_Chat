package com.zalochat.client.service;

import com.zalochat.client.KetNoiClient;
import com.zalochat.model.GoiTin;
import com.zalochat.model.LoaiGoiTin;
import com.zalochat.model.LoaiTinNhan;
import com.zalochat.model.NguoiDung;
import com.zalochat.model.NhomChat;
import com.zalochat.model.TinNhan;

import java.io.IOException;

/**
 * Dịch vụ tạo nhóm mới và gửi tin nhắn vào nhóm chat (Group Broadcast).
 */
public class DichVuNhom {
    private final KetNoiClient ketNoiClient;

    public DichVuNhom(KetNoiClient ketNoiClient) {
        this.ketNoiClient = ketNoiClient;
    }

    /**
     * Gửi yêu cầu tạo nhóm trò chuyện mới lên Server.
     */
    public void taoNhomMoi(NhomChat nhomMoi) throws IOException {
        GoiTin goi = new GoiTin(LoaiGoiTin.TAO_NHOM_MOI);
        goi.datNhomChat(nhomMoi);
        ketNoiClient.guiGoiTin(goi);
    }

    /**
     * Gửi một tin nhắn (chữ, ảnh, tệp, video, âm thanh) vào nhóm chat.
     */
    public void guiTinNhanNhom(NguoiDung nguoiGui, int maNhom, TinNhan tinNhan) throws IOException {
        tinNhan.datMaNguoiGui(nguoiGui.layMaNguoiDung());
        tinNhan.datTenNguoiGui(nguoiGui.layTenHienThi());
        tinNhan.datMaNguoiNhan(null);
        tinNhan.datMaNhom(maNhom);

        GoiTin goi = new GoiTin(LoaiGoiTin.GUI_TIN_NHAN_NHOM);
        goi.datTinNhan(tinNhan);
        ketNoiClient.guiGoiTin(goi);
    }

    /**
     * Gửi nhanh một tin nhắn văn bản vào nhóm chat.
     */
    public void guiTinVanBanNhom(NguoiDung nguoiGui, int maNhom, String noiDung) throws IOException {
        TinNhan tn = new TinNhan();
        tn.datLoaiTinNhan(LoaiTinNhan.VAN_BAN);
        tn.datNoiDung(noiDung);
        guiTinNhanNhom(nguoiGui, maNhom, tn);
    }
}
