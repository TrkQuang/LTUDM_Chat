package com.zalochat.server.gui;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Lớp JavaFX Application khởi chạy giao diện quản lý và giám sát Server ZaloChat.
 */
public class KhoiChayServerFX extends Application {

    @Override
    public void start(Stage primaryStage) {
        GiaoDienMayChu giaoDienMayChu = new GiaoDienMayChu();
        giaoDienMayChu.show();
    }
}
