package com.example.model;

import com.example.common.RoomInfo;

public class Room {
    private int id;
    private String name;
    private String hostUsername;

    private int currentPlayers;
    private int maxPlayers;
    private boolean inGame;

    private String password;  // mật khẩu phòng (có thể null / rỗng)

    public Room(int id, String name, String hostUsername, String password) {
        this.id = id;
        this.name = name;
        this.hostUsername = hostUsername;
        this.password = password;

        this.maxPlayers = 2;
        this.currentPlayers = 1;
        this.inGame = false;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getHostUsername() {
        return hostUsername;
    }

    public int getCurrentPlayers() {
        return currentPlayers;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public boolean isInGame() {
        return inGame;
    }

    public boolean canJoin() {
        return !inGame && currentPlayers < maxPlayers;
    }

    public void join() {
        if (canJoin()) {
            currentPlayers++;
        }
    }

    public boolean hasPassword() {
        return password != null && !password.isEmpty();
    }

    public boolean checkPassword(String input) {
        // nếu phòng không đặt password => ai cũng vào được
        if (!hasPassword()) return true;
        if (input == null) return false;
        return password.equals(input);
    }

    public RoomInfo toRoomInfo() {
        return new RoomInfo(
                id,
                name,
                hostUsername,
                currentPlayers,
                maxPlayers,
                inGame,
                hasPassword()   // << mới thêm
        );
    }
}
