package com.example.common;

public class CreateRoomRequest {
    private String roomName;
    private String password; // mật khẩu phòng

    public CreateRoomRequest() {
    }

    public CreateRoomRequest(String roomName, String password) {
        this.roomName = roomName;
        this.password = password;
    }

    public String getRoomName() {
        return roomName;
    }

    public String getPassword() {
        return password;
    }
}
