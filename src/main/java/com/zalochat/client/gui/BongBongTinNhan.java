package com.zalochat.client.gui;

import com.zalochat.client.service.DichVuAmThanh;
import com.zalochat.client.service.DichVuEmoji;
import com.zalochat.client.service.DichVuHinhAnh;
import com.zalochat.client.service.DichVuTepTin;
import com.zalochat.client.service.DichVuVideo;
import com.zalochat.model.LoaiTinNhan;
import com.zalochat.model.TinNhan;
import com.zalochat.model.TrangThaiTinNhan;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.TextFlow;
import javafx.stage.Window;

/**
 * Bong bóng tin nhắn JavaFX hiện đại:
 * Tin mình căn phải nền xanh #0B6DF7 chữ trắng; tin người khác căn trái nền trắng có bóng đổ kèm avatar.
 * Sửa chuẩn font tiếng Việt ("Segoe UI" ưu tiên trước "Segoe UI Emoji").
 */
public class BongBongTinNhan extends HBox {
    private final TinNhan tinNhan;
    private final boolean laCuaMinh;
    private final DichVuAmThanh dichVuAmThanh;
    private final Label nhanChanThongTin;

    public BongBongTinNhan(TinNhan tinNhan, boolean laCuaMinh, DichVuAmThanh dichVuAmThanh) {
        this(tinNhan, laCuaMinh, dichVuAmThanh, null);
    }

    public BongBongTinNhan(TinNhan tinNhan, boolean laCuaMinh, DichVuAmThanh dichVuAmThanh, byte[] duLieuAvatarNguoiGui) {
        this.tinNhan = tinNhan;
        this.laCuaMinh = laCuaMinh;
        this.dichVuAmThanh = dichVuAmThanh;

        setSpacing(10);
        setPadding(new Insets(3, 14, 3, 14));
        setAlignment(laCuaMinh ? Pos.BOTTOM_RIGHT : Pos.BOTTOM_LEFT);

        if (!laCuaMinh) {
            StackPane avatar;
            if (tinNhan.layMaNguoiGui() == 0) {
                avatar = GiaoDienChung.taoAvatarKenhThongBao(34);
            } else if (duLieuAvatarNguoiGui != null && duLieuAvatarNguoiGui.length > 0) {
                avatar = GiaoDienChung.taoAvatarAnhBoGoc(duLieuAvatarNguoiGui, 34, null);
            } else {
                avatar = GiaoDienChung.taoAvatarVuongBoGoc(
                        GiaoDienChung.layHaiChuCaiDau(tinNhan.layTenNguoiGui()),
                        GiaoDienChung.layMauAvatarHex(tinNhan.layMaNguoiGui()),
                        34, null
                );
            }
            getChildren().add(avatar);
        }

        VBox cotBongVaThoiGian = new VBox(4);
        cotBongVaThoiGian.setAlignment(laCuaMinh ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        VBox bongBong = taoKhungBongBong();

        nhanChanThongTin = new Label(taoChuoiThoiGianVaTrangThai());
        capNhatMauChanThongTin(tinNhan.layTrangThai());

        cotBongVaThoiGian.getChildren().addAll(bongBong, nhanChanThongTin);
        getChildren().add(cotBongVaThoiGian);
    }

    private VBox taoKhungBongBong() {
        VBox bongBong = new VBox(5);
        bongBong.getStyleClass().add(laCuaMinh ? "bubble-mine" : "bubble-other");
        bongBong.setMaxWidth(420);

        String tenNguoiGui = tinNhan.layTenNguoiGui() != null ? tinNhan.layTenNguoiGui() : "Người dùng";
        Label nhanNguoiGui = new Label(tenNguoiGui);
        nhanNguoiGui.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: "
                + (laCuaMinh ? "#DBEAFE" : "#0B6DF7") + ";");
        bongBong.getChildren().add(nhanNguoiGui);

        bongBong.getChildren().add(taoPhanNoiDungTheoLoai());
        return bongBong;
    }

    private Node taoPhanNoiDungTheoLoai() {
        LoaiTinNhan loai = tinNhan.layLoaiTinNhan() != null ? tinNhan.layLoaiTinNhan() : LoaiTinNhan.VAN_BAN;
        return switch (loai) {
            case ANH -> taoKhungAnh();
            case TEP -> taoTheTep();
            case VIDEO -> taoTheVideo();
            case AM_THANH -> taoTheAmThanh();
            default -> taoKhungVanBan();
        };
    }

    private Node taoKhungVanBan() {
        String noiDung = tinNhan.layNoiDung() != null ? tinNhan.layNoiDung() : "";
        TextFlow khungChu = DichVuEmoji.taoNoiDungTinNhanCoEmoji(
                noiDung, laCuaMinh ? "#FFFFFF" : "#0F172A", 13.8
        );
        khungChu.setMaxWidth(380);
        return khungChu;
    }

    private Node taoKhungAnh() {
        VBox khung = new VBox(5);
        Image anhThuNho = DichVuHinhAnh.taoAnhThuNho(tinNhan.layDuLieuTep(), 250);
        if (anhThuNho != null) {
            ImageView xemAnh = new ImageView(anhThuNho);
            xemAnh.setPreserveRatio(true);
            xemAnh.setFitWidth(Math.min(250, anhThuNho.getWidth()));

            Rectangle boGocAnh = new Rectangle(xemAnh.getFitWidth(), anhThuNho.getHeight());
            boGocAnh.setArcWidth(16);
            boGocAnh.setArcHeight(16);
            xemAnh.setClip(boGocAnh);
            xemAnh.setStyle("-fx-cursor: hand;");

            xemAnh.setOnMouseClicked(e -> DichVuHinhAnh.moXemAnhDayDu(
                    layCuaSoCha(), tinNhan.layTenTep(), tinNhan.layDuLieuTep()
            ));

            Label chuThich = new Label((tinNhan.layTenTep() != null ? tinNhan.layTenTep() : "Hình ảnh")
                    + " • Bấm vào ảnh để xem rõ");
            chuThich.setStyle("-fx-font-size: 11px; -fx-font-style: italic; -fx-text-fill: "
                    + (laCuaMinh ? "#DBEAFE" : "#64748B") + ";");
            khung.getChildren().addAll(xemAnh, chuThich);
        } else {
            Label loi = new Label("[Không thể hiển thị ảnh: " + tinNhan.layTenTep() + "]");
            loi.setStyle("-fx-text-fill: " + (laCuaMinh ? "#FFFFFF" : "#0F172A") + ";");
            khung.getChildren().add(loi);
        }
        return khung;
    }

    private Node taoTheTep() {
        HBox the = new HBox(10);
        the.getStyleClass().add("media-card");
        the.setAlignment(Pos.CENTER_LEFT);
        the.setPrefWidth(295);

        StackPane iconTep = GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_TEP, GiaoDienChung.MAU_XANH_CHU_DAO, 24);

        VBox thongTin = new VBox(2);
        HBox.setHgrow(thongTin, Priority.ALWAYS);
        String tenTep = tinNhan.layTenTep() != null ? tinNhan.layTenTep() : "tep_dinh_kem";
        Label nhanTen = new Label(tenTep);
        nhanTen.setMaxWidth(160);
        nhanTen.setStyle("-fx-font-weight: bold; -fx-font-size: 12.5px; -fx-text-fill: #0F172A;");

        Label nhanDungLuong = new Label(DichVuTepTin.dinhDangKichThuocTep(tinNhan.layKichThuocTep()));
        nhanDungLuong.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");
        thongTin.getChildren().addAll(nhanTen, nhanDungLuong);

        Button nutTai = new Button("Tải xuống");
        nutTai.setStyle("-fx-background-color: #0B6DF7; -fx-text-fill: white; -fx-font-weight: bold;"
                + "-fx-font-size: 11.5px; -fx-background-radius: 8px; -fx-padding: 6 10 6 10; -fx-cursor: hand;");
        nutTai.setOnAction(e -> DichVuTepTin.luuTepVeMay(layCuaSoCha(), tenTep, tinNhan.layDuLieuTep()));

        the.getChildren().addAll(iconTep, thongTin, nutTai);
        return the;
    }

    private Node taoTheVideo() {
        VBox the = new VBox(7);
        the.setPrefWidth(275);

        StackPane khungXemTruoc = new StackPane();
        khungXemTruoc.getStyleClass().add("video-preview-box");
        khungXemTruoc.setPrefSize(275, 124);

        VBox cumGiua = new VBox(4);
        cumGiua.setAlignment(Pos.CENTER);
        StackPane nutPlay = GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_PHAT, "#FFFFFF", 36);
        Label chuVideo = new Label("VIDEO");
        chuVideo.setStyle("-fx-text-fill: #E2E8F0; -fx-font-weight: bold; -fx-font-size: 11px;");
        cumGiua.getChildren().addAll(nutPlay, chuVideo);
        khungXemTruoc.getChildren().add(cumGiua);

        String tenVideo = tinNhan.layTenTep() != null ? tinNhan.layTenTep() : "video.mp4";
        khungXemTruoc.setOnMouseClicked(e -> DichVuVideo.luuVaMoVideo(
                layCuaSoCha(), tinNhan.layMaTinNhan(), tenVideo, tinNhan.layDuLieuTep()
        ));

        Label nhanTen = new Label(tenVideo + " (" + DichVuTepTin.dinhDangKichThuocTep(tinNhan.layKichThuocTep()) + ")");
        nhanTen.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: "
                + (laCuaMinh ? "#FFFFFF" : "#0F172A") + ";");

        Button nutPhat = new Button("Phát Video", GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_PHAT,
                laCuaMinh ? GiaoDienChung.MAU_XANH_CHU_DAO : "#FFFFFF", 13));
        nutPhat.setStyle("-fx-background-color: " + (laCuaMinh ? "#FFFFFF" : "#0B6DF7")
                + "; -fx-text-fill: " + (laCuaMinh ? "#0B6DF7" : "#FFFFFF")
                + "; -fx-font-weight: bold; -fx-font-size: 11.5px; -fx-background-radius: 8px; -fx-padding: 6 12 6 12; -fx-cursor: hand;");
        nutPhat.setOnAction(e -> DichVuVideo.luuVaMoVideo(
                layCuaSoCha(), tinNhan.layMaTinNhan(), tenVideo, tinNhan.layDuLieuTep()
        ));

        Button nutTai = new Button("Tải về");
        nutTai.setStyle("-fx-background-color: #F1F5F9; -fx-text-fill: #0F172A; -fx-font-weight: bold;"
                + "-fx-font-size: 11.5px; -fx-background-radius: 8px; -fx-padding: 6 12 6 12; -fx-cursor: hand;");
        nutTai.setOnAction(e -> DichVuTepTin.luuTepVeMay(layCuaSoCha(), tenVideo, tinNhan.layDuLieuTep()));

        HBox hangNut = new HBox(8, nutPhat, nutTai);
        the.getChildren().addAll(khungXemTruoc, nhanTen, hangNut);
        return the;
    }

    private Node taoTheAmThanh() {
        HBox the = new HBox(10);
        the.getStyleClass().add("media-card");
        the.setAlignment(Pos.CENTER_LEFT);
        the.setPrefWidth(305);

        String stylePhat = "-fx-background-color: #0B6DF7; -fx-text-fill: white; -fx-font-weight: bold;"
                + "-fx-font-size: 11.5px; -fx-background-radius: 8px; -fx-padding: 6 11 6 11; -fx-cursor: hand;";
        String styleDung = "-fx-background-color: #EF4444; -fx-text-fill: white; -fx-font-weight: bold;"
                + "-fx-font-size: 11.5px; -fx-background-radius: 8px; -fx-padding: 6 11 6 11; -fx-cursor: hand;";

        Button nutPhatDung = new Button("Phát", GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_PHAT, "#FFFFFF", 13));
        nutPhatDung.setStyle(stylePhat);

        final boolean[] dangPhat = {false};
        nutPhatDung.setOnAction(e -> {
            if (dichVuAmThanh == null) {
                return;
            }
            if (dangPhat[0]) {
                dichVuAmThanh.dungPhatAmThanh();
                datNutVeTrangThaiPhat(nutPhatDung, dangPhat, stylePhat);
            } else {
                try {
                    dangPhat[0] = true;
                    nutPhatDung.setText("Dừng");
                    nutPhatDung.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_DUNG, "#FFFFFF", 12));
                    nutPhatDung.setStyle(styleDung);
                    dichVuAmThanh.phatAmThanh(tinNhan.layDuLieuTep(), () -> datNutVeTrangThaiPhat(nutPhatDung, dangPhat, stylePhat));
                } catch (Exception ex) {
                    datNutVeTrangThaiPhat(nutPhatDung, dangPhat, stylePhat);
                    GiaoDienChung.hienThiThongBao(layCuaSoCha(), Alert.AlertType.ERROR,
                            "Lỗi âm thanh", "Không thể phát âm thanh: " + ex.getMessage());
                }
            }
        });

        VBox thongTin = new VBox(2);
        HBox.setHgrow(thongTin, Priority.ALWAYS);
        String tenTep = tinNhan.layTenTep() != null ? tinNhan.layTenTep() : "Tin_nhan_thoai.wav";
        Label nhanTen = new Label(tenTep);
        nhanTen.setMaxWidth(150);
        nhanTen.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #0F172A;");

        String thoiLuong = DichVuAmThanh.dinhDangThoiLuong(tinNhan.layThoiLuongGiay());
        Label nhanThoiLuong = new Label("Thời lượng: " + thoiLuong + " • "
                + DichVuTepTin.dinhDangKichThuocTep(tinNhan.layKichThuocTep()));
        nhanThoiLuong.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");
        thongTin.getChildren().addAll(nhanTen, nhanThoiLuong);

        Button nutTai = new Button("Lưu");
        nutTai.setStyle("-fx-background-color: #E2E8F0; -fx-text-fill: #0F172A; -fx-font-weight: bold;"
                + "-fx-font-size: 11px; -fx-background-radius: 8px; -fx-padding: 5 9 5 9; -fx-cursor: hand;");
        nutTai.setOnAction(e -> DichVuTepTin.luuTepVeMay(layCuaSoCha(), tenTep, tinNhan.layDuLieuTep()));

        the.getChildren().addAll(nutPhatDung, thongTin, nutTai);
        return the;
    }

    private void datNutVeTrangThaiPhat(Button nut, boolean[] dangPhat, String stylePhat) {
        dangPhat[0] = false;
        nut.setText("Phát");
        nut.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_PHAT, "#FFFFFF", 13));
        nut.setStyle(stylePhat);
    }

    /**
     * Cập nhật nhãn thời gian + trạng thái (Đã gửi -> Đã nhận -> Đã xem) theo thời gian thực.
     */
    public void capNhatTrangThai(TrangThaiTinNhan trangThaiMoi) {
        if (trangThaiMoi == null) {
            return;
        }
        tinNhan.datTrangThai(trangThaiMoi);
        nhanChanThongTin.setText(taoChuoiThoiGianVaTrangThai());
        capNhatMauChanThongTin(trangThaiMoi);
    }

    private String taoChuoiThoiGianVaTrangThai() {
        String thoiGian = tinNhan.layThoiGianGui() != null ? tinNhan.layThoiGianGui() : "";
        if (!laCuaMinh) {
            return thoiGian;
        }
        TrangThaiTinNhan tt = tinNhan.layTrangThai() != null ? tinNhan.layTrangThai() : TrangThaiTinNhan.DA_GUI;
        return thoiGian + "  ·  " + tt.layTenHienThi();
    }

    private void capNhatMauChanThongTin(TrangThaiTinNhan tt) {
        String mau = (laCuaMinh && tt == TrangThaiTinNhan.DA_XEM) ? "#0B6DF7" : "#64748B";
        nhanChanThongTin.setStyle("-fx-font-size: 11px; -fx-text-fill: " + mau + ";");
    }

    private Window layCuaSoCha() {
        return getScene() != null ? getScene().getWindow() : null;
    }
}
