package com.example.controller;

import com.example.client.MainApp;
import com.example.common.ChatMessage;
import com.example.common.CreateRoomResult;
import com.example.common.JoinRoomResult;
import com.example.common.RoomInfo;
import com.example.model.UserSession;
import com.example.network.NetworkClient;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;

public class LobbyController {

    @FXML
    private TextArea chatArea;

    @FXML
    private TextField chatInputField;

    @FXML
    private Label usernameLabel;

    @FXML
    private ListView<String> roomListView;

    // lưu lại danh sách phòng hiện tại để biết id khi join
    private RoomInfo[] currentRooms = new RoomInfo[0];

    // được gọi từ MainApp.showLobbyScene(username)
    public void setUsername(String username) {
        System.out.println("LobbyController.setUsername: " + username);
        usernameLabel.setText(username);
        loadRooms();
    }

    @FXML
    private void initialize() {
        System.out.println("LobbyController.initialize");

        if (UserSession.isLoggedIn()) {
            usernameLabel.setText(UserSession.getUsername());
            loadRooms();
        }

        setupChat();
    }

    // ================== CHAT ==================

    private void setupChat() {
        try {
            NetworkClient client = MainApp.getNetworkClient();
            client.setChatHandler(this::onChatReceived);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void onChatReceived(ChatMessage msg) {
        if (chatArea == null) return;

        String sender = msg.getSender() == null ? "Server" : msg.getSender();
        String line = String.format("[%s]: %s", sender, msg.getContent());
        chatArea.appendText(line + "\n");
    }

    @FXML
    private void onSendChatClicked() {
        if (chatInputField == null) return;

        String text = chatInputField.getText().trim();
        if (text.isEmpty()) {
            return;
        }
        NetworkClient client = MainApp.getNetworkClient();
        client.sendChat(text);
        chatInputField.clear();
    }

    // ================== ROOM LIST ==================

    private void loadRooms() {
        System.out.println("loadRooms called");
        try {
            MainApp.getNetworkClient().requestRoomList(rooms -> {
                System.out.println("Room list received, count = " + (rooms == null ? 0 : rooms.length));

                currentRooms = rooms != null ? rooms : new RoomInfo[0];
                String[] items = new String[currentRooms.length];
                for (int i = 0; i < currentRooms.length; i++) {
                    RoomInfo r = currentRooms[i];
                    String lock = r.isHasPassword() ? "🔒" : "🔓";
items[i] = String.format("%s #%d | %s | Chủ phòng: %s | %d/%d %s",
        lock,
        r.getId(),
        r.getName(),
        r.getHostUsername(),
        r.getCurrentPlayers(),
        r.getMaxPlayers(),
        r.isInGame() ? "(Đang chơi)" : "");

                }
                roomListView.setItems(FXCollections.observableArrayList(items));
            });
        } catch (Exception e) {
            e.printStackTrace();
            showError("Lỗi tải danh sách phòng: " + e.getMessage());
        }
    }

    @FXML
    private void onRefreshClicked() {
        System.out.println("onRefreshClicked");
        loadRooms();
    }

    @FXML
private void onCreateRoomClicked() {
    System.out.println("onCreateRoomClicked");

    // Hỏi tên phòng
    TextInputDialog nameDialog = new TextInputDialog("Phòng của " + UserSession.getUsername());
    nameDialog.setTitle("Tạo phòng");
    nameDialog.setHeaderText(null);
    nameDialog.setContentText("Tên phòng:");

    nameDialog.showAndWait().ifPresent(roomNameInput -> {
        String roomName = roomNameInput.trim();
        if (roomName.isEmpty()) {
            showError("Tên phòng không được để trống");
            return;
        }

        // Hỏi mật khẩu phòng
        TextInputDialog passDialog = new TextInputDialog();
        passDialog.setTitle("Mật khẩu phòng");
        passDialog.setHeaderText("Đặt mật khẩu cho phòng");
        passDialog.setContentText("Mật khẩu:");

        passDialog.showAndWait().ifPresent(pwInput -> {
            String password = pwInput.trim();
            if (password.length() < 3) {
                showError("Mật khẩu phải có ít nhất 3 ký tự");
                return;
            }

            MainApp.getNetworkClient().createRoom(roomName, password, this::handleCreateRoomResult);
        });
    });
}


    private void handleCreateRoomResult(CreateRoomResult result) {
        System.out.println("handleCreateRoomResult: success=" + result.isSuccess());
        if (result.isSuccess()) {
            showInfo("Tạo phòng thành công: " + result.getRoom().getName());
            loadRooms();
        } else {
            showError(result.getMessage());
        }
    }

    @FXML
private void onJoinRoomClicked() {
    System.out.println("onJoinRoomClicked");
    int index = roomListView.getSelectionModel().getSelectedIndex();
    if (index < 0 || index >= currentRooms.length) {
        showError("Vui lòng chọn một phòng để vào");
        return;
    }

    RoomInfo room = currentRooms[index];
    String password = null;

    if (room.isHasPassword()) {
        TextInputDialog pwdDialog = new TextInputDialog();
        pwdDialog.setTitle("Nhập mật khẩu phòng");
        pwdDialog.setHeaderText("Phòng này được bảo vệ bằng mật khẩu");
        pwdDialog.setContentText("Mật khẩu:");

        var opt = pwdDialog.showAndWait();
        if (opt.isEmpty()) {
            // người dùng bấm Cancel => không join
            return;
        }
        password = opt.get().trim();
    }

    MainApp.getNetworkClient().joinRoom(room.getId(), password, this::handleJoinRoomResult);
}


    private void handleJoinRoomResult(JoinRoomResult result) {
        System.out.println("handleJoinRoomResult: success=" + result.isSuccess());
        if (result.isSuccess()) {
            showInfo("Bạn đã vào phòng: " + result.getRoom().getName()
                    + " (#" + result.getRoom().getId() + ")");
            // TODO: sau này chuyển sang màn hình game
        } else {
            showError(result.getMessage());
            loadRooms(); // reload để cập nhật trạng thái phòng
        }
    }

    // ================== LOGOUT ==================

    @FXML
    private void onLogoutClicked() {
        System.out.println("onLogoutClicked");
        UserSession.clear();
        try {
            MainApp.showLoginScene();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================== DIALOG ==================

    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Thông báo");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Lỗi");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
    @FXML
private void onQuickPlayClicked() {
    System.out.println("onQuickPlayClicked");
    try {
        MainApp.getNetworkClient().sendQuickPlay(result -> {
            if (result.isSuccess()) {
                RoomInfo room = result.getRoom();
                showInfo("Đã vào phòng nhanh: " + room.getName()
                        + " (#" + room.getId() + ")");
                loadRooms();
                // TODO: sau này chuyển thẳng sang màn hình game của phòng đó
            } else {
                showError(result.getMessage());
            }
        });
    } catch (Exception e) {
        e.printStackTrace();
        showError("Lỗi khi gửi yêu cầu chơi nhanh: " + e.getMessage());
    }
}

}
