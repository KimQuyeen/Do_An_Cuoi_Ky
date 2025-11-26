package com.example.common;

public enum MessageType {
    LOGIN,
    LOGIN_RESULT,

    ROOM_LIST_REQUEST,
    ROOM_LIST,

    CREATE_ROOM,
    CREATE_ROOM_RESULT,

    JOIN_ROOM,
    JOIN_ROOM_RESULT,

    REGISTER,
    REGISTER_RESULT,
    GLOBAL_ANNOUNCEMENT,
    CHAT_GLOBAL,

    QUICK_PLAY,          // client -> server: yêu cầu chơi nhanh
    QUICK_PLAY_RESULT,   // server -> client: kết quả quick play

    ONLINE_USERS_REQUEST, // client/admin yêu cầu danh sách online (để dành)
    ONLINE_USERS_LIST 
}
