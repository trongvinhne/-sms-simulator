package com.example.smssimulator;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

/**
 * Thành phần bắt buộc ("trả lời nhanh khi từ chối cuộc gọi") cho ứng dụng SMS mặc định.
 * Cố ý KHÔNG gửi gì và không tự động trả lời.
 */
public class RespondViaMessageService extends Service {
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        stopSelf(startId);
        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
