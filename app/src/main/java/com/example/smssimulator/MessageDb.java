package com.example.smssimulator;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Lưu lịch sử tin nhắn mô phỏng trong SQLite cục bộ của ứng dụng.
 * Không dùng mạng, không dùng API SMS, không đọc SIM hay danh bạ.
 */
public final class MessageDb extends SQLiteOpenHelper {

    private static final String DB_NAME = "sms_simulator.db";
    private static final int DB_VERSION = 1;

    private static MessageDb instance;

    public static synchronized MessageDb get(Context context) {
        if (instance == null) {
            instance = new MessageDb(context.getApplicationContext());
        }
        return instance;
    }

    private MessageDb(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE messages ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "address TEXT NOT NULL, "
                + "body TEXT NOT NULL, "
                + "ts INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX idx_messages_address ON messages(address)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Chưa có thay đổi cấu trúc dữ liệu.
    }

    public Message insert(String address, String body) {
        long ts = System.currentTimeMillis();
        ContentValues values = new ContentValues();
        values.put("address", address);
        values.put("body", body);
        values.put("ts", ts);
        long id = getWritableDatabase().insertOrThrow("messages", null, values);
        return new Message(id, address, body, ts);
    }

    public List<Message> messagesFor(String address) {
        List<Message> out = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(
                "messages",
                new String[]{"id", "address", "body", "ts"},
                "address = ?",
                new String[]{address},
                null, null, "id ASC")) {
            while (c.moveToNext()) {
                out.add(new Message(c.getLong(0), c.getString(1), c.getString(2), c.getLong(3)));
            }
        }
        return out;
    }

    public List<Conversation> conversations() {
        String sql = "SELECT m.address, m.body, m.ts FROM messages m "
                + "INNER JOIN (SELECT MAX(id) AS mid FROM messages GROUP BY address) l "
                + "ON m.id = l.mid ORDER BY m.id DESC";
        List<Conversation> out = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(sql, null)) {
            while (c.moveToNext()) {
                out.add(new Conversation(c.getString(0), c.getString(1), c.getLong(2)));
            }
        }
        return out;
    }

    public void deleteConversation(String address) {
        getWritableDatabase().delete("messages", "address = ?", new String[]{address});
    }
}
