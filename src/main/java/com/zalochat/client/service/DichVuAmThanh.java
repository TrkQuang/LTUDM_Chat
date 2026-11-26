package com.zalochat.client.service;

import javafx.application.Platform;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.TargetDataLine;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

/**
 * Dịch vụ ghi âm từ micro thành định dạng WAV, chọn tệp .wav và phát lại trực tiếp trong app.
 */
public class DichVuAmThanh {
    private static final AudioFormat DINH_DANG_WAV = new AudioFormat(
            16000.0f, 16, 1, true, false
    );

    private TargetDataLine microLine;
    private ByteArrayOutputStream boDemPcm;
    private Thread luongGhiAm;
    private volatile boolean dangGhiAm = false;

    private Clip clipDangPhat;
    private Runnable khiKetThucClipHienTai;

    /**
     * Mở micro và bắt đầu thu âm vào bộ nhớ đệm.
     */
    public synchronized void batDauGhiAm() throws LineUnavailableException {
        if (dangGhiAm) {
            return;
        }
        DataLine.Info thongTinLine = new DataLine.Info(TargetDataLine.class, DINH_DANG_WAV);
        if (!AudioSystem.isLineSupported(thongTinLine)) {
            throw new LineUnavailableException("Thiết bị không hỗ trợ ghi âm định dạng 16kHz 16-bit.");
        }

        microLine = (TargetDataLine) AudioSystem.getLine(thongTinLine);
        microLine.open(DINH_DANG_WAV);
        microLine.start();

        boDemPcm = new ByteArrayOutputStream();
        dangGhiAm = true;

        luongGhiAm = new Thread(() -> {
            byte[] mangTam = new byte[4096];
            while (dangGhiAm && microLine != null) {
                int soByteDoc = microLine.read(mangTam, 0, mangTam.length);
                if (soByteDoc > 0) {
                    boDemPcm.write(mangTam, 0, soByteDoc);
                }
            }
        }, "ZaloAudio-Recorder");
        luongGhiAm.setDaemon(true);
        luongGhiAm.start();
    }

    /**
     * Dừng thu âm, đóng micro và đóng gói dữ liệu thành mảng byte .wav chuẩn.
     */
    public synchronized byte[] dungGhiAmVaLayDuLieuWav() {
        if (!dangGhiAm) {
            return null;
        }
        dangGhiAm = false;
        if (microLine != null) {
            microLine.stop();
            microLine.close();
        }
        if (luongGhiAm != null) {
            try {
                luongGhiAm.join(500);
            } catch (InterruptedException ignored) {
            }
        }

        byte[] duLieuPcm = boDemPcm != null ? boDemPcm.toByteArray() : new byte[0];
        if (duLieuPcm.length == 0) {
            return null;
        }

        try (ByteArrayInputStream luongPcm = new ByteArrayInputStream(duLieuPcm);
             AudioInputStream luongAmThanh = new AudioInputStream(
                     luongPcm, DINH_DANG_WAV, duLieuPcm.length / DINH_DANG_WAV.getFrameSize());
             ByteArrayOutputStream luongWav = new ByteArrayOutputStream()) {
            AudioSystem.write(luongAmThanh, AudioFileFormat.Type.WAVE, luongWav);
            return luongWav.toByteArray();
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Kiểm tra hiện tại có đang ghi âm từ micro hay không.
     */
    public boolean dangGhiAm() {
        return dangGhiAm;
    }

    /**
     * Mở bộ chọn tệp âm thanh định dạng WAV có sẵn trên máy tính.
     */
    public static File chonTepAmThanhWav(Window cuaSoCha) {
        FileChooser boChon = new FileChooser();
        boChon.setTitle("Chọn tệp âm thanh WAV");
        boChon.getExtensionFilters().add(new FileChooser.ExtensionFilter("Âm thanh WAV (*.wav)", "*.wav"));
        return DichVuTepTin.kiemTraTepHopLe(cuaSoCha, boChon.showOpenDialog(cuaSoCha));
    }

    /**
     * Tính thời lượng phát (tính bằng giây) của một mảng byte WAV.
     */
    public static int tinhThoiLuongGiay(byte[] duLieuWav) {
        if (duLieuWav == null || duLieuWav.length == 0) {
            return 0;
        }
        try (AudioInputStream ais = AudioSystem.getAudioInputStream(new ByteArrayInputStream(duLieuWav))) {
            AudioFormat format = ais.getFormat();
            long soKhung = ais.getFrameLength();
            if (soKhung > 0 && format.getFrameRate() > 0) {
                return Math.max(1, Math.round(soKhung / format.getFrameRate()));
            }
        } catch (Exception ignored) {
        }
        return 1;
    }

    /**
     * Định dạng số giây sang chuỗi mm:ss.
     */
    public static String dinhDangThoiLuong(int soGiay) {
        int phut = Math.max(0, soGiay) / 60;
        int giay = Math.max(0, soGiay) % 60;
        return String.format("%02d:%02d", phut, giay);
    }

    /**
     * Phát trực tiếp âm thanh .wav bằng Clip của Java Sound API.
     */
    public synchronized void phatAmThanh(byte[] duLieuWav, Runnable khiKetThuc) throws Exception {
        dungPhatAmThanh();
        if (duLieuWav == null || duLieuWav.length == 0) {
            throw new IllegalArgumentException("Dữ liệu âm thanh trống.");
        }

        AudioInputStream ais = AudioSystem.getAudioInputStream(new ByteArrayInputStream(duLieuWav));
        Clip clipMoi = AudioSystem.getClip();
        clipMoi.open(ais);
        this.clipDangPhat = clipMoi;
        this.khiKetThucClipHienTai = khiKetThuc;

        clipMoi.addLineListener(suKien -> {
            if (suKien.getType() == LineEvent.Type.STOP) {
                synchronized (DichVuAmThanh.this) {
                    if (clipDangPhat == clipMoi) {
                        clipMoi.close();
                        clipDangPhat = null;
                        Runnable callback = khiKetThucClipHienTai;
                        khiKetThucClipHienTai = null;
                        if (callback != null) {
                            Platform.runLater(callback);
                        }
                    }
                }
            }
        });
        clipMoi.start();
    }

    /**
     * Dừng phát âm thanh hiện tại nếu đang phát.
     */
    public synchronized void dungPhatAmThanh() {
        if (clipDangPhat != null) {
            Clip clipCu = clipDangPhat;
            Runnable callbackCu = khiKetThucClipHienTai;
            clipDangPhat = null;
            khiKetThucClipHienTai = null;
            clipCu.stop();
            clipCu.close();
            if (callbackCu != null) {
                Platform.runLater(callbackCu);
            }
        }
    }
}
