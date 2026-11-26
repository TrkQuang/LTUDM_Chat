package com.zalochat.server.service;

import com.zalochat.database.QuanLyCSDL;
import com.zalochat.model.GoiTin;
import com.zalochat.model.LoaiGoiTin;
import com.zalochat.model.NguoiDung;
import com.zalochat.server.MayChuChat;
import com.zalochat.server.XuLyClient;

import java.util.List;

/**
 * Xử lý dịch vụ tài khoản phía Server: cập nhật tên, tiểu sử, avatar, mật khẩu và chặn người dùng.
 */
public class XuLyTaiKhoan {
    private final MayChuChat mayChu;
    private final QuanLyCSDL quanLyCSDL;
    private final XuLyTrangThai xuLyTrangThai;

    public XuLyTaiKhoan(MayChuChat mayChu, QuanLyCSDL quanLyCSDL, XuLyTrangThai xuLyTrangThai) {
        this.mayChu = mayChu;
        this.quanLyCSDL = quanLyCSDL;
        this.xuLyTrangThai = xuLyTrangThai;
    }

    /**
     * Cập nhật hồ sơ người dùng vào SQLite và đồng bộ ngay cho toàn bộ Client đang online.
     */
    public void xuLyCapNhatHoSo(XuLyClient client, GoiTin yeuCau) {
        NguoiDung hienTai = client.layNguoiDungHienTai();
        if (hienTai == null || yeuCau.layNguoiDung() == null) {
            return;
        }
        NguoiDung duLieuMoi = yeuCau.layNguoiDung();
        String tenMoi = duLieuMoi.layTenHienThi() != null ? duLieuMoi.layTenHienThi().trim() : "";
        if (tenMoi.isEmpty()) {
            GoiTin loi = new GoiTin(LoaiGoiTin.KET_QUA_CAP_NHAT_HO_SO);
            loi.datThanhCong(false);
            loi.datThongBao("Tên hiển thị không được để trống!");
            client.guiGoiTin(loi);
            return;
        }

        NguoiDung daCapNhat = quanLyCSDL.capNhatHoSoNguoiDung(
                hienTai.layMaNguoiDung(),
                tenMoi,
                duLieuMoi.layTieuSu(),
                duLieuMoi.layDuLieuAvatar(),
                yeuCau.layMatKhauMoi()
        );
        daCapNhat.datDangOnline(true);
        client.datNguoiDungHienTai(daCapNhat);

        GoiTin phanHoi = new GoiTin(LoaiGoiTin.KET_QUA_CAP_NHAT_HO_SO);
        phanHoi.datThanhCong(true);
        phanHoi.datThongBao("Cập nhật hồ sơ cá nhân thành công!");
        phanHoi.datNguoiDung(daCapNhat);
        client.guiGoiTin(phanHoi);

        mayChu.ghiNhatKy("ACCOUNT", daCapNhat.layTenHienThi() + " (@" + daCapNhat.layTenDangNhap() + ") đã cập nhật hồ sơ.");
        xuLyTrangThai.capNhatTrangThaiOnline();
    }

    /**
     * Lưu trạng thái chặn hoặc bỏ chặn một người dùng khác và trả danh sách đã chặn mới nhất.
     */
    public void xuLyChanNguoiDung(XuLyClient client, GoiTin yeuCau) {
        NguoiDung hienTai = client.layNguoiDungHienTai();
        if (hienTai == null) {
            return;
        }
        int maBiChan = yeuCau.layMaDoiTuong();
        boolean chan = yeuCau.chan();
        quanLyCSDL.capNhatChanNguoiDung(hienTai.layMaNguoiDung(), maBiChan, chan);

        List<Integer> dsChan = quanLyCSDL.layDanhSachBiChan(hienTai.layMaNguoiDung());
        GoiTin phanHoi = new GoiTin(LoaiGoiTin.CAP_NHAT_DANH_SACH_CHAN);
        phanHoi.datDanhSachMaBiChan(dsChan);
        phanHoi.datThongBao(chan ? "Đã chặn người dùng này." : "Đã bỏ chặn người dùng.");
        client.guiGoiTin(phanHoi);

        mayChu.ghiNhatKy("ACCOUNT", hienTai.layTenHienThi() + (chan ? " đã chặn " : " đã bỏ chặn ") + "ID#" + maBiChan + ".");
    }
}
