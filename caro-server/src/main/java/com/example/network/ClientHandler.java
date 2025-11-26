package com.example.network;

// nếu có quick play
import com.example.common.*;

import java.io.*;
import java.net.Socket;

import com.example.dao.UserDao;
import com.example.model.Room;
import com.example.service.RoomService;
import com.example.server.ClientRegistry;
import com.example.service.BanService;



public class ClientHandler implements Runnable {

    private final Socket socket;
    private final UserDao userDao = new UserDao();
    private final RoomService roomService = RoomService.getInstance();
    private BufferedReader in;
    private PrintWriter out;
    private String username; // tên user sau khi login thành công

    public ClientHandler(Socket socket) {
        this.socket = socket;
        ClientRegistry.registerConnection(this); // đăng ký connection vào registry

        try {
            in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** Để ClientRegistry / Admin gọi */
    public String getUsername() {
        return username;
    }

    /** Gửi raw JSON cho client (dùng khi broadcast announcement) */
    public void sendJson(String json) {
        if (out != null) {
            out.println(json);
        }
    }

    /** Đóng kết nối (dùng khi bị ban) */
    public void closeConnection() {
        try {
            socket.close();
        } catch (IOException ignored) {}
    }

    @Override
    public void run() {
        System.out.println("Client connected: " + socket.getRemoteSocketAddress());
        try {
            String line;
            while ((line = in.readLine()) != null) {
                handleMessage(line);
            }
        } catch (IOException e) {
            System.out.println("Client disconnected: " + socket.getRemoteSocketAddress());
        } finally {
            ClientRegistry.unregisterConnection(this);
            try {
                socket.close();
            } catch (IOException ignored) {}
        }
    }

    private void handleMessage(String json) {
        Message message = JsonUtils.fromJson(json, Message.class);
        switch (message.getType()) {
            case LOGIN:
                handleLogin(message.getPayload());
                break;
            case ROOM_LIST_REQUEST:
                handleRoomListRequest();
                break;
            case CREATE_ROOM:
                handleCreateRoom(message.getPayload());
                break;
            case JOIN_ROOM:
                handleJoinRoom(message.getPayload());
                break;
            case REGISTER:
                handleRegister(message.getPayload());
                break;
                case CHAT_GLOBAL:                       // <<< THÊM CASE NÀY
            handleChatGlobal(message.getPayload());
            break;
            case QUICK_PLAY:
            handleQuickPlay();
            break;

        
            default:
                break;
        }
    }

    private void handleQuickPlay() {
    if (username == null) {
        QuickPlayResult result = new QuickPlayResult(false,
                "Bạn chưa đăng nhập", null);
        Message resp = new Message(
                MessageType.QUICK_PLAY_RESULT,
                JsonUtils.toJson(result)
        );
        out.println(JsonUtils.toJson(resp));
        return;
    }

    Room room = roomService.quickPlay(username);
    QuickPlayResult result = new QuickPlayResult(
            true,
            "Đã tham gia phòng nhanh",
            room.toRoomInfo()
    );

    Message resp = new Message(
            MessageType.QUICK_PLAY_RESULT,
            JsonUtils.toJson(result)
    );
    out.println(JsonUtils.toJson(resp));
}


    // ============ REGISTER ============

    private void handleRegister(String payloadJson) {
        RegisterRequest req = JsonUtils.fromJson(payloadJson, RegisterRequest.class);

        boolean success;
        String msg;

        if (req.getUsername() == null || req.getUsername().isEmpty()
                || req.getPassword() == null || req.getPassword().isEmpty()) {

            success = false;
            msg = "Tài khoản / mật khẩu không được để trống";
        } else if (userDao.isUsernameTaken(req.getUsername())) {

            success = false;
            msg = "Tên đăng nhập đã tồn tại";
        } else {
            boolean created = userDao.createUser(req.getUsername(), req.getPassword());
            success = created;
            msg = created ? "Đăng ký thành công" : "Lỗi hệ thống, thử lại sau";
        }

        RegisterResult result = new RegisterResult(success, msg, req.getUsername());

        Message resp = new Message(
                MessageType.REGISTER_RESULT,
                JsonUtils.toJson(result)
        );
        out.println(JsonUtils.toJson(resp));
    }

    // ============ LOGIN ============

    private void handleLogin(String payloadJson) {
        LoginRequest req = JsonUtils.fromJson(payloadJson, LoginRequest.class);

        // kiểm tra bị ban
        if (BanService.isBanned(req.getUsername())) {
            LoginResult bannedResult = new LoginResult(
                    false,
                    "Tài khoản đã bị ban bởi quản trị viên",
                    req.getUsername()
            );
            Message bannedResp = new Message(
                    MessageType.LOGIN_RESULT,
                    JsonUtils.toJson(bannedResult)
            );
            out.println(JsonUtils.toJson(bannedResp));
            return;
        }

        boolean ok = userDao.checkLogin(req.getUsername(), req.getPassword());

        if (ok) {
            this.username = req.getUsername();
            ClientRegistry.userLoggedIn(username, this);
        }

        LoginResult result = new LoginResult(
                ok,
                ok ? "Đăng nhập thành công" : "Sai tài khoản hoặc mật khẩu",
                req.getUsername()
        );

        Message resp = new Message(
                MessageType.LOGIN_RESULT,
                JsonUtils.toJson(result)
        );
        out.println(JsonUtils.toJson(resp));
    }

    // ============ ROOM LIST ============

    private void handleRoomListRequest() {
        RoomInfo[] infos = roomService.getRoomInfos();
        RoomListResult result = new RoomListResult(infos);
        Message resp = new Message(
                MessageType.ROOM_LIST,
                JsonUtils.toJson(result)
        );
        out.println(JsonUtils.toJson(resp));
    }

    // ============ CREATE ROOM ============

    private void handleCreateRoom(String payloadJson) {
    if (username == null) {
        CreateRoomResult result = new CreateRoomResult(false,
                "Bạn chưa đăng nhập", null);
        Message resp = new Message(
                MessageType.CREATE_ROOM_RESULT,
                JsonUtils.toJson(result)
        );
        out.println(JsonUtils.toJson(resp));
        return;
    }

    CreateRoomRequest req = JsonUtils.fromJson(payloadJson, CreateRoomRequest.class);

    Room room = roomService.createRoom(username, req.getRoomName(), req.getPassword());

    CreateRoomResult result = new CreateRoomResult(
            true,
            "Tạo phòng thành công",
            room.toRoomInfo()
    );
    Message resp = new Message(
            MessageType.CREATE_ROOM_RESULT,
            JsonUtils.toJson(result)
    );
    out.println(JsonUtils.toJson(resp));
}


    // ============ JOIN ROOM ============

    private void handleJoinRoom(String payloadJson) {
    if (username == null) {
        JoinRoomResult result = new JoinRoomResult(false,
                "Bạn chưa đăng nhập", null);
        Message resp = new Message(
                MessageType.JOIN_ROOM_RESULT,
                JsonUtils.toJson(result)
        );
        out.println(JsonUtils.toJson(resp));
        return;
    }

    JoinRoomRequest req = JsonUtils.fromJson(payloadJson, JoinRoomRequest.class);
    Room room = roomService.findRoom(req.getRoomId());
    JoinRoomResult result;

    if (room == null) {
        result = new JoinRoomResult(false, "Phòng không tồn tại", null);
    } else if (!room.checkPassword(req.getPassword())) {
        result = new JoinRoomResult(false, "Sai mật khẩu phòng", room.toRoomInfo());
    } else if (!room.canJoin()) {
        result = new JoinRoomResult(false, "Phòng đã đầy hoặc đang chơi", room.toRoomInfo());
    } else {
        room.join();
        result = new JoinRoomResult(true, "Vào phòng thành công", room.toRoomInfo());
    }

    Message resp = new Message(
            MessageType.JOIN_ROOM_RESULT,
            JsonUtils.toJson(result)
    );
    out.println(JsonUtils.toJson(resp));
}


    private void handleChatGlobal(String payloadJson) {
    // payload từ client: chỉ cần content, không tin username
    ChatMessage incoming = JsonUtils.fromJson(payloadJson, ChatMessage.class);
    String content = incoming.getContent();

    if (content == null || content.trim().isEmpty()) {
        return;
    }

    // Lấy tên user thực tế từ server để tránh client giả mạo sender
    String senderName = (username != null) ? username : "Ẩn danh";

    ChatMessage safeMsg = new ChatMessage(senderName, content.trim());

    Message broadcast = new Message(
            MessageType.CHAT_GLOBAL,
            JsonUtils.toJson(safeMsg)
    );

    ClientRegistry.broadcastMessage(broadcast);
}

}
