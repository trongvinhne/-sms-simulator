package com.example.smssimulator;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;
import java.util.Locale;

/**
 * Màn hình soạn tin / cuộc trò chuyện.
 * Bấm Gửi chỉ ghi tin nhắn vào cơ sở dữ liệu cục bộ: không gọi API gửi SMS,
 * không dùng mạng, không đọc SIM hay danh bạ.
 */
public class ChatActivity extends AppCompatActivity {

    public static final String EXTRA_ADDRESS = "address";
    private static final String STATE_ADDRESS = "state_address";

    private MessageDb db;
    private MessageAdapter adapter;
    private RecyclerView messageList;
    private View toRow;
    private EditText toInput;
    private EditText messageInput;

    /** null = đang soạn tin mới và chưa nhập số. */
    private String address;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        setSupportActionBar((MaterialToolbar) findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = MessageDb.get(this);
        toRow = findViewById(R.id.to_row);
        toInput = findViewById(R.id.input_to);
        messageInput = findViewById(R.id.input_message);
        messageList = findViewById(R.id.message_list);

        adapter = new MessageAdapter();
        LinearLayoutManager lm = new LinearLayoutManager(this);
        lm.setStackFromEnd(true);
        messageList.setLayoutManager(lm);
        messageList.setAdapter(adapter);

        address = savedInstanceState != null
                ? savedInstanceState.getString(STATE_ADDRESS)
                : null;
        if (address == null) {
            address = getIntent().getStringExtra(EXTRA_ADDRESS);
        }
        if (address == null) {
            address = addressFromSmsUri(getIntent().getData());
        }
        if (savedInstanceState == null) {
            prefillBodyFromIntent();
        }

        if (address == null) {
            getSupportActionBar().setTitle(R.string.new_message);
            toRow.setVisibility(View.VISIBLE);
            toInput.requestFocus();
        } else {
            showConversation(address);
        }

        findViewById(R.id.btn_send).setOnClickListener(v -> send());
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_ADDRESS, address);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    /**
     * Lấy số từ liên kết sms:/smsto:/mms:/mmsto: do ứng dụng khác mở tới.
     * Chỉ điền sẵn, không gửi. Số không hợp lệ thì bỏ qua.
     */
    private static String addressFromSmsUri(Uri uri) {
        if (uri == null || uri.getScheme() == null) return null;
        String scheme = uri.getScheme().toLowerCase(Locale.ROOT);
        if (!scheme.equals("sms") && !scheme.equals("smsto")
                && !scheme.equals("mms") && !scheme.equals("mmsto")) {
            return null;
        }
        String ssp = uri.getSchemeSpecificPart();
        if (ssp == null) return null;
        int q = ssp.indexOf('?');
        if (q >= 0) ssp = ssp.substring(0, q);
        int comma = ssp.indexOf(',');          // nhiều người nhận: lấy người đầu tiên
        if (comma >= 0) ssp = ssp.substring(0, comma);
        String normalized = Utils.normalizePhone(ssp);
        return Utils.isValidPhone(normalized) ? normalized : null;
    }

    /** Điền sẵn nội dung (sms_body / EXTRA_TEXT) vào ô soạn tin, giới hạn độ dài. */
    private void prefillBodyFromIntent() {
        Intent in = getIntent();
        String body = in.getStringExtra("sms_body");
        if (body == null) body = in.getStringExtra(Intent.EXTRA_TEXT);
        if (body != null && !body.isEmpty()) {
            if (body.length() > 1000) body = body.substring(0, 1000);
            messageInput.setText(body);
            messageInput.setSelection(messageInput.getText().length());
        }
    }

    private void showConversation(String addr) {
        address = addr;
        toRow.setVisibility(View.GONE);
        getSupportActionBar().setTitle(addr);
        reload(addr);
        messageInput.requestFocus();
    }

    private void reload(String addr) {
        List<Message> messages = db.messagesFor(addr);
        adapter.setAll(messages);
        if (!messages.isEmpty()) {
            messageList.scrollToPosition(messages.size() - 1);
        }
    }

    private void send() {
        String addr = address;
        boolean isNew = (addr == null);
        if (isNew) {
            String normalized = Utils.normalizePhone(toInput.getText().toString());
            if (!Utils.isValidPhone(normalized)) {
                toInput.setError(getString(R.string.error_invalid_number));
                toInput.requestFocus();
                return;
            }
            addr = normalized;
        }

        String body = messageInput.getText().toString().trim();
        if (body.isEmpty()) {
            messageInput.setError(getString(R.string.error_empty_message));
            messageInput.requestFocus();
            return;
        }

        db.insert(addr, body);          // chỉ lưu trên máy, KHÔNG gửi SMS thật
        messageInput.getText().clear();

        if (isNew) {
            showConversation(addr);
        } else {
            reload(addr);
        }
    }
}
