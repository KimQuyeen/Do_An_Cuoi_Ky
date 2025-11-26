package com.example.service;

import com.example.common.RoomInfo;
import com.example.model.Room;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
public class RoomService {

    private static final RoomService INSTANCE = new RoomService();
    public static RoomService getInstance() { return INSTANCE; }

    private final ConcurrentHashMap<Integer, Room> rooms = new ConcurrentHashMap<>();
    private final AtomicInteger roomIdGenerator = new AtomicInteger(1);

    private RoomService() {}

    public synchronized Room createRoom(String hostUsername, String roomName, String password) {
        int id = roomIdGenerator.getAndIncrement();
        Room room = new Room(id, roomName, hostUsername, password);
        rooms.put(id, room);
        return room;
    }

    // overload để QuickPlay hoặc chỗ cũ vẫn dùng được nếu không pass password
    public synchronized Room createRoom(String hostUsername, String roomName) {
        return createRoom(hostUsername, roomName, null);
    }

    public synchronized Room findRoom(int id) {
        return rooms.get(id);
    }

    public synchronized RoomInfo[] getRoomInfos() {
        List<RoomInfo> list = new ArrayList<>();
        for (Room r : rooms.values()) {
            list.add(r.toRoomInfo());
        }
        return list.toArray(new RoomInfo[0]);
    }

    // quickPlay có thể vẫn tạo phòng không password
    public synchronized Room quickPlay(String username) {
        for (Room r : rooms.values()) {
            if (!r.isInGame() && r.canJoin() && !r.hasPassword()) {
                r.join();
                return r;
            }
        }
        return createRoom(username, "Phòng nhanh của " + username, null);
    }
}
