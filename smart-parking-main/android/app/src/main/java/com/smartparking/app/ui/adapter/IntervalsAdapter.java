package com.smartparking.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.smartparking.app.R;
import com.smartparking.app.data.dto.SpotBookingOut;
import com.smartparking.app.util.DateTimeUtils;

import java.util.ArrayList;
import java.util.List;

public class IntervalsAdapter extends RecyclerView.Adapter<IntervalsAdapter.IntervalViewHolder> {

    private final List<SpotBookingOut> items = new ArrayList<>();

    public void submit(List<SpotBookingOut> intervals) {
        items.clear();
        if (intervals != null) {
            items.addAll(intervals);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public IntervalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_interval, parent, false);
        return new IntervalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull IntervalViewHolder holder, int position) {
        SpotBookingOut interval = items.get(position);
        holder.tvInterval.setText(DateTimeUtils.formatShort(interval.getStartTime())
                + " — " + DateTimeUtils.formatShort(interval.getEndTime()));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class IntervalViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvInterval;

        IntervalViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInterval = itemView.findViewById(R.id.tvInterval);
        }
    }
}
