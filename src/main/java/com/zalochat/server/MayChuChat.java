package com.zalochat.server;

import com.zalochat.database.QuanLyCSDL;
import com.zalochat.model.NguoiDung;
import com.zalochat.model.NhomChat;
import com.zalochat.model.TinNhan;
import com.zalochat.server.gui.KhoiChayServerFX;
import com.zalochat.server.service.XuLyLichSu;
import com.zalochat.server.service.XuLyNhomMulticast;
import com.zalochat.server.service.XuLyP2P;
import com.zalochat.server.service.XuLyTaiKhoan;
import com.zalochat.server.service.XuLyThongBaoBroadcast;
import com.zalochat.server.service.XuLyTrangThai;
import com.zalochat.server.service.XuLyXacThuc;
import javafx.application.Application;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Máy chủ Socket trung tâm điều phối kết nối và ủy quyền sang các Service chuyên biệt
 * (Xác thực, Tài khoản, P2P, Nhóm Multicast, Thông báo Admin Broadcast, Lịch sử, Trạng thái).
 */
public class MayChuChat {
    public static final int CONG_MAC_DINH = 5000;
    private static final DateTimeFormatter DINH_DANG_GIO = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final int cong;
    private final QuanLyCSDL quanLyCSDL;
    private final ConcurrentHashMap<Integer, XuLyClient> danhSachClientOnline = new ConcurrentHashMap<>();

    private final XuLyTrangThai xuLyTrangThai;
    private final XuLyXacThuc xuLyXacThuc;
    private final XuLyTaiKhoan xuLyTaiKhoan;
    private final XuLyP2P xuLyP2P;
    private final XuLyNhomMulticast xuLyNhomMulticast;
    private final XuLyThongBaoBroadcast xuLyThongBaoBroadcast;
    private final XuLyLichSu xuLyLichSu;

    private ExecutorService boXuLyLuong;
    private ServerSocket mayChuSocket;
    private volatile boolean dangChay = false;

    private volatile Consumer<String> boLangNgheNhatKy;
    private volatile Runnable boLangNgheThayDoiDuLieu;

    public MayChuChat() {
        this(CONG_MAC_DINH, "zalo_chat.db");
    }

    public MayChuChat(int cong, String duongDanCSDL) {
        this.cong = cong;
        this.quanLyCSDL = new QuanLyCSDL(duongDanCSDL);
        this.xuLyTrangThai = new XuLyTrangThai(this, quanLyCSDL);
        this.xuLyXacThuc = new XuLyXacThuc(this, quanLyCSDL, xuLyTrangThai);
        this.xuLyTaiKhoan = new XuLyTaiKhoan(this, quanLyCSDL, xuLyTrangThai);
        this.xuLyP2P = new XuLyP2P(this, quanLyCSDL);
        this.xuLyNhomMulticast = new XuLyNhomMulticast(this, quanLyCSDL);
        this.xuLyThongBaoBroadcast = new XuLyThongBaoBroadcast(this, quanLyCSDL);
        this.xuLyLichSu = new XuLyLichSu(this, quanLyCSDL);
    }

    /**
     * Khởi chạy giao diện quản lý và theo dõi Server (JavaFX Server GUI).
     */
    public static void main(String[] args) {
        Application.launch(KhoiChayServerFX.class, args);
    }

    /**
     * Mở ServerSocket tại cổng cấu hình và lắng nghe kết nối từ các Client.
     */
    public void khoiDongMayChu() {
        try {
            boXuLyLuong = Executors.newCachedThreadPool();
            mayChuSocket = new ServerSocket(cong);
            dangChay = true;
            ghiNhatKy("SERVER", "Máy chủ ZaloChat đang chạy tại cổng " + cong + " (tài khoản mẫu: an/123, binh/123, cuong/123).");
            thongBaoThayDoiDuLieu();

            while (dangChay) {
                Socket ketNoiMoi = mayChuSocket.accept();
                XuLyClient xuLyClient = new XuLyClient(ketNoiMoi, this);
                boXuLyLuong.execute(xuLyClient);
            }
        } catch (IOException e) {
            if (dangChay) {
                ghiNhatKy("ERROR", "Lỗi máy chủ Socket: " + e.getMessage());
            }
        } finally {
            dungMayChu();
        }
    }

    /**
     * Dừng máy chủ, ngắt toàn bộ kết nối Client và giải phóng cơ sở dữ liệu.
     */
    public synchronized void dungMayChu() {
        boolean tungChay = dangChay || (mayChuSocket != null && !mayChuSocket.isClosed());
        dangChay = false;
        try {
            if (mayChuSocket != null && !mayChuSocket.isClosed()) {
                mayChuSocket.close();
            }
        } catch (IOException ignored) {
        }
        for (XuLyClient client : danhSachClientOnline.values()) {
            client.dongKetNoi();
        }
        danhSachClientOnline.clear();
        if (boXuLyLuong != null) {
            boXuLyLuong.shutdownNow();
        }
        quanLyCSDL.dongKetNoi();
        if (tungChay) {
            ghiNhatKy("SERVER", "Đã dừng máy chủ ZaloChat.");
            thongBaoThayDoiDuLieu();
        }
    }

    public boolean dangChay() {
        return dangChay;
    }

    public int layCong() {
        return cong;
    }

    public QuanLyCSDL layQuanLyCSDL() {
        return quanLyCSDL;
    }

    public XuLyXacThuc layXuLyXacThuc() {
        return xuLyXacThuc;
    }

    public XuLyTaiKhoan layXuLyTaiKhoan() {
        return xuLyTaiKhoan;
    }

    public XuLyP2P layXuLyP2P() {
        return xuLyP2P;
    }

    public XuLyNhomMulticast layXuLyNhomMulticast() {
        return xuLyNhomMulticast;
    }

    public XuLyThongBaoBroadcast layXuLyThongBaoBroadcast() {
        return xuLyThongBaoBroadcast;
    }

    public XuLyLichSu layXuLyLichSu() {
        return xuLyLichSu;
    }

    public XuLyTrangThai layXuLyTrangThai() {
        return xuLyTrangThai;
    }

    public void datBoLangNgheNhatKy(Consumer<String> boLangNgheNhatKy) {
        this.boLangNgheNhatKy = boLangNgheNhatKy;
    }

    public void datBoLangNgheThayDoiDuLieu(Runnable boLangNgheThayDoiDuLieu) {
        this.boLangNgheThayDoiDuLieu = boLangNgheThayDoiDuLieu;
    }

    public void ghiNhatKy(String theLoai, String noiDung) {
        String dongLog = "[" + LocalTime.now().format(DINH_DANG_GIO) + "] [" + theLoai + "] " + noiDung;
        System.out.println(dongLog);
        Consumer<String> langNghe = this.boLangNgheNhatKy;
        if (langNghe != null) {
            langNghe.accept(dongLog);
        }
    }

    public void thongBaoThayDoiDuLieu() {
        Runnable langNghe = this.boLangNgheThayDoiDuLieu;
        if (langNghe != null) {
            langNghe.run();
        }
    }

    public boolean dangKyClientOnline(int maNguoiDung, XuLyClient xuLyClient) {
        return danhSachClientOnline.putIfAbsent(maNguoiDung, xuLyClient) == null;
    }

    public void huyDangKyClientOnline(int maNguoiDung, XuLyClient xuLyClient) {
        if (danhSachClientOnline.remove(maNguoiDung, xuLyClient) && dangChay) {
            xuLyTrangThai.capNhatTrangThaiOnline();
        }
    }

    public XuLyClient layClientOnline(int maNguoiDung) {
        return danhSachClientOnline.get(maNguoiDung);
    }

    public Collection<XuLyClient> layTatCaClientOnline() {
        return danhSachClientOnline.values();
    }

    public int demSoClientOnline() {
        return danhSachClientOnline.size();
    }

    public List<NguoiDung> layDanhSachNguoiDungKemTrangThai() {
        List<NguoiDung> danhSach = quanLyCSDL.layDanhSachTatCaNguoiDung();
        for (NguoiDung nd : danhSach) {
            nd.datDangOnline(danhSachClientOnline.containsKey(nd.layMaNguoiDung()));
        }
        return danhSach;
    }

    public List<NhomChat> layDanhSachTatCaNhom() {
        return quanLyCSDL.layDanhSachTatCaNhom();
    }

    public int demTongSoTinNhan() {
        return quanLyCSDL.demTongSoTinNhan();
    }

    public void xuLyGuiTinNhanCaNhan(TinNhan tinNhan) {
        xuLyP2P.xuLyGuiTinNhanCaNhan(tinNhan);
    }

    public void xuLyGuiTinNhanNhom(TinNhan tinNhan) {
        xuLyNhomMulticast.xuLyGuiTinNhanNhom(tinNhan);
    }

    public void xuLyTaoNhomMoi(NhomChat nhomYeuCau, int maNguoiTao) {
        xuLyNhomMulticast.xuLyTaoNhomMoi(nhomYeuCau, maNguoiTao);
    }

    public void xuLyDanhDauDaXem(int maNguoiXem, boolean laNhom, int maDoiTuong) {
        xuLyTrangThai.xuLyDanhDauDaXem(maNguoiXem, laNhom, maDoiTuong);
    }

    public void capNhatTrangThaiOnline() {
        xuLyTrangThai.capNhatTrangThaiOnline();
    }
}
