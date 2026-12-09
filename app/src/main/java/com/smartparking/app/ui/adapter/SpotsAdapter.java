package com.smartparking.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.smartparking.app.R;
import com.smartparking.app.data.dto.SpotOut;

import java.util.ArrayList;
import java.util.List;

public class SpotsAdapter extends RecyclerView.Adapter<SpotsAdapter.SpotViewHolder> {

    public interface OnSpotClick {
        void onSpotClick(SpotOut spot);
    }

    private final List<SpotOut> items = new ArrayList<>();
    private final OnSpotClick listener;

    public SpotsAdapter(OnSpotClick listener) {
        this.listener = listener;
    }

    public void submit(List<SpotOut> spots) {
        items.clear();
        if (spots != null) {
            items.addAll(spots);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SpotViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_spot, parent, false);
        return new SpotViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SpotViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class SpotViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName;
        private final TextView tvStatus;

        SpotViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvSpotName);
            tvStatus = itemView.findViewById(R.id.tvSpotStatus);
        }

        void bind(SpotOut spot, OnSpotClick listener) {
            tvName.setText(spot.getName());
            if (spot.isOccupied()) {
                tvStatus.setText("Занято");
                tvStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.occupied_red));
            } else {
                tvStatus.setText("Свободно");
                tvStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.free_green));
            }
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSpotClick(spot);
                }
            });
        }
    }
}
