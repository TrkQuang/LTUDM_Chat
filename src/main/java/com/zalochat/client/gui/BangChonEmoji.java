package com.zalochat.client.gui;

import com.zalochat.client.service.DichVuEmoji;
import com.zalochat.client.service.DichVuEmoji.ThongTinEmoji;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;

import java.util.List;
import java.util.function.Consumer;

/**
 * Popup bảng chọn nhanh 40 biểu tượng cảm xúc (Emoji Twemoji đa sắc màu) trong JavaFX.
 */
public class BangChonEmoji extends Popup {

    public BangChonEmoji(Consumer<String> khiChonEmoji) {
        setAutoHide(true);

        Label tieuDe = new Label("Biểu tượng cảm xúc");
        tieuDe.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12px;"
                + "-fx-font-weight: bold; -fx-text-fill: #64748B;");

        GridPane luoi = new GridPane();
        luoi.setHgap(4);
        luoi.setVgap(4);

        String styleThuong = "-fx-background-color: transparent; -fx-background-radius: 9px; -fx-cursor: hand; -fx-padding: 0;";
        String styleHover = "-fx-background-color: #EDF4FF; -fx-background-radius: 9px; -fx-cursor: hand; -fx-padding: 0;";

        List<ThongTinEmoji> dsEmoji = DichVuEmoji.layDanhSachThongTinEmoji();
        for (int i = 0; i < dsEmoji.size(); i++) {
            ThongTinEmoji tt = dsEmoji.get(i);
            Button nut = new Button();
            nut.setPrefSize(40, 38);

            ImageView icon = DichVuEmoji.taoIconEmoji(tt.layKyTu(), 24);
            if (icon != null) {
                nut.setGraphic(icon);
            } else {
                nut.setText(tt.layKyTu());
            }

            nut.setTooltip(new Tooltip(tt.layTenTiengViet()));
            nut.setStyle(styleThuong);
            nut.setOnMouseEntered(e -> nut.setStyle(styleHover));
            nut.setOnMouseExited(e -> nut.setStyle(styleThuong));
            nut.setOnAction(e -> {
                if (khiChonEmoji != null) {
                    khiChonEmoji.accept(tt.layKyTu());
                }
                hide();
            });
            luoi.add(nut, i % 8, i / 8);
        }

        VBox hopBang = new VBox(8, tieuDe, luoi);
        hopBang.setPadding(new Insets(12));
        hopBang.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 14px;"
                + "-fx-border-color: #E2E8F0; -fx-border-radius: 14px;"
                + "-fx-effect: dropshadow(gaussian, rgba(15,23,42,0.14), 14, 0, 0, 4);");

        getContent().add(hopBang);
    }

    /**
     * Hiển thị popup ngay phía trên nút Emoji.
     */
    public void hienThiPhiaTren(Node nutNeo) {
        if (nutNeo == null || nutNeo.getScene() == null || nutNeo.getScene().getWindow() == null) {
            return;
        }
        var toaDoManHinh = nutNeo.localToScreen(0, 0);
        if (toaDoManHinh != null) {
            show(nutNeo.getScene().getWindow(), toaDoManHinh.getX() - 315, toaDoManHinh.getY() - 265);
        }
    }

    /**
     * Trả về tổng số emoji hiển thị trong bảng chọn.
     */
    public int laySoLuongEmoji() {
        return DichVuEmoji.layDanhSachEmoji().length;
    }
}
