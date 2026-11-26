package com.zalochat.server.service;

import com.zalochat.database.QuanLyCSDL;
import com.zalochat.model.GoiTin;
import com.zalochat.model.LoaiGoiTin;
import com.zalochat.model.TinNhan;
import com.zalochat.server.MayChuChat;
import com.zalochat.server.XuLyClient;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Xử lý phát thông báo hệ thống từ Quản trị viên (Admin Broadcast) tới toàn bộ người dùng đang online.
 */
public class XuLyThongBaoBroadcast {
    private static final DateTimeFormatter DINH_DANG_THOI_GIAN = DateTimeFormatter.ofPattern("HH:mm dd/MM");

    private final MayChuChat mayChu;
    private final QuanLyCSDL quanLyCSDL;

    public XuLyThongBaoBroadcast(MayChuChat mayChu, QuanLyCSDL quanLyCSDL) {
        this.mayChu = mayChu;
        this.quanLyCSDL = quanLyCSDL;
    }

    /**
     * Lưu thông báo hệ thống vào CSDL và phát Broadcast đến TẤT CẢ các Client đang kết nối.
     */
    public TinNhan phatThongBaoHeThong(String noiDung) {
        if (noiDung == null || noiDung.trim().isEmpty()) {
            return null;
        }
        String thoiGian = LocalDateTime.now().format(DINH_DANG_THOI_GIAN);
        TinNhan thongBao = quanLyCSDL.luuThongBaoHeThong(noiDung.trim(), thoiGian);

        GoiTin goiBroadcast = new GoiTin(LoaiGoiTin.THONG_BAO_HE_THONG_BROADCAST);
        goiBroadcast.datTinNhan(thongBao);

        int soClientNhan = 0;
        for (XuLyClient client : mayChu.layTatCaClientOnline()) {
            client.guiGoiTin(goiBroadcast);
            soClientNhan++;
        }

        mayChu.ghiNhatKy("BROADCAST-ALL", "Thông báo ZaloChat -> " + soClientNhan + " người dùng online: " + noiDung.trim());
        mayChu.thongBaoThayDoiDuLieu();
        return thongBao;
    }

    /**
     * Trả về danh sách thông báo hệ thống trước đó khi Client yêu cầu.
     */
    public void xuLyYeuCauThongBaoHeThong(XuLyClient client) {
        List<TinNhan> dsThongBao = quanLyCSDL.layTatCaThongBaoHeThong();
        GoiTin phanHoi = new GoiTin(LoaiGoiTin.TRA_VE_THONG_BAO_HE_THONG);
        phanHoi.datDanhSachThongBao(dsThongBao);
        client.guiGoiTin(phanHoi);
    }
}
