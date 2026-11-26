package com.zalochat.server.service;

import com.zalochat.database.QuanLyCSDL;
import com.zalochat.model.GoiTin;
import com.zalochat.model.LoaiGoiTin;
import com.zalochat.model.NhomChat;
import com.zalochat.model.TinNhan;
import com.zalochat.model.TrangThaiTinNhan;
import com.zalochat.server.MayChuChat;
import com.zalochat.server.XuLyClient;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Xử lý tạo nhóm chat mới và gửi tin nhắn theo cơ chế Multicast (1 tới N thành viên trong nhóm).
 */
public class XuLyNhomMulticast {
    private static final DateTimeFormatter DINH_DANG_THOI_GIAN = DateTimeFormatter.ofPattern("HH:mm dd/MM");

    private final MayChuChat mayChu;
    private final QuanLyCSDL quanLyCSDL;

    public XuLyNhomMulticast(MayChuChat mayChu, QuanLyCSDL quanLyCSDL) {
        this.mayChu = mayChu;
        this.quanLyCSDL = quanLyCSDL;
    }

    /**
     * Lưu nhóm mới vào CSDL và gửi Multicast danh sách nhóm mới đến đúng các thành viên trong nhóm.
     */
    public void xuLyTaoNhomMoi(NhomChat nhomYeuCau, int maNguoiTao) {
        if (nhomYeuCau == null || nhomYeuCau.layTenNhom() == null || nhomYeuCau.layTenNhom().trim().isEmpty()) {
            return;
        }
        NhomChat nhomMoi = quanLyCSDL.taoNhomMoi(
                nhomYeuCau.layTenNhom().trim(),
                maNguoiTao,
                nhomYeuCau.layDanhSachMaThanhVien()
        );
        if (nhomMoi == null) {
            return;
        }

        for (Integer maThanhVien : nhomMoi.layDanhSachMaThanhVien()) {
            XuLyClient client = mayChu.layClientOnline(maThanhVien);
            if (client != null) {
                GoiTin goiCapNhat = new GoiTin(LoaiGoiTin.CAP_NHAT_DANH_SACH_NHOM);
                goiCapNhat.datNhomChat(nhomMoi);
                goiCapNhat.datDanhSachNhom(quanLyCSDL.layDanhSachNhomCuaNguoiDung(maThanhVien));
                client.guiGoiTin(goiCapNhat);
            }
        }

        mayChu.ghiNhatKy("GROUP-MULTICAST", "Tạo nhóm mới '" + nhomMoi.layTenNhom() + "' ("
                + nhomMoi.laySoLuongThanhVien() + " thành viên).");
        mayChu.thongBaoThayDoiDuLieu();
    }

    /**
     * Lưu tin nhắn nhóm và phát Multicast chỉ tới các thành viên thuộc nhóm đang online.
     */
    public void xuLyGuiTinNhanNhom(TinNhan tinNhan) {
        if (tinNhan == null || tinNhan.layMaNhom() == null) {
            return;
        }
        NhomChat nhom = quanLyCSDL.layNhomTheoMa(tinNhan.layMaNhom());
        if (nhom == null) {
            return;
        }

        tinNhan.datThoiGianGui(LocalDateTime.now().format(DINH_DANG_THOI_GIAN));

        boolean coThanhVienKhacOnline = false;
        for (Integer maThanhVien : nhom.layDanhSachMaThanhVien()) {
            if (maThanhVien != tinNhan.layMaNguoiGui() && mayChu.layClientOnline(maThanhVien) != null) {
                coThanhVienKhacOnline = true;
                break;
            }
        }
        tinNhan.datTrangThai(coThanhVienKhacOnline ? TrangThaiTinNhan.DA_NHAN : TrangThaiTinNhan.DA_GUI);

        TinNhan tinDaLuu = quanLyCSDL.luuTinNhan(tinNhan);

        GoiTin goiTinNhom = new GoiTin(LoaiGoiTin.NHAN_TIN_NHAN_NHOM);
        goiTinNhom.datTinNhan(tinDaLuu);

        int soNguoiNhanOnline = guiMulticastToiNhom(nhom, goiTinNhom);

        mayChu.ghiNhatKy("GROUP-MULTICAST", tinDaLuu.layTenNguoiGui() + " -> Nhóm '" + nhom.layTenNhom()
                + "' [" + tinDaLuu.layLoaiTinNhan() + "] tới " + soNguoiNhanOnline + " thành viên online.");
        mayChu.thongBaoThayDoiDuLieu();
    }

    /**
     * Phát gói tin theo mô hình Multicast đến danh sách thành viên của một nhóm cụ thể.
     */
    public int guiMulticastToiNhom(NhomChat nhom, GoiTin goiTin) {
        int soNguoiNhan = 0;
        for (Integer maThanhVien : nhom.layDanhSachMaThanhVien()) {
            XuLyClient clientThanhVien = mayChu.layClientOnline(maThanhVien);
            if (clientThanhVien != null) {
                clientThanhVien.guiGoiTin(goiTin);
                soNguoiNhan++;
            }
        }
        return soNguoiNhan;
    }
}
