package com.zalochat.client.gui;

import com.zalochat.model.NguoiDung;
import com.zalochat.model.NhomChat;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.ArrayList;
import java.util.List;

/**
 * Hộp thoại JavaFX cho phép đặt tên nhóm và tích chọn thành viên để tạo nhóm chat mới.
 */
public class HopThoaiTaoNhom extends Stage {
    private final TextField oTenNhom = new TextField();
    private final List<CheckBox> danhSachHopChon = new ArrayList<>();
    private final List<Integer> danhSachMaNguoiDung = new ArrayList<>();
    private final NguoiDung nguoiDungHienTai;
    private NhomChat nhomKetQua;

    public HopThoaiTaoNhom(Window cuaSoCha, NguoiDung nguoiDungHienTai, List<NguoiDung> tatCaNguoiDung) {
        this.nguoiDungHienTai = nguoiDungHienTai;
        if (cuaSoCha != null) {
            initOwner(cuaSoCha);
        }
        initModality(Modality.APPLICATION_MODAL);
        setTitle("Tạo nhóm trò chuyện mới");
        setResizable(false);

        VBox phanTren = new VBox(8);
        phanTren.setPadding(new Insets(18, 20, 8, 20));
        phanTren.setStyle("-fx-background-color: #FFFFFF;");

        Label nhanTenNhom = new Label("Tên nhóm trò chuyện");
        nhanTenNhom.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #0F172A;");

        oTenNhom.setPromptText("Ví dụ: Nhóm Dự Án Java...");
        oTenNhom.setPrefHeight(40);
        oTenNhom.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #CBD5E1; -fx-border-radius: 10px;"
                + "-fx-background-radius: 10px; -fx-padding: 0 12 0 12; -fx-font-size: 13.5px;");
        phanTren.getChildren().addAll(nhanTenNhom, oTenNhom);

        VBox khungDanhSach = new VBox(8);
        khungDanhSach.setPadding(new Insets(8, 20, 12, 20));
        khungDanhSach.setStyle("-fx-background-color: #FFFFFF;");

        Label nhanThanhVien = new Label("Chọn thành viên tham gia");
        nhanThanhVien.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #0F172A;");

        VBox danhSachCheckBox = new VBox(6);
        danhSachCheckBox.setPadding(new Insets(8));
        danhSachCheckBox.setStyle("-fx-background-color: #FFFFFF;");

        for (NguoiDung nd : tatCaNguoiDung) {
            if (nd.layMaNguoiDung() == nguoiDungHienTai.layMaNguoiDung()) {
                continue;
            }
            String trangThai = nd.dangOnline() ? " • Đang hoạt động" : " • Ngoại tuyến";
            CheckBox hopChon = new CheckBox(nd.layTenHienThi() + " (@" + nd.layTenDangNhap() + ")" + trangThai);
            hopChon.setStyle("-fx-font-size: 13px; -fx-text-fill: #0F172A; -fx-padding: 5 4 5 4;");
            danhSachHopChon.add(hopChon);
            danhSachMaNguoiDung.add(nd.layMaNguoiDung());
            danhSachCheckBox.getChildren().add(hopChon);
        }

        ScrollPane cuon = new ScrollPane(danhSachCheckBox);
        cuon.setFitToWidth(true);
        cuon.setPrefHeight(230);
        cuon.setStyle("-fx-background: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-radius: 10px;");
        khungDanhSach.getChildren().addAll(nhanThanhVien, cuon);

        Button nutHuy = new Button("Hủy");
        nutHuy.getStyleClass().add("neutral-btn");
        nutHuy.setOnAction(e -> {
            nhomKetQua = null;
            close();
        });

        Button nutTao = new Button("Tạo nhóm");
        nutTao.getStyleClass().add("primary-btn");
        nutTao.setStyle("-fx-padding: 8 18 8 18; -fx-font-size: 13px;");
        nutTao.setOnAction(e -> xacNhanTaoNhom());

        HBox phanDuoi = new HBox(10, nutHuy, nutTao);
        phanDuoi.setAlignment(Pos.CENTER_RIGHT);
        phanDuoi.setPadding(new Insets(12, 20, 14, 20));
        phanDuoi.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #E2E8F0 transparent transparent transparent;");

        BorderPane goc = new BorderPane();
        goc.setTop(phanTren);
        goc.setCenter(khungDanhSach);
        goc.setBottom(phanDuoi);
        goc.setStyle("-fx-background-color: #FFFFFF;");

        Scene scene = new Scene(goc, 430, 440);
        GiaoDienChung.apDungCss(scene);
        setScene(scene);
    }

    /**
     * Kiểm tra dữ liệu hợp lệ và đóng gói đối tượng NhomChat kết quả.
     */
    private void xacNhanTaoNhom() {
        String tenNhom = oTenNhom.getText() != null ? oTenNhom.getText().trim() : "";
        if (tenNhom.isEmpty()) {
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.WARNING, "Thiếu thông tin", "Vui lòng nhập tên nhóm!");
            oTenNhom.requestFocus();
            return;
        }

        List<Integer> dsDaChon = new ArrayList<>();
        dsDaChon.add(nguoiDungHienTai.layMaNguoiDung());
        for (int i = 0; i < danhSachHopChon.size(); i++) {
            if (danhSachHopChon.get(i).isSelected()) {
                dsDaChon.add(danhSachMaNguoiDung.get(i));
            }
        }

        if (dsDaChon.size() < 2) {
            GiaoDienChung.hienThiThongBao(this, Alert.AlertType.WARNING, "Thiếu thành viên", "Vui lòng chọn ít nhất 1 thành viên khác!");
            return;
        }

        NhomChat nhom = new NhomChat();
        nhom.datTenNhom(tenNhom);
        nhom.datMaNguoiTao(nguoiDungHienTai.layMaNguoiDung());
        nhom.datDanhSachMaThanhVien(dsDaChon);
        this.nhomKetQua = nhom;
        close();
    }

    /**
     * Hiển thị cửa sổ tạo nhóm và chờ người dùng xác nhận.
     */
    public NhomChat hienThiVaLayKetQua() {
        showAndWait();
        return nhomKetQua;
    }
}
