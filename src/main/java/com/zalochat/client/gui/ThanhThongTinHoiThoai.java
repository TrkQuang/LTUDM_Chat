package com.zalochat.client.gui;

import com.zalochat.client.service.DichVuHinhAnh;
import com.zalochat.client.service.DichVuTepTin;
import com.zalochat.client.service.DichVuVideo;
import com.zalochat.model.LoaiTinNhan;
import com.zalochat.model.NguoiDung;
import com.zalochat.model.NhomChat;
import com.zalochat.model.TinNhan;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Window;
import javafx.util.Duration;

import java.util.List;

/**
 * Thanh thông tin hội thoại trượt mượt từ cạnh phải khi bấm nút (i) trên header:
 * hiển thị thông tin người/nhóm, lưới Ảnh/Video đã gửi, danh sách File đã gửi,
 * nút Xóa đoạn chat và Chặn/Bỏ chặn người dùng.
 */
public class ThanhThongTinHoiThoai extends BorderPane {
    private static final double CHIEU_RONG_MO = 315.0;

    private final StackPane hopAvatarLon = new StackPane();
    private final Label nhanTen = new Label("Thông tin hội thoại");
    private final Label nhanPhu = new Label("");
    private final Label nhanTieuSuHoacThanhVien = new Label("");

    private final FlowPane luoiAnhVideo = new FlowPane(6, 6);
    private final VBox danhSachFile = new VBox(6);
    private final Button nutTaoNhomChung = new Button("Tạo nhóm");
    private final Button nutChanNguoiDung = new Button("Chặn người dùng");
    private final Button nutXoaDoanChat = new Button("Xóa lịch sử đoạn chat");

    private Runnable hanhDongDong;
    private Runnable hanhDongTaoNhom;
    private Runnable hanhDongChanBoChan;
    private Runnable hanhDongXoaLichSu;
    private boolean dangMo = false;

    public ThanhThongTinHoiThoai() {
        getStyleClass().add("info-drawer");
        setMinWidth(0);
        setPrefWidth(0);
        setMaxWidth(0);
        setVisible(false);
        setManaged(false);

        setTop(taoHeader());
        setCenter(taoNoiDungCuon());
    }

    private HBox taoHeader() {
        Label tieuDe = new Label("Thông tin hội thoại");
        tieuDe.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #0F172A;");
        Region trong = new Region();
        HBox.setHgrow(trong, Priority.ALWAYS);

        Button nutDong = new Button();
        nutDong.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_DONG, GiaoDienChung.MAU_CHU_PHU, 17));
        nutDong.getStyleClass().add("header-icon-btn");
        nutDong.setOnAction(e -> {
            dongPanel();
            if (hanhDongDong != null) {
                hanhDongDong.run();
            }
        });

        HBox header = new HBox(8, tieuDe, trong, nutDong);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 14, 14, 16));
        header.setStyle("-fx-border-color: transparent transparent #E8EDF3 transparent; -fx-border-width: 0 0 1 0;");
        return header;
    }

    private ScrollPane taoNoiDungCuon() {
        VBox than = new VBox(14);
        than.setPadding(new Insets(16, 14, 18, 14));
        than.setStyle("-fx-background-color: #FFFFFF;");

        // 1. Thẻ thông tin hồ sơ
        VBox theHoSo = new VBox(6);
        theHoSo.setAlignment(Pos.CENTER);
        theHoSo.getStyleClass().add("info-section-card");

        nhanTen.setStyle("-fx-font-weight: bold; -fx-font-size: 15.5px; -fx-text-fill: #0F172A;");
        nhanTen.setWrapText(true);
        nhanPhu.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
        nhanTieuSuHoacThanhVien.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");
        nhanTieuSuHoacThanhVien.setWrapText(true);
        nhanTieuSuHoacThanhVien.setAlignment(Pos.CENTER);

        nutTaoNhomChung.getStyleClass().add("info-action-btn");
        nutTaoNhomChung.setMaxWidth(Double.MAX_VALUE);
        nutTaoNhomChung.setOnAction(e -> {
            if (hanhDongTaoNhom != null) {
                hanhDongTaoNhom.run();
            }
        });

        theHoSo.getChildren().addAll(hopAvatarLon, nhanTen, nhanPhu, nhanTieuSuHoacThanhVien, nutTaoNhomChung);

        // 2. Mục Ảnh / Video đã chia sẻ
        VBox mucAnhVideo = new VBox(8);
        mucAnhVideo.getStyleClass().add("info-section-card");
        Label tieuDeMedia = new Label("Ảnh / Video đã gửi");
        tieuDeMedia.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #0F172A;");
        luoiAnhVideo.setPrefWrapLength(260);
        mucAnhVideo.getChildren().addAll(tieuDeMedia, luoiAnhVideo);

        // 3. Mục File đã chia sẻ
        VBox mucFile = new VBox(8);
        mucFile.getStyleClass().add("info-section-card");
        Label tieuDeFile = new Label("File đã gửi");
        tieuDeFile.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #0F172A;");
        mucFile.getChildren().addAll(tieuDeFile, danhSachFile);

        // 4. Các nút thao tác: Xóa đoạn chat & Chặn
        VBox nhomHanhDong = new VBox(8);
        nutXoaDoanChat.getStyleClass().add("info-danger-btn");
        nutXoaDoanChat.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_XOA, "#DC2626", 15));
        nutXoaDoanChat.setMaxWidth(Double.MAX_VALUE);
        nutXoaDoanChat.setOnAction(e -> {
            if (hanhDongXoaLichSu != null) {
                hanhDongXoaLichSu.run();
            }
        });

        nutChanNguoiDung.getStyleClass().add("info-danger-btn");
        nutChanNguoiDung.setGraphic(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_CHAN, "#DC2626", 15));
        nutChanNguoiDung.setMaxWidth(Double.MAX_VALUE);
        nutChanNguoiDung.setOnAction(e -> {
            if (hanhDongChanBoChan != null) {
                hanhDongChanBoChan.run();
            }
        });

        nhomHanhDong.getChildren().addAll(nutXoaDoanChat, nutChanNguoiDung);

        than.getChildren().addAll(theHoSo, mucAnhVideo, mucFile, nhomHanhDong);

        ScrollPane cuon = new ScrollPane(than);
        cuon.setFitToWidth(true);
        cuon.setStyle("-fx-background: #FFFFFF; -fx-background-color: #FFFFFF; -fx-border-width: 0;");
        return cuon;
    }

    public void datSuKien(Runnable dong, Runnable taoNhom, Runnable chanBoChan, Runnable xoaLichSu) {
        this.hanhDongDong = dong;
        this.hanhDongTaoNhom = taoNhom;
        this.hanhDongChanBoChan = chanBoChan;
        this.hanhDongXoaLichSu = xoaLichSu;
    }

    /**
     * Cập nhật toàn bộ nội dung sidebar phải theo cuộc trò chuyện và danh sách tin nhắn hiện tại.
     */
    public void capNhatNoiDung(NguoiDung nguoiDangChat, NhomChat nhomDangChat, boolean laKenhThongBao,
                               boolean daChan, List<TinNhan> danhSachTinNhan) {
        if (laKenhThongBao) {
            hopAvatarLon.getChildren().setAll(GiaoDienChung.taoAvatarKenhThongBao(58));
            nhanTen.setText("Thông báo ZaloChat");
            nhanPhu.setText("Kênh thông báo chính thức (Admin Broadcast)");
            nhanTieuSuHoacThanhVien.setText("Nơi tiếp nhận các thông báo hệ thống gửi tới toàn bộ người dùng.");
            nutTaoNhomChung.setVisible(false);
            nutTaoNhomChung.setManaged(false);
            nutChanNguoiDung.setVisible(false);
            nutChanNguoiDung.setManaged(false);
            nutXoaDoanChat.setVisible(false);
            nutXoaDoanChat.setManaged(false);
        } else if (nhomDangChat != null) {
            hopAvatarLon.getChildren().setAll(GiaoDienChung.taoAvatarVuongBoGoc(
                    GiaoDienChung.layHaiChuCaiDau(nhomDangChat.layTenNhom()), "#F59E0B", 58, null
            ));
            nhanTen.setText(nhomDangChat.layTenNhom());
            nhanPhu.setText("Nhóm Multicast • " + nhomDangChat.laySoLuongThanhVien() + " thành viên");
            String dsTen = nhomDangChat.layDanhSachTenThanhVien() != null
                    ? "Thành viên: " + String.join(", ", nhomDangChat.layDanhSachTenThanhVien())
                    : "";
            nhanTieuSuHoacThanhVien.setText(dsTen);
            nutTaoNhomChung.setVisible(false);
            nutTaoNhomChung.setManaged(false);
            nutChanNguoiDung.setVisible(false);
            nutChanNguoiDung.setManaged(false);
            nutXoaDoanChat.setVisible(true);
            nutXoaDoanChat.setManaged(true);
        } else if (nguoiDangChat != null) {
            hopAvatarLon.getChildren().setAll(GiaoDienChung.taoAvatarNguoiDung(nguoiDangChat, 58, nguoiDangChat.dangOnline()));
            nhanTen.setText(nguoiDangChat.layTenHienThi());
            nhanPhu.setText("@" + nguoiDangChat.layTenDangNhap()
                    + (nguoiDangChat.dangOnline() ? " • Đang hoạt động" : " • Ngoại tuyến"));
            String tieuSu = nguoiDangChat.layTieuSu() != null && !nguoiDangChat.layTieuSu().isEmpty()
                    ? nguoiDangChat.layTieuSu()
                    : "Chưa có tiểu sử";
            nhanTieuSuHoacThanhVien.setText(tieuSu);

            nutTaoNhomChung.setVisible(true);
            nutTaoNhomChung.setManaged(true);
            nutChanNguoiDung.setVisible(true);
            nutChanNguoiDung.setManaged(true);
            nutChanNguoiDung.setText(daChan ? "Bỏ chặn người dùng" : "Chặn người dùng");
            nutXoaDoanChat.setVisible(true);
            nutXoaDoanChat.setManaged(true);
        }

        capNhatMediaVaFile(danhSachTinNhan);
    }

    private void capNhatMediaVaFile(List<TinNhan> danhSachTinNhan) {
        luoiAnhVideo.getChildren().clear();
        danhSachFile.getChildren().clear();

        if (danhSachTinNhan != null) {
            for (TinNhan tn : danhSachTinNhan) {
                if (tn.layLoaiTinNhan() == LoaiTinNhan.ANH) {
                    Image anhNho = DichVuHinhAnh.taoAnhThuNho(tn.layDuLieuTep(), 82);
                    if (anhNho != null) {
                        ImageView iv = new ImageView(anhNho);
                        iv.setFitWidth(82);
                        iv.setFitHeight(82);
                        iv.setPreserveRatio(false);
                        Rectangle boGoc = new Rectangle(82, 82);
                        boGoc.setArcWidth(14);
                        boGoc.setArcHeight(14);
                        iv.setClip(boGoc);
                        iv.setStyle("-fx-cursor: hand;");
                        iv.setOnMouseClicked(e -> DichVuHinhAnh.moXemAnhDayDu(layCuaSoCha(), tn.layTenTep(), tn.layDuLieuTep()));
                        luoiAnhVideo.getChildren().add(iv);
                    }
                } else if (tn.layLoaiTinNhan() == LoaiTinNhan.VIDEO) {
                    StackPane oVideo = new StackPane(GiaoDienChung.taoIconSvg(GiaoDienChung.SVG_PHAT, "#FFFFFF", 24));
                    oVideo.setPrefSize(82, 82);
                    oVideo.setStyle("-fx-background-color: #1E293B; -fx-background-radius: 10px; -fx-cursor: hand;");
                    oVideo.setOnMouseClicked(e -> DichVuVideo.luuVaMoVideo(
                            layCuaSoCha(), tn.layMaTinNhan(), tn.layTenTep(), tn.layDuLieuTep()
                    ));
                    luoiAnhVideo.getChildren().add(oVideo);
                } else if (tn.layLoaiTinNhan() == LoaiTinNhan.TEP || tn.layLoaiTinNhan() == LoaiTinNhan.AM_THANH) {
                    HBox dongFile = new HBox(8);
                    dongFile.setAlignment(Pos.CENTER_LEFT);
                    dongFile.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 8px; -fx-border-color: #E2E8F0;"
                            + "-fx-border-radius: 8px; -fx-padding: 7 9 7 9; -fx-cursor: hand;");
                    StackPane icon = GiaoDienChung.taoIconSvg(
                            tn.layLoaiTinNhan() == LoaiTinNhan.AM_THANH ? GiaoDienChung.SVG_AM_THANH : GiaoDienChung.SVG_TEP,
                            GiaoDienChung.MAU_XANH_CHU_DAO, 16
                    );
                    Label tenFile = new Label((tn.layTenTep() != null ? tn.layTenTep() : "tep")
                            + " (" + DichVuTepTin.dinhDangKichThuocTep(tn.layKichThuocTep()) + ")");
                    tenFile.setMaxWidth(215);
                    tenFile.setStyle("-fx-font-size: 12px; -fx-text-fill: #0F172A;");
                    dongFile.getChildren().addAll(icon, tenFile);
                    dongFile.setOnMouseClicked(e -> DichVuTepTin.luuTepVeMay(layCuaSoCha(), tn.layTenTep(), tn.layDuLieuTep()));
                    danhSachFile.getChildren().add(dongFile);
                }
            }
        }

        if (luoiAnhVideo.getChildren().isEmpty()) {
            Label trong = new Label("Chưa có Ảnh / Video được chia sẻ");
            trong.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
            luoiAnhVideo.getChildren().add(trong);
        }
        if (danhSachFile.getChildren().isEmpty()) {
            Label trong = new Label("Chưa có File được chia sẻ");
            trong.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
            danhSachFile.getChildren().add(trong);
        }
    }

    public boolean dangMo() {
        return dangMo;
    }

    /**
     * Bật/tắt thanh thông tin hội thoại bằng hiệu ứng trượt mượt từ bên phải.
     */
    public void batTatPanel() {
        if (dangMo) {
            dongPanel();
        } else {
            moPanel();
        }
    }

    public void moPanel() {
        if (dangMo) {
            return;
        }
        dangMo = true;
        setVisible(true);
        setManaged(true);
        Timeline hieuUng = new Timeline(new KeyFrame(
                Duration.millis(220),
                new KeyValue(prefWidthProperty(), CHIEU_RONG_MO, Interpolator.EASE_BOTH),
                new KeyValue(maxWidthProperty(), CHIEU_RONG_MO, Interpolator.EASE_BOTH),
                new KeyValue(minWidthProperty(), CHIEU_RONG_MO, Interpolator.EASE_BOTH)
        ));
        hieuUng.play();
    }

    public void dongPanel() {
        if (!dangMo) {
            return;
        }
        dangMo = false;
        Timeline hieuUng = new Timeline(new KeyFrame(
                Duration.millis(220),
                new KeyValue(prefWidthProperty(), 0, Interpolator.EASE_BOTH),
                new KeyValue(maxWidthProperty(), 0, Interpolator.EASE_BOTH),
                new KeyValue(minWidthProperty(), 0, Interpolator.EASE_BOTH)
        ));
        hieuUng.setOnFinished(e -> {
            if (!dangMo) {
                setVisible(false);
                setManaged(false);
            }
        });
        hieuUng.play();
    }

    private Window layCuaSoCha() {
        return getScene() != null ? getScene().getWindow() : null;
    }
}
