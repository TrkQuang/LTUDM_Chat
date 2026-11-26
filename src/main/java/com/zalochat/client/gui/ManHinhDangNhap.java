package com.zalochat.client.gui;

import com.zalochat.client.KetNoiClient;
import com.zalochat.client.service.DichVuXacThuc;
import com.zalochat.model.GoiTin;
import com.zalochat.model.LoaiGoiTin;
import com.zalochat.server.MayChuChat;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Màn hình đăng nhập và đăng ký tài khoản JavaFX chia 2 cột giống hệt giao diện mẫu ZaloChat.
 */
public class ManHinhDangNhap extends Stage {
    private final TextField oMayChu = new TextField("localhost");
    private final TextField oCong = new TextField(String.valueOf(MayChuChat.CONG_MAC_DINH));

    private final TextField oTenDangNhap = new TextField();
    private final PasswordField oMatKhauAn = new PasswordField();
    private final TextField oMatKhauHien = new TextField();
    private final Button nutDangNhap = new Button("Đăng nhập  >");

    private final TextField oDangKyTenDN = new TextField();
    private final TextField oDangKyTenHienThi = new TextField();
    private final PasswordField oDangKyMatKhau = new PasswordField();
    private final PasswordField oDangKyNhapLaiMK = new PasswordField();
    private final Button nutDangKy = new Button("Đăng ký tài khoản  >");

    private final VBox formDangNhap = new VBox(12);
    private final VBox formDangKy = new VBox(9);
    private final StackPane vungForm = new StackPane();

    private final Label nhanTieuDeForm = new Label("Đăng nhập tài khoản");
    private final Button nutTabDangNhap = new Button("Đăng nhập");
    private final Button nutTabDangKy = new Button("Đăng ký");
    private final Label nhanChuyenCheDo = new Label("Chưa có tài khoản?");
    private final Label nutLinkChuyen = new Label("Đăng ký ngay");

    private boolean dangOModeDangNhap = true;
    private KetNoiClient ketNoiClient;
    private DichVuXacThuc dichVuXacThuc;

    public ManHinhDangNhap() {
        setTitle("ZaloChat - Kết nối không giới hạn");
        setResizable(false);

        BorderPane goc = new BorderPane();
        goc.setLeft(taoCotTraiGioiThieu());
        goc.setCenter(taoCotPhaiBieuMau());

        Scene scene = new Scene(goc, 940, 610);
        GiaoDienChung.apDungCss(scene);
        setScene(scene);

        setOnCloseRequest(e -> {
            if (ketNoiClient != null) {
                ketNoiClient.ngatKetNoi();
            }
            Platform.exit();
        });

        chuyenCheDo(true);
    }

    private StackPane taoCotTraiGioiThieu() {
        StackPane khungTrai = new StackPane();
        khungTrai.setPrefWidth(435);
        khungTrai.getStyleClass().add("login-left-pane");

        // Vòng tròn ánh sáng mờ trang trí
        Pane lopTrangTri = new Pane();
        Circle vongTren = new Circle(390, 40, 145, Color.rgb(255, 255, 255, 0.06));
        Circle vongDuoi = new Circle(45, 540, 130, Color.rgb(255, 255, 255, 0.05));
        lopTrangTri.getChildren().addAll(vongTren, vongDuoi);

        VBox noiDungTrai = new VBox();
        noiDungTrai.setPadding(new Insets(30, 34, 24, 34));

        // Logo Z + ZaloChat
        HBox hangLogo = new HBox(10);
        hangLogo.setAlignment(Pos.CENTER_LEFT);
        Label tenApp = new Label("ZaloChat");
        tenApp.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 18px;");
        hangLogo.getChildren().addAll(GiaoDienChung.taoLogoZ(34), tenApp);

        Region khoangTren = new Region();
        khoangTren.setPrefHeight(34);

        Label pillBadge = new Label("KẾT NỐI KHÔNG GIỚI HẠN");
        pillBadge.getStyleClass().add("login-pill-badge");

        Label tieuDeLon = new Label("Trò chuyện gần\nnhau hơn, dù bạn ở\nbất cứ đâu.");
        tieuDeLon.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 30px; -fx-line-spacing: 2px;");
        VBox.setMargin(tieuDeLon, new Insets(16, 0, 12, 0));

        Label moTaNgan = new Label("Một không gian riêng tư, đơn giản để chia sẻ câu chuyện và giữ liên lạc với những người quan trọng.");
        moTaNgan.setWrapText(true);
        moTaNgan.setStyle("-fx-text-fill: #DBEAFE; -fx-font-size: 13px;");
        VBox.setMargin(moTaNgan, new Insets(0, 0, 26, 0));

        // Thẻ kính mờ preview cuộc trò chuyện
        HBox thePreview = new HBox(14);
        thePreview.getStyleClass().add("login-glass-card");
        thePreview.setAlignment(Pos.CENTER_LEFT);

        VBox cotAvatarMC = new VBox(7);
        cotAvatarMC.setAlignment(Pos.CENTER_LEFT);
        StackPane avatarTrang = new StackPane();
        avatarTrang.setPrefSize(46, 46);
        avatarTrang.setMinSize(46, 46);
        avatarTrang.setMaxSize(46, 46);
        avatarTrang.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 13px;");
        Label chuMC = new Label("MC");
        chuMC.setStyle("-fx-text-fill: #0B6DF7; -fx-font-weight: bold; -fx-font-size: 15px;");
        avatarTrang.getChildren().add(chuMC);

        HBox dongTrangThai = new HBox(5);
        dongTrangThai.setAlignment(Pos.CENTER_LEFT);
        Circle chamXanh = new Circle(3.5, Color.web("#4ADE80"));
        Label chuOnline = new Label("Đang hoạt động");
        chuOnline.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 10.5px;");
        dongTrangThai.getChildren().addAll(chamXanh, chuOnline);
        cotAvatarMC.getChildren().addAll(avatarTrang, dongTrangThai);

        VBox bongBongMau = new VBox(4);
        bongBongMau.getStyleClass().add("login-preview-bubble");
        HBox.setHgrow(bongBongMau, Priority.ALWAYS);
        Label tinMau = new Label("Hẹn gặp bạn vào ngày mai nhé!");
        tinMau.setStyle("-fx-text-fill: #0F172A; -fx-font-size: 12.5px;");
        Label gioMau = new Label("21:47 · Đã xem");
        gioMau.setStyle("-fx-text-fill: #64748B; -fx-font-size: 10.5px;");
        bongBongMau.getChildren().addAll(tinMau, gioMau);

        thePreview.getChildren().addAll(cotAvatarMC, bongBongMau);

        Region khoangDuoi = new Region();
        VBox.setVgrow(khoangDuoi, Priority.ALWAYS);

        Label chanTrang = new Label("© 2026 ZaloChat • Trò chuyện an toàn và riêng tư");
        chanTrang.setStyle("-fx-text-fill: #93C5FD; -fx-font-size: 11px;");

        noiDungTrai.getChildren().addAll(
                hangLogo, khoangTren, pillBadge, tieuDeLon, moTaNgan, thePreview, khoangDuoi, chanTrang
        );

        khungTrai.getChildren().addAll(lopTrangTri, noiDungTrai);
        return khungTrai;
    }

    private VBox taoCotPhaiBieuMau() {
        VBox cotPhai = new VBox(12);
        cotPhai.setPadding(new Insets(32, 48, 22, 48));
        cotPhai.setStyle("-fx-background-color: #FFFFFF;");

        Label loiChao = new Label("CHÀO MỪNG TRỞ LẠI");
        loiChao.setStyle("-fx-text-fill: #0B6DF7; -fx-font-weight: bold; -fx-font-size: 11px;");

        nhanTieuDeForm.setStyle("-fx-text-fill: #0F172A; -fx-font-weight: bold; -fx-font-size: 24px;");

        // Thanh chuyển đổi pill Đăng nhập | Đăng ký chia đều 50/50 và căn giữa chữ hoàn toàn
        GridPane thanhPill = new GridPane();
        thanhPill.setHgap(4);
        thanhPill.getStyleClass().add("tab-pill-container");
        ColumnConstraints cot1 = new ColumnConstraints();
        cot1.setPercentWidth(50);
        ColumnConstraints cot2 = new ColumnConstraints();
        cot2.setPercentWidth(50);
        thanhPill.getColumnConstraints().addAll(cot1, cot2);

        nutTabDangNhap.setMaxWidth(Double.MAX_VALUE);
        nutTabDangKy.setMaxWidth(Double.MAX_VALUE);
        nutTabDangNhap.setAlignment(Pos.CENTER);
        nutTabDangKy.setAlignment(Pos.CENTER);
        nutTabDangNhap.setOnAction(e -> chuyenCheDo(true));
        nutTabDangKy.setOnAction(e -> chuyenCheDo(false));
        thanhPill.add(nutTabDangNhap, 0, 0);
        thanhPill.add(nutTabDangKy, 1, 0);

        xayDungFormDangNhap();
        xayDungFormDangKy();
        vungForm.getChildren().addAll(formDangNhap, formDangKy);
        VBox.setVgrow(vungForm, Priority.ALWAYS);

        // Link chuyển chế độ
        HBox hangLink = new HBox(5);
        hangLink.setAlignment(Pos.CENTER);
        nhanChuyenCheDo.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
        nutLinkChuyen.setStyle("-fx-text-fill: #0B6DF7; -fx-font-weight: bold; -fx-font-size: 12px; -fx-cursor: hand;");
        nutLinkChuyen.setOnMouseClicked(e -> chuyenCheDo(!dangOModeDangNhap));
        hangLink.getChildren().addAll(nhanChuyenCheDo, nutLinkChuyen);

        // Thẻ cấu hình Máy chủ / Cổng & tài khoản mẫu
        VBox theMayChu = new VBox(5);
        theMayChu.setPadding(new Insets(8, 12, 8, 12));
        theMayChu.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 12px;"
                + "-fx-border-color: #E8EDF3; -fx-border-radius: 12px;");

        HBox hangKetNoi = new HBox(8);
        hangKetNoi.setAlignment(Pos.CENTER_LEFT);
        Label nhanMC = new Label("Máy chủ:");
        nhanMC.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11.5px;");
        oMayChu.setPrefHeight(28);
        HBox.setHgrow(oMayChu, Priority.ALWAYS);

        Label nhanCong = new Label("Cổng:");
        nhanCong.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11.5px;");
        oCong.setPrefSize(62, 28);
        hangKetNoi.getChildren().addAll(nhanMC, oMayChu, nhanCong, oCong);

        Label ghiChuMau = new Label("Tài khoản mẫu: an / binh / cuong (Mật khẩu: 123)");
        ghiChuMau.setMaxWidth(Double.MAX_VALUE);
        ghiChuMau.setAlignment(Pos.CENTER);
        ghiChuMau.setStyle("-fx-text-fill: #64748B; -fx-font-style: italic; -fx-font-size: 11px;");
        theMayChu.getChildren().addAll(hangKetNoi, ghiChuMau);

        cotPhai.getChildren().addAll(loiChao, nhanTieuDeForm, thanhPill, vungForm, hangLink, theMayChu);
        return cotPhai;
    }

    private void xayDungFormDangNhap() {
        formDangNhap.setPadding(new Insets(8, 0, 0, 0));

        Label nhanTenDN = taoNhanTruong("Tên đăng nhập");
        oTenDangNhap.setPromptText("Nhập tên đăng nhập (vd: an)");
        oTenDangNhap.getStyleClass().add("modern-text-field");
        oTenDangNhap.setOnAction(e -> oMatKhauAn.requestFocus());
        HBox hopTenDN = new HBox(6,
                GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_NGUOI_DUNG, "#94A3B8", 16),
                oTenDangNhap);
        hopTenDN.setAlignment(Pos.CENTER_LEFT);
        hopTenDN.getStyleClass().add("modern-input-box");
        HBox.setHgrow(oTenDangNhap, Priority.ALWAYS);

        Label nhanMatKhau = taoNhanTruong("Mật khẩu");
        oMatKhauAn.setPromptText("Nhập mật khẩu");
        oMatKhauAn.getStyleClass().add("modern-text-field");
        oMatKhauHien.setPromptText("Nhập mật khẩu");
        oMatKhauHien.getStyleClass().add("modern-text-field");
        oMatKhauHien.textProperty().bindBidirectional(oMatKhauAn.textProperty());
        oMatKhauHien.setVisible(false);
        oMatKhauHien.setManaged(false);
        oMatKhauAn.setOnAction(e -> xuLyDangNhap());
        oMatKhauHien.setOnAction(e -> xuLyDangNhap());

        StackPane vungNhapMK = new StackPane(oMatKhauAn, oMatKhauHien);
        HBox.setHgrow(vungNhapMK, Priority.ALWAYS);

        Button nutMat = new Button();
        nutMat.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_MAT, "#94A3B8", 16));
        nutMat.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 4;");
        nutMat.setOnAction(e -> {
            boolean dangHien = oMatKhauHien.isVisible();
            oMatKhauHien.setVisible(!dangHien);
            oMatKhauHien.setManaged(!dangHien);
            oMatKhauAn.setVisible(dangHien);
            oMatKhauAn.setManaged(dangHien);
        });

        HBox hopMatKhau = new HBox(6,
                GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_KHOA, "#94A3B8", 16),
                vungNhapMK,
                nutMat);
        hopMatKhau.setAlignment(Pos.CENTER_LEFT);
        hopMatKhau.getStyleClass().add("modern-input-box");

        nutDangNhap.getStyleClass().add("primary-btn");
        nutDangNhap.setMaxWidth(Double.MAX_VALUE);
        VBox.setMargin(nutDangNhap, new Insets(10, 0, 0, 0));
        nutDangNhap.setOnAction(e -> xuLyDangNhap());

        formDangNhap.getChildren().addAll(nhanTenDN, hopTenDN, nhanMatKhau, hopMatKhau, nutDangNhap);
    }

    private void xayDungFormDangKy() {
        formDangKy.setPadding(new Insets(4, 0, 0, 0));

        oDangKyTenDN.setPromptText("Ví dụ: dung");
        oDangKyTenHienThi.setPromptText("Ví dụ: Phạm Văn Dũng");
        oDangKyMatKhau.setPromptText("Mật khẩu");
        oDangKyNhapLaiMK.setPromptText("Nhập lại mật khẩu");

        nutDangKy.getStyleClass().add("teal-btn");
        nutDangKy.setMaxWidth(Double.MAX_VALUE);
        VBox.setMargin(nutDangKy, new Insets(6, 0, 0, 0));
        nutDangKy.setOnAction(e -> xuLyDangKy());

        formDangKy.getChildren().addAll(
                taoNhanTruong("Tên đăng nhập"), taoHopInputDon(oDangKyTenDN),
                taoNhanTruong("Tên hiển thị"), taoHopInputDon(oDangKyTenHienThi),
                taoNhanTruong("Mật khẩu"), taoHopInputDon(oDangKyMatKhau),
                taoNhanTruong("Nhập lại mật khẩu"), taoHopInputDon(oDangKyNhapLaiMK),
                nutDangKy
        );
    }

    private HBox taoHopInputDon(TextField truong) {
        truong.getStyleClass().add("modern-text-field");
        truong.setStyle("-fx-padding: 7 4 7 4;");
        HBox hop = new HBox(truong);
        hop.getStyleClass().add("modern-input-box");
        HBox.setHgrow(truong, Priority.ALWAYS);
        return hop;
    }

    private Label taoNhanTruong(String chu) {
        Label nhan = new Label(chu);
        nhan.setStyle("-fx-text-fill: #0F172A; -fx-font-weight: bold; -fx-font-size: 12px;");
        return nhan;
    }

    private void chuyenCheDo(boolean laDangNhap) {
        this.dangOModeDangNhap = laDangNhap;
        formDangNhap.setVisible(laDangNhap);
        formDangNhap.setManaged(laDangNhap);
        formDangKy.setVisible(!laDangNhap);
        formDangKy.setManaged(!laDangNhap);

        nhanTieuDeForm.setText(laDangNhap ? "Đăng nhập tài khoản" : "Tạo tài khoản mới");
        nhanChuyenCheDo.setText(laDangNhap ? "Chưa có tài khoản?" : "Đã có tài khoản?");
        nutLinkChuyen.setText(laDangNhap ? "Đăng ký ngay" : "Đăng nhập ngay");

        nutTabDangNhap.getStyleClass().setAll(laDangNhap ? "tab-pill-btn-active" : "tab-pill-btn");
        nutTabDangKy.getStyleClass().setAll(!laDangNhap ? "tab-pill-btn-active" : "tab-pill-btn");
    }

    private boolean damBaoKetNoiMayChu() {
        if (ketNoiClient != null && ketNoiClient.dangKetNoi()) {
            return true;
        }
        String diaChi = oMayChu.getText().trim().isEmpty() ? "localhost" : oMayChu.getText().trim();
        int cong;
        try {
            cong = Integer.parseInt(oCong.getText().trim());
        } catch (NumberFormatException e) {
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.ERROR, "Lỗi kết nối", "Số cổng không hợp lệ!");
            return false;
        }

        try {
            ketNoiClient = new KetNoiClient();
            dichVuXacThuc = new DichVuXacThuc(ketNoiClient);
            ketNoiClient.datBoLangNgheGoiTin(goiTin -> Platform.runLater(() -> xuLyGoiTinTuMayChu(goiTin)));
            ketNoiClient.datBoLangNgheMatKetNoi(() -> Platform.runLater(() -> {
                nutDangNhap.setDisable(false);
                nutDangKy.setDisable(false);
                GiaoDienChung.hienThiThongBao(this, Alert.AlertType.WARNING, "Thông báo", "Mất kết nối tới máy chủ!");
            }));
            ketNoiClient.ketNoiMayChu(diaChi, cong);
            return true;
        } catch (IOException e) {
            ketNoiClient = null;
            dichVuXacThuc = null;
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.ERROR, "Lỗi kết nối",
                    "Không thể kết nối tới máy chủ (" + diaChi + ":" + cong + ").\nHãy đảm bảo bạn đã chạy MayChuChat trước!");
            return false;
        }
    }

    /**
     * Gửi yêu cầu đăng nhập thông qua DichVuXacThuc.
     */
    public void xuLyDangNhap() {
        String tenDN = oTenDangNhap.getText() != null ? oTenDangNhap.getText().trim() : "";
        String matKhau = oMatKhauAn.getText() != null ? oMatKhauAn.getText() : "";
        if (tenDN.isEmpty() || matKhau.isEmpty()) {
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.WARNING, "Thông báo",
                    "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu!");
            return;
        }
        if (!damBaoKetNoiMayChu()) {
            return;
        }
        try {
            nutDangNhap.setDisable(true);
            dichVuXacThuc.guiYeuCauDangNhap(tenDN, matKhau);
        } catch (IOException e) {
            nutDangNhap.setDisable(false);
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.ERROR, "Lỗi", "Lỗi gửi yêu cầu đăng nhập: " + e.getMessage());
        }
    }

    /**
     * Gửi yêu cầu đăng ký tài khoản mới thông qua DichVuXacThuc.
     */
    public void xuLyDangKy() {
        String tenDN = oDangKyTenDN.getText() != null ? oDangKyTenDN.getText().trim() : "";
        String tenHienThi = oDangKyTenHienThi.getText() != null ? oDangKyTenHienThi.getText().trim() : "";
        String matKhau = oDangKyMatKhau.getText() != null ? oDangKyMatKhau.getText() : "";
        String nhapLai = oDangKyNhapLaiMK.getText() != null ? oDangKyNhapLaiMK.getText() : "";

        if (tenDN.isEmpty() || tenHienThi.isEmpty() || matKhau.isEmpty()) {
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.WARNING, "Thông báo", "Vui lòng điền đầy đủ thông tin!");
            return;
        }
        if (!matKhau.equals(nhapLai)) {
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.WARNING, "Lỗi", "Mật khẩu nhập lại không khớp!");
            return;
        }
        if (!damBaoKetNoiMayChu()) {
            return;
        }

        try {
            nutDangKy.setDisable(true);
            dichVuXacThuc.guiYeuCauDangKy(tenDN, tenHienThi, matKhau);
        } catch (IOException e) {
            nutDangKy.setDisable(false);
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.ERROR, "Lỗi", "Lỗi gửi yêu cầu đăng ký: " + e.getMessage());
        }
    }

    private void xuLyGoiTinTuMayChu(GoiTin goiTin) {
        if (goiTin.layLoaiGoiTin() == LoaiGoiTin.KET_QUA_DANG_NHAP) {
            nutDangNhap.setDisable(false);
            if (goiTin.thanhCong()) {
                GiaoDienChinh giaoDienChinh = new GiaoDienChinh(
                        ketNoiClient,
                        goiTin.layNguoiDung(),
                        goiTin.layDanhSachNguoiDung(),
                        goiTin.layDanhSachNhom(),
                        goiTin.layDanhSachMaBiChan(),
                        goiTin.layDanhSachMaDaTroChuyen(),
                        goiTin.layDanhSachThongBao()
                );
                giaoDienChinh.show();
                close();
            } else {
                GiaoDienChung.hienThiThongBao(this, Alert.AlertType.ERROR, "Đăng nhập thất bại", goiTin.layThongBao());
            }
        } else if (goiTin.layLoaiGoiTin() == LoaiGoiTin.KET_QUA_DANG_KY) {
            nutDangKy.setDisable(false);
            if (goiTin.thanhCong()) {
                GiaoDienChung.hienThiThongBao(this, Alert.AlertType.INFORMATION, "Đăng ký thành công", goiTin.layThongBao());
                oTenDangNhap.setText(oDangKyTenDN.getText().trim());
                oMatKhauAn.setText("");
                chuyenCheDo(true);
                oMatKhauAn.requestFocus();
            } else {
                GiaoDienChung.hienThiThongBao(this, Alert.AlertType.ERROR, "Đăng ký thất bại", goiTin.layThongBao());
            }
        }
    }
}
