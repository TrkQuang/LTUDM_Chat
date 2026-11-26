package com.zalochat.client.service;

import com.zalochat.client.KetNoiClient;
import com.zalochat.model.GoiTin;
import com.zalochat.model.LoaiGoiTin;
import com.zalochat.model.NguoiDung;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

/**
 * Dịch vụ quản lý tài khoản cá nhân: đổi tên hiển thị, tiểu sử, ảnh đại diện (avatar), mật khẩu và chặn người dùng.
 */
public class DichVuTaiKhoan {
    private final KetNoiClient ketNoiClient;

    public DichVuTaiKhoan(KetNoiClient ketNoiClient) {
        this.ketNoiClient = ketNoiClient;
    }

    /**
     * Gửi yêu cầu cập nhật hồ sơ cá nhân lên Server.
     */
    public void capNhatHoSo(String tenHienThi, String tieuSu, byte[] duLieuAvatar, String matKhauMoi) throws IOException {
        NguoiDung thongTinMoi = new NguoiDung();
        thongTinMoi.datTenHienThi(tenHienThi);
        thongTinMoi.datTieuSu(tieuSu);
        thongTinMoi.datDuLieuAvatar(duLieuAvatar);

        GoiTin goi = new GoiTin(LoaiGoiTin.CAP_NHAT_HO_SO);
        goi.datNguoiDung(thongTinMoi);
        goi.datMatKhauMoi(matKhauMoi);
        ketNoiClient.guiGoiTin(goi);
    }

    /**
     * Gửi yêu cầu chặn hoặc bỏ chặn một người dùng khác.
     */
    public void chanHoacBoChan(int maNguoiBiChan, boolean chan) throws IOException {
        GoiTin goi = new GoiTin(LoaiGoiTin.CHAN_NGUOI_DUNG);
        goi.datMaDoiTuong(maNguoiBiChan);
        goi.datChan(chan);
        ketNoiClient.guiGoiTin(goi);
    }

    /**
     * Cho phép người dùng chọn ảnh đại diện và tự động nén về kích thước tối đa 200x200px PNG.
     */
    public static byte[] chonVaThuNhoAvatar(Window cuaSoCha) throws IOException {
        FileChooser boChon = new FileChooser();
        boChon.setTitle("Chọn ảnh đại diện");
        boChon.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Hình ảnh (PNG, JPG, JPEG)", "*.png", "*.jpg", "*.jpeg")
        );
        File tep = boChon.showOpenDialog(cuaSoCha);
        if (tep == null || !tep.exists()) {
            return null;
        }

        BufferedImage anhGoc = ImageIO.read(tep);
        if (anhGoc == null) {
            throw new IOException("Không thể đọc định dạng ảnh đã chọn.");
        }

        int kichThuocToiDa = 200;
        double tiLe = Math.min(1.0, Math.min((double) kichThuocToiDa / anhGoc.getWidth(),
                (double) kichThuocToiDa / anhGoc.getHeight()));
        int rongMoi = Math.max(1, (int) Math.round(anhGoc.getWidth() * tiLe));
        int caoMoi = Math.max(1, (int) Math.round(anhGoc.getHeight() * tiLe));

        BufferedImage anhNen = new BufferedImage(rongMoi, caoMoi, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = anhNen.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawImage(anhGoc, 0, 0, rongMoi, caoMoi, null);
        g2.dispose();

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(anhNen, "png", out);
            return out.toByteArray();
        }
    }
}
