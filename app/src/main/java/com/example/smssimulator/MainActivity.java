package com.example.smssimulator;

import android.app.role.RoleManager;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Telephony;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

/** Màn hình danh sách cuộc trò chuyện (lịch sử tin nhắn). */
public class MainActivity extends AppCompatActivity {

    private MessageDb db;
    private ConversationAdapter adapter;
    private TextView emptyView;
    private TextView defaultStatus;
    private View setDefaultButton;

    private final ActivityResultLauncher<Intent> roleLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> updateDefaultBanner());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setSupportActionBar((MaterialToolbar) findViewById(R.id.toolbar));

        defaultStatus = findViewById(R.id.default_status);
        setDefaultButton = findViewById(R.id.btn_set_default);
        setDefaultButton.setOnClickListener(v -> requestDefaultSms());

        db = MessageDb.get(this);
        emptyView = findViewById(R.id.empty_view);
        RecyclerView list = findViewById(R.id.conversation_list);

        adapter = new ConversationAdapter(new ConversationAdapter.Listener() {
            @Override
            public void onClick(Conversation c) {
                openChat(c.address);
            }

            @Override
            public void onLongClick(Conversation c) {
                confirmDelete(c);
            }
        });
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        findViewById(R.id.fab_new).setOnClickListener(v ->
                startActivity(new Intent(this, ChatActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
        updateDefaultBanner();
    }

    private boolean isDefaultSmsApp() {
        if (Build.VERSION.SDK_INT >= 29) {
            RoleManager rm = getSystemService(RoleManager.class);
            return rm != null && rm.isRoleAvailable(RoleManager.ROLE_SMS)
                    && rm.isRoleHeld(RoleManager.ROLE_SMS);
        }
        return getPackageName().equals(Telephony.Sms.getDefaultSmsPackage(this));
    }

    private void updateDefaultBanner() {
        boolean isDefault = isDefaultSmsApp();
        defaultStatus.setText(isDefault ? R.string.default_is_set : R.string.default_not_set);
        setDefaultButton.setVisibility(isDefault ? View.GONE : View.VISIBLE);
    }

    /** Mở hộp thoại hệ thống để người dùng tự chọn. Không đổi gì nếu người dùng từ chối. */
    private void requestDefaultSms() {
        Intent intent = null;
        if (Build.VERSION.SDK_INT >= 29) {
            RoleManager rm = getSystemService(RoleManager.class);
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_SMS)) {
                intent = rm.createRequestRoleIntent(RoleManager.ROLE_SMS);
            }
        } else {
            intent = new Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT)
                    .putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, getPackageName());
        }
        if (intent == null) {
            Toast.makeText(this, R.string.default_unavailable, Toast.LENGTH_LONG).show();
            return;
        }
        try {
            roleLauncher.launch(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.default_unavailable, Toast.LENGTH_LONG).show();
        }
    }

    private void refresh() {
        List<Conversation> conversations = db.conversations();
        adapter.submit(conversations);
        emptyView.setVisibility(conversations.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openChat(String address) {
        startActivity(new Intent(this, ChatActivity.class)
                .putExtra(ChatActivity.EXTRA_ADDRESS, address));
    }

    private void confirmDelete(final Conversation c) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, c.address))
                .setPositiveButton(R.string.delete, (d, w) -> {
                    db.deleteConversation(c.address);
                    refresh();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
