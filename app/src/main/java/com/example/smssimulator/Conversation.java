package com.example.smssimulator;

/** Một cuộc trò chuyện (gom theo số điện thoại) kèm tin nhắn cuối cùng. */
public final class Conversation {
    public final String address;
    public final String lastBody;
    public final long lastTimestamp;

    public Conversation(String address, String lastBody, long lastTimestamp) {
        this.address = address;
        this.lastBody = lastBody;
        this.lastTimestamp = lastTimestamp;
    }
}
