package com.example.sportbookingapp;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

public class TimeSlotAdapter extends BaseAdapter {
    private final Context context;
    private final List<TimeSlot> slots;

    public TimeSlotAdapter(Context context, List<TimeSlot> slots) {
        this.context = context;
        this.slots = slots;
    }

    @Override
    public int getCount() {
        return slots.size();
    }

    @Override
    public Object getItem(int position) {
        return slots.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_time_slot, parent, false);
        }

        LinearLayout container = view.findViewById(R.id.slotContainer);
        TextView tvTime = view.findViewById(R.id.tvSlotTime);
        TextView tvStatus = view.findViewById(R.id.tvSlotStatus);

        TimeSlot slot = slots.get(position);
        tvTime.setText(slot.getTimeLabel());

        if (slot.getStatus() == TimeSlot.Status.SELECTED) {
            container.setBackgroundResource(R.drawable.bg_slot_selected);
            tvTime.setTextColor(Color.WHITE);
            tvStatus.setText("✔ Dipilih");
            tvStatus.setTextColor(Color.WHITE);
        } else if (slot.getStatus() == TimeSlot.Status.BOOKED) {
            container.setBackgroundResource(R.drawable.bg_slot_booked);
            tvTime.setTextColor(Color.parseColor("#6B7280"));
            tvStatus.setText("Terisi");
            tvStatus.setTextColor(Color.parseColor("#9CA3AF"));
        } else {
            container.setBackgroundResource(R.drawable.bg_slot_available);
            tvTime.setTextColor(Color.parseColor("#1A1C1E"));
            tvStatus.setText("Tersedia");
            tvStatus.setTextColor(Color.parseColor("#6B7280"));
        }

        return view;
    }
}