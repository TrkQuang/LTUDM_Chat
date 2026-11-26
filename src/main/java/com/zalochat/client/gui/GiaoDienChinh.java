package com.zalochat.client.gui;

import com.zalochat.client.KetNoiClient;
import com.zalochat.client.service.DichVuAmThanh;
import com.zalochat.client.service.DichVuEmoji;
import com.zalochat.client.service.DichVuHinhAnh;
import com.zalochat.client.service.DichVuLichSu;
import com.zalochat.client.service.DichVuNhom;
import com.zalochat.client.service.DichVuP2P;
import com.zalochat.client.service.DichVuTaiKhoan;
import com.zalochat.client.service.DichVuTepTin;
import com.zalochat.client.service.DichVuTrangThai;
import com.zalochat.client.service.DichVuVideo;
import com.zalochat.client.service.DichVuXacThuc;
import com.zalochat.model.GoiTin;
import com.zalochat.model.LoaiTinNhan;
import com.zalochat.model.NguoiDung;
import com.zalochat.model.NhomChat;
import com.zalochat.model.TinNhan;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

/**
 * Cửa sổ trò chuyện chính JavaFX kiểu ZaloChat hoàn chỉnh:
 * - Tab Tin nhắn (chỉ hiển thị đoạn chat đã mở, nhóm & kênh Thông báo ZaloChat) & Tab Danh bạ (A-Z + Nhóm).
 * - Nút [+] mở 2 tùy chọn (Thêm người nhắn tin / Tạo nhóm mới).
 * - Dịch vụ Tài khoản (đổi tên, avatar, tiểu sử, mật khẩu).
 * - Ghi âm và gửi ngay khi bấm dừng; người gửi và người nhận bấm nghe trực tiếp trong bong bóng chat.
 * - Thanh thông tin hội thoại trượt từ bên phải khi bấm nút (i).
 */
public class GiaoDienChinh extends Stage {
    private static final int LOC_TAT_CA = 0;
    private static final int LOC_CHUA_DOC = 1;
    private static final int LOC_NHOM = 2;

    private final KetNoiClient ketNoiClient;
    private NguoiDung nguoiDungHienTai;

    private final DichVuXacThuc dichVuXacThuc;
    private final DichVuTaiKhoan dichVuTaiKhoan;
    private final DichVuP2P dichVuP2P;
    private final DichVuNhom dichVuNhom;
    private final DichVuLichSu dichVuLichSu;
    private final DichVuTrangThai dichVuTrangThai;
    private final DichVuAmThanh dichVuAmThanh = new DichVuAmThanh();

    // Thanh điều hướng trái
    private final Button nutNavTinNhan = new Button();
    private final Button nutNavDanhBa = new Button();
    private final StackPane hopAvatarCaNhan = new StackPane();

    // Vùng danh sách bên trái (chuyển đổi giữa Tin nhắn & Danh bạ)
    private final BorderPane cotGiua = new BorderPane();
    private final BorderPane panelSidebarTinNhan = new BorderPane();
    private final VBox panelSidebarDanhBa = new VBox(8);

    private final ObservableList<MucCuocTroChuyen> duLieuDanhSach = FXCollections.observableArrayList();
    private final ListView<MucCuocTroChuyen> danhSachCuocTroChuyenUI = new ListView<>(duLieuDanhSach);
    private final TextField oTimKiem = new TextField();
    private final Button nutLocTatCa = new Button("Tất cả");
    private final Button nutLocChuaDoc = new Button("Chưa đọc");
    private final Button nutLocNhom = new Button("Nhóm");

    private final Button nutMenuBanBe = new Button("Danh sách bạn bè");
    private final Button nutMenuNhom = new Button("Danh sách nhóm");

    // Vùng chính bên phải (chuyển đổi giữa Khung chat & Khung Danh bạ chi tiết)
    private final BorderPane vungPhai = new BorderPane();
    private final BorderPane khuVucChat = new BorderPane();
    private final BorderPane khuVucDanhBa = new BorderPane();
    private final VBox noiDungDanhBa = new VBox(8);
    private final TextField oTimDanhBa = new TextField();
    private final Label tieuDeDanhBa = new Label("Danh sách bạn bè");

    // Header & khung tin nhắn
    private final StackPane hopAvatarHeader = new StackPane();
    private final Label nhanTenCuocTroChuyen = new Label("Chọn một cuộc trò chuyện");
    private final Label nhanTrangThaiCuocTroChuyen = new Label("Chọn cuộc trò chuyện bên trái hoặc bấm [+] để bắt đầu");
    private final Button nutThongTin = new Button();

    private final VBox khungHienThiTinNhan = new VBox(8);
    private final ScrollPane khungCuonTinNhan = new ScrollPane(khungHienThiTinNhan);
    private final ThanhThongTinHoiThoai thanhThongTinPhai = new ThanhThongTinHoiThoai();

    private final Map<Integer, BongBongTinNhan> banDoBongBong = new HashMap<>();
    private final Map<String, Integer> banDoChuaDoc = new HashMap<>();
    private final Map<String, String> banDoTinCuoi = new HashMap<>();

    // Ô nhập tin nhắn và thanh công cụ đính kèm
    private final TextField oNhapTinNhan = new TextField();
    private final Button nutGui = new Button();
    private final Button nutEmoji = new Button();
    private final Button nutGuiAnh = new Button("Ảnh");
    private final Button nutGuiTep = new Button("Tệp");
    private final Button nutGuiVideo = new Button("Video");
    private final Button nutGhiAm = new Button("Ghi âm");
    private final Button nutGuiAmThanh = new Button("Âm thanh");

    private final BangChonEmoji bangChonEmoji;

    private List<NguoiDung> danhSachTatCaNguoiDung = new ArrayList<>();
    private List<NhomChat> danhSachNhomCuaMinh = new ArrayList<>();
    private final Set<Integer> tapMaNguoiDaTroChuyen = new LinkedHashSet<>();
    private final Set<Integer> tapMaBiChan = new LinkedHashSet<>();
    private final List<TinNhan> danhSachThongBaoHeThong = new ArrayList<>();
    private final List<TinNhan> danhSachTinNhanHienTai = new ArrayList<>();

    private int cheDoLoc = LOC_TAT_CA;
    private boolean dangOModeTinNhan = true;
    private boolean dangXemBanBeTrongDanhBa = true;
    private boolean dangCapNhatChon = false;

    private NguoiDung nguoiDangChat;
    private NhomChat nhomDangChat;
    private boolean dangXemKenhThongBao = false;

    private Timeline boDemGhiAm;
    private int soGiayGhiAm = 0;

    public GiaoDienChinh(KetNoiClient ketNoiClient,
                         NguoiDung nguoiDungHienTai,
                         List<NguoiDung> danhSachNguoiDungBanDau,
                         List<NhomChat> danhSachNhomBanDau) {
        this(ketNoiClient, nguoiDungHienTai, danhSachNguoiDungBanDau, danhSachNhomBanDau, null, null, null);
    }

    public GiaoDienChinh(KetNoiClient ketNoiClient,
                         NguoiDung nguoiDungHienTai,
                         List<NguoiDung> danhSachNguoiDungBanDau,
                         List<NhomChat> danhSachNhomBanDau,
                         List<Integer> danhSachMaBiChan,
                         List<Integer> danhSachMaDaTroChuyen,
                         List<TinNhan> danhSachThongBao) {
        this.ketNoiClient = ketNoiClient;
        this.nguoiDungHienTai = nguoiDungHienTai;
        this.dichVuXacThuc = new DichVuXacThuc(ketNoiClient);
        this.dichVuTaiKhoan = new DichVuTaiKhoan(ketNoiClient);
        this.dichVuP2P = new DichVuP2P(ketNoiClient);
        this.dichVuNhom = new DichVuNhom(ketNoiClient);
        this.dichVuLichSu = new DichVuLichSu(ketNoiClient);
        this.dichVuTrangThai = new DichVuTrangThai(ketNoiClient);

        if (danhSachMaBiChan != null) {
            this.tapMaBiChan.addAll(danhSachMaBiChan);
        }
        if (danhSachMaDaTroChuyen != null) {
            this.tapMaNguoiDaTroChuyen.addAll(danhSachMaDaTroChuyen);
        }
        if (danhSachThongBao != null) {
            this.danhSachThongBaoHeThong.addAll(danhSachThongBao);
            if (!danhSachThongBao.isEmpty()) {
                TinNhan cuoi = danhSachThongBao.get(danhSachThongBao.size() - 1);
                banDoTinCuoi.put("SYS", cuoi.layNoiDung());
            }
        }

        this.bangChonEmoji = new BangChonEmoji(emoji -> DichVuEmoji.chenEmojiVaoTruongNhap(oNhapTinNhan, emoji));

        setTitle("ZaloChat - " + nguoiDungHienTai.layTenHienThi());
        setMinWidth(980);
        setMinHeight(640);

        BorderPane goc = new BorderPane();
        HBox cumTrai = new HBox(taoThanhDieuHuongTrai(), cotGiua);
        goc.setLeft(cumTrai);
        goc.setCenter(vungPhai);

        xayDungSidebarTinNhan();
        xayDungSidebarDanhBa();
        xayDungKhuVucChat();
        xayDungKhuVucDanhBa();

        chuyenCheDoNav(true);

        Scene scene = new Scene(goc, 1180, 740);
        GiaoDienChung.apDungCss(scene);
        setScene(scene);

        capNhatTrangThaiOnline(danhSachNguoiDungBanDau);
        capNhatDanhSachNhom(danhSachNhomBanDau);
        datTrangThaiVungNhap(false);

        ketNoiClient.datBoLangNgheGoiTin(goiTin -> Platform.runLater(() -> xuLyGoiTinTuMayChu(goiTin)));
        ketNoiClient.datBoLangNgheMatKetNoi(() -> Platform.runLater(() -> {
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.WARNING, "Mất kết nối", "Kết nối tới máy chủ đã bị ngắt!");
            quayLaiManHinhDangNhap();
        }));

        setOnCloseRequest(e -> {
            e.consume();
            thoatUngDung();
        });
    }

    private VBox taoThanhDieuHuongTrai() {
        VBox thanhNav = new VBox(12);
        thanhNav.setPrefWidth(68);
        thanhNav.setAlignment(Pos.TOP_CENTER);
        thanhNav.setPadding(new Insets(16, 0, 16, 0));
        thanhNav.getStyleClass().add("nav-rail");

        StackPane logo = GiaoDienChung.taoLogoZ(38);
        VBox.setMargin(logo, new Insets(0, 0, 12, 0));

        nutNavTinNhan.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_TIN_NHAN, GiaoDienChung.MAU_XANH_CHU_DAO, 20));
        nutNavTinNhan.setTooltip(new Tooltip("Tin nhắn"));
        nutNavTinNhan.setOnAction(e -> chuyenCheDoNav(true));

        nutNavDanhBa.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_DANH_BA, GiaoDienChung.MAU_CHU_PHU, 21));
        nutNavDanhBa.setTooltip(new Tooltip("Danh bạ & Nhóm"));
        nutNavDanhBa.setOnAction(e -> chuyenCheDoNav(false));

        Region khoangTrong = new Region();
        VBox.setVgrow(khoangTrong, Priority.ALWAYS);

        Button nutCaiDatTaiKhoan = new Button();
        nutCaiDatTaiKhoan.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_CAI_DAT, GiaoDienChung.MAU_CHU_PHU, 20));
        nutCaiDatTaiKhoan.getStyleClass().add("nav-icon-btn");
        nutCaiDatTaiKhoan.setTooltip(new Tooltip("Tài khoản & Hồ sơ cá nhân"));
        nutCaiDatTaiKhoan.setOnAction(e -> moHopThoaiTaiKhoan());

        Button nutDangXuat = new Button();
        nutDangXuat.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_DANG_XUAT, "#EF4444", 20));
        nutDangXuat.getStyleClass().add("nav-icon-btn");
        nutDangXuat.setTooltip(new Tooltip("Đăng xuất tài khoản"));
        nutDangXuat.setOnAction(e -> xuLyDangXuat());

        capNhatAvatarCaNhanTrenNav();
        hopAvatarCaNhan.setStyle("-fx-cursor: hand;");
        hopAvatarCaNhan.setOnMouseClicked(e -> moHopThoaiTaiKhoan());

        thanhNav.getChildren().addAll(
                logo, nutNavTinNhan, nutNavDanhBa, khoangTrong, nutCaiDatTaiKhoan, nutDangXuat, hopAvatarCaNhan
        );
        return thanhNav;
    }

    private void capNhatAvatarCaNhanTrenNav() {
        hopAvatarCaNhan.getChildren().setAll(GiaoDienChung.taoAvatarNguoiDung(nguoiDungHienTai, 38, true));
        Tooltip.install(hopAvatarCaNhan, new Tooltip(nguoiDungHienTai.layTenHienThi() + " • Bấm để sửa hồ sơ"));
    }

    private void moHopThoaiTaiKhoan() {
        HopThoaiTaiKhoan hopThoai = new HopThoaiTaiKhoan(this, nguoiDungHienTai, dichVuTaiKhoan);
        hopThoai.showAndWait();
    }

    private void chuyenCheDoNav(boolean sangTinNhan) {
        this.dangOModeTinNhan = sangTinNhan;
        nutNavTinNhan.getStyleClass().setAll(sangTinNhan ? "nav-icon-btn-active" : "nav-icon-btn");
        nutNavTinNhan.setGraphic(GiaoDienChung.taoIconSvg(
                GiaoDienChung.SVG_TIN_NHAN,
                sangTinNhan ? GiaoDienChung.MAU_XANH_CHU_DAO : GiaoDienChung.MAU_CHU_PHU, 20
        ));

        nutNavDanhBa.getStyleClass().setAll(!sangTinNhan ? "nav-icon-btn-active" : "nav-icon-btn");
        nutNavDanhBa.setGraphic(GiaoDienChung.taoIconSvg(
                GiaoDienChung.SVG_DANH_BA,
                !sangTinNhan ? GiaoDienChung.MAU_XANH_CHU_DAO : GiaoDienChung.MAU_CHU_PHU, 21
        ));

        cotGiua.setCenter(sangTinNhan ? panelSidebarTinNhan : panelSidebarDanhBa);
        vungPhai.setCenter(sangTinNhan ? khuVucChat : khuVucDanhBa);
        if (!sangTinNhan) {
            lamMoiKhuVucDanhBa();
        }
    }

    private Button taoNutCongMenu() {
        Button nutCong = new Button();
        nutCong.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_CONG, GiaoDienChung.MAU_XANH_CHU_DAO, 17));
        nutCong.getStyleClass().add("plus-icon-btn");
        nutCong.setTooltip(new Tooltip("Thêm người nhắn tin hoặc Tạo nhóm mới"));

        ContextMenu menu = new ContextMenu();
        MenuItem mucThemNguoi = new MenuItem("Thêm người mới để nhắn tin");
        mucThemNguoi.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_NGUOI_DUNG, GiaoDienChung.MAU_XANH_CHU_DAO, 15));
        mucThemNguoi.setOnAction(e -> moHopThoaiThemNguoiChat());

        MenuItem mucTaoNhom = new MenuItem("Tạo nhóm trò chuyện mới");
        mucTaoNhom.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_NHOM, "#F59E0B", 15));
        mucTaoNhom.setOnAction(e -> taoNhomMoi());

        menu.getItems().addAll(mucThemNguoi, mucTaoNhom);
        nutCong.setOnAction(e -> menu.show(nutCong, Side.BOTTOM, 0, 4));
        return nutCong;
    }

    private void xayDungSidebarTinNhan() {
        panelSidebarTinNhan.setPrefWidth(310);
        panelSidebarTinNhan.getStyleClass().add("sidebar-pane");

        VBox phanDau = new VBox(11);
        phanDau.setPadding(new Insets(16, 16, 8, 16));

        VBox cumChu = new VBox(2);
        Label nhanKhongGian = new Label("KHÔNG GIAN LÀM VIỆC");
        nhanKhongGian.setStyle("-fx-text-fill: #64748B; -fx-font-weight: bold; -fx-font-size: 10px;");
        Label nhanTinNhan = new Label("Tin nhắn");
        nhanTinNhan.setStyle("-fx-text-fill: #0F172A; -fx-font-weight: bold; -fx-font-size: 21px;");
        cumChu.getChildren().addAll(nhanKhongGian, nhanTinNhan);

        BorderPane hangTieuDe = new BorderPane();
        hangTieuDe.setLeft(cumChu);
        hangTieuDe.setRight(taoNutCongMenu());

        oTimKiem.setPromptText("Tìm kiếm cuộc trò chuyện");
        oTimKiem.getStyleClass().add("search-field");
        oTimKiem.textProperty().addListener((obs, cu, moi) -> lamMoiDanhSachHienThi());
        HBox hopTimKiem = new HBox(6,
                GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_TIM_KIEM, "#94A3B8", 16),
                oTimKiem);
        hopTimKiem.setAlignment(Pos.CENTER_LEFT);
        hopTimKiem.getStyleClass().add("search-box");
        HBox.setHgrow(oTimKiem, Priority.ALWAYS);

        nutLocTatCa.setOnAction(e -> datCheDoLoc(LOC_TAT_CA));
        nutLocChuaDoc.setOnAction(e -> datCheDoLoc(LOC_CHUA_DOC));
        nutLocNhom.setOnAction(e -> datCheDoLoc(LOC_NHOM));
        HBox hangLoc = new HBox(6, nutLocTatCa, nutLocChuaDoc, nutLocNhom);

        Label nhanGanDay = new Label("ĐOẠN CHAT");
        nhanGanDay.setStyle("-fx-text-fill: #64748B; -fx-font-weight: bold; -fx-font-size: 10px;");

        phanDau.getChildren().addAll(hangTieuDe, hopTimKiem, hangLoc, nhanGanDay);

        danhSachCuocTroChuyenUI.getStyleClass().add("conversation-list");
        danhSachCuocTroChuyenUI.setCellFactory(lv -> new TrinhHienThiCuocTroChuyen());
        danhSachCuocTroChuyenUI.getSelectionModel().selectedItemProperty().addListener((obs, cu, moi) -> {
            if (!dangCapNhatChon && moi != null) {
                moCuocTroChuyen(moi);
            }
        });

        panelSidebarTinNhan.setTop(phanDau);
        panelSidebarTinNhan.setCenter(danhSachCuocTroChuyenUI);
        datCheDoLoc(LOC_TAT_CA);
    }

    private void xayDungSidebarDanhBa() {
        panelSidebarDanhBa.setPrefWidth(310);
        panelSidebarDanhBa.setPadding(new Insets(16, 14, 14, 14));
        panelSidebarDanhBa.getStyleClass().add("sidebar-pane");

        Label tieuDe = new Label("Danh bạ");
        tieuDe.setStyle("-fx-text-fill: #0F172A; -fx-font-weight: bold; -fx-font-size: 21px;");

        BorderPane hangTieuDe = new BorderPane();
        hangTieuDe.setLeft(tieuDe);
        hangTieuDe.setRight(taoNutCongMenu());
        VBox.setMargin(hangTieuDe, new Insets(0, 2, 10, 2));

        nutMenuBanBe.setMaxWidth(Double.MAX_VALUE);
        nutMenuBanBe.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_NGUOI_DUNG, GiaoDienChung.MAU_XANH_CHU_DAO, 18));
        nutMenuBanBe.setGraphicTextGap(10);
        nutMenuBanBe.setOnAction(e -> {
            dangXemBanBeTrongDanhBa = true;
            capNhatNutMenuDanhBa();
            lamMoiKhuVucDanhBa();
        });

        nutMenuNhom.setMaxWidth(Double.MAX_VALUE);
        nutMenuNhom.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_NHOM, GiaoDienChung.MAU_CHU_PHU, 18));
        nutMenuNhom.setGraphicTextGap(10);
        nutMenuNhom.setOnAction(e -> {
            dangXemBanBeTrongDanhBa = false;
            capNhatNutMenuDanhBa();
            lamMoiKhuVucDanhBa();
        });

        capNhatNutMenuDanhBa();
        panelSidebarDanhBa.getChildren().addAll(hangTieuDe, nutMenuBanBe, nutMenuNhom);
    }

    private void capNhatNutMenuDanhBa() {
        nutMenuBanBe.getStyleClass().setAll(dangXemBanBeTrongDanhBa ? "contact-menu-btn-active" : "contact-menu-btn");
        nutMenuNhom.getStyleClass().setAll(!dangXemBanBeTrongDanhBa ? "contact-menu-btn-active" : "contact-menu-btn");
    }

    private void xayDungKhuVucDanhBa() {
        khuVucDanhBa.setStyle("-fx-background-color: #F5F7FB;");

        tieuDeDanhBa.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #0F172A;");
        HBox header = new HBox(10,
                GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_DANH_BA, GiaoDienChung.MAU_XANH_CHU_DAO, 20),
                tieuDeDanhBa);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("chat-header");

        oTimDanhBa.setPromptText("Tìm bạn bè hoặc nhóm...");
        oTimDanhBa.getStyleClass().add("search-field");
        oTimDanhBa.textProperty().addListener((obs, cu, moi) -> lamMoiKhuVucDanhBa());
        HBox hopTim = new HBox(6, GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_TIM_KIEM, "#94A3B8", 16), oTimDanhBa);
        hopTim.setAlignment(Pos.CENTER_LEFT);
        hopTim.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 12px; -fx-border-color: #E2E8F0;"
                + "-fx-border-radius: 12px; -fx-padding: 3 12 3 12;");
        HBox.setHgrow(oTimDanhBa, Priority.ALWAYS);

        noiDungDanhBa.setPadding(new Insets(16, 22, 22, 22));
        noiDungDanhBa.setStyle("-fx-background-color: #F5F7FB;");

        VBox baoNoiDung = new VBox(12, hopTim, noiDungDanhBa);
        baoNoiDung.setPadding(new Insets(16, 22, 16, 22));
        baoNoiDung.setStyle("-fx-background-color: #F5F7FB;");

        ScrollPane cuon = new ScrollPane(baoNoiDung);
        cuon.setFitToWidth(true);
        cuon.getStyleClass().add("chat-scroll");

        khuVucDanhBa.setTop(header);
        khuVucDanhBa.setCenter(cuon);
    }

    private void lamMoiKhuVucDanhBa() {
        noiDungDanhBa.getChildren().clear();
        noiDungDanhBa.setPadding(Insets.EMPTY);
        String tuKhoa = oTimDanhBa.getText() != null ? oTimDanhBa.getText().trim().toLowerCase() : "";

        int soBanBe = Math.max(0, danhSachTatCaNguoiDung.size() - 1);
        nutMenuBanBe.setText("Danh sách bạn bè (" + soBanBe + ")");
        nutMenuNhom.setText("Danh sách nhóm (" + danhSachNhomCuaMinh.size() + ")");

        if (dangXemBanBeTrongDanhBa) {
            tieuDeDanhBa.setText("Danh sách bạn bè (" + soBanBe + ")");
            List<NguoiDung> dsBanBe = new ArrayList<>();
            for (NguoiDung nd : danhSachTatCaNguoiDung) {
                if (nd.layMaNguoiDung() == nguoiDungHienTai.layMaNguoiDung()) {
                    continue;
                }
                if (!tuKhoa.isEmpty() && !nd.layTenHienThi().toLowerCase().contains(tuKhoa)) {
                    continue;
                }
                dsBanBe.add(nd);
            }
            dsBanBe.sort(Comparator.comparing(NguoiDung::layTenHienThi, String.CASE_INSENSITIVE_ORDER));

            TreeMap<String, List<NguoiDung>> nhomTheoChuCai = new TreeMap<>();
            for (NguoiDung nd : dsBanBe) {
                String chuCaiDau = nd.layTenHienThi() != null && !nd.layTenHienThi().isEmpty()
                        ? nd.layTenHienThi().substring(0, 1).toUpperCase()
                        : "#";
                nhomTheoChuCai.computeIfAbsent(chuCaiDau, k -> new ArrayList<>()).add(nd);
            }

            for (Map.Entry<String, List<NguoiDung>> muc : nhomTheoChuCai.entrySet()) {
                Label chuCai = new Label(muc.getKey());
                chuCai.getStyleClass().add("contact-section-letter");
                noiDungDanhBa.getChildren().add(chuCai);

                for (NguoiDung nd : muc.getValue()) {
                    HBox hang = new HBox(12);
                    hang.getStyleClass().add("contact-row");
                    hang.setAlignment(Pos.CENTER_LEFT);

                    StackPane avatar = GiaoDienChung.taoAvatarNguoiDung(nd, 42, nd.dangOnline());
                    Label ten = new Label(nd.layTenHienThi());
                    ten.setStyle("-fx-font-weight: bold; -fx-font-size: 13.5px; -fx-text-fill: #0F172A;");
                    String phuStr = (nd.dangOnline() ? "● Đang hoạt động" : "○ Ngoại tuyến")
                            + (nd.layTieuSu() != null && !nd.layTieuSu().isEmpty() ? "  •  " + nd.layTieuSu() : "");
                    Label phu = new Label(phuStr);
                    phu.setStyle("-fx-font-size: 12px; -fx-text-fill: " + (nd.dangOnline() ? "#16A34A" : "#64748B") + ";");
                    VBox cum = new VBox(2, ten, phu);
                    HBox.setHgrow(cum, Priority.ALWAYS);

                    Button nutNhanTin = new Button("Nhắn tin");
                    nutNhanTin.getStyleClass().add("primary-btn");
                    nutNhanTin.setStyle("-fx-padding: 7 14 7 14; -fx-font-size: 12px;");
                    nutNhanTin.setOnAction(e -> moChatCaNhanTuDanhBa(nd));

                    hang.getChildren().addAll(avatar, cum, nutNhanTin);
                    noiDungDanhBa.getChildren().add(hang);
                }
            }
        } else {
            tieuDeDanhBa.setText("Danh sách nhóm (" + danhSachNhomCuaMinh.size() + ")");
            for (NhomChat nhom : danhSachNhomCuaMinh) {
                if (!tuKhoa.isEmpty() && !nhom.layTenNhom().toLowerCase().contains(tuKhoa)) {
                    continue;
                }
                HBox hang = new HBox(12);
                hang.getStyleClass().add("contact-row");
                hang.setAlignment(Pos.CENTER_LEFT);

                StackPane avatar = GiaoDienChung.taoAvatarVuongBoGoc(
                        GiaoDienChung.layHaiChuCaiDau(nhom.layTenNhom()), "#F59E0B", 42, null
                );
                Label ten = new Label(nhom.layTenNhom());
                ten.setStyle("-fx-font-weight: bold; -fx-font-size: 13.5px; -fx-text-fill: #0F172A;");
                String dsTen = nhom.layDanhSachTenThanhVien() != null ? String.join(", ", nhom.layDanhSachTenThanhVien()) : "";
                Label phu = new Label(nhom.laySoLuongThanhVien() + " thành viên • " + dsTen);
                phu.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
                VBox cum = new VBox(2, ten, phu);
                HBox.setHgrow(cum, Priority.ALWAYS);

                Button nutMoNhom = new Button("Mở chat");
                nutMoNhom.getStyleClass().add("primary-btn");
                nutMoNhom.setStyle("-fx-padding: 7 14 7 14; -fx-font-size: 12px;");
                nutMoNhom.setOnAction(e -> moChatNhomTuDanhBa(nhom));

                hang.getChildren().addAll(avatar, cum, nutMoNhom);
                noiDungDanhBa.getChildren().add(hang);
            }
        }
    }

    private void moHopThoaiThemNguoiChat() {
        HopThoaiThemNguoiChat hopThoai = new HopThoaiThemNguoiChat(this, nguoiDungHienTai, danhSachTatCaNguoiDung);
        NguoiDung duocChon = hopThoai.hienThiVaLayKetQua();
        if (duocChon != null) {
            moChatCaNhanTuDanhBa(duocChon);
        }
    }

    private void moChatCaNhanTuDanhBa(NguoiDung nd) {
        tapMaNguoiDaTroChuyen.add(nd.layMaNguoiDung());
        chuyenCheDoNav(true);
        datCheDoLoc(LOC_TAT_CA);
        for (int i = 0; i < duLieuDanhSach.size(); i++) {
            MucCuocTroChuyen muc = duLieuDanhSach.get(i);
            if (!muc.laNhom && !muc.laKenhThongBao && muc.nguoiDung.layMaNguoiDung() == nd.layMaNguoiDung()) {
                danhSachCuocTroChuyenUI.getSelectionModel().select(i);
                return;
            }
        }
    }

    private void moChatNhomTuDanhBa(NhomChat nhom) {
        chuyenCheDoNav(true);
        datCheDoLoc(LOC_TAT_CA);
        for (int i = 0; i < duLieuDanhSach.size(); i++) {
            MucCuocTroChuyen muc = duLieuDanhSach.get(i);
            if (muc.laNhom && muc.nhom.layMaNhom() == nhom.layMaNhom()) {
                danhSachCuocTroChuyenUI.getSelectionModel().select(i);
                return;
            }
        }
    }

    private void datCheDoLoc(int cheDoMoi) {
        this.cheDoLoc = cheDoMoi;
        nutLocTatCa.getStyleClass().setAll(cheDoMoi == LOC_TAT_CA ? "filter-pill-active" : "filter-pill");
        nutLocChuaDoc.getStyleClass().setAll(cheDoMoi == LOC_CHUA_DOC ? "filter-pill-active" : "filter-pill");
        nutLocNhom.getStyleClass().setAll(cheDoMoi == LOC_NHOM ? "filter-pill-active" : "filter-pill");
        lamMoiDanhSachHienThi();
    }

    private void xayDungKhuVucChat() {
        BorderPane phanChinhChat = new BorderPane();

        hopAvatarHeader.getChildren().setAll(
                GiaoDienChung.taoAvatarVuongBoGoc("ZC", GiaoDienChung.MAU_XANH_CHU_DAO, 42, null)
        );
        nhanTenCuocTroChuyen.setStyle("-fx-text-fill: #0F172A; -fx-font-weight: bold; -fx-font-size: 16px;");
        nhanTrangThaiCuocTroChuyen.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
        VBox cumTieuDe = new VBox(2, nhanTenCuocTroChuyen, nhanTrangThaiCuocTroChuyen);
        cumTieuDe.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(cumTieuDe, Priority.ALWAYS);

        Button nutLamMoi = new Button();
        nutLamMoi.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_LAM_MOI, GiaoDienChung.MAU_CHU_PHU, 18));
        nutLamMoi.getStyleClass().add("header-icon-btn");
        nutLamMoi.setTooltip(new Tooltip("Tải lại lịch sử trò chuyện"));
        nutLamMoi.setOnAction(e -> taiLichSuTroChuyen());

        nutThongTin.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_THONG_TIN, GiaoDienChung.MAU_CHU_PHU, 18));
        nutThongTin.getStyleClass().add("header-icon-btn");
        nutThongTin.setTooltip(new Tooltip("Thông tin hội thoại"));
        nutThongTin.setOnAction(e -> {
            if (nguoiDangChat == null && nhomDangChat == null && !dangXemKenhThongBao) {
                return;
            }
            capNhatThanhThongTinPhai();
            thanhThongTinPhai.batTatPanel();
            capNhatStyleNutThongTin();
        });

        thanhThongTinPhai.datSuKien(
                this::capNhatStyleNutThongTin,
                this::taoNhomMoi,
                this::xuLyChanHoacBoChanHienTai,
                this::xuLyXoaDoanChatHienTai
        );

        HBox header = new HBox(12, hopAvatarHeader, cumTieuDe, nutLamMoi, nutThongTin);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("chat-header");

        khungHienThiTinNhan.setPadding(new Insets(16, 10, 16, 10));
        khungHienThiTinNhan.setStyle("-fx-background-color: #F5F7FB;");
        themNhanNgay();

        khungCuonTinNhan.setFitToWidth(true);
        khungCuonTinNhan.getStyleClass().add("chat-scroll");

        // Thanh công cụ đính kèm
        nutGuiAnh.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_ANH, GiaoDienChung.MAU_CHU_PHU, 17));
        nutGuiTep.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_TEP, GiaoDienChung.MAU_CHU_PHU, 17));
        nutGuiVideo.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_VIDEO, GiaoDienChung.MAU_CHU_PHU, 17));
        nutGhiAm.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_MICRO, GiaoDienChung.MAU_CHU_PHU, 17));
        nutGuiAmThanh.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_AM_THANH, GiaoDienChung.MAU_CHU_PHU, 17));

        for (Button nut : new Button[]{nutGuiAnh, nutGuiTep, nutGuiVideo, nutGhiAm, nutGuiAmThanh}) {
            nut.getStyleClass().add("toolbar-btn");
        }

        nutGuiAnh.setOnAction(e -> chonVaGuiAnh());
        nutGuiTep.setOnAction(e -> chonVaGuiTep());
        nutGuiVideo.setOnAction(e -> chonVaGuiVideo());
        nutGhiAm.setOnAction(e -> {
            if (dichVuAmThanh.dangGhiAm()) {
                dungGhiAmVaGui();
            } else {
                batDauGhiAm();
            }
        });
        nutGuiAmThanh.setOnAction(e -> chonVaGuiAmThanh());

        HBox thanhCongCu = new HBox(6, nutGuiAnh, nutGuiTep, nutGuiVideo, nutGhiAm, nutGuiAmThanh);
        thanhCongCu.setAlignment(Pos.CENTER_LEFT);

        // Sửa chuẩn font Segoe UI đứng đầu để hiển thị đúng tiếng Việt
        oNhapTinNhan.setPromptText("Nhập tin nhắn...");
        oNhapTinNhan.setStyle("-fx-background-color: transparent; -fx-border-width: 0; -fx-padding: 8 4 8 4;"
                + "-fx-font-family: 'Segoe UI', 'Segoe UI Emoji', sans-serif; -fx-font-size: 14px;");
        oNhapTinNhan.setOnAction(e -> guiTinNhanVanBan());
        HBox.setHgrow(oNhapTinNhan, Priority.ALWAYS);

        nutEmoji.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_EMOJI, GiaoDienChung.MAU_CHU_PHU, 20));
        nutEmoji.getStyleClass().add("header-icon-btn");
        nutEmoji.setTooltip(new Tooltip("Chọn biểu tượng cảm xúc"));
        nutEmoji.setOnAction(e -> bangChonEmoji.hienThiPhiaTren(nutEmoji));

        nutGui.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_GUI, "#FFFFFF", 17));
        nutGui.getStyleClass().add("send-circle-btn");
        nutGui.setTooltip(new Tooltip("Gửi tin nhắn (Enter)"));
        nutGui.setOnAction(e -> guiTinNhanVanBan());

        HBox hopNhapBoTron = new HBox(6, oNhapTinNhan, nutEmoji, nutGui);
        hopNhapBoTron.setAlignment(Pos.CENTER_LEFT);
        hopNhapBoTron.getStyleClass().add("composer-input-pill");

        VBox khuVucNhap = new VBox(8, thanhCongCu, hopNhapBoTron);
        khuVucNhap.getStyleClass().add("composer-area");

        phanChinhChat.setTop(header);
        phanChinhChat.setCenter(khungCuonTinNhan);
        phanChinhChat.setBottom(khuVucNhap);

        khuVucChat.setCenter(phanChinhChat);
        khuVucChat.setRight(thanhThongTinPhai);
    }

    private void capNhatStyleNutThongTin() {
        nutThongTin.getStyleClass().setAll(thanhThongTinPhai.dangMo() ? "header-icon-btn-active" : "header-icon-btn");
        nutThongTin.setGraphic(GiaoDienChung.taoIconSvg(
                GiaoDienChung.SVG_THONG_TIN,
                thanhThongTinPhai.dangMo() ? GiaoDienChung.MAU_XANH_CHU_DAO : GiaoDienChung.MAU_CHU_PHU, 18
        ));
    }

    private void capNhatThanhThongTinPhai() {
        boolean daChan = nguoiDangChat != null && tapMaBiChan.contains(nguoiDangChat.layMaNguoiDung());
        thanhThongTinPhai.capNhatNoiDung(nguoiDangChat, nhomDangChat, dangXemKenhThongBao, daChan, danhSachTinNhanHienTai);
    }

    private void themNhanNgay() {
        Label pill = new Label("Cuộc trò chuyện");
        pill.getStyleClass().add("day-pill");
        HBox hangGiua = new HBox(pill);
        hangGiua.setAlignment(Pos.CENTER);
        hangGiua.setPadding(new Insets(0, 0, 8, 0));
        khungHienThiTinNhan.getChildren().add(hangGiua);
    }

    private void datTrangThaiVungNhap(boolean bat) {
        oNhapTinNhan.setDisable(!bat);
        nutGui.setDisable(!bat);
        nutEmoji.setDisable(!bat);
        nutGuiAnh.setDisable(!bat);
        nutGuiTep.setDisable(!bat);
        nutGuiVideo.setDisable(!bat);
        nutGhiAm.setDisable(!bat);
        nutGuiAmThanh.setDisable(!bat);
    }

    private void xuLyChanHoacBoChanHienTai() {
        if (nguoiDangChat == null) {
            return;
        }
        boolean dangBiChan = tapMaBiChan.contains(nguoiDangChat.layMaNguoiDung());
        try {
            dichVuTaiKhoan.chanHoacBoChan(nguoiDangChat.layMaNguoiDung(), !dangBiChan);
        } catch (IOException e) {
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.ERROR, "Lỗi", e.getMessage());
        }
    }

    private void xuLyXoaDoanChatHienTai() {
        if (nguoiDangChat == null && nhomDangChat == null) {
            return;
        }
        Alert xacNhan = new Alert(Alert.AlertType.CONFIRMATION);
        xacNhan.initOwner(this);
        xacNhan.setTitle("Xóa lịch sử đoạn chat");
        xacNhan.setHeaderText(null);
        xacNhan.setContentText("Bạn có chắc muốn xóa toàn bộ tin nhắn và file trong cuộc trò chuyện này?");
        Optional<ButtonType> ketQua = xacNhan.showAndWait();
        if (ketQua.isEmpty() || ketQua.get() != ButtonType.OK) {
            return;
        }

        try {
            if (nhomDangChat != null) {
                dichVuLichSu.xoaLichSuNhom(nhomDangChat.layMaNhom());
            } else {
                dichVuLichSu.xoaLichSuCaNhan(nguoiDangChat.layMaNguoiDung());
            }
        } catch (IOException e) {
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.ERROR, "Lỗi", "Không thể xóa lịch sử: " + e.getMessage());
        }
    }

    private void moCuocTroChuyen(MucCuocTroChuyen muc) {
        if (muc.laKenhThongBao) {
            this.dangXemKenhThongBao = true;
            this.nguoiDangChat = null;
            this.nhomDangChat = null;
            banDoChuaDoc.remove("SYS");
            hopAvatarHeader.getChildren().setAll(GiaoDienChung.taoAvatarKenhThongBao(42));
            nhanTenCuocTroChuyen.setText("Thông báo ZaloChat");
            nhanTrangThaiCuocTroChuyen.setText("Kênh nhận thông báo Broadcast từ Quản trị viên");
            nhanTrangThaiCuocTroChuyen.setStyle("-fx-font-size: 12px; -fx-text-fill: #0B6DF7;");
            datTrangThaiVungNhap(false);
            oNhapTinNhan.setPromptText("Kênh thông báo chỉ đọc...");
            hienThiDanhSachThongBaoHeThong();
        } else if (muc.laNhom) {
            this.dangXemKenhThongBao = false;
            this.nhomDangChat = muc.nhom;
            this.nguoiDangChat = null;
            banDoChuaDoc.remove("G:" + muc.nhom.layMaNhom());
            capNhatHeaderNhom(muc.nhom);
            oNhapTinNhan.setPromptText("Nhập tin nhắn tới nhóm " + muc.nhom.layTenNhom() + "...");
            datTrangThaiVungNhap(true);
            taiLichSuTroChuyen();
            guiTinHieuDaXem();
        } else {
            this.dangXemKenhThongBao = false;
            this.nguoiDangChat = muc.nguoiDung;
            this.nhomDangChat = null;
            banDoChuaDoc.remove("U:" + muc.nguoiDung.layMaNguoiDung());
            capNhatHeaderCaNhan(muc.nguoiDung);
            boolean daChan = tapMaBiChan.contains(muc.nguoiDung.layMaNguoiDung());
            oNhapTinNhan.setPromptText(daChan ? "Bạn đã chặn người này..." : "Nhập tin nhắn...");
            datTrangThaiVungNhap(!daChan);
            taiLichSuTroChuyen();
            guiTinHieuDaXem();
        }

        danhSachCuocTroChuyenUI.refresh();
        capNhatThanhThongTinPhai();
        if (!dangXemKenhThongBao) {
            oNhapTinNhan.requestFocus();
        }
    }

    private void hienThiDanhSachThongBaoHeThong() {
        khungHienThiTinNhan.getChildren().clear();
        banDoBongBong.clear();
        danhSachTinNhanHienTai.clear();
        themNhanNgay();
        for (TinNhan tb : danhSachThongBaoHeThong) {
            hienThiBongBongTinNhan(tb);
        }
        capNhatThanhThongTinPhai();
    }

    private void capNhatHeaderCaNhan(NguoiDung nd) {
        hopAvatarHeader.getChildren().setAll(GiaoDienChung.taoAvatarNguoiDung(nd, 42, nd.dangOnline()));
        nhanTenCuocTroChuyen.setText(nd.layTenHienThi());
        String tieuSu = nd.layTieuSu() != null && !nd.layTieuSu().isEmpty() ? " • " + nd.layTieuSu() : "";
        nhanTrangThaiCuocTroChuyen.setText((nd.dangOnline() ? "● Đang hoạt động" : "○ Ngoại tuyến") + tieuSu);
        nhanTrangThaiCuocTroChuyen.setStyle("-fx-font-size: 12px; -fx-text-fill: "
                + (nd.dangOnline() ? "#16A34A" : "#64748B") + ";");
    }

    private void capNhatHeaderNhom(NhomChat nhom) {
        hopAvatarHeader.getChildren().setAll(GiaoDienChung.taoAvatarVuongBoGoc(
                GiaoDienChung.layHaiChuCaiDau(nhom.layTenNhom()),
                "#F59E0B", 42, null
        ));
        nhanTenCuocTroChuyen.setText(nhom.layTenNhom());
        String dsTen = nhom.layDanhSachTenThanhVien() != null && !nhom.layDanhSachTenThanhVien().isEmpty()
                ? String.join(", ", nhom.layDanhSachTenThanhVien())
                : "";
        nhanTrangThaiCuocTroChuyen.setText(nhom.laySoLuongThanhVien() + " thành viên"
                + (dsTen.isEmpty() ? "" : " • " + dsTen));
        nhanTrangThaiCuocTroChuyen.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
    }

    /**
     * Tải lại lịch sử trò chuyện cho cuộc trò chuyện đang mở qua DichVuLichSu.
     */
    public void taiLichSuTroChuyen() {
        if (dangXemKenhThongBao) {
            try {
                dichVuLichSu.taiThongBaoHeThong();
            } catch (IOException ignored) {
            }
            return;
        }
        if (nguoiDangChat == null && nhomDangChat == null) {
            return;
        }
        try {
            if (nhomDangChat != null) {
                dichVuLichSu.taiLichSuNhom(nhomDangChat.layMaNhom());
            } else {
                dichVuLichSu.taiLichSuCaNhan(nguoiDangChat.layMaNguoiDung());
            }
        } catch (IOException e) {
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.ERROR, "Lỗi",
                    "Không thể tải lịch sử trò chuyện: " + e.getMessage());
        }
    }

    public void guiTinHieuDaXem() {
        if (nhomDangChat != null) {
            dichVuTrangThai.guiTinHieuDaXemNhom(nhomDangChat.layMaNhom());
        } else if (nguoiDangChat != null) {
            dichVuTrangThai.guiTinHieuDaXemCaNhan(nguoiDangChat.layMaNguoiDung());
        }
    }

    private void guiTinNhanVanBan() {
        String noiDung = oNhapTinNhan.getText() != null ? oNhapTinNhan.getText().trim() : "";
        if (noiDung.isEmpty()) {
            return;
        }
        TinNhan tn = new TinNhan();
        tn.datLoaiTinNhan(LoaiTinNhan.VAN_BAN);
        tn.datNoiDung(noiDung);

        if (nhomDangChat != null) {
            guiTinNhanNhom(tn);
        } else if (nguoiDangChat != null) {
            guiTinNhanCaNhan(tn);
        }
        oNhapTinNhan.clear();
        oNhapTinNhan.requestFocus();
    }

    public void guiTinNhanCaNhan(TinNhan tinNhan) {
        if (nguoiDangChat == null) {
            return;
        }
        try {
            tapMaNguoiDaTroChuyen.add(nguoiDangChat.layMaNguoiDung());
            dichVuP2P.guiTinNhanCaNhan(nguoiDungHienTai, nguoiDangChat.layMaNguoiDung(), tinNhan);
        } catch (IOException e) {
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.ERROR, "Lỗi", "Lỗi gửi tin nhắn cá nhân: " + e.getMessage());
        }
    }

    public void guiTinNhanNhom(TinNhan tinNhan) {
        if (nhomDangChat == null) {
            return;
        }
        try {
            dichVuNhom.guiTinNhanNhom(nguoiDungHienTai, nhomDangChat.layMaNhom(), tinNhan);
        } catch (IOException e) {
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.ERROR, "Lỗi", "Lỗi gửi tin nhắn nhóm: " + e.getMessage());
        }
    }

    public void taoNhomMoi() {
        HopThoaiTaoNhom hopThoai = new HopThoaiTaoNhom(this, nguoiDungHienTai, danhSachTatCaNguoiDung);
        NhomChat nhomMoi = hopThoai.hienThiVaLayKetQua();
        if (nhomMoi == null) {
            return;
        }
        try {
            dichVuNhom.taoNhomMoi(nhomMoi);
        } catch (IOException e) {
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.ERROR, "Lỗi", "Không thể tạo nhóm mới: " + e.getMessage());
        }
    }

    public void chonVaGuiTep() {
        if (nguoiDangChat == null && nhomDangChat == null) {
            return;
        }
        File tep = DichVuTepTin.chonTepTin(this);
        if (tep != null) {
            guiTepDaChon(tep, LoaiTinNhan.TEP);
        }
    }

    public void chonVaGuiAnh() {
        if (nguoiDangChat == null && nhomDangChat == null) {
            return;
        }
        File tep = DichVuHinhAnh.chonHinhAnh(this);
        if (tep != null) {
            guiTepDaChon(tep, LoaiTinNhan.ANH);
        }
    }

    public void chonVaGuiVideo() {
        if (nguoiDangChat == null && nhomDangChat == null) {
            return;
        }
        File tep = DichVuVideo.chonVideo(this);
        if (tep != null) {
            guiTepDaChon(tep, LoaiTinNhan.VIDEO);
        }
    }

    public void chonVaGuiAmThanh() {
        if (nguoiDangChat == null && nhomDangChat == null) {
            return;
        }
        File tep = DichVuAmThanh.chonTepAmThanhWav(this);
        if (tep != null) {
            guiTepDaChon(tep, LoaiTinNhan.AM_THANH);
        }
    }

    private void guiTepDaChon(File tep, LoaiTinNhan loai) {
        try {
            TinNhan tn = DichVuTepTin.taoTinNhanTep(tep, loai);
            if (loai == LoaiTinNhan.AM_THANH) {
                tn.datThoiLuongGiay(DichVuAmThanh.tinhThoiLuongGiay(tn.layDuLieuTep()));
            }
            if (nhomDangChat != null) {
                guiTinNhanNhom(tn);
            } else {
                guiTinNhanCaNhan(tn);
            }
        } catch (IOException e) {
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.ERROR, "Lỗi đọc tệp", "Không thể đọc tệp: " + e.getMessage());
        }
    }

    /**
     * Bắt đầu ghi âm từ micro; khi bấm dừng sẽ tự động gửi ngay vào khung chat.
     */
    public void batDauGhiAm() {
        if (nguoiDangChat == null && nhomDangChat == null) {
            return;
        }
        try {
            dichVuAmThanh.batDauGhiAm();
            soGiayGhiAm = 0;
            nutGhiAm.getStyleClass().setAll("toolbar-btn-recording");
            nutGhiAm.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_DUNG, "#DC2626", 14));
            nutGhiAm.setText("Dừng & Gửi (00:00)");

            boDemGhiAm = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
                soGiayGhiAm++;
                nutGhiAm.setText("Dừng & Gửi (" + DichVuAmThanh.dinhDangThoiLuong(soGiayGhiAm) + ")");
            }));
            boDemGhiAm.setCycleCount(Timeline.INDEFINITE);
            boDemGhiAm.play();
        } catch (Exception e) {
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.ERROR, "Lỗi ghi âm",
                    "Không thể mở micro để ghi âm: " + e.getMessage());
        }
    }

    /**
     * Dừng ghi âm và gửi ngay tin nhắn thoại vào khung chat để có thể bấm phát nghe trực tiếp.
     */
    public void dungGhiAmVaGui() {
        if (boDemGhiAm != null) {
            boDemGhiAm.stop();
            boDemGhiAm = null;
        }
        byte[] duLieuWav = dichVuAmThanh.dungGhiAmVaLayDuLieuWav();

        nutGhiAm.getStyleClass().setAll("toolbar-btn");
        nutGhiAm.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_MICRO, GiaoDienChung.MAU_CHU_PHU, 17));
        nutGhiAm.setText("Ghi âm");

        if (duLieuWav == null || duLieuWav.length == 0) {
            return;
        }

        TinNhan tn = new TinNhan();
        tn.datLoaiTinNhan(LoaiTinNhan.AM_THANH);
        tn.datTenTep("Tin_nhan_thoai.wav");
        tn.datKichThuocTep(duLieuWav.length);
        tn.datDuLieuTep(duLieuWav);
        tn.datThoiLuongGiay(Math.max(1, DichVuAmThanh.tinhThoiLuongGiay(duLieuWav)));

        if (nhomDangChat != null) {
            guiTinNhanNhom(tn);
        } else if (nguoiDangChat != null) {
            guiTinNhanCaNhan(tn);
        }
    }

    /**
     * Thêm một bong bóng tin nhắn vào khung hiển thị và cuộn xuống cuối.
     */
    public void hienThiBongBongTinNhan(TinNhan tn) {
        danhSachTinNhanHienTai.add(tn);
        boolean laCuaMinh = tn.layMaNguoiGui() == nguoiDungHienTai.layMaNguoiDung();
        byte[] avatarNguoiGui = timAvatarNguoiDung(tn.layMaNguoiGui());
        BongBongTinNhan bongBong = new BongBongTinNhan(tn, laCuaMinh, dichVuAmThanh, avatarNguoiGui);
        banDoBongBong.put(tn.layMaTinNhan(), bongBong);
        khungHienThiTinNhan.getChildren().add(bongBong);
        cuonXuongCuoi();
    }

    private byte[] timAvatarNguoiDung(int maNguoiDung) {
        if (maNguoiDung == nguoiDungHienTai.layMaNguoiDung()) {
            return nguoiDungHienTai.layDuLieuAvatar();
        }
        for (NguoiDung nd : danhSachTatCaNguoiDung) {
            if (nd.layMaNguoiDung() == maNguoiDung) {
                return nd.layDuLieuAvatar();
            }
        }
        return null;
    }

    private void cuonXuongCuoi() {
        Platform.runLater(() -> {
            khungHienThiTinNhan.layout();
            khungCuonTinNhan.layout();
            khungCuonTinNhan.setVvalue(1.0);
        });
    }

    /**
     * Cập nhật danh sách người dùng và trạng thái Online/Offline theo thời gian thực.
     */
    public void capNhatTrangThaiOnline(List<NguoiDung> danhSachMoi) {
        if (danhSachMoi == null) {
            return;
        }
        this.danhSachTatCaNguoiDung = danhSachMoi;
        if (nguoiDangChat != null) {
            for (NguoiDung nd : danhSachMoi) {
                if (nd.layMaNguoiDung() == nguoiDangChat.layMaNguoiDung()) {
                    nguoiDangChat = nd;
                    capNhatHeaderCaNhan(nd);
                    capNhatThanhThongTinPhai();
                    break;
                }
            }
        }
        lamMoiDanhSachHienThi();
        if (!dangOModeTinNhan) {
            lamMoiKhuVucDanhBa();
        }
    }

    private void capNhatDanhSachNhom(List<NhomChat> danhSachNhom) {
        this.danhSachNhomCuaMinh = danhSachNhom != null ? danhSachNhom : new ArrayList<>();
        if (nhomDangChat != null) {
            for (NhomChat nhom : this.danhSachNhomCuaMinh) {
                if (nhom.layMaNhom() == nhomDangChat.layMaNhom()) {
                    nhomDangChat = nhom;
                    capNhatHeaderNhom(nhom);
                    capNhatThanhThongTinPhai();
                    break;
                }
            }
        }
        lamMoiDanhSachHienThi();
        if (!dangOModeTinNhan) {
            lamMoiKhuVucDanhBa();
        }
    }

    private void lamMoiDanhSachHienThi() {
        String tuKhoa = oTimKiem.getText() != null ? oTimKiem.getText().trim().toLowerCase() : "";

        dangCapNhatChon = true;
        duLieuDanhSach.clear();
        int viTriChonLai = -1;

        // 1. Kênh thông báo Admin Broadcast
        if (cheDoLoc != LOC_NHOM) {
            int chuaDocSys = banDoChuaDoc.getOrDefault("SYS", 0);
            boolean khopTuKhoa = tuKhoa.isEmpty() || "thông báo zalochat".contains(tuKhoa);
            if (khopTuKhoa && (cheDoLoc != LOC_CHUA_DOC || chuaDocSys > 0)) {
                duLieuDanhSach.add(MucCuocTroChuyen.kenhThongBao());
                if (dangXemKenhThongBao) {
                    viTriChonLai = duLieuDanhSach.size() - 1;
                }
            }
        }

        // 2. Các nhóm Multicast của mình
        for (NhomChat nhom : danhSachNhomCuaMinh) {
            if (!tuKhoa.isEmpty() && !nhom.layTenNhom().toLowerCase().contains(tuKhoa)) {
                continue;
            }
            int chuaDoc = banDoChuaDoc.getOrDefault("G:" + nhom.layMaNhom(), 0);
            if (cheDoLoc == LOC_CHUA_DOC && chuaDoc == 0) {
                continue;
            }
            duLieuDanhSach.add(new MucCuocTroChuyen(nhom));
            if (nhomDangChat != null && nhom.layMaNhom() == nhomDangChat.layMaNhom()) {
                viTriChonLai = duLieuDanhSach.size() - 1;
            }
        }

        // 3. Chỉ những cuộc trò chuyện 1-1 đã từng nhắn tin / vừa thêm từ [+] hoặc Danh bạ
        if (cheDoLoc != LOC_NHOM) {
            for (NguoiDung nd : danhSachTatCaNguoiDung) {
                if (nd.layMaNguoiDung() == nguoiDungHienTai.layMaNguoiDung()) {
                    continue;
                }
                if (!tapMaNguoiDaTroChuyen.contains(nd.layMaNguoiDung())) {
                    continue;
                }
                if (!tuKhoa.isEmpty() && !nd.layTenHienThi().toLowerCase().contains(tuKhoa)) {
                    continue;
                }
                int chuaDoc = banDoChuaDoc.getOrDefault("U:" + nd.layMaNguoiDung(), 0);
                if (cheDoLoc == LOC_CHUA_DOC && chuaDoc == 0) {
                    continue;
                }
                duLieuDanhSach.add(new MucCuocTroChuyen(nd));
                if (nguoiDangChat != null && nd.layMaNguoiDung() == nguoiDangChat.layMaNguoiDung()) {
                    viTriChonLai = duLieuDanhSach.size() - 1;
                }
            }
        }

        if (viTriChonLai >= 0) {
            danhSachCuocTroChuyenUI.getSelectionModel().select(viTriChonLai);
        }
        dangCapNhatChon = false;
    }

    private void xuLyGoiTinTuMayChu(GoiTin goiTin) {
        if (goiTin.layLoaiGoiTin() == null) {
            return;
        }
        switch (goiTin.layLoaiGoiTin()) {
            case CAP_NHAT_TRANG_THAI_ONLINE -> capNhatTrangThaiOnline(goiTin.layDanhSachNguoiDung());
            case CAP_NHAT_DANH_SACH_NHOM -> {
                capNhatDanhSachNhom(goiTin.layDanhSachNhom());
                if (goiTin.layNhomChat() != null
                        && goiTin.layNhomChat().layMaNguoiTao() == nguoiDungHienTai.layMaNguoiDung()) {
                    moChatNhomTuDanhBa(goiTin.layNhomChat());
                }
            }
            case KET_QUA_CAP_NHAT_HO_SO -> {
                if (goiTin.thanhCong() && goiTin.layNguoiDung() != null) {
                    this.nguoiDungHienTai = goiTin.layNguoiDung();
                    setTitle("ZaloChat - " + nguoiDungHienTai.layTenHienThi());
                    capNhatAvatarCaNhanTrenNav();
                    GiaoDienChung.hienThiThongBao(this, Alert.AlertType.INFORMATION, "Hồ sơ cá nhân", goiTin.layThongBao());
                } else {
                    GiaoDienChung.hienThiThongBao(this, Alert.AlertType.ERROR, "Lỗi cập nhật", goiTin.layThongBao());
                }
            }
            case TRA_VE_LICH_SU -> {
                boolean khopCuocTroChuyen = (!goiTin.laNhom() && nguoiDangChat != null
                        && goiTin.layMaDoiTuong() == nguoiDangChat.layMaNguoiDung())
                        || (goiTin.laNhom() && nhomDangChat != null
                        && goiTin.layMaDoiTuong() == nhomDangChat.layMaNhom());
                if (!khopCuocTroChuyen) {
                    return;
                }
                khungHienThiTinNhan.getChildren().clear();
                banDoBongBong.clear();
                danhSachTinNhanHienTai.clear();
                themNhanNgay();
                if (goiTin.layDanhSachTinNhan() != null) {
                    for (TinNhan tn : goiTin.layDanhSachTinNhan()) {
                        hienThiBongBongTinNhan(tn);
                    }
                }
                capNhatThanhThongTinPhai();
                cuonXuongCuoi();
            }
            case NHAN_TIN_NHAN_CA_NHAN -> {
                TinNhan tn = goiTin.layTinNhan();
                if (tn == null) {
                    return;
                }
                int maDoiTac = tn.layMaNguoiGui() == nguoiDungHienTai.layMaNguoiDung()
                        ? tn.layMaNguoiNhan()
                        : tn.layMaNguoiGui();
                boolean laNguoiMoi = tapMaNguoiDaTroChuyen.add(maDoiTac);
                banDoTinCuoi.put("U:" + maDoiTac, tomTatTinNhan(tn));

                boolean thuocKhungHienTai = nguoiDangChat != null && maDoiTac == nguoiDangChat.layMaNguoiDung();
                if (thuocKhungHienTai) {
                    hienThiBongBongTinNhan(tn);
                    capNhatThanhThongTinPhai();
                    if (tn.layMaNguoiGui() != nguoiDungHienTai.layMaNguoiDung()) {
                        guiTinHieuDaXem();
                    }
                } else if (tn.layMaNguoiGui() != nguoiDungHienTai.layMaNguoiDung()) {
                    tangSoChuaDoc("U:" + tn.layMaNguoiGui());
                }
                if (laNguoiMoi) {
                    lamMoiDanhSachHienThi();
                } else {
                    danhSachCuocTroChuyenUI.refresh();
                }
            }
            case NHAN_TIN_NHAN_NHOM -> {
                TinNhan tn = goiTin.layTinNhan();
                if (tn == null || tn.layMaNhom() == null) {
                    return;
                }
                banDoTinCuoi.put("G:" + tn.layMaNhom(), tn.layTenNguoiGui() + ": " + tomTatTinNhan(tn));
                if (nhomDangChat != null && tn.layMaNhom() == nhomDangChat.layMaNhom()) {
                    hienThiBongBongTinNhan(tn);
                    capNhatThanhThongTinPhai();
                    if (tn.layMaNguoiGui() != nguoiDungHienTai.layMaNguoiDung()) {
                        guiTinHieuDaXem();
                    }
                } else if (tn.layMaNguoiGui() != nguoiDungHienTai.layMaNguoiDung()) {
                    tangSoChuaDoc("G:" + tn.layMaNhom());
                }
                danhSachCuocTroChuyenUI.refresh();
            }
            case THONG_BAO_HE_THONG_BROADCAST -> {
                TinNhan tb = goiTin.layTinNhan();
                if (tb == null) {
                    return;
                }
                danhSachThongBaoHeThong.add(tb);
                banDoTinCuoi.put("SYS", tb.layNoiDung());
                if (dangXemKenhThongBao) {
                    hienThiBongBongTinNhan(tb);
                } else {
                    tangSoChuaDoc("SYS");
                }
                danhSachCuocTroChuyenUI.refresh();
            }
            case TRA_VE_THONG_BAO_HE_THONG -> {
                danhSachThongBaoHeThong.clear();
                if (goiTin.layDanhSachThongBao() != null) {
                    danhSachThongBaoHeThong.addAll(goiTin.layDanhSachThongBao());
                }
                if (dangXemKenhThongBao) {
                    hienThiDanhSachThongBaoHeThong();
                }
            }
            case KET_QUA_XOA_LICH_SU -> {
                boolean khop = (!goiTin.laNhom() && nguoiDangChat != null
                        && goiTin.layMaDoiTuong() == nguoiDangChat.layMaNguoiDung())
                        || (goiTin.laNhom() && nhomDangChat != null
                        && goiTin.layMaDoiTuong() == nhomDangChat.layMaNhom());
                if (khop) {
                    khungHienThiTinNhan.getChildren().clear();
                    banDoBongBong.clear();
                    danhSachTinNhanHienTai.clear();
                    themNhanNgay();
                    capNhatThanhThongTinPhai();
                }
                banDoTinCuoi.remove((goiTin.laNhom() ? "G:" : "U:") + goiTin.layMaDoiTuong());
                danhSachCuocTroChuyenUI.refresh();
            }
            case CAP_NHAT_DANH_SACH_CHAN -> {
                tapMaBiChan.clear();
                if (goiTin.layDanhSachMaBiChan() != null) {
                    tapMaBiChan.addAll(goiTin.layDanhSachMaBiChan());
                }
                if (nguoiDangChat != null) {
                    boolean daChan = tapMaBiChan.contains(nguoiDangChat.layMaNguoiDung());
                    oNhapTinNhan.setPromptText(daChan ? "Bạn đã chặn người này..." : "Nhập tin nhắn...");
                    datTrangThaiVungNhap(!daChan);
                }
                capNhatThanhThongTinPhai();
                if (goiTin.layThongBao() != null) {
                    GiaoDienChung.hienThiThongBao(this, Alert.AlertType.INFORMATION, "Thông báo", goiTin.layThongBao());
                }
            }
            case CAP_NHAT_TRANG_THAI_TIN_NHAN -> {
                if (goiTin.layDanhSachMaTinNhan() != null && goiTin.layTrangThaiMoi() != null) {
                    for (Integer maTin : goiTin.layDanhSachMaTinNhan()) {
                        BongBongTinNhan bongBong = banDoBongBong.get(maTin);
                        if (bongBong != null) {
                            bongBong.capNhatTrangThai(goiTin.layTrangThaiMoi());
                        }
                    }
                }
            }
            case THONG_BAO_LOI -> {
                if (goiTin.layThongBao() != null) {
                    GiaoDienChung.hienThiThongBao(this, Alert.AlertType.WARNING, "Không thể gửi", goiTin.layThongBao());
                }
            }
            default -> {
            }
        }
    }

    private String tomTatTinNhan(TinNhan tn) {
        if (tn.layLoaiTinNhan() == null) {
            return "";
        }
        return switch (tn.layLoaiTinNhan()) {
            case ANH -> "[Hình ảnh] " + (tn.layTenTep() != null ? tn.layTenTep() : "");
            case TEP -> "[Tệp] " + (tn.layTenTep() != null ? tn.layTenTep() : "");
            case VIDEO -> "[Video] " + (tn.layTenTep() != null ? tn.layTenTep() : "");
            case AM_THANH -> "[Tin nhắn thoại]";
            default -> tn.layNoiDung() != null ? tn.layNoiDung() : "";
        };
    }

    private void tangSoChuaDoc(String khoa) {
        banDoChuaDoc.put(khoa, banDoChuaDoc.getOrDefault(khoa, 0) + 1);
        danhSachCuocTroChuyenUI.refresh();
    }

    private void xuLyDangXuat() {
        donDepTaiNguyenMedia();
        dichVuXacThuc.guiYeuCauDangXuat();
        ketNoiClient.ngatKetNoi();
        quayLaiManHinhDangNhap();
    }

    private void quayLaiManHinhDangNhap() {
        close();
        new ManHinhDangNhap().show();
    }

    private void thoatUngDung() {
        donDepTaiNguyenMedia();
        dichVuXacThuc.guiYeuCauDangXuat();
        ketNoiClient.ngatKetNoi();
        close();
        Platform.exit();
    }

    private void donDepTaiNguyenMedia() {
        if (boDemGhiAm != null) {
            boDemGhiAm.stop();
        }
        if (dichVuAmThanh.dangGhiAm()) {
            dichVuAmThanh.dungGhiAmVaLayDuLieuWav();
        }
        dichVuAmThanh.dungPhatAmThanh();
    }

    private static class MucCuocTroChuyen {
        final boolean laKenhThongBao;
        final boolean laNhom;
        final NguoiDung nguoiDung;
        final NhomChat nhom;

        private MucCuocTroChuyen() {
            this.laKenhThongBao = true;
            this.laNhom = false;
            this.nguoiDung = null;
            this.nhom = null;
        }

        static MucCuocTroChuyen kenhThongBao() {
            return new MucCuocTroChuyen();
        }

        MucCuocTroChuyen(NguoiDung nguoiDung) {
            this.laKenhThongBao = false;
            this.laNhom = false;
            this.nguoiDung = nguoiDung;
            this.nhom = null;
        }

        MucCuocTroChuyen(NhomChat nhom) {
            this.laKenhThongBao = false;
            this.laNhom = true;
            this.nguoiDung = null;
            this.nhom = nhom;
        }
    }

    private class TrinhHienThiCuocTroChuyen extends ListCell<MucCuocTroChuyen> {
        private final HBox the = new HBox(10);
        private final StackPane khungAvatar = new StackPane();
        private final Label ten = new Label();
        private final Label phuDe = new Label();
        private final Label huyHieuChuaDoc = new Label();

        public TrinhHienThiCuocTroChuyen() {
            the.setAlignment(Pos.CENTER_LEFT);
            VBox cumChu = new VBox(2, ten, phuDe);
            HBox.setHgrow(cumChu, Priority.ALWAYS);

            ten.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
            phuDe.setStyle("-fx-font-size: 12px;");
            phuDe.setMaxWidth(175);
            huyHieuChuaDoc.getStyleClass().add("unread-badge");

            the.getChildren().addAll(khungAvatar, cumChu, huyHieuChuaDoc);
        }

        @Override
        protected void updateItem(MucCuocTroChuyen muc, boolean empty) {
            super.updateItem(muc, empty);
            if (empty || muc == null) {
                setGraphic(null);
                return;
            }

            boolean dangChon = isSelected();
            the.getStyleClass().setAll(dangChon ? "conversation-cell-card-selected" : "conversation-cell-card");

            int chuaDoc;
            if (muc.laKenhThongBao) {
                khungAvatar.getChildren().setAll(GiaoDienChung.taoAvatarKenhThongBao(40));
                ten.setText("Thông báo ZaloChat");
                ten.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: "
                        + (dangChon ? "#0B6DF7" : "#0F172A") + ";");
                String tinCuoi = banDoTinCuoi.getOrDefault("SYS", "Kênh thông báo từ Quản trị viên");
                phuDe.setText(tinCuoi);
                phuDe.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #64748B;");
                chuaDoc = banDoChuaDoc.getOrDefault("SYS", 0);
            } else if (muc.laNhom) {
                khungAvatar.getChildren().setAll(GiaoDienChung.taoAvatarVuongBoGoc(
                        GiaoDienChung.layHaiChuCaiDau(muc.nhom.layTenNhom()),
                        "#F59E0B", 40, null
                ));
                ten.setText(muc.nhom.layTenNhom());
                ten.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: "
                        + (dangChon ? "#0B6DF7" : "#0F172A") + ";");
                String macDinh = "Nhóm • " + muc.nhom.laySoLuongThanhVien() + " thành viên";
                phuDe.setText(banDoTinCuoi.getOrDefault("G:" + muc.nhom.layMaNhom(), macDinh));
                phuDe.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #64748B;");
                chuaDoc = banDoChuaDoc.getOrDefault("G:" + muc.nhom.layMaNhom(), 0);
            } else {
                NguoiDung nd = muc.nguoiDung;
                khungAvatar.getChildren().setAll(GiaoDienChung.taoAvatarNguoiDung(nd, 40, nd.dangOnline()));
                ten.setText(nd.layTenHienThi());
                ten.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: "
                        + (dangChon ? "#0B6DF7" : "#0F172A") + ";");
                String macDinh = nd.dangOnline() ? "Đang hoạt động" : "Ngoại tuyến";
                phuDe.setText(banDoTinCuoi.getOrDefault("U:" + nd.layMaNguoiDung(), macDinh));
                phuDe.setStyle("-fx-font-size: 11.5px; -fx-text-fill: "
                        + (nd.dangOnline() && !banDoTinCuoi.containsKey("U:" + nd.layMaNguoiDung()) ? "#16A34A" : "#64748B") + ";");
                chuaDoc = banDoChuaDoc.getOrDefault("U:" + nd.layMaNguoiDung(), 0);
            }

            huyHieuChuaDoc.setVisible(chuaDoc > 0);
            huyHieuChuaDoc.setManaged(chuaDoc > 0);
            huyHieuChuaDoc.setText(chuaDoc > 9 ? "9+" : String.valueOf(chuaDoc));
            setGraphic(the);
        }
    }
}
