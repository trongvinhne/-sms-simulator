package com.example.smssimulator;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.VH> {

    private List<Message> items = new ArrayList<>();

    public void setAll(List<Message> list) {
        items = list;
        notifyDataSetChanged();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView body;
        final TextView status;

        VH(View v) {
            super(v);
            body = v.findViewById(R.id.msg_body);
            status = v.findViewById(R.id.msg_status);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new VH(v);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Message m = items.get(position);
        holder.body.setText(m.body);
        holder.status.setText(holder.itemView.getContext()
                .getString(R.string.status_sent_simulated, Utils.formatTime(m.timestamp)));
    }
}
