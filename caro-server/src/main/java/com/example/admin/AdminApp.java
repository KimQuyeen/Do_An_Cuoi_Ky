package com.example.admin;

import com.example.network.ServerMain;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class AdminApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // chạy server ở thread nền
        Thread serverThread = new Thread(() -> {
            try {
                ServerMain.startServer(); // ta sẽ thêm hàm static này
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();

        FXMLLoader loader = new FXMLLoader(AdminApp.class.getResource("/admin-view.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Caro Server Admin");
        stage.setScene(scene);
        stage.setWidth(900);
        stage.setHeight(550);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
