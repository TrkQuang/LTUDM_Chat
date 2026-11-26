package com.zalochat.client.service;

import com.zalochat.model.LoaiTinNhan;
import com.zalochat.model.TinNhan;
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.text.DecimalFormat;

/**
 * Dịch vụ chọn tệp đính kèm, kiểm tra dung lượng tối đa 30MB và lưu tệp tải xuống về máy.
 */
public class DichVuTepTin {
    public static final long GIOI_HAN_KICH_THUOC_TEP = 30L * 1024 * 1024;

    /**
     * Chuyển đổi dung lượng byte sang chuỗi B / KB / MB dễ đọc.
     */
    public static String dinhDangKichThuocTep(long soByte) {
        if (soByte < 1024) {
            return soByte + " B";
        }
        DecimalFormat df = new DecimalFormat("0.0");
        if (soByte < 1024L * 1024L) {
            return df.format(soByte / 1024.0) + " KB";
        }
        return df.format(soByte / (1024.0 * 1024.0)) + " MB";
    }

    /**
     * Mở FileChooser JavaFX để chọn một tệp bất kỳ gửi đi.
     */
    public static File chonTepTin(Window cuaSoCha) {
        FileChooser boChon = new FileChooser();
        boChon.setTitle("Chọn tệp tin đính kèm");
        File tep = boChon.showOpenDialog(cuaSoCha);
        return kiemTraTepHopLe(cuaSoCha, tep);
    }

    /**
     * Kiểm tra tệp tồn tại và không vượt quá giới hạn 30 MB.
     */
    public static File kiemTraTepHopLe(Window cuaSoCha, File tep) {
        if (tep == null || !tep.exists()) {
            return null;
        }
        if (tep.length() > GIOI_HAN_KICH_THUOC_TEP) {
            hienThiCanhBao(cuaSoCha, "Tệp quá lớn", "Kích thước tệp vượt quá giới hạn 30 MB!");
            return null;
        }
        return tep;
    }

    /**
     * Đọc nội dung byte của tệp và đóng gói thành đối tượng TinNhan sẵn sàng gửi.
     */
    public static TinNhan taoTinNhanTep(File tep, LoaiTinNhan loaiTinNhan) throws IOException {
        byte[] duLieu = Files.readAllBytes(tep.toPath());
        TinNhan tn = new TinNhan();
        tn.datLoaiTinNhan(loaiTinNhan);
        tn.datTenTep(tep.getName());
        tn.datKichThuocTep(duLieu.length);
        tn.datDuLieuTep(duLieu);
        return tn;
    }

    /**
     * Mở hộp thoại lưu tệp về vị trí người dùng chọn trên máy tính.
     */
    public static void luuTepVeMay(Window cuaSoCha, String tenTepMacDinh, byte[] duLieuTep) {
        if (duLieuTep == null) {
            hienThiCanhBao(cuaSoCha, "Thông báo", "Không có dữ liệu tệp để tải xuống!");
            return;
        }
        FileChooser boChon = new FileChooser();
        boChon.setTitle("Chọn nơi lưu tệp");
        boChon.setInitialFileName(tenTepMacDinh != null ? tenTepMacDinh : "tep_tai_ve");
        File tepDich = boChon.showSaveDialog(cuaSoCha);
        if (tepDich != null) {
            try {
                Files.write(tepDich.toPath(), duLieuTep);
                Alert thongBao = new Alert(Alert.AlertType.INFORMATION);
                if (cuaSoCha != null) {
                    thongBao.initOwner(cuaSoCha);
                }
                thongBao.setTitle("Tải xuống hoàn tất");
                thongBao.setHeaderText(null);
                thongBao.setContentText("Đã lưu tệp thành công tại:\n" + tepDich.getAbsolutePath());
                thongBao.showAndWait();
            } catch (IOException e) {
                hienThiCanhBao(cuaSoCha, "Lỗi lưu tệp", "Không thể lưu tệp: " + e.getMessage());
            }
        }
    }

    private static void hienThiCanhBao(Window cuaSoCha, String tieuDe, String noiDung) {
        Alert canhBao = new Alert(Alert.AlertType.WARNING);
        if (cuaSoCha != null) {
            canhBao.initOwner(cuaSoCha);
        }
        canhBao.setTitle(tieuDe);
        canhBao.setHeaderText(null);
        canhBao.setContentText(noiDung);
        canhBao.showAndWait();
    }
}
