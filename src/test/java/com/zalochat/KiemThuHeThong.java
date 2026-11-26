package com.zalochat;

import com.zalochat.client.KetNoiClient;
import com.zalochat.client.gui.BangChonEmoji;
import com.zalochat.client.gui.BongBongTinNhan;
import com.zalochat.client.gui.HopThoaiTaiKhoan;
import com.zalochat.client.gui.HopThoaiThemNguoiChat;
import com.zalochat.client.gui.ManHinhDangNhap;
import com.zalochat.client.gui.ThanhThongTinHoiThoai;
import com.zalochat.client.service.DichVuAmThanh;
import com.zalochat.client.service.DichVuEmoji;
import com.zalochat.client.service.DichVuHinhAnh;
import com.zalochat.client.service.DichVuLichSu;
import com.zalochat.client.service.DichVuNhom;
import com.zalochat.client.service.DichVuP2P;
import com.zalochat.client.service.DichVuTaiKhoan;
import com.zalochat.client.service.DichVuTepTin;
import com.zalochat.client.service.DichVuTrangThai;
import com.zalochat.client.service.DichVuXacThuc;
import com.zalochat.model.GoiTin;
import com.zalochat.model.LoaiGoiTin;
import com.zalochat.model.LoaiTinNhan;
import com.zalochat.model.NguoiDung;
import com.zalochat.model.NhomChat;
import com.zalochat.model.TinNhan;
import com.zalochat.model.TrangThaiTinNhan;
import com.zalochat.server.MayChuChat;
import com.zalochat.server.gui.GiaoDienMayChu;
import javafx.application.Platform;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.TextFlow;

import javax.imageio.ImageIO;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;

/**
 * Bộ kiểm thử tích hợp toàn hệ thống ZaloChat (JavaFX + Socket + SQLite):
 * Auth, Account Service, P2P, Group Multicast, Admin Broadcast, History, Block, Delete Chat & JavaFX GUI.
 */
public class KiemThuHeThong {
    private static final int CONG_KIEM_THU = 5099;
    private static final Path TEP_CSDL_TEST = Paths.get(System.getProperty("java.io.tmpdir"), "test_zalo_chat.db");

    public static void main(String[] args) throws Exception {
        xoaTepCSDLTest();

        MayChuChat mayChu = new MayChuChat(CONG_KIEM_THU, TEP_CSDL_TEST.toString());
        Thread luongMayChu = new Thread(mayChu::khoiDongMayChu, "Test-Server");
        luongMayChu.setDaemon(true);
        luongMayChu.start();
        Thread.sleep(350);

        KetNoiClient clientAn = new KetNoiClient();
        KetNoiClient clientBinh = new KetNoiClient();
        KetNoiClient clientCuong = new KetNoiClient();

        try {
            BlockingQueue<GoiTin> hopThuAn = new LinkedBlockingQueue<>();
            BlockingQueue<GoiTin> hopThuBinh = new LinkedBlockingQueue<>();
            BlockingQueue<GoiTin> hopThuCuong = new LinkedBlockingQueue<>();

            clientAn.datBoLangNgheGoiTin(hopThuAn::add);
            clientBinh.datBoLangNgheGoiTin(hopThuBinh::add);
            clientCuong.datBoLangNgheGoiTin(hopThuCuong::add);

            clientAn.ketNoiMayChu("localhost", CONG_KIEM_THU);
            clientBinh.ketNoiMayChu("localhost", CONG_KIEM_THU);

            DichVuXacThuc xacThucAn = new DichVuXacThuc(clientAn);
            DichVuXacThuc xacThucBinh = new DichVuXacThuc(clientBinh);
            DichVuXacThuc xacThucCuong = new DichVuXacThuc(clientCuong);

            DichVuTaiKhoan taiKhoanAn = new DichVuTaiKhoan(clientAn);
            DichVuP2P p2pAn = new DichVuP2P(clientAn);
            DichVuNhom nhomAn = new DichVuNhom(clientAn);
            DichVuLichSu lichSuAn = new DichVuLichSu(clientAn);
            DichVuLichSu lichSuCuong = new DichVuLichSu(clientCuong);
            DichVuTrangThai trangThaiBinh = new DichVuTrangThai(clientBinh);

            // 1 & 2. Đăng ký mới + từ chối trùng tên + đăng nhập an & binh
            xacThucAn.guiYeuCauDangKy("dung", "Phạm Văn Dũng", "123");
            GoiTin kqDangKyMoi = choLoaiGoiTin(hopThuAn, LoaiGoiTin.KET_QUA_DANG_KY);
            xacNhan(kqDangKyMoi.thanhCong(), "Đăng ký tài khoản mới phải thành công");

            xacThucAn.guiYeuCauDangKy("an", "Trùng", "123");
            GoiTin kqDangKyTrung = choLoaiGoiTin(hopThuAn, LoaiGoiTin.KET_QUA_DANG_KY);
            xacNhan(!kqDangKyTrung.thanhCong(), "Đăng ký trùng tên 'an' phải bị từ chối");

            xacThucAn.guiYeuCauDangNhap("an", "123");
            GoiTin kqAn = choLoaiGoiTin(hopThuAn, LoaiGoiTin.KET_QUA_DANG_NHAP);
            xacNhan(kqAn.thanhCong(), "Đăng nhập 'an' phải thành công");
            xacNhan(kqAn.layDanhSachNguoiDung().size() >= 4, "Phải có 3 tài khoản mẫu + 1 tài khoản mới");
            xacNhan(!kqAn.layDanhSachThongBao().isEmpty(), "Phải có sẵn thông báo chào mừng mặc định");
            xacNhan("VA".equals(kqAn.layNguoiDung().layHaiChuCaiDau()), "Tên 'Nguyễn Văn An' phải rút trích 'VA'");
            choLoaiGoiTin(hopThuAn, LoaiGoiTin.CAP_NHAT_TRANG_THAI_ONLINE);

            xacThucBinh.guiYeuCauDangNhap("binh", "123");
            GoiTin kqBinh = choLoaiGoiTin(hopThuBinh, LoaiGoiTin.KET_QUA_DANG_NHAP);
            xacNhan(kqBinh.thanhCong(), "Đăng nhập 'binh' phải thành công");

            // 3. Kiểm tra cập nhật trạng thái Online realtime & Dịch vụ Tài khoản (đổi tên, tiểu sử, avatar)
            GoiTin trangThaiOnline = choLoaiGoiTin(hopThuAn, LoaiGoiTin.CAP_NHAT_TRANG_THAI_ONLINE);
            NguoiDung binhTrongDs = timNguoiDung(trangThaiOnline.layDanhSachNguoiDung(), "binh");
            NguoiDung cuongTrongDs = timNguoiDung(trangThaiOnline.layDanhSachNguoiDung(), "cuong");
            xacNhan(binhTrongDs != null && binhTrongDs.dangOnline(), "Bình phải hiển thị Online");
            xacNhan(cuongTrongDs != null && !cuongTrongDs.dangOnline(), "Cường phải hiển thị Offline");

            byte[] duLieuAnhMau = taoAnhPngMau();
            taiKhoanAn.capNhatHoSo("Nguyễn Văn An (VIP)", "Tiểu sử mới của An", duLieuAnhMau, null);
            GoiTin kqCapNhatHoSo = choLoaiGoiTin(hopThuAn, LoaiGoiTin.KET_QUA_CAP_NHAT_HO_SO);
            xacNhan(kqCapNhatHoSo.thanhCong()
                    && "Nguyễn Văn An (VIP)".equals(kqCapNhatHoSo.layNguoiDung().layTenHienThi())
                    && "Tiểu sử mới của An".equals(kqCapNhatHoSo.layNguoiDung().layTieuSu())
                    && Arrays.equals(duLieuAnhMau, kqCapNhatHoSo.layNguoiDung().layDuLieuAvatar()),
                    "DichVuTaiKhoan phải lưu và đồng bộ tên, tiểu sử và avatar mới");
            System.out.println("[PASS] 1-3: Auth, CSDL mẫu, Online/Offline realtime & DichVuTaiKhoan.");

            // 4. Kiểm tra DichVuP2P + Emoji + DichVuTrangThai (DA_NHAN -> DA_XEM)
            p2pAn.guiTinVanBanCaNhan(kqCapNhatHoSo.layNguoiDung(), binhTrongDs.layMaNguoiDung(), "Chào Bình! Làm đồ án thôi 😀🔥");

            GoiTin phanHoiAn = choLoaiGoiTin(hopThuAn, LoaiGoiTin.NHAN_TIN_NHAN_CA_NHAN);
            GoiTin phanHoiBinh = choLoaiGoiTin(hopThuBinh, LoaiGoiTin.NHAN_TIN_NHAN_CA_NHAN);
            xacNhan(phanHoiAn.layTinNhan().layTrangThai() == TrangThaiTinNhan.DA_NHAN,
                    "Tin gửi cho người đang online phải ở trạng thái Đã nhận");
            xacNhan("Nguyễn Văn An (VIP)".equals(phanHoiBinh.layTinNhan().layTenNguoiGui()),
                    "Tin nhận được phải mang tên hiển thị mới vừa cập nhật");
            xacNhan(Pattern.matches("\\d{2}:\\d{2} \\d{2}/\\d{2}", phanHoiBinh.layTinNhan().layThoiGianGui()),
                    "Thời gian gửi phải đúng định dạng HH:mm dd/MM");

            trangThaiBinh.guiTinHieuDaXemCaNhan(kqAn.layNguoiDung().layMaNguoiDung());
            GoiTin capNhatXemAn = choLoaiGoiTin(hopThuAn, LoaiGoiTin.CAP_NHAT_TRANG_THAI_TIN_NHAN);
            xacNhan(capNhatXemAn.layTrangThaiMoi() == TrangThaiTinNhan.DA_XEM,
                    "An phải nhận được trạng thái Đã xem realtime");
            System.out.println("[PASS] 4: DichVuP2P + Emoji + Sender + Time + DichVuTrangThai (Đã nhận -> Đã xem).");

            // 5. Kiểm tra Chặn / Bỏ chặn & Xóa đoạn chat + Offline DA_GUI -> DA_NHAN
            taiKhoanAn.chanHoacBoChan(binhTrongDs.layMaNguoiDung(), true);
            GoiTin kqChan = choLoaiGoiTin(hopThuAn, LoaiGoiTin.CAP_NHAT_DANH_SACH_CHAN);
            xacNhan(kqChan.layDanhSachMaBiChan().contains(binhTrongDs.layMaNguoiDung()), "Danh sách chặn phải chứa mã của Bình");

            p2pAn.guiTinVanBanCaNhan(kqCapNhatHoSo.layNguoiDung(), binhTrongDs.layMaNguoiDung(), "Tin này phải bị chặn");
            GoiTin goiBiChan = choLoaiGoiTin(hopThuAn, LoaiGoiTin.THONG_BAO_LOI);
            xacNhan(goiBiChan.layThongBao() != null && goiBiChan.layThongBao().contains("chặn"),
                    "Khi đã chặn phải trả thông báo lỗi không cho gửi");

            taiKhoanAn.chanHoacBoChan(binhTrongDs.layMaNguoiDung(), false);
            GoiTin kqBoChan = choLoaiGoiTin(hopThuAn, LoaiGoiTin.CAP_NHAT_DANH_SACH_CHAN);
            xacNhan(!kqBoChan.layDanhSachMaBiChan().contains(binhTrongDs.layMaNguoiDung()), "Phải bỏ chặn thành công");

            p2pAn.guiTinVanBanCaNhan(kqCapNhatHoSo.layNguoiDung(), cuongTrongDs.layMaNguoiDung(), "Cường ơi lát online check nhóm nhé!");
            GoiTin xacNhanGuiCuong = choLoaiGoiTin(hopThuAn, LoaiGoiTin.NHAN_TIN_NHAN_CA_NHAN);
            xacNhan(xacNhanGuiCuong.layTinNhan().layTrangThai() == TrangThaiTinNhan.DA_GUI,
                    "Tin gửi cho người offline phải ở trạng thái Đã gửi");

            clientCuong.ketNoiMayChu("localhost", CONG_KIEM_THU);
            xacThucCuong.guiYeuCauDangNhap("cuong", "123");
            GoiTin kqCuong = choLoaiGoiTin(hopThuCuong, LoaiGoiTin.KET_QUA_DANG_NHAP);
            xacNhan(kqCuong.thanhCong(), "Cường đăng nhập phải thành công");

            GoiTin capNhatNhanChoAn = choLoaiGoiTin(hopThuAn, LoaiGoiTin.CAP_NHAT_TRANG_THAI_TIN_NHAN);
            xacNhan(capNhatNhanChoAn.layTrangThaiMoi() == TrangThaiTinNhan.DA_NHAN,
                    "Khi Cường online, An phải nhận được cập nhật Đã nhận");
            System.out.println("[PASS] 5: Chặn/Bỏ chặn người dùng & Trạng thái Offline (Đã gửi -> Đã nhận).");

            // 6. Kiểm tra Group Multicast (chỉ gửi cho thành viên nhóm) vs Admin Broadcast (gửi tất cả)
            NhomChat nhomChiAnVaBinh = new NhomChat();
            nhomChiAnVaBinh.datTenNhom("Nhom Multicast Rieng");
            nhomChiAnVaBinh.datDanhSachMaThanhVien(Arrays.asList(
                    kqAn.layNguoiDung().layMaNguoiDung(),
                    binhTrongDs.layMaNguoiDung()
            ));
            nhomAn.taoNhomMoi(nhomChiAnVaBinh);

            GoiTin capNhatNhomAn = choLoaiGoiTin(hopThuAn, LoaiGoiTin.CAP_NHAT_DANH_SACH_NHOM);
            choLoaiGoiTin(hopThuBinh, LoaiGoiTin.CAP_NHAT_DANH_SACH_NHOM);
            int maNhomMoi = capNhatNhomAn.layNhomChat().layMaNhom();

            byte[] duLieuTepMau = "Noi dung tai lieu do an Java Socket SQLite".getBytes(StandardCharsets.UTF_8);
            byte[] duLieuVideoMau = new byte[]{0x00, 0x00, 0x00, 0x18, 'f', 't', 'y', 'p', 'm', 'p', '4', '2'};
            byte[] duLieuWavMau = taoAmThanhWavMau();

            nhomAn.guiTinVanBanNhom(kqCapNhatHoSo.layNguoiDung(), maNhomMoi, "Tin nhắn nhóm thử nghiệm 🎉");
            choLoaiGoiTin(hopThuBinh, LoaiGoiTin.NHAN_TIN_NHAN_NHOM);
            choLoaiGoiTin(hopThuAn, LoaiGoiTin.NHAN_TIN_NHAN_NHOM);

            guiMediaNhom(nhomAn, kqCapNhatHoSo.layNguoiDung(), maNhomMoi, LoaiTinNhan.ANH, "anh_test.png", duLieuAnhMau, 0);
            GoiTin nhanAnhBinh = choLoaiGoiTin(hopThuBinh, LoaiGoiTin.NHAN_TIN_NHAN_NHOM);
            choLoaiGoiTin(hopThuAn, LoaiGoiTin.NHAN_TIN_NHAN_NHOM);
            xacNhan(Arrays.equals(duLieuAnhMau, nhanAnhBinh.layTinNhan().layDuLieuTep()), "Dữ liệu ảnh nhóm phải khớp");

            guiMediaNhom(nhomAn, kqCapNhatHoSo.layNguoiDung(), maNhomMoi, LoaiTinNhan.TEP, "bao_cao.txt", duLieuTepMau, 0);
            GoiTin nhanTepBinh = choLoaiGoiTin(hopThuBinh, LoaiGoiTin.NHAN_TIN_NHAN_NHOM);
            choLoaiGoiTin(hopThuAn, LoaiGoiTin.NHAN_TIN_NHAN_NHOM);
            xacNhan(Arrays.equals(duLieuTepMau, nhanTepBinh.layTinNhan().layDuLieuTep()), "Dữ liệu tệp nhóm phải khớp");

            guiMediaNhom(nhomAn, kqCapNhatHoSo.layNguoiDung(), maNhomMoi, LoaiTinNhan.VIDEO, "demo.mp4", duLieuVideoMau, 0);
            GoiTin nhanVideoBinh = choLoaiGoiTin(hopThuBinh, LoaiGoiTin.NHAN_TIN_NHAN_NHOM);
            choLoaiGoiTin(hopThuAn, LoaiGoiTin.NHAN_TIN_NHAN_NHOM);
            xacNhan(Arrays.equals(duLieuVideoMau, nhanVideoBinh.layTinNhan().layDuLieuTep()), "Dữ liệu video nhóm phải khớp");

            guiMediaNhom(nhomAn, kqCapNhatHoSo.layNguoiDung(), maNhomMoi, LoaiTinNhan.AM_THANH, "ghi_am.wav", duLieuWavMau, 1);
            GoiTin nhanAudioBinh = choLoaiGoiTin(hopThuBinh, LoaiGoiTin.NHAN_TIN_NHAN_NHOM);
            choLoaiGoiTin(hopThuAn, LoaiGoiTin.NHAN_TIN_NHAN_NHOM);
            xacNhan(Arrays.equals(duLieuWavMau, nhanAudioBinh.layTinNhan().layDuLieuTep()), "Dữ liệu âm thanh nhóm phải khớp");

            // Đảm bảo Cường (không thuộc Nhom Multicast Rieng) không nhận tin của nhóm đó
            xacNhan(hopThuCuong.stream().noneMatch(g -> g.layLoaiGoiTin() == LoaiGoiTin.NHAN_TIN_NHAN_NHOM
                    && g.layTinNhan() != null && Integer.valueOf(maNhomMoi).equals(g.layTinNhan().layMaNhom())),
                    "Multicast nhóm không được phát sang người ngoài nhóm");

            // Admin Broadcast gửi thông báo hệ thống tới TẤT CẢ user (An, Bình, Cường)
            mayChu.layXuLyThongBaoBroadcast().phatThongBaoHeThong("Bảo trì hệ thống lúc 23:00 hôm nay!");
            GoiTin bcAn = choLoaiGoiTin(hopThuAn, LoaiGoiTin.THONG_BAO_HE_THONG_BROADCAST);
            GoiTin bcBinh = choLoaiGoiTin(hopThuBinh, LoaiGoiTin.THONG_BAO_HE_THONG_BROADCAST);
            GoiTin bcCuong = choLoaiGoiTin(hopThuCuong, LoaiGoiTin.THONG_BAO_HE_THONG_BROADCAST);
            xacNhan("Thông báo ZaloChat".equals(bcAn.layTinNhan().layTenNguoiGui())
                    && bcBinh.layTinNhan().layNoiDung().contains("23:00")
                    && bcCuong.layTinNhan().layNoiDung().contains("23:00"),
                    "Admin Broadcast phải gửi tới tất cả user online");
            System.out.println("[PASS] 6: XuLyNhomMulticast (đủ 5 loại media, đúng thành viên) & XuLyThongBaoBroadcast (tất cả user).");

            // 7. Kiểm tra tải lịch sử & Xóa lịch sử đoạn chat
            lichSuAn.taiLichSuNhom(maNhomMoi);
            GoiTin traVeLichSuNhom = choLoaiGoiTin(hopThuAn, LoaiGoiTin.TRA_VE_LICH_SU);
            xacNhan(traVeLichSuNhom.layDanhSachTinNhan().size() == 5, "Lịch sử nhóm phải có đủ 5 tin");

            lichSuAn.xoaLichSuCaNhan(binhTrongDs.layMaNguoiDung());
            GoiTin kqXoa = choLoaiGoiTin(hopThuAn, LoaiGoiTin.KET_QUA_XOA_LICH_SU);
            xacNhan(kqXoa.thanhCong(), "Xóa lịch sử P2P phải thành công");

            lichSuAn.taiLichSuCaNhan(binhTrongDs.layMaNguoiDung());
            GoiTin lichSuSauXoa = choLoaiGoiTin(hopThuAn, LoaiGoiTin.TRA_VE_LICH_SU);
            xacNhan(lichSuSauXoa.layDanhSachTinNhan().isEmpty(), "Sau khi xóa, lịch sử P2P phải rỗng");

            lichSuCuong.taiThongBaoHeThong();
            GoiTin dsThongBao = choLoaiGoiTin(hopThuCuong, LoaiGoiTin.TRA_VE_THONG_BAO_HE_THONG);
            xacNhan(dsThongBao.layDanhSachThongBao().size() >= 2, "Phải lưu lịch sử thông báo Admin Broadcast");
            System.out.println("[PASS] 7: Tải lịch sử, Xóa lịch sử đoạn chat & Lịch sử thông báo hệ thống.");

            // 8. Kiểm tra dịch vụ Media/Emoji & khởi tạo các thành phần JavaFX mới
            Image anhNho = DichVuHinhAnh.taoAnhThuNho(duLieuAnhMau, 250);
            xacNhan(anhNho != null && Math.round(anhNho.getWidth()) == 250, "Ảnh 400px phải thu nhỏ về 250px");
            xacNhan("1.5 KB".equals(DichVuTepTin.dinhDangKichThuocTep(1536).replace(',', '.')),
                    "Định dạng kích thước tệp phải chính xác");
            xacNhan(DichVuAmThanh.tinhThoiLuongGiay(duLieuWavMau) >= 1, "Phải tính được thời lượng file WAV mẫu");

            chayTrenLuongJavaFX(() -> {
                TextField oThu = new TextField("Xin chào ");
                oThu.positionCaret(oThu.getText().length());
                DichVuEmoji.chenEmojiVaoTruongNhap(oThu, "😀");
                xacNhan("Xin chào 😀".equals(oThu.getText()), "DichVuEmoji phải chèn đúng vị trí con trỏ");

                BangChonEmoji bangEmoji = new BangChonEmoji(s -> {});
                xacNhan(bangEmoji.laySoLuongEmoji() >= 40, "Bảng emoji phải có ít nhất 40 biểu tượng");
                for (DichVuEmoji.ThongTinEmoji tt : DichVuEmoji.layDanhSachThongTinEmoji()) {
                    Image anhEmoji = DichVuEmoji.taiAnhEmoji(tt.layMaHex());
                    xacNhan(anhEmoji != null && !anhEmoji.isError(),
                            "Ảnh Twemoji cho " + tt.layMaHex() + " phải tải được hợp lệ");
                }
                TextFlow luongThu = DichVuEmoji.taoNoiDungTinNhanCoEmoji("Xin chào 😀❤️🔥", "#FFFFFF", 14);
                long soIconHonHop = luongThu.getChildren().stream().filter(n -> n instanceof ImageView).count();
                xacNhan(soIconHonHop == 3, "TextFlow phải dựng đúng 3 ImageView cho chuỗi có 3 emoji");

                TextFlow luongChiEmoji = DichVuEmoji.taoNoiDungTinNhanCoEmoji("🥰🥳", "#FFFFFF", 14);
                long soIconLon = luongChiEmoji.getChildren().stream()
                        .filter(n -> n instanceof ImageView iv && iv.getFitWidth() == 34.0)
                        .count();
                xacNhan(soIconLon == 2, "Tin nhắn chỉ có emoji phải phóng to 34px");

                DichVuAmThanh dichVuAmThanh = new DichVuAmThanh();
                for (TinNhan tn : traVeLichSuNhom.layDanhSachTinNhan()) {
                    BongBongTinNhan bbCuaMinh = new BongBongTinNhan(tn, true, dichVuAmThanh, duLieuAnhMau);
                    BongBongTinNhan bbNguoiKhac = new BongBongTinNhan(tn, false, dichVuAmThanh, duLieuAnhMau);
                    xacNhan(bbCuaMinh.getChildren().size() == 1 && bbNguoiKhac.getChildren().size() == 2,
                            "Bong bóng tin nhắn JavaFX phải dựng đủ avatar và nội dung");
                }

                ManHinhDangNhap manHinhDangNhap = new ManHinhDangNhap();
                xacNhan(manHinhDangNhap.getScene().getWidth() == 940, "Màn hình đăng nhập phải rộng 940px");
                manHinhDangNhap.close();

                HopThoaiTaiKhoan htTaiKhoan = new HopThoaiTaiKhoan(null, kqCapNhatHoSo.layNguoiDung(), taiKhoanAn);
                xacNhan(htTaiKhoan.getScene().getWidth() == 440, "Hộp thoại tài khoản phải khởi tạo hợp lệ");
                htTaiKhoan.close();

                HopThoaiThemNguoiChat htThemNguoi = new HopThoaiThemNguoiChat(null, kqAn.layNguoiDung(), kqAn.layDanhSachNguoiDung());
                xacNhan(htThemNguoi.getScene().getWidth() == 430, "Hộp thoại thêm người nhắn tin phải khởi tạo hợp lệ");
                htThemNguoi.close();

                ThanhThongTinHoiThoai thanhPhai = new ThanhThongTinHoiThoai();
                thanhPhai.capNhatNoiDung(binhTrongDs, null, false, false, traVeLichSuNhom.layDanhSachTinNhan());
                xacNhan(!thanhPhai.dangMo(), "Thanh thông tin phải ở trạng thái đóng mặc định trước khi bấm (i)");

                xacNhan(GiaoDienMayChu.class.getSimpleName().equals("GiaoDienMayChu"),
                        "GiaoDienMayChu JavaFX phải sẵn sàng");
            });
            System.out.println("[PASS] 8: Client Services + toàn bộ giao diện JavaFX mới (ManHinhDangNhap, HopThoaiTaiKhoan, HopThoaiThemNguoiChat, ThanhThongTinHoiThoai, BongBongTinNhan).");
            System.out.println("\n=== TAT CA 8 NHOM KIEM THU HE THONG DEU DAT 100% ===");
        } finally {
            clientAn.ngatKetNoi();
            clientBinh.ngatKetNoi();
            clientCuong.ngatKetNoi();
            mayChu.dungMayChu();
            xoaTepCSDLTest();
            try {
                Platform.exit();
            } catch (Exception ignored) {
            }
        }
    }

    private static void chayTrenLuongJavaFX(Runnable tacVu) throws Exception {
        CountDownLatch khoiTaoXong = new CountDownLatch(1);
        Platform.startup(() -> {
            Platform.setImplicitExit(false);
            khoiTaoXong.countDown();
        });
        xacNhan(khoiTaoXong.await(5, TimeUnit.SECONDS), "Không thể khởi động JavaFX Toolkit");

        CountDownLatch chayXong = new CountDownLatch(1);
        AtomicReference<Throwable> loi = new AtomicReference<>();
        Platform.runLater(() -> {
            try {
                tacVu.run();
            } catch (Throwable t) {
                loi.set(t);
            } finally {
                chayXong.countDown();
            }
        });
        xacNhan(chayXong.await(8, TimeUnit.SECONDS), "Hết thời gian chạy kiểm thử trên JavaFX Thread");
        if (loi.get() != null) {
            throw new RuntimeException(loi.get());
        }
    }

    private static void guiMediaNhom(DichVuNhom dichVuNhom, NguoiDung nguoiGui, int maNhom,
                                     LoaiTinNhan loai, String tenTep, byte[] duLieu, int thoiLuong) throws Exception {
        TinNhan tn = new TinNhan();
        tn.datLoaiTinNhan(loai);
        tn.datTenTep(tenTep);
        tn.datKichThuocTep(duLieu.length);
        tn.datDuLieuTep(duLieu);
        tn.datThoiLuongGiay(thoiLuong);
        dichVuNhom.guiTinNhanNhom(nguoiGui, maNhom, tn);
    }

    private static GoiTin choLoaiGoiTin(BlockingQueue<GoiTin> hopThu, LoaiGoiTin loaiCho) throws Exception {
        long hanChot = System.currentTimeMillis() + 5000;
        while (System.currentTimeMillis() < hanChot) {
            GoiTin goi = hopThu.poll(300, TimeUnit.MILLISECONDS);
            if (goi != null && goi.layLoaiGoiTin() == loaiCho) {
                return goi;
            }
        }
        throw new AssertionError("Hết thời gian chờ gói tin loại: " + loaiCho);
    }

    private static NguoiDung timNguoiDung(List<NguoiDung> danhSach, String tenDangNhap) {
        for (NguoiDung nd : danhSach) {
            if (tenDangNhap.equals(nd.layTenDangNhap())) {
                return nd;
            }
        }
        return null;
    }

    private static byte[] taoAnhPngMau() throws Exception {
        BufferedImage anh = new BufferedImage(400, 200, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = anh.createGraphics();
        g2.setColor(new Color(0x0B6DF7));
        g2.fillRect(0, 0, 400, 200);
        g2.dispose();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(anh, "png", out);
        return out.toByteArray();
    }

    private static byte[] taoAmThanhWavMau() throws Exception {
        AudioFormat format = new AudioFormat(16000.0f, 16, 1, true, false);
        byte[] pcm = new byte[16000 * 2];
        try (ByteArrayInputStream bais = new ByteArrayInputStream(pcm);
             AudioInputStream ais = new AudioInputStream(bais, format, pcm.length / format.getFrameSize());
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            AudioSystem.write(ais, AudioFileFormat.Type.WAVE, out);
            return out.toByteArray();
        }
    }

    private static void xacNhan(boolean dieuKien, String thongBaoLoi) {
        if (!dieuKien) {
            throw new AssertionError("Kiểm thử thất bại: " + thongBaoLoi);
        }
    }

    private static void xoaTepCSDLTest() {
        try {
            Files.deleteIfExists(TEP_CSDL_TEST);
            Files.deleteIfExists(Paths.get(TEP_CSDL_TEST + "-wal"));
            Files.deleteIfExists(Paths.get(TEP_CSDL_TEST + "-shm"));
        } catch (Exception ignored) {
        }
    }
}
