package com.zalochat.server.gui;

import com.zalochat.client.gui.GiaoDienChung;
import com.zalochat.model.NguoiDung;
import com.zalochat.model.NhomChat;
import com.zalochat.server.MayChuChat;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

/**
 * Giao diện JavaFX điều khiển và giám sát máy chủ ZaloChat (Server GUI)
 * kèm công cụ Admin Broadcast phát thông báo tới toàn bộ người dùng.
 */
public class GiaoDienMayChu extends Stage {
    private final TextField oCong = new TextField(String.valueOf(MayChuChat.CONG_MAC_DINH));
    private final Label nhanTrangThaiServer = new Label("○ Đang dừng");
    private final Button nutKhoiDong = new Button("Khởi động");
    private final Button nutDung = new Button("Dừng Server");
    private final Button nutXoaLog = new Button("Xóa log");

    private final TextField oThongBaoBroadcast = new TextField();
    private final Button nutPhatBroadcast = new Button("Phát Broadcast toàn hệ thống");

    private final Label giaTriOnline = new Label("0");
    private final Label giaTriTaiKhoan = new Label("0");
    private final Label giaTriNhom = new Label("0");
    private final Label giaTriTinNhan = new Label("0");

    private final ObservableList<NguoiDung> duLieuNguoiDung = FXCollections.observableArrayList();
    private final ObservableList<NhomChat> duLieuNhom = FXCollections.observableArrayList();
    private final ListView<NguoiDung> danhSachNguoiDungUI = new ListView<>(duLieuNguoiDung);
    private final ListView<NhomChat> danhSachNhomUI = new ListView<>(duLieuNhom);

    private final TextArea vungNhatKy = new TextArea();

    private MayChuChat mayChu;

    public GiaoDienMayChu() {
        setTitle("ZaloChat Server Monitor - Quản trị & Theo dõi");
        setMinWidth(900);
        setMinHeight(620);

        BorderPane goc = new BorderPane();
        goc.setPadding(new Insets(14));
        goc.setStyle("-fx-background-color: #F5F7FB;");

        goc.setTop(taoPhanDau());
        goc.setCenter(taoPhanGiua());

        Scene scene = new Scene(goc, 1050, 710);
        GiaoDienChung.apDungCss(scene);
        setScene(scene);

        setOnCloseRequest(e -> {
            if (mayChu != null) {
                mayChu.dungMayChu();
            }
            Platform.exit();
        });

        capNhatTrangThaiNut(false);
        Platform.runLater(this::khoiDongMayChu);
    }

    private VBox taoPhanDau() {
        VBox cumDau = new VBox(12);
        cumDau.setPadding(new Insets(0, 0, 12, 0));

        // 1. Thanh điều khiển
        HBox thanhDieuKhien = new HBox(12);
        thanhDieuKhien.getStyleClass().add("server-card");
        thanhDieuKhien.setAlignment(Pos.CENTER_LEFT);

        StackPane logo = GiaoDienChung.taoLogoZ(38);
        VBox cumTieuDe = new VBox(2);
        Label tieuDe = new Label("ZaloChat Server Monitor");
        tieuDe.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #0F172A;");
        nhanTrangThaiServer.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #DC2626;");
        cumTieuDe.getChildren().addAll(tieuDe, nhanTrangThaiServer);

        Region khoangTrong = new Region();
        HBox.setHgrow(khoangTrong, Priority.ALWAYS);

        Label nhanCong = new Label("Cổng:");
        nhanCong.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F172A;");
        oCong.setPrefSize(72, 34);
        oCong.setAlignment(Pos.CENTER);
        oCong.setStyle("-fx-background-radius: 10px; -fx-border-color: #CBD5E1; -fx-border-radius: 10px; -fx-font-weight: bold;");

        nutKhoiDong.getStyleClass().add("primary-btn");
        nutKhoiDong.setStyle("-fx-padding: 8 16 8 16; -fx-font-size: 13px;");
        nutDung.getStyleClass().add("danger-btn");
        nutXoaLog.getStyleClass().add("neutral-btn");

        nutKhoiDong.setOnAction(e -> khoiDongMayChu());
        nutDung.setOnAction(e -> dungMayChu());
        nutXoaLog.setOnAction(e -> vungNhatKy.clear());

        thanhDieuKhien.getChildren().addAll(logo, cumTieuDe, khoangTrong, nhanCong, oCong, nutKhoiDong, nutDung, nutXoaLog);

        // 2. Thanh Admin Broadcast tới kênh "Thông báo ZaloChat" của tất cả người dùng
        HBox thanhBroadcast = new HBox(10);
        thanhBroadcast.getStyleClass().add("server-card");
        thanhBroadcast.setAlignment(Pos.CENTER_LEFT);

        StackPane iconLoa = GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_LOA, GiaoDienChung.MAU_XANH_CHU_DAO, 20);
        Label nhanBroadcast = new Label("Admin Broadcast:");
        nhanBroadcast.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F172A;");

        oThongBaoBroadcast.setPromptText("Nhập thông báo hệ thống để Broadcast tới tất cả người dùng vào kênh Thông báo ZaloChat...");
        oThongBaoBroadcast.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 10px; -fx-border-color: #CBD5E1; -fx-border-radius: 10px; -fx-padding: 7 12 7 12;");
        oThongBaoBroadcast.setOnAction(e -> guiThongBaoBroadcast());
        HBox.setHgrow(oThongBaoBroadcast, Priority.ALWAYS);

        nutPhatBroadcast.getStyleClass().add("primary-btn");
        nutPhatBroadcast.setStyle("-fx-padding: 8 16 8 16; -fx-font-size: 12.5px;");
        nutPhatBroadcast.setOnAction(e -> guiThongBaoBroadcast());

        thanhBroadcast.getChildren().addAll(iconLoa, nhanBroadcast, oThongBaoBroadcast, nutPhatBroadcast);

        // 3. 4 thẻ thống kê
        GridPane luoiThongKe = new GridPane();
        luoiThongKe.setHgap(12);
        for (int i = 0; i < 4; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(25);
            luoiThongKe.getColumnConstraints().add(col);
        }
        luoiThongKe.add(taoTheThongKe("Đang trực tuyến", giaTriOnline, "#16A34A"), 0, 0);
        luoiThongKe.add(taoTheThongKe("Tổng tài khoản", giaTriTaiKhoan, "#0B6DF7"), 1, 0);
        luoiThongKe.add(taoTheThongKe("Nhóm Multicast", giaTriNhom, "#7C3AED"), 2, 0);
        luoiThongKe.add(taoTheThongKe("Tổng tin nhắn", giaTriTinNhan, "#EA580C"), 3, 0);

        cumDau.getChildren().addAll(thanhDieuKhien, thanhBroadcast, luoiThongKe);
        return cumDau;
    }

    private void guiThongBaoBroadcast() {
        if (mayChu == null || !mayChu.dangChay()) {
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.WARNING, "Chưa chạy Server",
                    "Hãy khởi động máy chủ trước khi phát thông báo!");
            return;
        }
        String noiDung = oThongBaoBroadcast.getText() != null ? oThongBaoBroadcast.getText().trim() : "";
        if (noiDung.isEmpty()) {
            return;
        }
        mayChu.layXuLyThongBaoBroadcast().phatThongBaoHeThong(noiDung);
        oThongBaoBroadcast.clear();
    }

    private VBox taoTheThongKe(String tieuDe, Label nhanGiaTri, String mauHex) {
        VBox the = new VBox(4);
        the.getStyleClass().add("server-card");
        Label nhanTen = new Label(tieuDe);
        nhanTen.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
        nhanGiaTri.setStyle("-fx-text-fill: " + mauHex + "; -fx-font-weight: bold; -fx-font-size: 24px;");
        the.getChildren().addAll(nhanTen, nhanGiaTri);
        return the;
    }

    private HBox taoPhanGiua() {
        HBox hangGiua = new HBox(12);

        VBox cotTrai = new VBox(12);
        cotTrai.setPrefWidth(310);
        cotTrai.setMinWidth(280);

        danhSachNguoiDungUI.getStyleClass().add("conversation-list");
        danhSachNguoiDungUI.setCellFactory(lv -> new TrinhHienThiNguoiDungServer());

        danhSachNhomUI.getStyleClass().add("conversation-list");
        danhSachNhomUI.setCellFactory(lv -> new TrinhHienThiNhomServer());

        VBox theNguoiDung = taoKhungDanhSach("Người dùng trong hệ thống", danhSachNguoiDungUI);
        VBox theNhom = taoKhungDanhSach("Nhóm Multicast hiện có", danhSachNhomUI);
        VBox.setVgrow(theNguoiDung, Priority.ALWAYS);
        VBox.setVgrow(theNhom, Priority.SOMETIMES);
        theNhom.setPrefHeight(200);

        cotTrai.getChildren().addAll(theNguoiDung, theNhom);

        VBox theNhatKy = new VBox(8);
        theNhatKy.getStyleClass().add("server-card");
        HBox.setHgrow(theNhatKy, Priority.ALWAYS);

        Label tieuDeLog = new Label("Nhật ký hoạt động thời gian thực (Auth • Account • P2P • Group Multicast • Broadcast All • State)");
        tieuDeLog.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #0F172A;");

        vungNhatKy.setEditable(false);
        vungNhatKy.setWrapText(true);
        vungNhatKy.getStyleClass().add("server-log-area");
        VBox.setVgrow(vungNhatKy, Priority.ALWAYS);

        theNhatKy.getChildren().addAll(tieuDeLog, vungNhatKy);

        hangGiua.getChildren().addAll(cotTrai, theNhatKy);
        return hangGiua;
    }

    private VBox taoKhungDanhSach(String tieuDe, ListView<?> listView) {
        VBox the = new VBox(8);
        the.getStyleClass().add("server-card");
        Label nhan = new Label(tieuDe);
        nhan.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #0F172A;");
        VBox.setVgrow(listView, Priority.ALWAYS);
        the.getChildren().addAll(nhan, listView);
        return the;
    }

    /**
     * Khởi động MayChuChat trên luồng nền và gắn listener cập nhật nhật ký + thống kê.
     */
    public void khoiDongMayChu() {
        if (mayChu != null && mayChu.dangChay()) {
            return;
        }
        int cong;
        try {
            cong = Integer.parseInt(oCong.getText().trim());
        } catch (NumberFormatException e) {
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.ERROR, "Lỗi", "Số cổng không hợp lệ!");
            return;
        }

        mayChu = new MayChuChat(cong, "zalo_chat.db");
        mayChu.datBoLangNgheNhatKy(dongLog -> Platform.runLater(() -> {
            vungNhatKy.appendText(dongLog + "\n");
            vungNhatKy.positionCaret(vungNhatKy.getText().length());
        }));
        mayChu.datBoLangNgheThayDoiDuLieu(() -> Platform.runLater(this::lamMoiDuLieuThongKe));

        Thread luongServer = new Thread(mayChu::khoiDongMayChu, "ZaloServer-Main");
        luongServer.setDaemon(true);
        luongServer.start();

        capNhatTrangThaiNut(true);
        lamMoiDuLieuThongKe();
    }

    /**
     * Dừng máy chủ hiện tại an toàn.
     */
    public void dungMayChu() {
        if (mayChu != null) {
            mayChu.dungMayChu();
        }
        capNhatTrangThaiNut(false);
    }

    private void capNhatTrangThaiNut(boolean dangChay) {
        nutKhoiDong.setDisable(dangChay);
        nutDung.setDisable(!dangChay);
        oCong.setDisable(dangChay);
        nutPhatBroadcast.setDisable(!dangChay);
        if (dangChay) {
            nhanTrangThaiServer.setText("● Đang hoạt động tại cổng " + oCong.getText().trim());
            nhanTrangThaiServer.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #16A34A;");
        } else {
            nhanTrangThaiServer.setText("○ Đã dừng");
            nhanTrangThaiServer.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #DC2626;");
        }
    }

    /**
     * Làm mới 4 thẻ thống kê, danh sách người dùng và danh sách nhóm chat.
     */
    public void lamMoiDuLieuThongKe() {
        if (mayChu == null) {
            return;
        }
        try {
            List<NguoiDung> dsNguoiDung = mayChu.layDanhSachNguoiDungKemTrangThai();
            List<NhomChat> dsNhom = mayChu.layDanhSachTatCaNhom();
            int tongTinNhan = mayChu.demTongSoTinNhan();

            giaTriOnline.setText(String.valueOf(mayChu.demSoClientOnline()));
            giaTriTaiKhoan.setText(String.valueOf(dsNguoiDung.size()));
            giaTriNhom.setText(String.valueOf(dsNhom.size()));
            giaTriTinNhan.setText(String.valueOf(tongTinNhan));

            duLieuNguoiDung.setAll(dsNguoiDung);
            duLieuNhom.setAll(dsNhom);
        } catch (Exception ignored) {
        }
    }

    private static class TrinhHienThiNguoiDungServer extends ListCell<NguoiDung> {
        private final HBox the = new HBox(10);
        private final StackPane khungAvatar = new StackPane();
        private final Label ten = new Label();
        private final Label trangThai = new Label();

        public TrinhHienThiNguoiDungServer() {
            the.setAlignment(Pos.CENTER_LEFT);
            the.setPadding(new Insets(6, 8, 6, 8));
            ten.setStyle("-fx-font-weight: bold; -fx-font-size: 12.5px; -fx-text-fill: #0F172A;");
            trangThai.setStyle("-fx-font-size: 11px;");
            the.getChildren().addAll(khungAvatar, new VBox(2, ten, trangThai));
        }

        @Override
        protected void updateItem(NguoiDung nd, boolean empty) {
            super.updateItem(nd, empty);
            if (empty || nd == null) {
                setGraphic(null);
                return;
            }
            khungAvatar.getChildren().setAll(GiaoDienChung.taoAvatarNguoiDung(nd, 34, nd.dangOnline()));
            ten.setText(nd.layTenHienThi() + " (@" + nd.layTenDangNhap() + ")");
            trangThai.setText(nd.dangOnline() ? "● Đang hoạt động" : "○ Ngoại tuyến");
            trangThai.setStyle("-fx-font-size: 11px; -fx-text-fill: " + (nd.dangOnline() ? "#16A34A" : "#64748B") + ";");
            setGraphic(the);
        }
    }

    private static class TrinhHienThiNhomServer extends ListCell<NhomChat> {
        private final HBox the = new HBox(10);
        private final StackPane khungAvatar = new StackPane();
        private final Label ten = new Label();
        private final Label thanhVien = new Label();

        public TrinhHienThiNhomServer() {
            the.setAlignment(Pos.CENTER_LEFT);
            the.setPadding(new Insets(6, 8, 6, 8));
            ten.setStyle("-fx-font-weight: bold; -fx-font-size: 12.5px; -fx-text-fill: #0F172A;");
            thanhVien.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");
            the.getChildren().addAll(khungAvatar, new VBox(2, ten, thanhVien));
        }

        @Override
        protected void updateItem(NhomChat nhom, boolean empty) {
            super.updateItem(nhom, empty);
            if (empty || nhom == null) {
                setGraphic(null);
                return;
            }
            khungAvatar.getChildren().setAll(GiaoDienChung.taoAvatarVuongBoGoc(
                    GiaoDienChung.layHaiChuCaiDau(nhom.layTenNhom()),
                    "#F59E0B", 34, null
            ));
            ten.setText(nhom.layTenNhom());
            thanhVien.setText(nhom.laySoLuongThanhVien() + " thành viên");
            setGraphic(the);
        }
    }
}
