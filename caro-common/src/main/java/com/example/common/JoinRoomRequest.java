package com.example.common;

public class JoinRoomRequest {
    private int roomId;
    private String password; // mật khẩu do client nhập khi join

    public JoinRoomRequest() {
    }

    public JoinRoomRequest(int roomId, String password) {
        this.roomId = roomId;
        this.password = password;
    }

    public int getRoomId() {
        return roomId;
    }

    public String getPassword() {
        return password;
    }
}
