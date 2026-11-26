package com.zalochat.server.service;

import com.zalochat.database.QuanLyCSDL;
import com.zalochat.model.GoiTin;
import com.zalochat.model.LoaiGoiTin;
import com.zalochat.model.NguoiDung;
import com.zalochat.model.TinNhan;
import com.zalochat.server.MayChuChat;
import com.zalochat.server.XuLyClient;

import java.util.List;

/**
 * Xử lý truy vấn và xóa lịch sử trò chuyện P2P và Nhóm từ SQLite.
 */
public class XuLyLichSu {
    private final MayChuChat mayChu;
    private final QuanLyCSDL quanLyCSDL;

    public XuLyLichSu(MayChuChat mayChu, QuanLyCSDL quanLyCSDL) {
        this.mayChu = mayChu;
        this.quanLyCSDL = quanLyCSDL;
    }

    /**
     * Tải danh sách tin nhắn cũ của cuộc trò chuyện cá nhân hoặc nhóm gửi về Client.
     */
    public void xuLyYeuCauLichSu(XuLyClient client, GoiTin yeuCau) {
        NguoiDung nguoiDungHienTai = client.layNguoiDungHienTai();
        if (nguoiDungHienTai == null) {
            return;
        }
        List<TinNhan> lichSu = yeuCau.laNhom()
                ? quanLyCSDL.layLichSuNhom(yeuCau.layMaDoiTuong())
                : quanLyCSDL.layLichSuCaNhan(nguoiDungHienTai.layMaNguoiDung(), yeuCau.layMaDoiTuong());

        GoiTin phanHoi = new GoiTin(LoaiGoiTin.TRA_VE_LICH_SU);
        phanHoi.datLaNhom(yeuCau.laNhom());
        phanHoi.datMaDoiTuong(yeuCau.layMaDoiTuong());
        phanHoi.datDanhSachTinNhan(lichSu);
        client.guiGoiTin(phanHoi);

        mayChu.ghiNhatKy("HISTORY", nguoiDungHienTai.layTenHienThi() + " tải "
                + lichSu.size() + " tin (" + (yeuCau.laNhom() ? "Nhóm #" : "P2P #") + yeuCau.layMaDoiTuong() + ").");
    }

    /**
     * Xóa toàn bộ tin nhắn trong cuộc trò chuyện hiện tại khỏi SQLite.
     */
    public void xuLyXoaLichSu(XuLyClient client, GoiTin yeuCau) {
        NguoiDung nguoiDungHienTai = client.layNguoiDungHienTai();
        if (nguoiDungHienTai == null) {
            return;
        }
        if (yeuCau.laNhom()) {
            quanLyCSDL.xoaLichSuNhom(yeuCau.layMaDoiTuong());
        } else {
            quanLyCSDL.xoaLichSuCaNhan(nguoiDungHienTai.layMaNguoiDung(), yeuCau.layMaDoiTuong());
        }

        GoiTin phanHoi = new GoiTin(LoaiGoiTin.KET_QUA_XOA_LICH_SU);
        phanHoi.datThanhCong(true);
        phanHoi.datLaNhom(yeuCau.laNhom());
        phanHoi.datMaDoiTuong(yeuCau.layMaDoiTuong());
        phanHoi.datThongBao("Đã xóa toàn bộ lịch sử đoạn chat!");
        client.guiGoiTin(phanHoi);

        mayChu.ghiNhatKy("HISTORY", nguoiDungHienTai.layTenHienThi() + " đã xóa lịch sử "
                + (yeuCau.laNhom() ? "Nhóm #" : "P2P #") + yeuCau.layMaDoiTuong() + ".");
        mayChu.thongBaoThayDoiDuLieu();
    }
}
