package com.zalochat.client.gui;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Lớp JavaFX Application khởi chạy màn hình đăng nhập ZaloChat cho Client.
 */
public class KhoiChayClientFX extends Application {

    @Override
    public void start(Stage primaryStage) {
        ManHinhDangNhap manHinhDangNhap = new ManHinhDangNhap();
        manHinhDangNhap.show();
    }
}
