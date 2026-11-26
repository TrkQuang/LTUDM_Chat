package com.zalochat.client.gui;

import com.zalochat.client.service.DichVuTaiKhoan;
import com.zalochat.model.NguoiDung;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;

/**
 * Hộp thoại quản lý tài khoản cá nhân: đổi tên hiển thị, ảnh đại diện (avatar), tiểu sử và mật khẩu.
 */
public class HopThoaiTaiKhoan extends Stage {
    private final DichVuTaiKhoan dichVuTaiKhoan;
    private final NguoiDung nguoiDungHienTai;

    private final StackPane khungAvatar = new StackPane();
    private final TextField oTenHienThi = new TextField();
    private final TextArea oTieuSu = new TextArea();
    private final PasswordField oMatKhauMoi = new PasswordField();

    private byte[] duLieuAvatarDangChon;

    public HopThoaiTaiKhoan(Window cuaSoCha, NguoiDung nguoiDungHienTai, DichVuTaiKhoan dichVuTaiKhoan) {
        this.nguoiDungHienTai = nguoiDungHienTai;
        this.dichVuTaiKhoan = dichVuTaiKhoan;
        this.duLieuAvatarDangChon = nguoiDungHienTai.layDuLieuAvatar();

        if (cuaSoCha != null) {
            initOwner(cuaSoCha);
        }
        initModality(Modality.APPLICATION_MODAL);
        setTitle("Cài đặt tài khoản cá nhân");
        setResizable(false);

        BorderPane goc = new BorderPane();
        goc.setStyle("-fx-background-color: #FFFFFF;");
        goc.setCenter(taoNoiDungChinh());
        goc.setBottom(taoThanhNutDuoi());

        Scene scene = new Scene(goc, 440, 520);
        GiaoDienChung.apDungCss(scene);
        setScene(scene);
    }

    private VBox taoNoiDungChinh() {
        VBox noiDung = new VBox(12);
        noiDung.setPadding(new Insets(20, 24, 16, 24));

        // Phần ảnh đại diện
        VBox phanAvatar = new VBox(8);
        phanAvatar.setAlignment(Pos.CENTER);
        capNhatXemTruocAvatar();

        Label tenTaiKhoan = new Label("@" + nguoiDungHienTai.layTenDangNhap());
        tenTaiKhoan.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");

        Button nutDoiAnh = new Button("Chọn ảnh đại diện");
        nutDoiAnh.getStyleClass().add("neutral-btn");
        nutDoiAnh.setOnAction(e -> {
            try {
                byte[] anhMoi = DichVuTaiKhoan.chonVaThuNhoAvatar(this);
                if (anhMoi != null) {
                    duLieuAvatarDangChon = anhMoi;
                    capNhatXemTruocAvatar();
                }
            } catch (IOException ex) {
                GiaoDienChung.hienThiThongBao(this, Alert.AlertType.ERROR, "Lỗi ảnh", ex.getMessage());
            }
        });

        Button nutXoaAnh = new Button("Dùng chữ viết tắt");
        nutXoaAnh.getStyleClass().add("neutral-btn");
        nutXoaAnh.setOnAction(e -> {
            duLieuAvatarDangChon = null;
            capNhatXemTruocAvatar();
        });

        HBox hangNutAnh = new HBox(8, nutDoiAnh, nutXoaAnh);
        hangNutAnh.setAlignment(Pos.CENTER);
        phanAvatar.getChildren().addAll(khungAvatar, tenTaiKhoan, hangNutAnh);

        // Các trường thông tin
        Label nhanTen = taoNhan("Tên hiển thị");
        oTenHienThi.setText(nguoiDungHienTai.layTenHienThi());
        oTenHienThi.setPromptText("Nhập tên hiển thị...");
        oTenHienThi.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #CBD5E1; -fx-border-radius: 10px;"
                + "-fx-background-radius: 10px; -fx-padding: 8 12 8 12;");

        Label nhanTieuSu = taoNhan("Tiểu sử / Giới thiệu bản thân");
        oTieuSu.setText(nguoiDungHienTai.layTieuSu() != null ? nguoiDungHienTai.layTieuSu() : "");
        oTieuSu.setPromptText("Ví dụ: Đang làm đồ án Java Socket...");
        oTieuSu.setWrapText(true);
        oTieuSu.setPrefRowCount(3);
        oTieuSu.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #CBD5E1; -fx-border-radius: 10px;"
                + "-fx-background-radius: 10px;");

        Label nhanMatKhau = taoNhan("Mật khẩu mới (bỏ trống nếu giữ nguyên)");
        oMatKhauMoi.setPromptText("Nhập mật khẩu mới nếu muốn đổi...");
        oMatKhauMoi.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #CBD5E1; -fx-border-radius: 10px;"
                + "-fx-background-radius: 10px; -fx-padding: 8 12 8 12;");

        noiDung.getChildren().addAll(phanAvatar, nhanTen, oTenHienThi, nhanTieuSu, oTieuSu, nhanMatKhau, oMatKhauMoi);
        return noiDung;
    }

    private HBox taoThanhNutDuoi() {
        Button nutDong = new Button("Đóng");
        nutDong.getStyleClass().add("neutral-btn");
        nutDong.setOnAction(e -> close());

        Button nutLuu = new Button("Lưu thay đổi");
        nutLuu.getStyleClass().add("primary-btn");
        nutLuu.setStyle("-fx-padding: 8 18 8 18; -fx-font-size: 13px;");
        nutLuu.setOnAction(e -> luuThayDoi());

        HBox thanhDuoi = new HBox(10, nutDong, nutLuu);
        thanhDuoi.setAlignment(Pos.CENTER_RIGHT);
        thanhDuoi.setPadding(new Insets(12, 24, 14, 24));
        thanhDuoi.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #E2E8F0 transparent transparent transparent;");
        return thanhDuoi;
    }

    private void capNhatXemTruocAvatar() {
        if (duLieuAvatarDangChon != null && duLieuAvatarDangChon.length > 0) {
            khungAvatar.getChildren().setAll(GiaoDienChung.taoAvatarAnhBoGoc(duLieuAvatarDangChon, 68, true));
        } else {
            khungAvatar.getChildren().setAll(GiaoDienChung.taoAvatarVuongBoGoc(
                    nguoiDungHienTai.layHaiChuCaiDau(),
                    GiaoDienChung.layMauAvatarHex(nguoiDungHienTai.layMaNguoiDung()),
                    68, true
            ));
        }
    }

    private Label taoNhan(String chu) {
        Label nhan = new Label(chu);
        nhan.setStyle("-fx-font-weight: bold; -fx-font-size: 12.5px; -fx-text-fill: #0F172A;");
        return nhan;
    }

    private void luuThayDoi() {
        String tenMoi = oTenHienThi.getText() != null ? oTenHienThi.getText().trim() : "";
        String tieuSuMoi = oTieuSu.getText() != null ? oTieuSu.getText().trim() : "";
        String matKhauMoi = oMatKhauMoi.getText() != null ? oMatKhauMoi.getText().trim() : "";

        if (tenMoi.isEmpty()) {
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.WARNING, "Thiếu thông tin",
                    "Tên hiển thị không được để trống!");
            oTenHienThi.requestFocus();
            return;
        }

        try {
            dichVuTaiKhoan.capNhatHoSo(tenMoi, tieuSuMoi, duLieuAvatarDangChon, matKhauMoi.isEmpty() ? null : matKhauMoi);
            close();
        } catch (IOException e) {
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.ERROR, "Lỗi",
                    "Không thể cập nhật hồ sơ: " + e.getMessage());
        }
    }
}
