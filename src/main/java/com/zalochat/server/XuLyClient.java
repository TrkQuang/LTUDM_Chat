package com.zalochat.server;

import com.zalochat.model.GoiTin;
import com.zalochat.model.NguoiDung;
import com.zalochat.model.TinNhan;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * Luồng đọc/ghi Socket riêng cho từng Client và chuyển gói tin về các Service xử lý tương ứng.
 */
public class XuLyClient implements Runnable {
    private final Socket socket;
    private final MayChuChat mayChu;
    private final Object khoaGhi = new Object();

    private ObjectOutputStream luongGhi;
    private ObjectInputStream luongDoc;
    private NguoiDung nguoiDungHienTai;
    private volatile boolean dangHoatDong = true;

    public XuLyClient(Socket socket, MayChuChat mayChu) {
        this.socket = socket;
        this.mayChu = mayChu;
    }

    @Override
    public void run() {
        try {
            // Luôn khởi tạo và flush ObjectOutputStream trước ObjectInputStream để tránh treo kết nối
            luongGhi = new ObjectOutputStream(socket.getOutputStream());
            luongGhi.flush();
            luongDoc = new ObjectInputStream(socket.getInputStream());

            while (dangHoatDong) {
                Object duLieu = luongDoc.readObject();
                if (!(duLieu instanceof GoiTin goiTin)) {
                    continue;
                }
                dieuPhoiGoiTin(goiTin);
            }
        } catch (EOFException ignored) {
            // Client ngắt kết nối bình thường
        } catch (IOException | ClassNotFoundException e) {
            if (dangHoatDong && nguoiDungHienTai != null) {
                mayChu.ghiNhatKy("NET", nguoiDungHienTai.layTenHienThi() + " mất kết nối (" + e.getMessage() + ").");
            }
        } finally {
            dongKetNoi();
            if (nguoiDungHienTai != null) {
                mayChu.ghiNhatKy("AUTH", nguoiDungHienTai.layTenHienThi() + " đã ngắt kết nối.");
                mayChu.huyDangKyClientOnline(nguoiDungHienTai.layMaNguoiDung(), this);
                nguoiDungHienTai = null;
            }
        }
    }

    /**
     * Phân loại gói tin và gọi đúng Service xử lý.
     */
    private void dieuPhoiGoiTin(GoiTin goiTin) {
        if (goiTin.layLoaiGoiTin() == null) {
            return;
        }
        switch (goiTin.layLoaiGoiTin()) {
            case YEU_CAU_DANG_NHAP -> mayChu.layXuLyXacThuc().xuLyDangNhap(this, goiTin);
            case YEU_CAU_DANG_KY -> mayChu.layXuLyXacThuc().xuLyDangKy(this, goiTin);
            case DANG_XUAT -> {
                dangHoatDong = false;
                mayChu.layXuLyXacThuc().xuLyDangXuat(this);
            }
            case CAP_NHAT_HO_SO -> mayChu.layXuLyTaiKhoan().xuLyCapNhatHoSo(this, goiTin);
            case CHAN_NGUOI_DUNG -> mayChu.layXuLyTaiKhoan().xuLyChanNguoiDung(this, goiTin);
            case GUI_TIN_NHAN_CA_NHAN -> {
                if (nguoiDungHienTai != null && goiTin.layTinNhan() != null) {
                    TinNhan tn = goiTin.layTinNhan();
                    tn.datMaNguoiGui(nguoiDungHienTai.layMaNguoiDung());
                    tn.datTenNguoiGui(nguoiDungHienTai.layTenHienThi());
                    mayChu.layXuLyP2P().xuLyGuiTinNhanCaNhan(tn);
                }
            }
            case GUI_TIN_NHAN_NHOM -> {
                if (nguoiDungHienTai != null && goiTin.layTinNhan() != null) {
                    TinNhan tn = goiTin.layTinNhan();
                    tn.datMaNguoiGui(nguoiDungHienTai.layMaNguoiDung());
                    tn.datTenNguoiGui(nguoiDungHienTai.layTenHienThi());
                    mayChu.layXuLyNhomMulticast().xuLyGuiTinNhanNhom(tn);
                }
            }
            case TAO_NHOM_MOI -> {
                if (nguoiDungHienTai != null) {
                    mayChu.layXuLyNhomMulticast().xuLyTaoNhomMoi(goiTin.layNhomChat(), nguoiDungHienTai.layMaNguoiDung());
                }
            }
            case YEU_CAU_LICH_SU -> mayChu.layXuLyLichSu().xuLyYeuCauLichSu(this, goiTin);
            case XOA_LICH_SU_TRO_CHUYEN -> mayChu.layXuLyLichSu().xuLyXoaLichSu(this, goiTin);
            case YEU_CAU_THONG_BAO_HE_THONG -> mayChu.layXuLyThongBaoBroadcast().xuLyYeuCauThongBaoHeThong(this);
            case DANH_DAU_DA_XEM -> {
                if (nguoiDungHienTai != null) {
                    mayChu.layXuLyTrangThai().xuLyDanhDauDaXem(
                            nguoiDungHienTai.layMaNguoiDung(),
                            goiTin.laNhom(),
                            goiTin.layMaDoiTuong()
                    );
                }
            }
            default -> {
            }
        }
    }

    public NguoiDung layNguoiDungHienTai() {
        return nguoiDungHienTai;
    }

    public void datNguoiDungHienTai(NguoiDung nguoiDungHienTai) {
        this.nguoiDungHienTai = nguoiDungHienTai;
    }

    /**
     * Gửi gói tin về Client một cách đồng bộ, tránh lỗi khi nhiều luồng gửi song song.
     */
    public void guiGoiTin(GoiTin goiTin) {
        synchronized (khoaGhi) {
            if (!dangHoatDong || luongGhi == null) {
                return;
            }
            try {
                luongGhi.writeObject(goiTin);
                luongGhi.flush();
                luongGhi.reset();
            } catch (IOException e) {
                dongKetNoi();
            }
        }
    }

    /**
     * Đóng toàn bộ luồng đọc/ghi và Socket của Client này.
     */
    public void dongKetNoi() {
        dangHoatDong = false;
        try {
            if (luongDoc != null) {
                luongDoc.close();
            }
        } catch (IOException ignored) {
        }
        try {
            if (luongGhi != null) {
                luongGhi.close();
            }
        } catch (IOException ignored) {
        }
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
    }
}
