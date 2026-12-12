package com.example.smssimulator;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Thành phần bắt buộc để Android coi đây là ứng dụng SMS đủ điều kiện.
 * Cố ý KHÔNG làm gì: không đọc, không lưu, không trả lời tin nhắn thật.
 */
public class SmsDeliverReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        // Không xử lý. Ứng dụng này chỉ mô phỏng.
    }
}
