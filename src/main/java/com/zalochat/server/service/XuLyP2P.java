package com.zalochat.server.service;

import com.zalochat.database.QuanLyCSDL;
import com.zalochat.model.GoiTin;
import com.zalochat.model.LoaiGoiTin;
import com.zalochat.model.TinNhan;
import com.zalochat.model.TrangThaiTinNhan;
import com.zalochat.server.MayChuChat;
import com.zalochat.server.XuLyClient;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Xử lý truyền tin nhắn cá nhân 1-1 (P2P) giữa hai người dùng qua Server.
 */
public class XuLyP2P {
    private static final DateTimeFormatter DINH_DANG_THOI_GIAN = DateTimeFormatter.ofPattern("HH:mm dd/MM");

    private final MayChuChat mayChu;
    private final QuanLyCSDL quanLyCSDL;

    public XuLyP2P(MayChuChat mayChu, QuanLyCSDL quanLyCSDL) {
        this.mayChu = mayChu;
        this.quanLyCSDL = quanLyCSDL;
    }

    /**
     * Kiểm tra chặn, lưu tin nhắn P2P vào SQLite và chuyển tiếp ngay cho 2 bên.
     */
    public void xuLyGuiTinNhanCaNhan(TinNhan tinNhan) {
        if (tinNhan == null || tinNhan.layMaNguoiNhan() == null) {
            return;
        }
        XuLyClient clientGui = mayChu.layClientOnline(tinNhan.layMaNguoiGui());

        if (quanLyCSDL.kiemTraBiChan(tinNhan.layMaNguoiGui(), tinNhan.layMaNguoiNhan())) {
            if (clientGui != null) {
                GoiTin loi = new GoiTin(LoaiGoiTin.THONG_BAO_LOI);
                loi.datThongBao("Không thể gửi tin nhắn vì cuộc trò chuyện này đang ở trạng thái chặn!");
                clientGui.guiGoiTin(loi);
            }
            return;
        }

        tinNhan.datThoiGianGui(LocalDateTime.now().format(DINH_DANG_THOI_GIAN));

        XuLyClient clientNhan = mayChu.layClientOnline(tinNhan.layMaNguoiNhan());
        tinNhan.datTrangThai(clientNhan != null ? TrangThaiTinNhan.DA_NHAN : TrangThaiTinNhan.DA_GUI);

        TinNhan tinDaLuu = quanLyCSDL.luuTinNhan(tinNhan);

        GoiTin goiTinPhanHoi = new GoiTin(LoaiGoiTin.NHAN_TIN_NHAN_CA_NHAN);
        goiTinPhanHoi.datTinNhan(tinDaLuu);

        if (clientGui != null) {
            clientGui.guiGoiTin(goiTinPhanHoi);
        }
        if (clientNhan != null && clientNhan != clientGui) {
            clientNhan.guiGoiTin(goiTinPhanHoi);
        }

        mayChu.ghiNhatKy("P2P", tinDaLuu.layTenNguoiGui() + " -> ID#" + tinDaLuu.layMaNguoiNhan()
                + " [" + tinDaLuu.layLoaiTinNhan() + "] (" + tinDaLuu.layTrangThai().layTenHienThi() + ")");
        mayChu.thongBaoThayDoiDuLieu();
    }
}
