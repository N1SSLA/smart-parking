package com.smartparking.app.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.smartparking.app.BuildConfig;
import com.smartparking.app.R;
import com.smartparking.app.data.dto.BookingOut;
import com.smartparking.app.data.dto.SpotBookingOut;
import com.smartparking.app.data.network.ApiError;
import com.smartparking.app.data.network.ApiException;
import com.smartparking.app.data.network.ResultCallback;
import com.smartparking.app.data.prefs.TokenStore;
import com.smartparking.app.data.repo.BookingRepository;
import com.smartparking.app.data.repo.SpotRepository;
import com.smartparking.app.ui.adapter.IntervalsAdapter;
import com.smartparking.app.util.DateTimeUtils;
import com.smartparking.app.util.UiUtils;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;

public class SpotBookingActivity extends AppCompatActivity {
    public static final String EXTRA_SPOT_ID = "extra_spot_id";
    public static final String EXTRA_SPOT_NAME = "extra_spot_name";

    private int spotId;
    private String spotName;

    private TextView tvSpotName;
    private TextView tvNoIntervals;
    private TextView tvCost;
    private RecyclerView rvIntervals;
    private Button btnStart;
    private Button btnEnd;
    private Button btnBook;
    private ProgressBar progress;

    private IntervalsAdapter intervalsAdapter;
    private final SpotRepository spotRepository = new SpotRepository();
    private final BookingRepository bookingRepository = new BookingRepository();

    private OffsetDateTime startSel;
    private OffsetDateTime endSel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_spot_booking);

        spotId = getIntent().getIntExtra(EXTRA_SPOT_ID, -1);
        spotName = getIntent().getStringExtra(EXTRA_SPOT_NAME);

        tvSpotName = findViewById(R.id.tvSpotName);
        tvNoIntervals = findViewById(R.id.tvNoIntervals);
        tvCost = findViewById(R.id.tvCost);
        rvIntervals = findViewById(R.id.rvIntervals);
        btnStart = findViewById(R.id.btnStart);
        btnEnd = findViewById(R.id.btnEnd);
        btnBook = findViewById(R.id.btnBook);
        progress = findViewById(R.id.progress);

        tvSpotName.setText(spotName == null ? "Место" : spotName);
        TextView tvTariff = findViewById(R.id.tvTariff);
        tvTariff.setText("Тариф: " + BuildConfig.PRICE_PER_HOUR + " \u20BD/\u0447\u0430\u0441");

        intervalsAdapter = new IntervalsAdapter();
        rvIntervals.setLayoutManager(new LinearLayoutManager(this));
        rvIntervals.setAdapter(intervalsAdapter);

        btnStart.setOnClickListener(v -> pickDateTime(true));
        btnEnd.setOnClickListener(v -> pickDateTime(false));
        btnBook.setOnClickListener(v -> book());

        updateSelection();
        loadIntervals();
    }

    private void loadIntervals() {
        spotRepository.getSpotBookings(spotId, new ResultCallback<List<SpotBookingOut>>() {
            @Override
            public void onSuccess(List<SpotBookingOut> data) {
                intervalsAdapter.submit(data);
                boolean empty = data == null || data.isEmpty();
                tvNoIntervals.setVisibility(empty ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(ApiException error) {
                if (error.getType() == ApiError.UNAUTHORIZED) {
                    UiUtils.sessionExpired(SpotBookingActivity.this);
                } else {
                    UiUtils.toast(SpotBookingActivity.this, error.getMessage());
                }
            }
        });
    }

    private void pickDateTime(boolean isStart) {
        LocalDateTime base;
        if (isStart) {
            base = startSel != null ? startSel.toLocalDateTime() : LocalDateTime.now().plusHours(1);
        } else {
            base = endSel != null ? endSel.toLocalDateTime() : LocalDateTime.now().plusHours(2);
        }

        new DatePickerDialog(this, (dateView, year, month, dayOfMonth) ->
                new TimePickerDialog(this, (timeView, hour, minute) -> {
                    LocalDateTime chosen = LocalDateTime.of(year, month + 1, dayOfMonth, hour, minute);
                    chosen = DateTimeUtils.snapToHalfHour(chosen);
                    OffsetDateTime value = DateTimeUtils.fromLocal(chosen);
                    if (isStart) {
                        startSel = value;
                    } else {
                        endSel = value;
                    }
                    updateSelection();
                }, base.getHour(), base.getMinute(), true).show(),
                base.getYear(), base.getMonthValue() - 1, base.getDayOfMonth())
                .show();
    }

    private void updateSelection() {
        btnStart.setText(startSel == null
                ? "Начало: не выбрано"
                : "Начало: " + DateTimeUtils.formatDisplay(startSel));
        btnEnd.setText(endSel == null
                ? "Конец: не выбрано"
                : "Конец: " + DateTimeUtils.formatDisplay(endSel));

        boolean valid = startSel != null && endSel != null && endSel.isAfter(startSel);
        if (valid) {
            double hours = DateTimeUtils.hoursBetween(startSel, endSel);
            int price = DateTimeUtils.priceForHours(hours);
            String duration = hours == Math.floor(hours)
                    ? String.valueOf((int) hours)
                    : String.format(Locale.getDefault(), "%.1f", hours);
            tvCost.setText("Стоимость: " + DateTimeUtils.formatMoney(price)
                    + " (" + duration + " ч)");
        } else {
            tvCost.setText("");
        }
        btnBook.setEnabled(valid);
    }

    private void book() {
        if (startSel == null || endSel == null || !endSel.isAfter(startSel)) {
            return;
        }
        final String startIso = DateTimeUtils.toIso(startSel);
        final String endIso = DateTimeUtils.toIso(endSel);
        final int price = DateTimeUtils.priceForHours(DateTimeUtils.hoursBetween(startSel, endSel));

        setLoading(true);
        bookingRepository.createBooking(spotId, startIso, endIso, new ResultCallback<BookingOut>() {
            @Override
            public void onSuccess(BookingOut data) {
                setLoading(false);
                TokenStore.get().adjustBalance(-price);
                UiUtils.toast(SpotBookingActivity.this, "Бронь создана");
                finish();
            }

            @Override
            public void onError(ApiException error) {
                setLoading(false);
                switch (error.getType()) {
                    case UNAUTHORIZED:
                        UiUtils.sessionExpired(SpotBookingActivity.this);
                        break;
                    case PAYMENT_REQUIRED:
                        showTopUpDialog();
                        break;
                    case CONFLICT:
                        UiUtils.toast(SpotBookingActivity.this,
                                "Это время уже занято, выберите другое");
                        loadIntervals();
                        break;
                    default:
                        UiUtils.toast(SpotBookingActivity.this, error.getMessage());
                }
            }
        });
    }

    private void showTopUpDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Недостаточно средств")
                .setMessage("Пополните баланс, чтобы забронировать место.")
                .setPositiveButton("Пополнить", (dialog, which) ->
                        startActivity(new Intent(this, TopUpActivity.class)))
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void setLoading(boolean value) {
        progress.setVisibility(value ? View.VISIBLE : View.GONE);
        btnStart.setEnabled(!value);
        btnEnd.setEnabled(!value);
        if (value) {
            btnBook.setEnabled(false);
        } else {
            updateSelection();
        }
    }
}
