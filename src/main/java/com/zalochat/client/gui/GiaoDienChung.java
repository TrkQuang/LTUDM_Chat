package com.zalochat.client.gui;

import com.zalochat.model.NguoiDung;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.stage.Window;

import java.io.ByteArrayInputStream;
import java.net.URL;

/**
 * Tiện ích giao diện JavaFX dùng chung: CSS, bảng màu, logo Z, avatar ảnh/chữ cái và SVG icon sắc nét.
 */
public class GiaoDienChung {
    public static final String MAU_XANH_CHU_DAO = "#0B6DF7";
    public static final String MAU_XANH_NHAT = "#EDF4FF";
    public static final String MAU_CHU_CHINH = "#0F172A";
    public static final String MAU_CHU_PHU = "#64748B";

    private static final String[] BANG_MAU_AVATAR = {
            "#7C3AED", "#10B981", "#F59E0B", "#EC4899", "#0B6DF7", "#06B6D4"
    };

    // Các đường dẫn SVG vector chuẩn 24x24
    public static final String SVG_TIN_NHAN = "M20 2H4c-1.1 0-2 .9-2 2v18l4-4h14c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2z";
    public static final String SVG_DANH_BA = "M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5s-3 1.34-3 3 1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z";
    public static final String SVG_NHOM = SVG_DANH_BA;
    public static final String SVG_CAI_DAT = "M19.14 12.94c.04-.31.06-.63.06-.94s-.02-.63-.06-.94l2.03-1.58a.49.49 0 0 0 .12-.61l-1.92-3.32a.488.488 0 0 0-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94l-.36-2.54a.484.484 0 0 0-.48-.41h-3.84c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96c-.22-.08-.47 0-.59.22L2.74 8.87c-.12.21-.08.47.12.61l2.03 1.58c-.05.31-.07.63-.07.94s.02.63.07.94l-2.03 1.58a.49.49 0 0 0-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32c.12-.22.07-.47-.12-.61l-2.01-1.58zM12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z";
    public static final String SVG_CONG = "M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z";
    public static final String SVG_TIM_KIEM = "M15.5 14h-.79l-.28-.27A6.47 6.47 0 0 0 16 9.5 6.5 6.5 0 1 0 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z";
    public static final String SVG_DANG_XUAT = "M17 7l-1.41 1.41L18.17 11H8v2h10.17l-2.58 2.58L17 17l5-5zM4 5h8V3H4c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h8v-2H4V5z";
    public static final String SVG_LAM_MOI = "M17.65 6.35A7.95 7.95 0 0 0 12 4c-4.42 0-7.99 3.58-7.99 8s3.57 8 7.99 8c3.73 0 6.84-2.55 7.73-6h-2.08A5.99 5.99 0 0 1 12 18c-3.31 0-6-2.69-6-6s2.69-6 6-6c1.66 0 3.14.69 4.22 1.78L13 11h7V4l-2.35 2.35z";
    public static final String SVG_THONG_TIN = "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z";
    public static final String SVG_ANH = "M21 19V5c0-1.1-.9-2-2-2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2zM8.5 13.5l2.5 3.01L14.5 12l4.5 6H5l3.5-4.5z";
    public static final String SVG_TEP = "M14 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V8l-6-6zm2 16H8v-2h8v2zm0-4H8v-2h8v2zm-3-5V3.5L18.5 9H13z";
    public static final String SVG_VIDEO = "M17 10.5V7c0-.55-.45-1-1-1H4c-.55 0-1 .45-1 1v10c0 .55.45 1 1 1h12c.55 0 1-.45 1-1v-3.5l4 4v-11l-4 4z";
    public static final String SVG_MICRO = "M12 14c1.66 0 3-1.34 3-3V5c0-1.66-1.34-3-3-3S9 3.34 9 5v6c0 1.66 1.34 3 3 3zm5.3-3c0 3-2.54 5.1-5.3 5.1S6.7 14 6.7 11H5c0 3.41 2.72 6.23 6 6.72V21h2v-3.28c3.28-.48 6-3.3 6-6.72h-1.7z";
    public static final String SVG_AM_THANH = "M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02zM14 3.23v2.06c2.89.86 5 3.54 5 6.71s-2.11 5.85-5 6.71v2.06c4.01-.91 7-4.49 7-8.77s-2.99-7.86-7-8.77z";
    public static final String SVG_EMOJI = "M11.99 2C6.47 2 2 6.48 2 12s4.47 10 9.99 10C17.52 22 22 17.52 22 12S17.52 2 11.99 2zM12 20c-4.42 0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8zm3.5-9c.83 0 1.5-.67 1.5-1.5S16.33 8 15.5 8 14 8.67 14 9.5s.67 1.5 1.5 1.5zm-7 0c.83 0 1.5-.67 1.5-1.5S9.33 8 8.5 8 7 8.67 7 9.5 7.67 11 8.5 11zm3.5 6.5c2.33 0 4.31-1.46 5.11-3.5H6.89c.8 2.04 2.78 3.5 5.11 3.5z";
    public static final String SVG_GUI = "M2.01 21L23 12 2.01 3 2 10l15 2-15 2z";
    public static final String SVG_PHAT = "M8 5v14l11-7z";
    public static final String SVG_DUNG = "M6 6h12v12H6z";
    public static final String SVG_NGUOI_DUNG = "M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z";
    public static final String SVG_KHOA = "M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1s3.1 1.39 3.1 3.1v2z";
    public static final String SVG_MAT = "M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z";
    public static final String SVG_LOA = "M18 11v2h4v-2h-4zm-2 6.61c.96.71 2.21 1.65 3.2 2.39.4-.53.8-1.07 1.2-1.6-.99-.74-2.24-1.68-3.2-2.4-.4.54-.8 1.08-1.2 1.61zM20.4 5.6c-.4-.53-.8-1.07-1.2-1.6-.99.74-2.24 1.68-3.2 2.4.4.53.8 1.07 1.2 1.6.96-.72 2.21-1.65 3.2-2.4zM4 9c-1.1 0-2 .9-2 2v2c0 1.1.9 2 2 2h1v4h2v-4h1l5 3V6L8 9H4zm11.5 3c0-1.33-.58-2.53-1.5-3.35v6.69c.92-.81 1.5-2.01 1.5-3.34z";
    public static final String SVG_XOA = "M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z";
    public static final String SVG_CHAN = "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zM4 12c0-4.42 3.58-8 8-8 1.85 0 3.55.63 4.9 1.69L5.69 16.9C4.63 15.55 4 13.85 4 12zm8 8c-1.85 0-3.55-.63-4.9-1.69L18.31 7.1C19.37 8.45 20 10.15 20 12c0 4.42-3.58 8-8 8z";
    public static final String SVG_DONG = "M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z";

    /**
     * Nạp stylesheet zalochat.css cho Scene JavaFX.
     */
    public static void apDungCss(Scene scene) {
        URL url = GiaoDienChung.class.getResource("/style/zalochat.css");
        if (url != null) {
            scene.getStylesheets().add(url.toExternalForm());
        }
    }

    public static String layMauAvatarHex(int maDoiTuong) {
        return BANG_MAU_AVATAR[Math.abs(maDoiTuong) % BANG_MAU_AVATAR.length];
    }

    public static String layHaiChuCaiDau(String ten) {
        if (ten == null || ten.trim().isEmpty()) {
            return "?";
        }
        String[] cacTu = ten.trim().split("\\s+");
        if (cacTu.length == 1) {
            String tu = cacTu[0].toUpperCase();
            return tu.length() >= 2 ? tu.substring(0, 2) : tu;
        }
        return (cacTu[cacTu.length - 2].substring(0, 1) + cacTu[cacTu.length - 1].substring(0, 1)).toUpperCase();
    }

    public static StackPane taoLogoZ(double kichThuoc) {
        StackPane logo = new StackPane();
        logo.setMinSize(kichThuoc, kichThuoc);
        logo.setPrefSize(kichThuoc, kichThuoc);
        logo.setMaxSize(kichThuoc, kichThuoc);
        double boGoc = Math.round(kichThuoc * 0.28);
        logo.setStyle("-fx-background-color: linear-gradient(to bottom right, #257BFF, #0952C5);"
                + "-fx-background-radius: " + boGoc + "px;");

        Label chuZ = new Label("Z");
        chuZ.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: " + Math.round(kichThuoc * 0.52) + "px;");
        logo.getChildren().add(chuZ);
        return logo;
    }

    /**
     * Tạo avatar cho một NguoiDung: ưu tiên ảnh thật nếu người dùng đã đổi avatar, nếu không sẽ vẽ 2 chữ cái đầu.
     */
    public static StackPane taoAvatarNguoiDung(NguoiDung nd, double kichThuoc, Boolean dangOnline) {
        if (nd != null && nd.layDuLieuAvatar() != null && nd.layDuLieuAvatar().length > 0) {
            return taoAvatarAnhBoGoc(nd.layDuLieuAvatar(), kichThuoc, dangOnline);
        }
        String haiChuCai = nd != null ? nd.layHaiChuCaiDau() : "?";
        String mau = nd != null ? layMauAvatarHex(nd.layMaNguoiDung()) : MAU_XANH_CHU_DAO;
        return taoAvatarVuongBoGoc(haiChuCai, mau, kichThuoc, dangOnline);
    }

    /**
     * Tạo avatar từ mảng byte ảnh thật được bo góc và gắn chấm Online/Offline nếu cần.
     */
    public static StackPane taoAvatarAnhBoGoc(byte[] duLieuAnh, double kichThuoc, Boolean dangOnline) {
        Image anh = new Image(new ByteArrayInputStream(duLieuAnh), kichThuoc, kichThuoc, false, true);
        if (anh.isError()) {
            return taoAvatarVuongBoGoc("?", MAU_XANH_CHU_DAO, kichThuoc, dangOnline);
        }
        StackPane khung = new StackPane();
        khung.setMinSize(kichThuoc, kichThuoc);
        khung.setPrefSize(kichThuoc, kichThuoc);
        khung.setMaxSize(kichThuoc, kichThuoc);

        double boGoc = Math.round(kichThuoc * 0.30);
        ImageView xemAnh = new ImageView(anh);
        xemAnh.setFitWidth(kichThuoc);
        xemAnh.setFitHeight(kichThuoc);
        Rectangle matNa = new Rectangle(kichThuoc, kichThuoc);
        matNa.setArcWidth(boGoc * 2);
        matNa.setArcHeight(boGoc * 2);
        xemAnh.setClip(matNa);
        khung.getChildren().add(xemAnh);

        if (dangOnline != null) {
            themChamTrangThai(khung, kichThuoc, dangOnline);
        }
        return khung;
    }

    /**
     * Tạo avatar vuông bo góc 2 chữ cái, có thể kèm chấm xanh/xám trạng thái Online/Offline.
     */
    public static StackPane taoAvatarVuongBoGoc(String haiChuCai, String mauHex, double kichThuoc, Boolean dangOnline) {
        StackPane khung = new StackPane();
        khung.setMinSize(kichThuoc, kichThuoc);
        khung.setPrefSize(kichThuoc, kichThuoc);
        khung.setMaxSize(kichThuoc, kichThuoc);
        double boGoc = Math.round(kichThuoc * 0.30);
        khung.setStyle("-fx-background-color: " + mauHex + "; -fx-background-radius: " + boGoc + "px;");

        Label chu = new Label(haiChuCai != null && !haiChuCai.isEmpty() ? haiChuCai : "?");
        chu.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: " + Math.round(kichThuoc * 0.34) + "px;");
        khung.getChildren().add(chu);

        if (dangOnline != null) {
            themChamTrangThai(khung, kichThuoc, dangOnline);
        }
        return khung;
    }

    /**
     * Tạo avatar cho kênh thông báo chính thức "Thông báo ZaloChat".
     */
    public static StackPane taoAvatarKenhThongBao(double kichThuoc) {
        StackPane khung = new StackPane();
        khung.setMinSize(kichThuoc, kichThuoc);
        khung.setPrefSize(kichThuoc, kichThuoc);
        khung.setMaxSize(kichThuoc, kichThuoc);
        double boGoc = Math.round(kichThuoc * 0.30);
        khung.setStyle("-fx-background-color: linear-gradient(to bottom right, #0B6DF7, #2563EB);"
                + "-fx-background-radius: " + boGoc + "px;");
        khung.getChildren().add(taoIconSvg(SVG_LOA, "#FFFFFF", kichThuoc * 0.52));
        return khung;
    }

    private static void themChamTrangThai(StackPane khung, double kichThuoc, boolean dangOnline) {
        Circle cham = new Circle(Math.max(4.5, kichThuoc * 0.14));
        cham.setFill(Color.web(dangOnline ? "#22C55E" : "#94A3B8"));
        cham.setStroke(Color.WHITE);
        cham.setStrokeWidth(2.0);
        StackPane.setAlignment(cham, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(cham, new Insets(0, -2, -2, 0));
        khung.getChildren().add(cham);
    }

    public static StackPane taoIconSvg(String duongDanSvg, String mauHex, double kichThuoc) {
        SVGPath svg = new SVGPath();
        svg.setContent(duongDanSvg);
        svg.setFill(Color.web(mauHex));

        double tiLe = kichThuoc / 24.0;
        svg.setScaleX(tiLe);
        svg.setScaleY(tiLe);

        StackPane hop = new StackPane(svg);
        hop.setMinSize(kichThuoc, kichThuoc);
        hop.setPrefSize(kichThuoc, kichThuoc);
        hop.setMaxSize(kichThuoc, kichThuoc);
        return hop;
    }

    public static void hienThiThongBao(Window cuaSoCha, Alert.AlertType loai, String tieuDe, String noiDung) {
        Alert alert = new Alert(loai);
        if (cuaSoCha != null) {
            alert.initOwner(cuaSoCha);
        }
        alert.setTitle(tieuDe);
        alert.setHeaderText(null);
        alert.setContentText(noiDung);
        alert.showAndWait();
    }
}
