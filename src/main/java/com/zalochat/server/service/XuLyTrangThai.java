package com.zalochat.server.service;

import com.zalochat.database.QuanLyCSDL;
import com.zalochat.model.GoiTin;
import com.zalochat.model.LoaiGoiTin;
import com.zalochat.model.NguoiDung;
import com.zalochat.model.NhomChat;
import com.zalochat.model.TinNhan;
import com.zalochat.model.TrangThaiTinNhan;
import com.zalochat.server.MayChuChat;
import com.zalochat.server.XuLyClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Xử lý trạng thái Online/Offline của người dùng và trạng thái tin nhắn (Đã gửi -> Đã nhận -> Đã xem).
 */
public class XuLyTrangThai {
    private final MayChuChat mayChu;
    private final QuanLyCSDL quanLyCSDL;

    public XuLyTrangThai(MayChuChat mayChu, QuanLyCSDL quanLyCSDL) {
        this.mayChu = mayChu;
        this.quanLyCSDL = quanLyCSDL;
    }

    /**
     * Phát danh sách người dùng kèm trạng thái Online/Offline tới tất cả Client đang kết nối.
     */
    public void capNhatTrangThaiOnline() {
        List<NguoiDung> danhSach = mayChu.layDanhSachNguoiDungKemTrangThai();
        GoiTin goiTin = new GoiTin(LoaiGoiTin.CAP_NHAT_TRANG_THAI_ONLINE);
        goiTin.datDanhSachNguoiDung(danhSach);
        for (XuLyClient client : mayChu.layTatCaClientOnline()) {
            client.guiGoiTin(goiTin);
        }
        mayChu.thongBaoThayDoiDuLieu();
    }

    /**
     * Cập nhật các tin nhắn thành Đã xem và gửi tín hiệu thời gian thực về cho người gửi.
     */
    public void xuLyDanhDauDaXem(int maNguoiXem, boolean laNhom, int maDoiTuong) {
        if (!laNhom) {
            List<Integer> dsId = quanLyCSDL.capNhatDaXemCaNhan(maDoiTuong, maNguoiXem);
            if (!dsId.isEmpty()) {
                XuLyClient clientGui = mayChu.layClientOnline(maDoiTuong);
                if (clientGui != null) {
                    GoiTin goi = new GoiTin(LoaiGoiTin.CAP_NHAT_TRANG_THAI_TIN_NHAN);
                    goi.datLaNhom(false);
                    goi.datMaDoiTuong(maNguoiXem);
                    goi.datDanhSachMaTinNhan(dsId);
                    goi.datTrangThaiMoi(TrangThaiTinNhan.DA_XEM);
                    clientGui.guiGoiTin(goi);
                }
                mayChu.ghiNhatKy("STATE", "ID#" + maNguoiXem + " đã xem " + dsId.size() + " tin từ ID#" + maDoiTuong + ".");
            }
        } else {
            List<Integer> dsId = quanLyCSDL.capNhatDaXemNhom(maDoiTuong, maNguoiXem);
            if (!dsId.isEmpty()) {
                NhomChat nhom = quanLyCSDL.layNhomTheoMa(maDoiTuong);
                if (nhom != null) {
                    for (Integer maThanhVien : nhom.layDanhSachMaThanhVien()) {
                        if (maThanhVien != maNguoiXem) {
                            XuLyClient client = mayChu.layClientOnline(maThanhVien);
                            if (client != null) {
                                GoiTin goi = new GoiTin(LoaiGoiTin.CAP_NHAT_TRANG_THAI_TIN_NHAN);
                                goi.datLaNhom(true);
                                goi.datMaDoiTuong(maDoiTuong);
                                goi.datDanhSachMaTinNhan(dsId);
                                goi.datTrangThaiMoi(TrangThaiTinNhan.DA_XEM);
                                client.guiGoiTin(goi);
                            }
                        }
                    }
                }
                mayChu.ghiNhatKy("STATE", "ID#" + maNguoiXem + " đã xem " + dsId.size() + " tin nhóm #" + maDoiTuong + ".");
            }
        }
    }

    /**
     * Khi người dùng vừa đăng nhập, chuyển các tin nhắn đang ở Đã gửi sang Đã nhận và báo người gửi.
     */
    public void thongBaoDaNhanKhiMoiDangNhap(int maNguoiDung) {
        List<TinNhan> dsCapNhat = quanLyCSDL.capNhatTinNhanDaNhanKhiOnline(maNguoiDung);
        if (dsCapNhat.isEmpty()) {
            return;
        }

        Map<Integer, List<Integer>> nhomTheoNguoiGui = new HashMap<>();
        for (TinNhan tn : dsCapNhat) {
            nhomTheoNguoiGui.computeIfAbsent(tn.layMaNguoiGui(), k -> new ArrayList<>()).add(tn.layMaTinNhan());
        }

        for (Map.Entry<Integer, List<Integer>> muc : nhomTheoNguoiGui.entrySet()) {
            XuLyClient clientGui = mayChu.layClientOnline(muc.getKey());
            if (clientGui != null) {
                GoiTin goi = new GoiTin(LoaiGoiTin.CAP_NHAT_TRANG_THAI_TIN_NHAN);
                goi.datDanhSachMaTinNhan(muc.getValue());
                goi.datTrangThaiMoi(TrangThaiTinNhan.DA_NHAN);
                clientGui.guiGoiTin(goi);
            }
        }
        mayChu.ghiNhatKy("STATE", "Cập nhật " + dsCapNhat.size() + " tin chờ sang Đã nhận cho ID#" + maNguoiDung + ".");
    }
}
