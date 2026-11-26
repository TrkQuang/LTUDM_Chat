package com.zalochat.model;

/**
 * Biểu diễn trạng thái xử lý của tin nhắn đã gửi.
 */
public enum TrangThaiTinNhan {
    DA_GUI("Đã gửi"),
    DA_NHAN("Đã nhận"),
    DA_XEM("Đã xem");

    private final String tenHienThi;

    TrangThaiTinNhan(String tenHienThi) {
        this.tenHienThi = tenHienThi;
    }

    /**
     * Lấy nhãn tiếng Việt hiển thị dưới bong bóng tin nhắn.
     */
    public String layTenHienThi() {
        return tenHienThi;
    }
}
