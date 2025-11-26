package com.example.common;

public class RoomInfo {
    private int id;
    private String name;
    private String hostUsername;
    private int currentPlayers;
    private int maxPlayers;
    private boolean inGame;

    private boolean hasPassword;   // << mới thêm

    public RoomInfo() {
    }

    public RoomInfo(int id,
                    String name,
                    String hostUsername,
                    int currentPlayers,
                    int maxPlayers,
                    boolean inGame,
                    boolean hasPassword) {
        this.id = id;
        this.name = name;
        this.hostUsername = hostUsername;
        this.currentPlayers = currentPlayers;
        this.maxPlayers = maxPlayers;
        this.inGame = inGame;
        this.hasPassword = hasPassword;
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

    public boolean isHasPassword() {
        return hasPassword;
    }
}
