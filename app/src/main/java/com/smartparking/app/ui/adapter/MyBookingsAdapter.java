package com.smartparking.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.smartparking.app.R;
import com.smartparking.app.data.dto.BookingOut;
import com.smartparking.app.util.DateTimeUtils;

import java.util.ArrayList;
import java.util.List;

public class MyBookingsAdapter extends RecyclerView.Adapter<MyBookingsAdapter.BookingViewHolder> {

    public interface OnCancelClick {
        void onCancelClick(BookingOut booking);
    }

    private final List<BookingOut> items = new ArrayList<>();
    private final OnCancelClick listener;

    public MyBookingsAdapter(OnCancelClick listener) {
        this.listener = listener;
    }

    public void submit(List<BookingOut> bookings) {
        items.clear();
        if (bookings != null) {
            items.addAll(bookings);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvSpotName;
        private final TextView tvStatus;
        private final TextView tvTime;
        private final TextView tvPrice;
        private final Button btnCancel;

        BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSpotName = itemView.findViewById(R.id.tvSpotName);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            btnCancel = itemView.findViewById(R.id.btnCancel);
        }

        void bind(BookingOut booking, OnCancelClick listener) {
            tvSpotName.setText(booking.getSpotName());
            tvTime.setText(DateTimeUtils.formatDisplay(booking.getStartTime())
                    + " — " + DateTimeUtils.formatDisplay(booking.getEndTime()));

            int price = DateTimeUtils.bookingPrice(booking.getStartTime(), booking.getEndTime());
            if (price > 0) {
                tvPrice.setVisibility(View.VISIBLE);
                tvPrice.setText("Стоимость: " + DateTimeUtils.formatMoney(price));
            } else {
                tvPrice.setVisibility(View.GONE);
            }

            applyStatus(booking.getStatus());

            if (booking.isPlan()) {
                btnCancel.setVisibility(View.VISIBLE);
                btnCancel.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onCancelClick(booking);
                    }
                });
            } else {
                btnCancel.setVisibility(View.GONE);
                btnCancel.setOnClickListener(null);
            }
        }

        private void applyStatus(String status) {
            int color;
            String text;
            if (BookingOut.STATUS_PLAN.equals(status)) {
                text = "Запланирована";
                color = R.color.green_primary;
            } else if (BookingOut.STATUS_IN_PROGRESS.equals(status)) {
                text = "Активна";
                color = R.color.occupied_red;
            } else {
                text = "Завершена";
                color = R.color.text_secondary;
            }
            tvStatus.setText(text);
            tvStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), color));
        }
    }
}
