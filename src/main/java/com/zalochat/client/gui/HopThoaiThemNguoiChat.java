package com.zalochat.client.gui;

import com.zalochat.model.NguoiDung;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.List;

/**
 * Hộp thoại cho phép tìm và chọn một người dùng mới để bắt đầu cuộc trò chuyện 1-1.
 */
public class HopThoaiThemNguoiChat extends Stage {
    private final List<NguoiDung> tatCaNguoiDung;
    private final NguoiDung nguoiDungHienTai;
    private final ObservableList<NguoiDung> duLieuHienThi = FXCollections.observableArrayList();
    private final ListView<NguoiDung> danhSachUI = new ListView<>(duLieuHienThi);
    private final TextField oTimKiem = new TextField();
    private NguoiDung nguoiDuocChon;

    public HopThoaiThemNguoiChat(Window cuaSoCha, NguoiDung nguoiDungHienTai, List<NguoiDung> tatCaNguoiDung) {
        this.nguoiDungHienTai = nguoiDungHienTai;
        this.tatCaNguoiDung = tatCaNguoiDung;

        if (cuaSoCha != null) {
            initOwner(cuaSoCha);
        }
        initModality(Modality.APPLICATION_MODAL);
        setTitle("Thêm người mới để nhắn tin");
        setResizable(false);

        VBox phanTren = new VBox(8);
        phanTren.setPadding(new Insets(16, 18, 10, 18));
        phanTren.setStyle("-fx-background-color: #FFFFFF;");

        Label tieuDe = new Label("Chọn người bạn muốn bắt đầu trò chuyện");
        tieuDe.setStyle("-fx-font-weight: bold; -fx-font-size: 13.5px; -fx-text-fill: #0F172A;");

        oTimKiem.setPromptText("Tìm theo tên hiển thị hoặc @tên_đăng_nhập...");
        oTimKiem.getStyleClass().add("search-field");
        oTimKiem.textProperty().addListener((obs, cu, moi) -> locDanhSach());

        HBox hopTim = new HBox(6, GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_TIM_KIEM, "#94A3B8", 16), oTimKiem);
        hopTim.setAlignment(Pos.CENTER_LEFT);
        hopTim.getStyleClass().add("search-box");
        HBox.setHgrow(oTimKiem, Priority.ALWAYS);

        phanTren.getChildren().addAll(tieuDe, hopTim);

        danhSachUI.getStyleClass().add("conversation-list");
        danhSachUI.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(NguoiDung nd, boolean empty) {
                super.updateItem(nd, empty);
                if (empty || nd == null) {
                    setGraphic(null);
                    return;
                }
                HBox hang = new HBox(10);
                hang.setAlignment(Pos.CENTER_LEFT);
                hang.getStyleClass().add(isSelected() ? "conversation-cell-card-selected" : "conversation-cell-card");

                StackPane avatar = GiaoDienChung.taoAvatarNguoiDung(nd, 38, nd.dangOnline());
                Label ten = new Label(nd.layTenHienThi() + " (@" + nd.layTenDangNhap() + ")");
                ten.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #0F172A;");
                String tieuSu = nd.layTieuSu() != null && !nd.layTieuSu().isEmpty()
                        ? nd.layTieuSu()
                        : (nd.dangOnline() ? "Đang hoạt động" : "Ngoại tuyến");
                Label phu = new Label(tieuSu);
                phu.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #64748B;");
                VBox cum = new VBox(2, ten, phu);
                HBox.setHgrow(cum, Priority.ALWAYS);

                hang.getChildren().addAll(avatar, cum);
                setGraphic(hang);
            }
        });

        danhSachUI.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && danhSachUI.getSelectionModel().getSelectedItem() != null) {
                nguoiDuocChon = danhSachUI.getSelectionModel().getSelectedItem();
                close();
            }
        });

        Button nutHuy = new Button("Hủy");
        nutHuy.getStyleClass().add("neutral-btn");
        nutHuy.setOnAction(e -> {
            nguoiDuocChon = null;
            close();
        });

        Button nutNhanTin = new Button("Bắt đầu nhắn tin");
        nutNhanTin.getStyleClass().add("primary-btn");
        nutNhanTin.setStyle("-fx-padding: 8 16 8 16; -fx-font-size: 13px;");
        nutNhanTin.setOnAction(e -> {
            NguoiDung chon = danhSachUI.getSelectionModel().getSelectedItem();
            if (chon != null) {
                nguoiDuocChon = chon;
                close();
            }
        });

        HBox phanDuoi = new HBox(10, nutHuy, nutNhanTin);
        phanDuoi.setAlignment(Pos.CENTER_RIGHT);
        phanDuoi.setPadding(new Insets(12, 18, 14, 18));
        phanDuoi.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #E2E8F0 transparent transparent transparent;");

        BorderPane goc = new BorderPane();
        goc.setTop(phanTren);
        goc.setCenter(danhSachUI);
        goc.setBottom(phanDuoi);
        goc.setStyle("-fx-background-color: #FFFFFF;");

        locDanhSach();
        Scene scene = new Scene(goc, 430, 460);
        GiaoDienChung.apDungCss(scene);
        setScene(scene);
    }

    private void locDanhSach() {
        String tuKhoa = oTimKiem.getText() != null ? oTimKiem.getText().trim().toLowerCase() : "";
        duLieuHienThi.clear();
        for (NguoiDung nd : tatCaNguoiDung) {
            if (nd.layMaNguoiDung() == nguoiDungHienTai.layMaNguoiDung()) {
                continue;
            }
            if (!tuKhoa.isEmpty()
                    && !nd.layTenHienThi().toLowerCase().contains(tuKhoa)
                    && !nd.layTenDangNhap().toLowerCase().contains(tuKhoa)) {
                continue;
            }
            duLieuHienThi.add(nd);
        }
        if (!duLieuHienThi.isEmpty()) {
            danhSachUI.getSelectionModel().select(0);
        }
    }

    /**
     * Hiển thị hộp thoại và trả về người dùng vừa chọn (hoặc null nếu hủy).
     */
    public NguoiDung hienThiVaLayKetQua() {
        showAndWait();
        return nguoiDuocChon;
    }
}
