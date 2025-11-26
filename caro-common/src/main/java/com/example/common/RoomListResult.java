package com.example.common;

public class RoomListResult {
    private RoomInfo[] rooms;

    public RoomListResult() {
    }

    public RoomListResult(RoomInfo[] rooms) {
        this.rooms = rooms;
    }

    public RoomInfo[] getRooms() {
        return rooms;
    }
}
