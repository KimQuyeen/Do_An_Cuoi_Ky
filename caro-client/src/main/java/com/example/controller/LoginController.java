package com.example.controller;

import com.example.client.MainApp;
import com.example.common.LoginResult;
import com.example.model.UserSession;
import com.example.network.NetworkClient;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private void onLoginButtonClicked() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Vui lòng nhập đầy đủ tài khoản và mật khẩu");
            return;
        }

        errorLabel.setText("Đang đăng nhập...");

        NetworkClient client = MainApp.getNetworkClient();
        client.sendLogin(username, password, this::handleLoginResult);
    }

    private void handleLoginResult(LoginResult result) {
        if (result.isSuccess()) {
            errorLabel.setText("");
            // lưu username vào session
            UserSession.setUsername(result.getUsername());
            try {
                MainApp.showLobbyScene(result.getUsername());
            } catch (Exception e) {
                e.printStackTrace();
                showErrorDialog("Lỗi chuyển màn hình: " + e.getMessage());
            }
        } else {
            errorLabel.setText(result.getMessage());
        }
    }

    @FXML
    private void onRegisterButtonClicked() {
        try {
            MainApp.showRegisterScene();
        } catch (Exception e) {
            e.printStackTrace();
            showErrorDialog("Lỗi chuyển màn hình đăng ký: " + e.getMessage());
        }
    }

    private void showErrorDialog(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Lỗi");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
