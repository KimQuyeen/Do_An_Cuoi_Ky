package com.example.controller;

import com.example.client.MainApp;
import com.example.common.RegisterResult;
import com.example.network.NetworkClient;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;

public class RegisterController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Label errorLabel;

    @FXML
    private void onRegisterClicked() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        String confirm  = confirmPasswordField.getText().trim();

        if (username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            errorLabel.setText("Vui lòng nhập đầy đủ thông tin");
            return;
        }

        if (!password.equals(confirm)) {
            errorLabel.setText("Mật khẩu nhập lại không khớp");
            return;
        }

        errorLabel.setText("Đang đăng ký...");

        NetworkClient client = MainApp.getNetworkClient();
        client.sendRegister(username, password, this::handleRegisterResult);
    }

    private void handleRegisterResult(RegisterResult result) {
        if (result.isSuccess()) {
            errorLabel.setText("");
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText(null);
            alert.setContentText("Đăng ký thành công! Bạn có thể đăng nhập với tài khoản: " + result.getUsername());
            alert.showAndWait();

            try {
                MainApp.showLoginScene();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            errorLabel.setText(result.getMessage());
        }
    }

    @FXML
    private void onBackToLoginClicked() {
        try {
            MainApp.showLoginScene();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
