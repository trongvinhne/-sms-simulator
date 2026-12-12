package com.example.smssimulator;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Thành phần bắt buộc (WAP push / MMS) cho ứng dụng SMS mặc định.
 * Cố ý KHÔNG làm gì.
 */
public class MmsDeliverReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        // Không xử lý. Ứng dụng này chỉ mô phỏng.
    }
}
