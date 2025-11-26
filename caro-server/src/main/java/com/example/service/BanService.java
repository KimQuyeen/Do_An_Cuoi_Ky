package com.example.service;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class BanService {

    private static final Set<String> bannedUsers =
            Collections.newSetFromMap(new ConcurrentHashMap<>());

    public static void ban(String username) {
        bannedUsers.add(username.toLowerCase());
    }

    public static boolean isBanned(String username) {
        return bannedUsers.contains(username.toLowerCase());
    }
}
