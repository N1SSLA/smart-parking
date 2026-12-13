package com.smartparking.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.smartparking.app.R;
import com.smartparking.app.data.dto.BookingOut;
import com.smartparking.app.data.network.ApiError;
import com.smartparking.app.data.network.ApiException;
import com.smartparking.app.data.network.ResultCallback;
import com.smartparking.app.data.prefs.TokenStore;
import com.smartparking.app.data.repo.BookingRepository;
import com.smartparking.app.ui.adapter.MyBookingsAdapter;
import com.smartparking.app.util.DateTimeUtils;
import com.smartparking.app.util.UiUtils;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;

public class MyBookingsActivity extends AppCompatActivity {

    private RecyclerView rvBookings;
    private SwipeRefreshLayout swipeRefresh;
    private View progress;
    private TextView tvEmpty;

    private MyBookingsAdapter adapter;
    private final BookingRepository bookingRepository = new BookingRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_bookings);

        rvBookings = findViewById(R.id.rvBookings);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        progress = findViewById(R.id.progress);
        tvEmpty = findViewById(R.id.tvEmpty);

        adapter = new MyBookingsAdapter(this::confirmCancel);
        rvBookings.setLayoutManager(new LinearLayoutManager(this));
        rvBookings.setAdapter(adapter);

        swipeRefresh.setOnRefreshListener(this::load);
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        if (adapter.getItemCount() == 0) {
            progress.setVisibility(View.VISIBLE);
        }
        bookingRepository.getMyBookings(new ResultCallback<List<BookingOut>>() {
            @Override
            public void onSuccess(List<BookingOut> data) {
                finishLoading();
                adapter.submit(data);
                boolean empty = data == null || data.isEmpty();
                tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(ApiException error) {
                finishLoading();
                if (error.getType() == ApiError.UNAUTHORIZED) {
                    UiUtils.sessionExpired(MyBookingsActivity.this);
                } else {
                    UiUtils.toast(MyBookingsActivity.this, error.getMessage());
                }
            }
        });
    }

    private void confirmCancel(BookingOut booking) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Отменить бронь?")
                .setMessage("Место " + booking.getSpotName()
                        + ". Возврат: более 10 минут до начала — полная сумма, "
                        + "иначе половина.")
                .setPositiveButton("Отменить", (dialog, which) -> cancelBooking(booking))
                .setNegativeButton("Нет", null)
                .show();
    }

    private void cancelBooking(BookingOut booking) {
        progress.setVisibility(View.VISIBLE);
        bookingRepository.cancelBooking(booking.getId(), new ResultCallback<BookingOut>() {
            @Override
            public void onSuccess(BookingOut data) {
                progress.setVisibility(View.GONE);
                applyRefund(booking);
                UiUtils.toast(MyBookingsActivity.this, "Бронь отменена");
                load();
            }

            @Override
            public void onError(ApiException error) {
                progress.setVisibility(View.GONE);
                if (error.getType() == ApiError.UNAUTHORIZED) {
                    UiUtils.sessionExpired(MyBookingsActivity.this);
                } else {
                    UiUtils.toast(MyBookingsActivity.this, error.getMessage());
                }
            }
        });
    }

    private void applyRefund(BookingOut booking) {
        int price = DateTimeUtils.bookingPrice(booking.getStartTime(), booking.getEndTime());
        if (price <= 0) {
            return;
        }
        OffsetDateTime start = DateTimeUtils.parseIso(booking.getStartTime());
        long minutesToStart = start == null
                ? 0
                : Duration.between(OffsetDateTime.now(), start).toMinutes();
        double refund = minutesToStart > 10 ? price : price / 2.0;
        TokenStore.get().adjustBalance(refund);
    }

    private void finishLoading() {
        progress.setVisibility(View.GONE);
        swipeRefresh.setRefreshing(false);
    }
}
