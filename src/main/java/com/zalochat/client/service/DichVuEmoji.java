package com.zalochat.client.service;

import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Dịch vụ quản lý kho biểu tượng cảm xúc (Emoji Twemoji sắc nét đa sắc màu),
 * chèn Emoji vào ô nhập và dựng TextFlow hiển thị đồng nhất 100% trong khung chat.
 */
public class DichVuEmoji {

    /**
     * Thông tin một biểu tượng cảm xúc trong bảng chọn.
     */
    public static class ThongTinEmoji {
        private final String kyTu;
        private final String maHex;
        private final String tenTiengViet;

        public ThongTinEmoji(int maCodePoint, String maHex, String tenTiengViet) {
            this.kyTu = new String(Character.toChars(maCodePoint));
            this.maHex = maHex;
            this.tenTiengViet = tenTiengViet;
        }

        public String layKyTu() {
            return kyTu;
        }

        public String layMaHex() {
            return maHex;
        }

        public String layTenTiengViet() {
            return tenTiengViet;
        }
    }

    private static final List<ThongTinEmoji> DANH_SACH_THONG_TIN_EMOJI = Arrays.asList(
            new ThongTinEmoji(0x1F600, "1f600", "Cười tươi"),
            new ThongTinEmoji(0x1F602, "1f602", "Cười ra nước mắt"),
            new ThongTinEmoji(0x1F923, "1f923", "Cười lăn lộn"),
            new ThongTinEmoji(0x1F60A, "1f60a", "Mỉm cười"),
            new ThongTinEmoji(0x1F60D, "1f60d", "Mắt trái tim"),
            new ThongTinEmoji(0x1F618, "1f618", "Hôn gió"),
            new ThongTinEmoji(0x1F60E, "1f60e", "Ngầu"),
            new ThongTinEmoji(0x1F609, "1f609", "Nháy mắt"),
            new ThongTinEmoji(0x1F60B, "1f60b", "Ngon miệng"),
            new ThongTinEmoji(0x1F61C, "1f61c", "Tinh nghịch"),
            new ThongTinEmoji(0x1F633, "1f633", "Ngượng ngùng"),
            new ThongTinEmoji(0x1F622, "1f622", "Buồn bã"),
            new ThongTinEmoji(0x1F62D, "1f62d", "Khóc lớn"),
            new ThongTinEmoji(0x1F621, "1f621", "Giận dữ"),
            new ThongTinEmoji(0x1F631, "1f631", "Hốt hoảng"),
            new ThongTinEmoji(0x1F914, "1f914", "Suy nghĩ"),
            new ThongTinEmoji(0x1F634, "1f634", "Buồn ngủ"),
            new ThongTinEmoji(0x1F917, "1f917", "Ôm ấp"),
            new ThongTinEmoji(0x1F644, "1f644", "Lườm nhẹ"),
            new ThongTinEmoji(0x1F605, "1f605", "Cười gượng"),
            new ThongTinEmoji(0x1F44D, "1f44d", "Thích"),
            new ThongTinEmoji(0x1F44E, "1f44e", "Không thích"),
            new ThongTinEmoji(0x1F44F, "1f44f", "Vỗ tay"),
            new ThongTinEmoji(0x1F64C, "1f64c", "Hoan hô"),
            new ThongTinEmoji(0x1F64F, "1f64f", "Cảm ơn"),
            new ThongTinEmoji(0x1F91D, "1f91d", "Bắt tay"),
            new ThongTinEmoji(0x270C, "270c", "Chiến thắng"),
            new ThongTinEmoji(0x1F4AA, "1f4aa", "Cố lên"),
            new ThongTinEmoji(0x1F44C, "1f44c", "Tuyệt vời"),
            new ThongTinEmoji(0x1F44B, "1f44b", "Vẫy chào"),
            new ThongTinEmoji(0x2764, "2764", "Trái tim đỏ"),
            new ThongTinEmoji(0x1F49B, "1f49b", "Trái tim vàng"),
            new ThongTinEmoji(0x1F49A, "1f49a", "Trái tim xanh lá"),
            new ThongTinEmoji(0x1F499, "1f499", "Trái tim xanh dương"),
            new ThongTinEmoji(0x1F49C, "1f49c", "Trái tim tím"),
            new ThongTinEmoji(0x1F494, "1f494", "Tan vỡ"),
            new ThongTinEmoji(0x1F525, "1f525", "Ngọn lửa"),
            new ThongTinEmoji(0x2728, "2728", "Lấp lánh"),
            new ThongTinEmoji(0x1F389, "1f389", "Chúc mừng"),
            new ThongTinEmoji(0x1F4AF, "1f4af", "Hoàn hảo 100%")
    );

    private static final Map<Integer, String> BAN_DO_CODEPOINT_HEX = new HashMap<>();
    private static final Map<String, Image> BO_NHO_ANH_EMOJI = new HashMap<>();

    static {
        for (ThongTinEmoji tt : DANH_SACH_THONG_TIN_EMOJI) {
            BAN_DO_CODEPOINT_HEX.put(tt.layKyTu().codePointAt(0), tt.layMaHex());
        }
        // 8 emoji bổ sung để hiển thị mượt các tin nhắn cũ hoặc nhập từ bàn phím Win+.
        BAN_DO_CODEPOINT_HEX.put(0x1F970, "1f970");
        BAN_DO_CODEPOINT_HEX.put(0x1F929, "1f929");
        BAN_DO_CODEPOINT_HEX.put(0x1F973, "1f973");
        BAN_DO_CODEPOINT_HEX.put(0x1F92D, "1f92d");
        BAN_DO_CODEPOINT_HEX.put(0x1F9E1, "1f9e1");
        BAN_DO_CODEPOINT_HEX.put(0x1F3B5, "1f3b5");
        BAN_DO_CODEPOINT_HEX.put(0x2615, "2615");
        BAN_DO_CODEPOINT_HEX.put(0x1F382, "1f382");
    }

    /**
     * Trả về danh sách mảng chuỗi 40 biểu tượng cảm xúc phổ biến.
     */
    public static String[] layDanhSachEmoji() {
        String[] ketQua = new String[DANH_SACH_THONG_TIN_EMOJI.size()];
        for (int i = 0; i < DANH_SACH_THONG_TIN_EMOJI.size(); i++) {
            ketQua[i] = DANH_SACH_THONG_TIN_EMOJI.get(i).layKyTu();
        }
        return ketQua;
    }

    /**
     * Trả về danh sách đầy đủ thông tin (ký tự, mã hex ảnh, tên tiếng Việt) của 40 emoji.
     */
    public static List<ThongTinEmoji> layDanhSachThongTinEmoji() {
        return DANH_SACH_THONG_TIN_EMOJI;
    }

    /**
     * Tải ảnh PNG Twemoji từ thư mục resources/emoji và lưu cache để tái sử dụng nhanh.
     */
    public static synchronized Image taiAnhEmoji(String maHex) {
        if (maHex == null || maHex.isEmpty()) {
            return null;
        }
        if (BO_NHO_ANH_EMOJI.containsKey(maHex)) {
            return BO_NHO_ANH_EMOJI.get(maHex);
        }
        try (InputStream luongAnh = DichVuEmoji.class.getResourceAsStream("/emoji/" + maHex + ".png")) {
            if (luongAnh == null) {
                return null;
            }
            Image anh = new Image(luongAnh);
            if (!anh.isError()) {
                BO_NHO_ANH_EMOJI.put(maHex, anh);
                return anh;
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    /**
     * Tạo ImageView Twemoji sắc nét theo kích thước mong muốn.
     */
    public static ImageView taoIconEmoji(String kyTuEmoji, double kichThuoc) {
        if (kyTuEmoji == null || kyTuEmoji.isEmpty()) {
            return null;
        }
        String maHex = BAN_DO_CODEPOINT_HEX.get(kyTuEmoji.codePointAt(0));
        Image anh = taiAnhEmoji(maHex);
        if (anh == null || anh.isError()) {
            return null;
        }
        ImageView xemAnh = new ImageView(anh);
        xemAnh.setFitWidth(kichThuoc);
        xemAnh.setFitHeight(kichThuoc);
        xemAnh.setPreserveRatio(true);
        xemAnh.setSmooth(true);
        return xemAnh;
    }

    /**
     * Chèn biểu tượng cảm xúc vào đúng vị trí con trỏ trong ô nhập tin nhắn JavaFX.
     */
    public static void chenEmojiVaoTruongNhap(TextField oNhap, String emoji) {
        if (oNhap == null || emoji == null) {
            return;
        }
        int viTri = oNhap.getCaretPosition();
        String noiDungCu = oNhap.getText() != null ? oNhap.getText() : "";
        if (viTri < 0 || viTri > noiDungCu.length()) {
            viTri = noiDungCu.length();
        }
        String noiDungMoi = noiDungCu.substring(0, viTri) + emoji + noiDungCu.substring(viTri);
        oNhap.setText(noiDungMoi);
        oNhap.positionCaret(viTri + emoji.length());
        oNhap.requestFocus();
    }

    /**
     * Dựng TextFlow cho bong bóng chat: chữ giữ nguyên Segoe UI, còn Emoji render bằng ảnh PNG Twemoji đa sắc màu.
     */
    public static TextFlow taoNoiDungTinNhanCoEmoji(String noiDung, String mauChuHex, double coChu) {
        TextFlow khungChu = new TextFlow();
        khungChu.setLineSpacing(2);
        if (noiDung == null || noiDung.isEmpty()) {
            khungChu.getChildren().add(taoDoanChu("", mauChuHex, coChu));
            return khungChu;
        }

        boolean laChiEmoji = laTinNhanChiCoEmoji(noiDung);
        double kichThuocEmoji = laChiEmoji ? 34.0 : 20.0;

        StringBuilder boDemChu = new StringBuilder();
        int i = 0;
        while (i < noiDung.length()) {
            int cp = noiDung.codePointAt(i);
            int soChar = Character.charCount(cp);

            if (BAN_DO_CODEPOINT_HEX.containsKey(cp)) {
                String maHex = BAN_DO_CODEPOINT_HEX.get(cp);
                Image anh = taiAnhEmoji(maHex);
                if (anh != null && !anh.isError()) {
                    if (boDemChu.length() > 0) {
                        khungChu.getChildren().add(taoDoanChu(boDemChu.toString(), mauChuHex, coChu));
                        boDemChu.setLength(0);
                    }
                    ImageView icon = new ImageView(anh);
                    icon.setFitWidth(kichThuocEmoji);
                    icon.setFitHeight(kichThuocEmoji);
                    icon.setPreserveRatio(true);
                    icon.setSmooth(true);
                    icon.setTranslateY(laChiEmoji ? 0 : 3);
                    khungChu.getChildren().add(icon);

                    i += soChar;
                    if (i < noiDung.length() && noiDung.charAt(i) == '\uFE0F') {
                        i++;
                    }
                    continue;
                }
            } else if (cp == 0xFE0F) {
                i += soChar;
                continue;
            }

            boDemChu.append(Character.toChars(cp));
            i += soChar;
        }

        if (boDemChu.length() > 0) {
            khungChu.getChildren().add(taoDoanChu(boDemChu.toString(), mauChuHex, coChu));
        }
        return khungChu;
    }

    private static Text taoDoanChu(String vanBan, String mauChuHex, double coChu) {
        Text chu = new Text(vanBan);
        chu.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: " + coChu
                + "px; -fx-fill: " + mauChuHex + ";");
        return chu;
    }

    private static boolean laTinNhanChiCoEmoji(String noiDung) {
        String daCat = noiDung != null ? noiDung.trim() : "";
        if (daCat.isEmpty()) {
            return false;
        }
        int demEmoji = 0;
        int i = 0;
        while (i < daCat.length()) {
            int cp = daCat.codePointAt(i);
            i += Character.charCount(cp);
            if (cp == 0xFE0F || Character.isWhitespace(cp)) {
                continue;
            }
            if (BAN_DO_CODEPOINT_HEX.containsKey(cp)) {
                demEmoji++;
            } else {
                return false;
            }
        }
        return demEmoji >= 1 && demEmoji <= 3;
    }
}
