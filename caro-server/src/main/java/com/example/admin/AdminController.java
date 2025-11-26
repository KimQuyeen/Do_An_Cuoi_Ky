package com.example.admin;

import com.example.common.RoomInfo;
import com.example.server.ClientRegistry;
import com.example.service.RoomService;
import com.example.service.BanService;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class AdminController {

    @FXML
    private ListView<String> onlineUsersList;

    @FXML
    private ListView<String> roomListView;

    @FXML
    private TextArea broadcastArea;

    @FXML
    private TextField broadcastField;

    @FXML
    private TextField warnUserField;

    @FXML
    private TextField warnMessageField;

    @FXML
    private TextField banUserField;

    @FXML
    private Label statusLabel;

    @FXML
    private void initialize() {
        refreshUsers();
        refreshRooms();
    }

    @FXML
    private void onRefreshUsers() {
        refreshUsers();
    }

    @FXML
    private void onRefreshRooms() {
        refreshRooms();
    }

    private void refreshUsers() {
        String[] users = ClientRegistry.getOnlineUsernames();
        onlineUsersList.getItems().setAll(users);
        statusLabel.setText("Đang online: " + users.length + " người chơi");
    }

    private void refreshRooms() {
        RoomInfo[] rooms = RoomService.getInstance().getRoomInfos();
        roomListView.getItems().clear();
        for (RoomInfo r : rooms) {
            String text = String.format("#%d | %s | Chủ: %s | %d/%d %s",
                    r.getId(), r.getName(), r.getHostUsername(),
                    r.getCurrentPlayers(), r.getMaxPlayers(),
                    r.isInGame() ? "(Đang chơi)" : "");
            roomListView.getItems().add(text);
        }
    }

    @FXML
    private void onSendBroadcast() {
        String content = broadcastField.getText().trim();
        if (content.isEmpty()) {
            return;
        }
        ClientRegistry.broadcastAnnouncement(content);
        broadcastArea.appendText("[ADMIN]: " + content + "\n");
        broadcastField.clear();
        statusLabel.setText("Đã gửi thông báo tới tất cả người chơi.");
    }

    @FXML
    private void onWarnUser() {
        String user = warnUserField.getText().trim();
        String msg  = warnMessageField.getText().trim();
        if (user.isEmpty() || msg.isEmpty()) {
            statusLabel.setText("Vui lòng nhập username và nội dung cảnh báo.");
            return;
        }

        // đơn giản: gửi thông báo toàn server (sau này có thể gửi riêng)
        ClientRegistry.broadcastAnnouncement("[CẢNH BÁO tới " + user + "]: " + msg);
        broadcastArea.appendText("[WARN " + user + "]: " + msg + "\n");
        statusLabel.setText("Đã phát cảnh báo (toàn server).");
    }

    @FXML
    private void onBanUser() {
        String user = banUserField.getText().trim();
        if (user.isEmpty()) {
            statusLabel.setText("Vui lòng nhập username để ban.");
            return;
        }

        BanService.ban(user);
        ClientRegistry.kickUser(user);

        statusLabel.setText("Đã ban user: " + user);
        refreshUsers();
    }
}
