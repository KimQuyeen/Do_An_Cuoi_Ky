package com.example.common;

public class JoinRoomResult {
    private boolean success;
    private String message;
    private RoomInfo room;

    public JoinRoomResult() {
    }

    public JoinRoomResult(boolean success, String message, RoomInfo room) {
        this.success = success;
        this.message = message;
        this.room = room;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public RoomInfo getRoom() { return room; }
}
