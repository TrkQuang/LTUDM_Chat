package com.zalochat.database;

import com.zalochat.model.LoaiTinNhan;
import com.zalochat.model.NguoiDung;
import com.zalochat.model.NhomChat;
import com.zalochat.model.TinNhan;
import com.zalochat.model.TrangThaiTinNhan;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Quản lý kết nối SQLite, tự động khởi tạo/nâng cấp bảng, dữ liệu mẫu,
 * hồ sơ cá nhân, chặn người dùng, thông báo hệ thống và lịch sử trò chuyện.
 */
public class QuanLyCSDL {
    private static final String DUONG_DAN_MAC_DINH = "zalo_chat.db";
    private static final DateTimeFormatter DINH_DANG_THOI_GIAN = DateTimeFormatter.ofPattern("HH:mm dd/MM");

    private final Connection ketNoi;

    public QuanLyCSDL() {
        this(DUONG_DAN_MAC_DINH);
    }

    public QuanLyCSDL(String duongDanTep) {
        try {
            this.ketNoi = DriverManager.getConnection("jdbc:sqlite:" + duongDanTep);
            try (Statement lenh = ketNoi.createStatement()) {
                lenh.execute("PRAGMA foreign_keys = ON;");
                lenh.execute("PRAGMA journal_mode = WAL;");
                lenh.execute("PRAGMA busy_timeout = 5000;");
            }
            khoiTaoCSDL();
        } catch (SQLException e) {
            throw new RuntimeException("Không thể kết nối cơ sở dữ liệu SQLite: " + e.getMessage(), e);
        }
    }

    /**
     * Tự động tạo các bảng cần thiết, nâng cấp cột mới nếu dùng DB cũ và chèn dữ liệu mẫu.
     */
    public synchronized void khoiTaoCSDL() {
        String taoBangNguoiDung = """
                CREATE TABLE IF NOT EXISTS nguoi_dung (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    ten_dang_nhap TEXT NOT NULL UNIQUE,
                    mat_khau TEXT NOT NULL,
                    ten_hien_thi TEXT NOT NULL,
                    tieu_su TEXT DEFAULT '',
                    du_lieu_avatar BLOB
                );
                """;

        String taoBangNhomChat = """
                CREATE TABLE IF NOT EXISTS nhom_chat (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    ten_nhom TEXT NOT NULL,
                    ma_nguoi_tao INTEGER NOT NULL,
                    FOREIGN KEY (ma_nguoi_tao) REFERENCES nguoi_dung(id)
                );
                """;

        String taoBangThanhVienNhom = """
                CREATE TABLE IF NOT EXISTS thanh_vien_nhom (
                    ma_nhom INTEGER NOT NULL,
                    ma_nguoi_dung INTEGER NOT NULL,
                    PRIMARY KEY (ma_nhom, ma_nguoi_dung),
                    FOREIGN KEY (ma_nhom) REFERENCES nhom_chat(id) ON DELETE CASCADE,
                    FOREIGN KEY (ma_nguoi_dung) REFERENCES nguoi_dung(id) ON DELETE CASCADE
                );
                """;

        String taoBangTinNhan = """
                CREATE TABLE IF NOT EXISTS tin_nhan (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    ma_nguoi_gui INTEGER NOT NULL,
                    ma_nguoi_nhan INTEGER,
                    ma_nhom INTEGER,
                    loai_tin_nhan TEXT NOT NULL,
                    noi_dung TEXT,
                    ten_tep TEXT,
                    kich_thuoc_tep INTEGER DEFAULT 0,
                    du_lieu_tep BLOB,
                    thoi_luong_giay INTEGER DEFAULT 0,
                    thoi_gian_gui TEXT NOT NULL,
                    trang_thai TEXT NOT NULL,
                    FOREIGN KEY (ma_nguoi_gui) REFERENCES nguoi_dung(id),
                    FOREIGN KEY (ma_nguoi_nhan) REFERENCES nguoi_dung(id),
                    FOREIGN KEY (ma_nhom) REFERENCES nhom_chat(id) ON DELETE CASCADE
                );
                """;

        String taoBangChan = """
                CREATE TABLE IF NOT EXISTS chan_nguoi_dung (
                    ma_nguoi_chan INTEGER NOT NULL,
                    ma_nguoi_bi_chan INTEGER NOT NULL,
                    PRIMARY KEY (ma_nguoi_chan, ma_nguoi_bi_chan),
                    FOREIGN KEY (ma_nguoi_chan) REFERENCES nguoi_dung(id) ON DELETE CASCADE,
                    FOREIGN KEY (ma_nguoi_bi_chan) REFERENCES nguoi_dung(id) ON DELETE CASCADE
                );
                """;

        String taoBangThongBao = """
                CREATE TABLE IF NOT EXISTS thong_bao_he_thong (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    noi_dung TEXT NOT NULL,
                    thoi_gian_gui TEXT NOT NULL
                );
                """;

        try (Statement lenh = ketNoi.createStatement()) {
            lenh.execute(taoBangNguoiDung);
            lenh.execute(taoBangNhomChat);
            lenh.execute(taoBangThanhVienNhom);
            lenh.execute(taoBangTinNhan);
            lenh.execute(taoBangChan);
            lenh.execute(taoBangThongBao);

            // Tự động bổ sung cột hồ sơ nếu mở file zalo_chat.db từ phiên bản cũ
            thuThemCotNeuThieu(lenh, "ALTER TABLE nguoi_dung ADD COLUMN tieu_su TEXT DEFAULT '';");
            thuThemCotNeuThieu(lenh, "ALTER TABLE nguoi_dung ADD COLUMN du_lieu_avatar BLOB;");

            themDuLieuMau();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khởi tạo bảng SQLite: " + e.getMessage(), e);
        }
    }

    private void thuThemCotNeuThieu(Statement lenh, String sql) {
        try {
            lenh.execute(sql);
        } catch (SQLException ignored) {
        }
    }

    /**
     * Thêm sẵn 3 tài khoản mẫu (an, binh, cuong), nhóm mẫu "Nhom Do An" và thông báo hệ thống đầu tiên.
     */
    private synchronized void themDuLieuMau() throws SQLException {
        try (Statement lenh = ketNoi.createStatement();
             ResultSet ketQua = lenh.executeQuery("SELECT COUNT(*) FROM nguoi_dung")) {
            if (ketQua.next() && ketQua.getInt(1) > 0) {
                damBaoThongBaoMacDinh();
                return;
            }
        }

        dangKyTaiKhoan("an", "123", "Nguyễn Văn An");
        dangKyTaiKhoan("binh", "123", "Trần Thị Bình");
        dangKyTaiKhoan("cuong", "123", "Lê Minh Cường");

        List<NguoiDung> tatCa = layDanhSachTatCaNguoiDung();
        List<Integer> danhSachId = new ArrayList<>();
        int maNguoiTao = 1;
        for (NguoiDung nd : tatCa) {
            danhSachId.add(nd.layMaNguoiDung());
            if ("an".equals(nd.layTenDangNhap())) {
                maNguoiTao = nd.layMaNguoiDung();
                capNhatHoSoNguoiDung(nd.layMaNguoiDung(), nd.layTenHienThi(), "Sinh viên CNTT • Yêu thích lập trình Java", null, null);
            } else if ("binh".equals(nd.layTenDangNhap())) {
                capNhatHoSoNguoiDung(nd.layMaNguoiDung(), nd.layTenHienThi(), "Thiết kế giao diện & UI/UX", null, null);
            } else if ("cuong".equals(nd.layTenDangNhap())) {
                capNhatHoSoNguoiDung(nd.layMaNguoiDung(), nd.layTenHienThi(), "Quản trị mạng & Cơ sở dữ liệu", null, null);
            }
        }

        NhomChat nhomMau = taoNhomMoi("Nhom Do An", maNguoiTao, danhSachId);
        if (nhomMau != null) {
            TinNhan tinChao = new TinNhan();
            tinChao.datMaNguoiGui(maNguoiTao);
            tinChao.datTenNguoiGui("Nguyễn Văn An");
            tinChao.datMaNhom(nhomMau.layMaNhom());
            tinChao.datLoaiTinNhan(LoaiTinNhan.VAN_BAN);
            tinChao.datNoiDung("Chào mừng cả nhóm đến với Nhom Do An! 👋");
            tinChao.datThoiGianGui(LocalDateTime.now().format(DINH_DANG_THOI_GIAN));
            tinChao.datTrangThai(TrangThaiTinNhan.DA_GUI);
            luuTinNhan(tinChao);
        }
        damBaoThongBaoMacDinh();
    }

    private void damBaoThongBaoMacDinh() throws SQLException {
        try (Statement lenh = ketNoi.createStatement();
             ResultSet rs = lenh.executeQuery("SELECT COUNT(*) FROM thong_bao_he_thong")) {
            if (rs.next() && rs.getInt(1) == 0) {
                luuThongBaoHeThong(
                        "Chào mừng bạn đến với ZaloChat! Kênh này dùng để nhận thông báo Broadcast từ Quản trị viên.",
                        LocalDateTime.now().format(DINH_DANG_THOI_GIAN)
                );
            }
        }
    }

    /**
     * Kiểm tra thông tin đăng nhập và trả về NguoiDung đầy đủ tên, tiểu sử, avatar nếu hợp lệ.
     */
    public synchronized NguoiDung kiemTraDangNhap(String tenDangNhap, String matKhau) {
        String sql = "SELECT id, ten_dang_nhap, ten_hien_thi, tieu_su, du_lieu_avatar FROM nguoi_dung WHERE ten_dang_nhap = ? AND mat_khau = ?";
        try (PreparedStatement ps = ketNoi.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            ps.setString(2, matKhau);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return docNguoiDungTuResultSet(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi kiểm tra đăng nhập: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Đăng ký tài khoản mới, trả về false nếu tên đăng nhập đã tồn tại.
     */
    public synchronized boolean dangKyTaiKhoan(String tenDangNhap, String matKhau, String tenHienThi) {
        String kiemTraSql = "SELECT id FROM nguoi_dung WHERE ten_dang_nhap = ?";
        try (PreparedStatement kiemTraPs = ketNoi.prepareStatement(kiemTraSql)) {
            kiemTraPs.setString(1, tenDangNhap);
            try (ResultSet rs = kiemTraPs.executeQuery()) {
                if (rs.next()) {
                    return false;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi kiểm tra tài khoản tồn tại: " + e.getMessage(), e);
        }

        String chenSql = "INSERT INTO nguoi_dung (ten_dang_nhap, mat_khau, ten_hien_thi, tieu_su) VALUES (?, ?, ?, '')";
        try (PreparedStatement ps = ketNoi.prepareStatement(chenSql)) {
            ps.setString(1, tenDangNhap);
            ps.setString(2, matKhau);
            ps.setString(3, tenHienThi);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Cập nhật tên hiển thị, tiểu sử, ảnh đại diện (tùy chọn) và mật khẩu mới (nếu có).
     */
    public synchronized NguoiDung capNhatHoSoNguoiDung(int maNguoiDung, String tenHienThi,
                                                       String tieuSu, byte[] duLieuAvatar, String matKhauMoi) {
        boolean coMatKhauMoi = matKhauMoi != null && !matKhauMoi.isEmpty();
        String sql = coMatKhauMoi
                ? "UPDATE nguoi_dung SET ten_hien_thi = ?, tieu_su = ?, du_lieu_avatar = ?, mat_khau = ? WHERE id = ?"
                : "UPDATE nguoi_dung SET ten_hien_thi = ?, tieu_su = ?, du_lieu_avatar = ? WHERE id = ?";

        try (PreparedStatement ps = ketNoi.prepareStatement(sql)) {
            ps.setString(1, tenHienThi);
            ps.setString(2, tieuSu != null ? tieuSu : "");
            if (duLieuAvatar != null && duLieuAvatar.length > 0) {
                ps.setBytes(3, duLieuAvatar);
            } else {
                ps.setNull(3, Types.BLOB);
            }
            if (coMatKhauMoi) {
                ps.setString(4, matKhauMoi);
                ps.setInt(5, maNguoiDung);
            } else {
                ps.setInt(4, maNguoiDung);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật hồ sơ người dùng: " + e.getMessage(), e);
        }

        String truyVan = "SELECT id, ten_dang_nhap, ten_hien_thi, tieu_su, du_lieu_avatar FROM nguoi_dung WHERE id = ?";
        try (PreparedStatement ps = ketNoi.prepareStatement(truyVan)) {
            ps.setInt(1, maNguoiDung);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return docNguoiDungTuResultSet(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đọc hồ sơ sau cập nhật: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Lấy danh sách toàn bộ người dùng đã đăng ký kèm tiểu sử và avatar.
     */
    public synchronized List<NguoiDung> layDanhSachTatCaNguoiDung() {
        List<NguoiDung> danhSach = new ArrayList<>();
        String sql = "SELECT id, ten_dang_nhap, ten_hien_thi, tieu_su, du_lieu_avatar FROM nguoi_dung ORDER BY ten_hien_thi ASC";
        try (Statement lenh = ketNoi.createStatement();
             ResultSet rs = lenh.executeQuery(sql)) {
            while (rs.next()) {
                danhSach.add(docNguoiDungTuResultSet(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách người dùng: " + e.getMessage(), e);
        }
        return danhSach;
    }

    private NguoiDung docNguoiDungTuResultSet(ResultSet rs) throws SQLException {
        NguoiDung nd = new NguoiDung(
                rs.getInt("id"),
                rs.getString("ten_dang_nhap"),
                rs.getString("ten_hien_thi"),
                false
        );
        nd.datTieuSu(rs.getString("tieu_su"));
        nd.datDuLieuAvatar(rs.getBytes("du_lieu_avatar"));
        return nd;
    }

    /**
     * Lấy danh sách mã những người dùng đã từng có lịch sử nhắn tin 1-1 với maNguoiDung.
     */
    public synchronized List<Integer> layDanhSachMaNguoiDaTroChuyen(int maNguoiDung) {
        Set<Integer> tapMa = new LinkedHashSet<>();
        String sql = """
                SELECT ma_nguoi_gui, ma_nguoi_nhan
                FROM tin_nhan
                WHERE ma_nhom IS NULL AND (ma_nguoi_gui = ? OR ma_nguoi_nhan = ?)
                ORDER BY id DESC
                """;
        try (PreparedStatement ps = ketNoi.prepareStatement(sql)) {
            ps.setInt(1, maNguoiDung);
            ps.setInt(2, maNguoiDung);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int gui = rs.getInt("ma_nguoi_gui");
                    int nhan = rs.getInt("ma_nguoi_nhan");
                    if (gui != maNguoiDung) {
                        tapMa.add(gui);
                    }
                    if (nhan != maNguoiDung && nhan > 0) {
                        tapMa.add(nhan);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách người đã trò chuyện: " + e.getMessage(), e);
        }
        return new ArrayList<>(tapMa);
    }

    /**
     * Tạo nhóm chat mới và lưu danh sách thành viên vào CSDL.
     */
    public synchronized NhomChat taoNhomMoi(String tenNhom, int maNguoiTao, List<Integer> danhSachMaThanhVien) {
        Set<Integer> tapThanhVien = new LinkedHashSet<>();
        tapThanhVien.add(maNguoiTao);
        if (danhSachMaThanhVien != null) {
            tapThanhVien.addAll(danhSachMaThanhVien);
        }

        String chenNhomSql = "INSERT INTO nhom_chat (ten_nhom, ma_nguoi_tao) VALUES (?, ?)";
        int maNhomMoi = -1;
        try {
            ketNoi.setAutoCommit(false);
            try (PreparedStatement ps = ketNoi.prepareStatement(chenNhomSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, tenNhom);
                ps.setInt(2, maNguoiTao);
                ps.executeUpdate();
                try (ResultSet khoa = ps.getGeneratedKeys()) {
                    if (khoa.next()) {
                        maNhomMoi = khoa.getInt(1);
                    }
                }
            }

            String chenThanhVienSql = "INSERT INTO thanh_vien_nhom (ma_nhom, ma_nguoi_dung) VALUES (?, ?)";
            try (PreparedStatement psTv = ketNoi.prepareStatement(chenThanhVienSql)) {
                for (Integer maThanhVien : tapThanhVien) {
                    psTv.setInt(1, maNhomMoi);
                    psTv.setInt(2, maThanhVien);
                    psTv.addBatch();
                }
                psTv.executeBatch();
            }
            ketNoi.commit();
        } catch (SQLException e) {
            try {
                ketNoi.rollback();
            } catch (SQLException ignored) {
            }
            throw new RuntimeException("Lỗi tạo nhóm mới: " + e.getMessage(), e);
        } finally {
            try {
                ketNoi.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }

        return layNhomTheoMa(maNhomMoi);
    }

    /**
     * Lấy danh sách tất cả các nhóm mà một người dùng là thành viên.
     */
    public synchronized List<NhomChat> layDanhSachNhomCuaNguoiDung(int maNguoiDung) {
        List<NhomChat> danhSach = new ArrayList<>();
        String sql = """
                SELECT nc.id
                FROM nhom_chat nc
                INNER JOIN thanh_vien_nhom tv ON nc.id = tv.ma_nhom
                WHERE tv.ma_nguoi_dung = ?
                ORDER BY nc.id ASC
                """;
        try (PreparedStatement ps = ketNoi.prepareStatement(sql)) {
            ps.setInt(1, maNguoiDung);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    NhomChat nhom = layNhomTheoMa(rs.getInt("id"));
                    if (nhom != null) {
                        danhSach.add(nhom);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách nhóm: " + e.getMessage(), e);
        }
        return danhSach;
    }

    /**
     * Lấy danh sách toàn bộ nhóm chat hiện có trong cơ sở dữ liệu (phục vụ Server GUI).
     */
    public synchronized List<NhomChat> layDanhSachTatCaNhom() {
        List<NhomChat> danhSach = new ArrayList<>();
        String sql = "SELECT id FROM nhom_chat ORDER BY id ASC";
        try (Statement lenh = ketNoi.createStatement();
             ResultSet rs = lenh.executeQuery(sql)) {
            while (rs.next()) {
                NhomChat nhom = layNhomTheoMa(rs.getInt("id"));
                if (nhom != null) {
                    danhSach.add(nhom);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách tất cả nhóm: " + e.getMessage(), e);
        }
        return danhSach;
    }

    /**
     * Đếm tổng số tin nhắn đã lưu trong hệ thống (phục vụ thống kê Server GUI).
     */
    public synchronized int demTongSoTinNhan() {
        String sql = "SELECT COUNT(*) FROM tin_nhan";
        try (Statement lenh = ketNoi.createStatement();
             ResultSet rs = lenh.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đếm tổng số tin nhắn: " + e.getMessage(), e);
        }
        return 0;
    }

    /**
     * Lấy thông tin chi tiết một nhóm cùng toàn bộ danh sách mã và tên thành viên.
     */
    public synchronized NhomChat layNhomTheoMa(int maNhom) {
        String nhomSql = "SELECT id, ten_nhom, ma_nguoi_tao FROM nhom_chat WHERE id = ?";
        NhomChat nhom = null;
        try (PreparedStatement ps = ketNoi.prepareStatement(nhomSql)) {
            ps.setInt(1, maNhom);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    nhom = new NhomChat();
                    nhom.datMaNhom(rs.getInt("id"));
                    nhom.datTenNhom(rs.getString("ten_nhom"));
                    nhom.datMaNguoiTao(rs.getInt("ma_nguoi_tao"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn nhóm: " + e.getMessage(), e);
        }

        if (nhom == null) {
            return null;
        }

        String tvSql = """
                SELECT nd.id, nd.ten_hien_thi
                FROM thanh_vien_nhom tv
                INNER JOIN nguoi_dung nd ON tv.ma_nguoi_dung = nd.id
                WHERE tv.ma_nhom = ?
                ORDER BY nd.ten_hien_thi ASC
                """;
        List<Integer> dsMa = new ArrayList<>();
        List<String> dsTen = new ArrayList<>();
        try (PreparedStatement ps = ketNoi.prepareStatement(tvSql)) {
            ps.setInt(1, maNhom);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    dsMa.add(rs.getInt("id"));
                    dsTen.add(rs.getString("ten_hien_thi"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy thành viên nhóm: " + e.getMessage(), e);
        }
        nhom.datDanhSachMaThanhVien(dsMa);
        nhom.datDanhSachTenThanhVien(dsTen);
        return nhom;
    }

    /**
     * Lưu một tin nhắn mới (văn bản hoặc tệp/ảnh/video/âm thanh) vào bảng tin_nhan.
     */
    public synchronized TinNhan luuTinNhan(TinNhan tinNhan) {
        String sql = """
                INSERT INTO tin_nhan (
                    ma_nguoi_gui, ma_nguoi_nhan, ma_nhom, loai_tin_nhan,
                    noi_dung, ten_tep, kich_thuoc_tep, du_lieu_tep,
                    thoi_luong_giay, thoi_gian_gui, trang_thai
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = ketNoi.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, tinNhan.layMaNguoiGui());
            if (tinNhan.layMaNguoiNhan() != null) {
                ps.setInt(2, tinNhan.layMaNguoiNhan());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            if (tinNhan.layMaNhom() != null) {
                ps.setInt(3, tinNhan.layMaNhom());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setString(4, tinNhan.layLoaiTinNhan().name());
            ps.setString(5, tinNhan.layNoiDung());
            ps.setString(6, tinNhan.layTenTep());
            ps.setLong(7, tinNhan.layKichThuocTep());
            if (tinNhan.layDuLieuTep() != null) {
                ps.setBytes(8, tinNhan.layDuLieuTep());
            } else {
                ps.setNull(8, Types.BLOB);
            }
            ps.setInt(9, tinNhan.layThoiLuongGiay());
            ps.setString(10, tinNhan.layThoiGianGui());
            ps.setString(11, tinNhan.layTrangThai().name());
            ps.executeUpdate();

            try (ResultSet khoa = ps.getGeneratedKeys()) {
                if (khoa.next()) {
                    tinNhan.datMaTinNhan(khoa.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lưu tin nhắn: " + e.getMessage(), e);
        }
        return tinNhan;
    }

    /**
     * Tải toàn bộ lịch sử trò chuyện 1-1 giữa hai người dùng theo thứ tự thời gian.
     */
    public synchronized List<TinNhan> layLichSuCaNhan(int maNguoiDung1, int maNguoiDung2) {
        String sql = """
                SELECT tn.*, nd.ten_hien_thi AS ten_nguoi_gui
                FROM tin_nhan tn
                INNER JOIN nguoi_dung nd ON tn.ma_nguoi_gui = nd.id
                WHERE tn.ma_nhom IS NULL
                  AND ((tn.ma_nguoi_gui = ? AND tn.ma_nguoi_nhan = ?)
                    OR (tn.ma_nguoi_gui = ? AND tn.ma_nguoi_nhan = ?))
                ORDER BY tn.id ASC
                """;
        List<TinNhan> danhSach = new ArrayList<>();
        try (PreparedStatement ps = ketNoi.prepareStatement(sql)) {
            ps.setInt(1, maNguoiDung1);
            ps.setInt(2, maNguoiDung2);
            ps.setInt(3, maNguoiDung2);
            ps.setInt(4, maNguoiDung1);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(docTinNhanTuResultSet(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tải lịch sử trò chuyện cá nhân: " + e.getMessage(), e);
        }
        return danhSach;
    }

    /**
     * Tải toàn bộ lịch sử trò chuyện của một nhóm theo thứ tự thời gian.
     */
    public synchronized List<TinNhan> layLichSuNhom(int maNhom) {
        String sql = """
                SELECT tn.*, nd.ten_hien_thi AS ten_nguoi_gui
                FROM tin_nhan tn
                INNER JOIN nguoi_dung nd ON tn.ma_nguoi_gui = nd.id
                WHERE tn.ma_nhom = ?
                ORDER BY tn.id ASC
                """;
        List<TinNhan> danhSach = new ArrayList<>();
        try (PreparedStatement ps = ketNoi.prepareStatement(sql)) {
            ps.setInt(1, maNhom);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(docTinNhanTuResultSet(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tải lịch sử trò chuyện nhóm: " + e.getMessage(), e);
        }
        return danhSach;
    }

    /**
     * Xóa toàn bộ lịch sử tin nhắn 1-1 giữa hai người dùng.
     */
    public synchronized void xoaLichSuCaNhan(int maNguoi1, int maNguoi2) {
        String sql = """
                DELETE FROM tin_nhan
                WHERE ma_nhom IS NULL
                  AND ((ma_nguoi_gui = ? AND ma_nguoi_nhan = ?)
                    OR (ma_nguoi_gui = ? AND ma_nguoi_nhan = ?))
                """;
        try (PreparedStatement ps = ketNoi.prepareStatement(sql)) {
            ps.setInt(1, maNguoi1);
            ps.setInt(2, maNguoi2);
            ps.setInt(3, maNguoi2);
            ps.setInt(4, maNguoi1);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xóa lịch sử cá nhân: " + e.getMessage(), e);
        }
    }

    /**
     * Xóa toàn bộ tin nhắn trong một nhóm chat.
     */
    public synchronized void xoaLichSuNhom(int maNhom) {
        String sql = "DELETE FROM tin_nhan WHERE ma_nhom = ?";
        try (PreparedStatement ps = ketNoi.prepareStatement(sql)) {
            ps.setInt(1, maNhom);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xóa lịch sử nhóm: " + e.getMessage(), e);
        }
    }

    /**
     * Thêm hoặc gỡ một người dùng khỏi danh sách chặn.
     */
    public synchronized void capNhatChanNguoiDung(int maNguoiChan, int maNguoiBiChan, boolean chan) {
        String sql = chan
                ? "INSERT OR IGNORE INTO chan_nguoi_dung (ma_nguoi_chan, ma_nguoi_bi_chan) VALUES (?, ?)"
                : "DELETE FROM chan_nguoi_dung WHERE ma_nguoi_chan = ? AND ma_nguoi_bi_chan = ?";
        try (PreparedStatement ps = ketNoi.prepareStatement(sql)) {
            ps.setInt(1, maNguoiChan);
            ps.setInt(2, maNguoiBiChan);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật danh sách chặn: " + e.getMessage(), e);
        }
    }

    /**
     * Lấy danh sách mã những người dùng bị maNguoiChan chặn.
     */
    public synchronized List<Integer> layDanhSachBiChan(int maNguoiChan) {
        List<Integer> ds = new ArrayList<>();
        String sql = "SELECT ma_nguoi_bi_chan FROM chan_nguoi_dung WHERE ma_nguoi_chan = ?";
        try (PreparedStatement ps = ketNoi.prepareStatement(sql)) {
            ps.setInt(1, maNguoiChan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(rs.getInt("ma_nguoi_bi_chan"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách chặn: " + e.getMessage(), e);
        }
        return ds;
    }

    /**
     * Kiểm tra hai người dùng có đang chặn nhau hay không.
     */
    public synchronized boolean kiemTraBiChan(int maNguoi1, int maNguoi2) {
        String sql = """
                SELECT 1 FROM chan_nguoi_dung
                WHERE (ma_nguoi_chan = ? AND ma_nguoi_bi_chan = ?)
                   OR (ma_nguoi_chan = ? AND ma_nguoi_bi_chan = ?)
                LIMIT 1
                """;
        try (PreparedStatement ps = ketNoi.prepareStatement(sql)) {
            ps.setInt(1, maNguoi1);
            ps.setInt(2, maNguoi2);
            ps.setInt(3, maNguoi2);
            ps.setInt(4, maNguoi1);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi kiểm tra chặn: " + e.getMessage(), e);
        }
    }

    /**
     * Lưu một thông báo hệ thống Broadcast từ Admin và trả về đối tượng TinNhan đại diện.
     */
    public synchronized TinNhan luuThongBaoHeThong(String noiDung, String thoiGianGui) {
        String sql = "INSERT INTO thong_bao_he_thong (noi_dung, thoi_gian_gui) VALUES (?, ?)";
        TinNhan tb = new TinNhan();
        tb.datMaNguoiGui(0);
        tb.datTenNguoiGui("Thông báo ZaloChat");
        tb.datLoaiTinNhan(LoaiTinNhan.VAN_BAN);
        tb.datNoiDung(noiDung);
        tb.datThoiGianGui(thoiGianGui);
        tb.datTrangThai(TrangThaiTinNhan.DA_NHAN);

        try (PreparedStatement ps = ketNoi.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, noiDung);
            ps.setString(2, thoiGianGui);
            ps.executeUpdate();
            try (ResultSet khoa = ps.getGeneratedKeys()) {
                if (khoa.next()) {
                    tb.datMaTinNhan(khoa.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lưu thông báo hệ thống: " + e.getMessage(), e);
        }
        return tb;
    }

    /**
     * Tải toàn bộ thông báo Broadcast của hệ thống theo thứ tự thời gian.
     */
    public synchronized List<TinNhan> layTatCaThongBaoHeThong() {
        List<TinNhan> ds = new ArrayList<>();
        String sql = "SELECT id, noi_dung, thoi_gian_gui FROM thong_bao_he_thong ORDER BY id ASC";
        try (Statement lenh = ketNoi.createStatement();
             ResultSet rs = lenh.executeQuery(sql)) {
            while (rs.next()) {
                TinNhan tb = new TinNhan();
                tb.datMaTinNhan(rs.getInt("id"));
                tb.datMaNguoiGui(0);
                tb.datTenNguoiGui("Thông báo ZaloChat");
                tb.datLoaiTinNhan(LoaiTinNhan.VAN_BAN);
                tb.datNoiDung(rs.getString("noi_dung"));
                tb.datThoiGianGui(rs.getString("thoi_gian_gui"));
                tb.datTrangThai(TrangThaiTinNhan.DA_XEM);
                ds.add(tb);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tải thông báo hệ thống: " + e.getMessage(), e);
        }
        return ds;
    }

    /**
     * Khi một người dùng vừa online, chuyển các tin nhắn đang ở DA_GUI gửi tới họ sang DA_NHAN.
     */
    public synchronized List<TinNhan> capNhatTinNhanDaNhanKhiOnline(int maNguoiDung) {
        List<TinNhan> danhSachDaCapNhat = new ArrayList<>();

        String truyVanSql = """
                SELECT tn.*, nd.ten_hien_thi AS ten_nguoi_gui
                FROM tin_nhan tn
                INNER JOIN nguoi_dung nd ON tn.ma_nguoi_gui = nd.id
                WHERE tn.trang_thai = 'DA_GUI'
                  AND (
                        (tn.ma_nhom IS NULL AND tn.ma_nguoi_nhan = ?)
                     OR (tn.ma_nhom IN (SELECT ma_nhom FROM thanh_vien_nhom WHERE ma_nguoi_dung = ?)
                         AND tn.ma_nguoi_gui <> ?)
                  )
                """;
        try (PreparedStatement ps = ketNoi.prepareStatement(truyVanSql)) {
            ps.setInt(1, maNguoiDung);
            ps.setInt(2, maNguoiDung);
            ps.setInt(3, maNguoiDung);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TinNhan tn = docTinNhanTuResultSet(rs);
                    tn.datTrangThai(TrangThaiTinNhan.DA_NHAN);
                    danhSachDaCapNhat.add(tn);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn tin nhắn cần cập nhật Đã nhận: " + e.getMessage(), e);
        }

        if (!danhSachDaCapNhat.isEmpty()) {
            String capNhatSql = "UPDATE tin_nhan SET trang_thai = 'DA_NHAN' WHERE id = ?";
            try (PreparedStatement ps = ketNoi.prepareStatement(capNhatSql)) {
                for (TinNhan tn : danhSachDaCapNhat) {
                    ps.setInt(1, tn.layMaTinNhan());
                    ps.addBatch();
                }
                ps.executeBatch();
            } catch (SQLException e) {
                throw new RuntimeException("Lỗi cập nhật trạng thái Đã nhận: " + e.getMessage(), e);
            }
        }
        return danhSachDaCapNhat;
    }

    /**
     * Đánh dấu các tin nhắn 1-1 từ maNguoiGui gửi tới maNguoiXem là Đã xem.
     */
    public synchronized List<Integer> capNhatDaXemCaNhan(int maNguoiGui, int maNguoiXem) {
        List<Integer> danhSachId = new ArrayList<>();
        String timSql = """
                SELECT id FROM tin_nhan
                WHERE ma_nhom IS NULL AND ma_nguoi_gui = ? AND ma_nguoi_nhan = ? AND trang_thai <> 'DA_XEM'
                """;
        try (PreparedStatement ps = ketNoi.prepareStatement(timSql)) {
            ps.setInt(1, maNguoiGui);
            ps.setInt(2, maNguoiXem);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSachId.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm tin nhắn cần đánh dấu Đã xem: " + e.getMessage(), e);
        }

        if (!danhSachId.isEmpty()) {
            String capNhatSql = """
                    UPDATE tin_nhan SET trang_thai = 'DA_XEM'
                    WHERE ma_nhom IS NULL AND ma_nguoi_gui = ? AND ma_nguoi_nhan = ? AND trang_thai <> 'DA_XEM'
                    """;
            try (PreparedStatement ps = ketNoi.prepareStatement(capNhatSql)) {
                ps.setInt(1, maNguoiGui);
                ps.setInt(2, maNguoiXem);
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException("Lỗi cập nhật Đã xem cá nhân: " + e.getMessage(), e);
            }
        }
        return danhSachId;
    }

    /**
     * Đánh dấu các tin nhắn trong nhóm (không phải do maNguoiXem gửi) là Đã xem.
     */
    public synchronized List<Integer> capNhatDaXemNhom(int maNhom, int maNguoiXem) {
        List<Integer> danhSachId = new ArrayList<>();
        String timSql = """
                SELECT id FROM tin_nhan
                WHERE ma_nhom = ? AND ma_nguoi_gui <> ? AND trang_thai <> 'DA_XEM'
                """;
        try (PreparedStatement ps = ketNoi.prepareStatement(timSql)) {
            ps.setInt(1, maNhom);
            ps.setInt(2, maNguoiXem);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSachId.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm tin nhắn nhóm cần đánh dấu Đã xem: " + e.getMessage(), e);
        }

        if (!danhSachId.isEmpty()) {
            String capNhatSql = """
                    UPDATE tin_nhan SET trang_thai = 'DA_XEM'
                    WHERE ma_nhom = ? AND ma_nguoi_gui <> ? AND trang_thai <> 'DA_XEM'
                    """;
            try (PreparedStatement ps = ketNoi.prepareStatement(capNhatSql)) {
                ps.setInt(1, maNhom);
                ps.setInt(2, maNguoiXem);
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException("Lỗi cập nhật Đã xem nhóm: " + e.getMessage(), e);
            }
        }
        return danhSachId;
    }

    private TinNhan docTinNhanTuResultSet(ResultSet rs) throws SQLException {
        TinNhan tn = new TinNhan();
        tn.datMaTinNhan(rs.getInt("id"));
        tn.datMaNguoiGui(rs.getInt("ma_nguoi_gui"));
        tn.datTenNguoiGui(rs.getString("ten_nguoi_gui"));

        int maNguoiNhan = rs.getInt("ma_nguoi_nhan");
        tn.datMaNguoiNhan(rs.wasNull() ? null : maNguoiNhan);

        int maNhom = rs.getInt("ma_nhom");
        tn.datMaNhom(rs.wasNull() ? null : maNhom);

        tn.datLoaiTinNhan(LoaiTinNhan.valueOf(rs.getString("loai_tin_nhan")));
        tn.datNoiDung(rs.getString("noi_dung"));
        tn.datTenTep(rs.getString("ten_tep"));
        tn.datKichThuocTep(rs.getLong("kich_thuoc_tep"));
        tn.datDuLieuTep(rs.getBytes("du_lieu_tep"));
        tn.datThoiLuongGiay(rs.getInt("thoi_luong_giay"));
        tn.datThoiGianGui(rs.getString("thoi_gian_gui"));
        tn.datTrangThai(TrangThaiTinNhan.valueOf(rs.getString("trang_thai")));
        return tn;
    }

    /**
     * Đóng kết nối cơ sở dữ liệu khi tắt Server.
     */
    public synchronized void dongKetNoi() {
        try {
            if (ketNoi != null && !ketNoi.isClosed()) {
                ketNoi.close();
            }
        } catch (SQLException ignored) {
        }
    }
}
