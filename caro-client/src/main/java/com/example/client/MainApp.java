package com.example.client;

import com.example.controller.LobbyController;
import com.example.network.NetworkClient;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static Stage primaryStage;
    private static NetworkClient networkClient;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;

        // Kết nối server
        networkClient = new NetworkClient("localhost", 5000);

        showLoginScene();

        primaryStage.setTitle("Caro Online - Client");
        primaryStage.show();
    }

    public static NetworkClient getNetworkClient() {
        return networkClient;
    }

    public static void showLoginScene() throws Exception {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/login-view.fxml"));
        Scene scene = new Scene(loader.load(), 900, 600);
        primaryStage.setScene(scene);
    }

    public static void showRegisterScene() throws Exception {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/register-view.fxml"));
        Scene scene = new Scene(loader.load(), 900, 600);
        primaryStage.setScene(scene);
    }

    public static void showLobbyScene(String username) throws Exception {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/lobby-view.fxml"));
        Scene scene = new Scene(loader.load(), 1100, 700);

        LobbyController controller = loader.getController();
        controller.setUsername(username);

        primaryStage.setScene(scene);
    }

    public static void main(String[] args) {
        launch();
    }
}
