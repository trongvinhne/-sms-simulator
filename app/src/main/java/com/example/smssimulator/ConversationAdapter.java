package com.example.smssimulator;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ConversationAdapter extends RecyclerView.Adapter<ConversationAdapter.VH> {

    public interface Listener {
        void onClick(Conversation c);
        void onLongClick(Conversation c);
    }

    private final Listener listener;
    private List<Conversation> items = new ArrayList<>();

    public ConversationAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Conversation> list) {
        items = list;
        notifyDataSetChanged();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView address;
        final TextView preview;
        final TextView time;

        VH(View v) {
            super(v);
            address = v.findViewById(R.id.conv_address);
            preview = v.findViewById(R.id.conv_preview);
            time = v.findViewById(R.id.conv_time);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_conversation, parent, false);
        return new VH(v);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        final Conversation item = items.get(position);
        holder.address.setText(item.address);
        holder.preview.setText(holder.itemView.getContext()
                .getString(R.string.preview_you, item.lastBody));
        holder.time.setText(Utils.formatTime(item.lastTimestamp));
        holder.itemView.setOnClickListener(v -> listener.onClick(item));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(item);
            return true;
        });
    }
}
