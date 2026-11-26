package com.zalochat.client.service;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.ByteArrayInputStream;
import java.io.File;

/**
 * Dịch vụ chọn hình ảnh, tạo ảnh thu nhỏ (thumbnail) JavaFX và mở cửa sổ xem ảnh kích thước đầy đủ.
 */
public class DichVuHinhAnh {

    /**
     * Mở bộ lọc chỉ chọn tệp hình ảnh (PNG, JPG, JPEG, GIF).
     */
    public static File chonHinhAnh(Window cuaSoCha) {
        FileChooser boChon = new FileChooser();
        boChon.setTitle("Chọn hình ảnh để gửi");
        boChon.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Hình ảnh (PNG, JPG, JPEG, GIF)", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        return DichVuTepTin.kiemTraTepHopLe(cuaSoCha, boChon.showOpenDialog(cuaSoCha));
    }

    /**
     * Tạo đối tượng Image JavaFX thu nhỏ giữ đúng tỉ lệ gốc với chiều rộng tối đa cho trước.
     */
    public static Image taoAnhThuNho(byte[] duLieuAnh, double chieuRongToiDa) {
        if (duLieuAnh == null || duLieuAnh.length == 0) {
            return null;
        }
        Image anhGoc = new Image(new ByteArrayInputStream(duLieuAnh));
        if (anhGoc.isError() || anhGoc.getWidth() <= 0) {
            return null;
        }
        if (anhGoc.getWidth() <= chieuRongToiDa && anhGoc.getHeight() <= 280) {
            return anhGoc;
        }
        double tiLe = Math.min(chieuRongToiDa / anhGoc.getWidth(), 280.0 / anhGoc.getHeight());
        double rongMoi = Math.max(1, Math.round(anhGoc.getWidth() * tiLe));
        double caoMoi = Math.max(1, Math.round(anhGoc.getHeight() * tiLe));
        return new Image(new ByteArrayInputStream(duLieuAnh), rongMoi, caoMoi, true, true);
    }

    /**
     * Mở cửa sổ xem ảnh kích thước đầy đủ kèm nút Lưu ảnh về máy.
     */
    public static void moXemAnhDayDu(Window cuaSoCha, String tenTep, byte[] duLieuAnh) {
        if (duLieuAnh == null || duLieuAnh.length == 0) {
            return;
        }
        Image anhGoc = new Image(new ByteArrayInputStream(duLieuAnh));
        if (anhGoc.isError()) {
            Alert loi = new Alert(Alert.AlertType.ERROR);
            if (cuaSoCha != null) {
                loi.initOwner(cuaSoCha);
            }
            loi.setTitle("Lỗi");
            loi.setHeaderText(null);
            loi.setContentText("Không thể đọc dữ liệu hình ảnh!");
            loi.showAndWait();
            return;
        }

        Stage cuaSoXem = new Stage();
        if (cuaSoCha != null) {
            cuaSoXem.initOwner(cuaSoCha);
            cuaSoXem.initModality(Modality.WINDOW_MODAL);
        }
        cuaSoXem.setTitle("Xem ảnh - " + (tenTep != null ? tenTep : "Hình ảnh"));

        ImageView khungAnh = new ImageView(anhGoc);
        khungAnh.setPreserveRatio(true);

        ScrollPane khungCuon = new ScrollPane(khungAnh);
        khungCuon.setFitToWidth(true);
        khungCuon.setFitToHeight(true);
        khungCuon.setStyle("-fx-background: #0F172A; -fx-background-color: #0F172A;");

        Label thongTin = new Label((int) anhGoc.getWidth() + " x " + (int) anhGoc.getHeight() + " px ("
                + DichVuTepTin.dinhDangKichThuocTep(duLieuAnh.length) + ")");
        thongTin.setStyle("-fx-text-fill: #475569;");

        Button nutLuu = new Button("Lưu ảnh về máy");
        nutLuu.setStyle("-fx-background-color: #0B6DF7; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 7 14 7 14; -fx-cursor: hand;");
        nutLuu.setOnAction(e -> DichVuTepTin.luuTepVeMay(cuaSoXem, tenTep != null ? tenTep : "anh.png", duLieuAnh));

        Button nutDong = new Button("Đóng");
        nutDong.setStyle("-fx-background-color: #E2E8F0; -fx-text-fill: #0F172A; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 7 14 7 14; -fx-cursor: hand;");
        nutDong.setOnAction(e -> cuaSoXem.close());

        HBox thanhDuoi = new HBox(10, thongTin, nutLuu, nutDong);
        thanhDuoi.setAlignment(Pos.CENTER_RIGHT);
        thanhDuoi.setPadding(new Insets(10, 14, 10, 14));
        thanhDuoi.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0 transparent transparent transparent;");

        BorderPane goc = new BorderPane();
        goc.setCenter(khungCuon);
        goc.setBottom(thanhDuoi);

        double rongToiDa = Screen.getPrimary().getVisualBounds().getWidth() * 0.85;
        double caoToiDa = Screen.getPrimary().getVisualBounds().getHeight() * 0.82;
        double rong = Math.min(rongToiDa, Math.max(460, anhGoc.getWidth() + 30));
        double cao = Math.min(caoToiDa, Math.max(360, anhGoc.getHeight() + 80));

        cuaSoXem.setScene(new Scene(goc, rong, cao));
        cuaSoXem.show();
    }
}
