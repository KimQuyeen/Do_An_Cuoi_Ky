package com.example.network;

import com.example.common.CreateRoomRequest;
import com.example.common.CreateRoomResult;
import com.example.common.JoinRoomRequest;
import com.example.common.JoinRoomResult;
import com.example.common.JsonUtils;
import com.example.common.LoginRequest;
import com.example.common.LoginResult;
import com.example.common.Message;
import com.example.common.MessageType;
import com.example.common.RoomInfo;
import com.example.common.RoomListResult;
import com.example.common.RegisterRequest;
import com.example.common.RegisterResult;
import com.example.common.Announcement;
import com.example.common.ChatMessage;
import com.example.common.QuickPlayResult;




import javafx.application.Platform;

import java.io.*;
import java.net.Socket;
import java.util.function.Consumer;

public class NetworkClient {
private Consumer<QuickPlayResult> quickPlayHandler;

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    // callback cho các loại message
    private Consumer<LoginResult> loginResultHandler;
    private Consumer<RoomInfo[]> roomListHandler;
    private Consumer<CreateRoomResult> createRoomHandler;
    private Consumer<JoinRoomResult> joinRoomHandler;
    private Consumer<RegisterResult> registerHandler;
    private Consumer<ChatMessage> chatHandler;

    public NetworkClient(String host, int port) throws IOException {
        socket = new Socket(host, port);
        out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
        in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        listen();
    }

    public void setChatHandler(Consumer<ChatMessage> handler) {
        this.chatHandler = handler;
    }

    private void listen() {
        Thread t = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    handleMessage(line);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        t.setDaemon(true);
        t.start();
    }

    private void handleMessage(String json) {
        Message msg = JsonUtils.fromJson(json, Message.class);
        System.out.println("Client received: " + msg.getType());

        switch (msg.getType()) {
            case LOGIN_RESULT: {
                LoginResult result = JsonUtils.fromJson(msg.getPayload(), LoginResult.class);
                if (loginResultHandler != null) {
                    Platform.runLater(() -> loginResultHandler.accept(result));
                }
                break;
            }

            case ROOM_LIST: {
                RoomListResult result = JsonUtils.fromJson(msg.getPayload(), RoomListResult.class);
                if (roomListHandler != null) {
                    RoomInfo[] rooms = result != null ? result.getRooms() : new RoomInfo[0];
                    Platform.runLater(() -> roomListHandler.accept(rooms));
                }
                break;
            }

            case CREATE_ROOM_RESULT: {
                CreateRoomResult result = JsonUtils.fromJson(msg.getPayload(), CreateRoomResult.class);
                if (createRoomHandler != null) {
                    Platform.runLater(() -> createRoomHandler.accept(result));
                }
                break;
            }

            case JOIN_ROOM_RESULT: {
                JoinRoomResult result = JsonUtils.fromJson(msg.getPayload(), JoinRoomResult.class);
                if (joinRoomHandler != null) {
                    Platform.runLater(() -> joinRoomHandler.accept(result));
                }
                break;
            }

            case REGISTER_RESULT: {
                RegisterResult result = JsonUtils.fromJson(msg.getPayload(), RegisterResult.class);
                if (registerHandler != null) {
                    Platform.runLater(() -> registerHandler.accept(result));
                }
                break;
            }

            case GLOBAL_ANNOUNCEMENT: {   // chỉ còn 1 case này
                Announcement ann = JsonUtils.fromJson(msg.getPayload(), Announcement.class);
                if (chatHandler != null) {
                    ChatMessage cm = new ChatMessage("SERVER", ann.getMessage());
                    Platform.runLater(() -> chatHandler.accept(cm));
                } else {
                    System.out.println("[THÔNG BÁO TỪ SERVER] " + ann.getMessage());
                }
                break;
            }

            case CHAT_GLOBAL: {
                ChatMessage cm = JsonUtils.fromJson(msg.getPayload(), ChatMessage.class);
                if (chatHandler != null) {
                    Platform.runLater(() -> chatHandler.accept(cm));
                } else {
                    System.out.println("[CHAT] " + cm.getSender() + ": " + cm.getContent());
                }
                break;
            }

            case QUICK_PLAY_RESULT: {
    QuickPlayResult result = JsonUtils.fromJson(msg.getPayload(), QuickPlayResult.class);
    if (quickPlayHandler != null) {
        Platform.runLater(() -> quickPlayHandler.accept(result));
    }
    break;
}


            default:
                // chưa xử lý các type khác
                break;
        }
    }

    private void send(Message msg) {
        String json = JsonUtils.toJson(msg);
        out.println(json);
        System.out.println("Client sent: " + msg.getType());
    }

    // ================== API cho Login ==================

    public void sendLogin(String username, String password, Consumer<LoginResult> handler) {
        this.loginResultHandler = handler;
        LoginRequest req = new LoginRequest(username, password);
        Message msg = new Message(MessageType.LOGIN, JsonUtils.toJson(req));
        send(msg);
    }

    // ================== API cho Register ==================

    public void sendRegister(String username, String password, Consumer<RegisterResult> handler) {
        this.registerHandler = handler;
        RegisterRequest req = new RegisterRequest(username, password);
        Message msg = new Message(MessageType.REGISTER, JsonUtils.toJson(req));
        send(msg);
    }

    // ================== API cho Chat ==================

    public void sendChat(String text) {
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        ChatMessage msg = new ChatMessage(null, text.trim());
        Message wrapper = new Message(
                MessageType.CHAT_GLOBAL,
                JsonUtils.toJson(msg)
        );
        send(wrapper);
    }

    // ================== API cho Lobby ==================

    public void requestRoomList(Consumer<RoomInfo[]> handler) {
        this.roomListHandler = handler;
        Message msg = new Message(MessageType.ROOM_LIST_REQUEST, "");
        send(msg);
    }

    public void createRoom(String roomName, String password, Consumer<CreateRoomResult> handler) {
    this.createRoomHandler = handler;
    CreateRoomRequest req = new CreateRoomRequest(roomName, password);
    Message msg = new Message(MessageType.CREATE_ROOM, JsonUtils.toJson(req));
    send(msg);
}


    public void joinRoom(int roomId, String password, Consumer<JoinRoomResult> handler) {
    this.joinRoomHandler = handler;
    JoinRoomRequest req = new JoinRoomRequest(roomId, password);
    Message msg = new Message(MessageType.JOIN_ROOM, JsonUtils.toJson(req));
    send(msg);
}

// overload cho chỗ nào chưa cần password (nếu muốn)
public void joinRoom(int roomId, Consumer<JoinRoomResult> handler) {
    joinRoom(roomId, null, handler);
}

    public void sendQuickPlay(Consumer<QuickPlayResult> handler) {
    this.quickPlayHandler = handler;
    Message msg = new Message(MessageType.QUICK_PLAY, "");
    send(msg);
}

}
