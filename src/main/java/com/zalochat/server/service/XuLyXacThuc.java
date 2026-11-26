package com.zalochat.server.service;

import com.zalochat.database.QuanLyCSDL;
import com.zalochat.model.GoiTin;
import com.zalochat.model.LoaiGoiTin;
import com.zalochat.model.NguoiDung;
import com.zalochat.server.MayChuChat;
import com.zalochat.server.XuLyClient;

/**
 * Xử lý nghiệp vụ đăng nhập, đăng ký và đăng xuất tài khoản ở phía Server.
 */
public class XuLyXacThuc {
    private final MayChuChat mayChu;
    private final QuanLyCSDL quanLyCSDL;
    private final XuLyTrangThai xuLyTrangThai;

    public XuLyXacThuc(MayChuChat mayChu, QuanLyCSDL quanLyCSDL, XuLyTrangThai xuLyTrangThai) {
        this.mayChu = mayChu;
        this.quanLyCSDL = quanLyCSDL;
        this.xuLyTrangThai = xuLyTrangThai;
    }

    /**
     * Xác thực tài khoản đăng nhập, kiểm tra trùng phiên và trả về danh sách người dùng, nhóm, chặn & thông báo.
     */
    public void xuLyDangNhap(XuLyClient client, GoiTin yeuCau) {
        String tenDangNhap = yeuCau.layTenDangNhap() != null ? yeuCau.layTenDangNhap().trim() : "";
        String matKhau = yeuCau.layMatKhau() != null ? yeuCau.layMatKhau() : "";

        GoiTin phanHoi = new GoiTin(LoaiGoiTin.KET_QUA_DANG_NHAP);
        NguoiDung nd = quanLyCSDL.kiemTraDangNhap(tenDangNhap, matKhau);
        if (nd == null) {
            phanHoi.datThanhCong(false);
            phanHoi.datThongBao("Sai tên đăng nhập hoặc mật khẩu!");
            client.guiGoiTin(phanHoi);
            mayChu.ghiNhatKy("AUTH", "Đăng nhập thất bại cho tài khoản '" + tenDangNhap + "'.");
            return;
        }

        if (!mayChu.dangKyClientOnline(nd.layMaNguoiDung(), client)) {
            phanHoi.datThanhCong(false);
            phanHoi.datThongBao("Tài khoản này đang đăng nhập ở một cửa sổ khác!");
            client.guiGoiTin(phanHoi);
            mayChu.ghiNhatKy("AUTH", "Từ chối đăng nhập trùng phiên: " + tenDangNhap);
            return;
        }

        nd.datDangOnline(true);
        client.datNguoiDungHienTai(nd);

        // Cập nhật trạng thái Đã nhận cho các tin nhắn gửi lúc người dùng còn offline
        xuLyTrangThai.thongBaoDaNhanKhiMoiDangNhap(nd.layMaNguoiDung());

        phanHoi.datThanhCong(true);
        phanHoi.datThongBao("Đăng nhập thành công!");
        phanHoi.datNguoiDung(nd);
        phanHoi.datDanhSachNguoiDung(mayChu.layDanhSachNguoiDungKemTrangThai());
        phanHoi.datDanhSachNhom(quanLyCSDL.layDanhSachNhomCuaNguoiDung(nd.layMaNguoiDung()));
        phanHoi.datDanhSachMaBiChan(quanLyCSDL.layDanhSachBiChan(nd.layMaNguoiDung()));
        phanHoi.datDanhSachMaDaTroChuyen(quanLyCSDL.layDanhSachMaNguoiDaTroChuyen(nd.layMaNguoiDung()));
        phanHoi.datDanhSachThongBao(quanLyCSDL.layTatCaThongBaoHeThong());
        client.guiGoiTin(phanHoi);

        mayChu.ghiNhatKy("AUTH", nd.layTenHienThi() + " (@" + nd.layTenDangNhap() + ") đã đăng nhập.");
        xuLyTrangThai.capNhatTrangThaiOnline();
    }

    /**
     * Đăng ký tài khoản mới vào CSDL SQLite và thông báo kết quả về Client.
     */
    public void xuLyDangKy(XuLyClient client, GoiTin yeuCau) {
        String tenDangNhap = yeuCau.layTenDangNhap() != null ? yeuCau.layTenDangNhap().trim() : "";
        String matKhau = yeuCau.layMatKhau() != null ? yeuCau.layMatKhau() : "";
        String tenHienThi = yeuCau.layTenHienThi() != null ? yeuCau.layTenHienThi().trim() : "";

        GoiTin phanHoi = new GoiTin(LoaiGoiTin.KET_QUA_DANG_KY);
        if (tenDangNhap.isEmpty() || matKhau.isEmpty() || tenHienThi.isEmpty()) {
            phanHoi.datThanhCong(false);
            phanHoi.datThongBao("Vui lòng nhập đầy đủ tên đăng nhập, mật khẩu và tên hiển thị.");
            client.guiGoiTin(phanHoi);
            return;
        }

        boolean daTao = quanLyCSDL.dangKyTaiKhoan(tenDangNhap, matKhau, tenHienThi);
        if (daTao) {
            phanHoi.datThanhCong(true);
            phanHoi.datThongBao("Đăng ký thành công! Bạn có thể đăng nhập ngay.");
            mayChu.ghiNhatKy("AUTH", "Tạo tài khoản mới: " + tenHienThi + " (@" + tenDangNhap + ").");
            xuLyTrangThai.capNhatTrangThaiOnline();
        } else {
            phanHoi.datThanhCong(false);
            phanHoi.datThongBao("Tên đăng nhập '" + tenDangNhap + "' đã tồn tại!");
        }
        client.guiGoiTin(phanHoi);
    }

    /**
     * Xử lý đăng xuất và ngắt kết nối phiên hiện tại của Client.
     */
    public void xuLyDangXuat(XuLyClient client) {
        NguoiDung nd = client.layNguoiDungHienTai();
        if (nd != null) {
            mayChu.ghiNhatKy("AUTH", nd.layTenHienThi() + " (@" + nd.layTenDangNhap() + ") đã đăng xuất.");
            mayChu.huyDangKyClientOnline(nd.layMaNguoiDung(), client);
            client.datNguoiDungHienTai(null);
        }
        client.dongKetNoi();
    }
}
