package com.example.smssimulator;

/** Một tin nhắn mô phỏng đã "gửi". */
public final class Message {
    public final long id;
    public final String address;
    public final String body;
    public final long timestamp;

    public Message(long id, String address, String body, long timestamp) {
        this.id = id;
        this.address = address;
        this.body = body;
        this.timestamp = timestamp;
    }
}
