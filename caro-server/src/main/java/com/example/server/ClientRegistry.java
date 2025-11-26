package com.example.server;

import com.example.common.Announcement;
import com.example.common.JsonUtils;
import com.example.common.Message;
import com.example.common.MessageType;
import com.example.network.ClientHandler;
import com.example.common.Message;
import com.example.common.JsonUtils;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ClientRegistry {

    private static final Set<ClientHandler> connections =
            Collections.newSetFromMap(new ConcurrentHashMap<>());

    private static final ConcurrentHashMap<String, ClientHandler> onlineUsers =
            new ConcurrentHashMap<>();

    public static void registerConnection(ClientHandler handler) {
        connections.add(handler);
    }

    public static void unregisterConnection(ClientHandler handler) {
        connections.remove(handler);
        String username = handler.getUsername();
        if (username != null) {
            onlineUsers.remove(username);
        }
    }

    public static void userLoggedIn(String username, ClientHandler handler) {
        onlineUsers.put(username, handler);
    }

    public static void userLoggedOut(String username) {
        if (username != null) {
            onlineUsers.remove(username);
        }
    }

    public static String[] getOnlineUsernames() {
        return onlineUsers.keySet().toArray(new String[0]);
    }

    public static void broadcastAnnouncement(String text) {
        Announcement ann = new Announcement(text);
        Message msg = new Message(
                MessageType.GLOBAL_ANNOUNCEMENT,
                JsonUtils.toJson(ann)
        );
        String json = JsonUtils.toJson(msg);
        for (ClientHandler handler : connections) {
            handler.sendJson(json);
        }
    }

    public static void kickUser(String username) {
        ClientHandler handler = onlineUsers.get(username);
        if (handler != null) {
            handler.closeConnection();
        }
    }
    public static void broadcastMessage(Message msg) {
    String json = JsonUtils.toJson(msg);
    for (ClientHandler handler : connections) {
        handler.sendJson(json);
    }
}

}
