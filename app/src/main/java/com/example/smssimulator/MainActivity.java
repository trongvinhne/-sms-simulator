package com.example.smssimulator;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setSupportActionBar((MaterialToolbar) findViewById(R.id.toolbar));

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
