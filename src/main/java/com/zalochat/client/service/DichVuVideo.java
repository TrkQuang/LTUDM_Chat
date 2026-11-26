package com.zalochat.client.service;

import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.awt.Desktop;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Dịch vụ chọn tệp Video, lưu tạm vào thư mục downloads/ và mở phát bằng trình phát mặc định.
 */
public class DichVuVideo {

    /**
     * Mở bộ lọc chỉ chọn các định dạng Video phổ biến (MP4, AVI, MOV, MKV).
     */
    public static File chonVideo(Window cuaSoCha) {
        FileChooser boChon = new FileChooser();
        boChon.setTitle("Chọn video để gửi");
        boChon.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Video (MP4, AVI, MOV, MKV)", "*.mp4", "*.avi", "*.mov", "*.mkv")
        );
        return DichVuTepTin.kiemTraTepHopLe(cuaSoCha, boChon.showOpenDialog(cuaSoCha));
    }

    /**
     * Lưu video tạm vào thư mục downloads/ và mở phát ngay bằng trình phát của hệ thống.
     */
    public static void luuVaMoVideo(Window cuaSoCha, int maTinNhan, String tenTep, byte[] duLieuVideo) {
        if (duLieuVideo == null || duLieuVideo.length == 0) {
            hienThiThongBao(cuaSoCha, Alert.AlertType.ERROR, "Lỗi", "Dữ liệu video trống!");
            return;
        }
        try {
            Path thuMucTai = Paths.get("downloads");
            Files.createDirectories(thuMucTai);
            String tenAnToan = (tenTep != null ? tenTep : "video.mp4").replaceAll("[\\\\/:*?\"<>|]", "_");
            Path tepVideo = thuMucTai.resolve(maTinNhan + "_" + tenAnToan);
            if (!Files.exists(tepVideo) || Files.size(tepVideo) != duLieuVideo.length) {
                Files.write(tepVideo, duLieuVideo);
            }

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(tepVideo.toFile());
            } else {
                hienThiThongBao(cuaSoCha, Alert.AlertType.INFORMATION, "Thông báo",
                        "Video đã được lưu tại: " + tepVideo.toAbsolutePath());
            }
        } catch (Exception e) {
            hienThiThongBao(cuaSoCha, Alert.AlertType.ERROR, "Lỗi phát video",
                    "Không thể mở trình phát video: " + e.getMessage() + "\nBạn có thể bấm 'Tải về' để mở thủ công.");
        }
    }

    private static void hienThiThongBao(Window cuaSoCha, Alert.AlertType loai, String tieuDe, String noiDung) {
        Alert hop = new Alert(loai);
        if (cuaSoCha != null) {
            hop.initOwner(cuaSoCha);
        }
        hop.setTitle(tieuDe);
        hop.setHeaderText(null);
        hop.setContentText(noiDung);
        hop.showAndWait();
    }
}
