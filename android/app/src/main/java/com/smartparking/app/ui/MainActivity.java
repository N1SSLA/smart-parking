package com.smartparking.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.button.MaterialButton;
import com.smartparking.app.R;
import com.smartparking.app.data.dto.SpotOut;
import com.smartparking.app.data.dto.UserOut;
import com.smartparking.app.data.network.ApiError;
import com.smartparking.app.data.network.ApiException;
import com.smartparking.app.data.network.ResultCallback;
import com.smartparking.app.data.prefs.TokenStore;
import com.smartparking.app.data.repo.SpotRepository;
import com.smartparking.app.ui.adapter.SpotsAdapter;
import com.smartparking.app.util.DateTimeUtils;
import com.smartparking.app.util.UiUtils;

import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final int REFRESH_INTERVAL_MS = 12000;

    private TextView tvBalance;
    private TextView tvUser;
    private MaterialButton btnMyBookings;
    private MaterialButton btnTopUp;
    private MaterialButton btnBindCard;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView rvSpots;
    private View progress;
    private TextView tvEmpty;

    private SpotsAdapter adapter;
    private final SpotRepository spotRepository = new SpotRepository();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable refreshTask = new Runnable() {
        @Override
        public void run() {
            loadSpots(false);
            handler.postDelayed(this, REFRESH_INTERVAL_MS);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle(R.string.title_main);

        tvBalance = findViewById(R.id.tvBalance);
        tvUser = findViewById(R.id.tvUser);
        btnMyBookings = findViewById(R.id.btnMyBookings);
        btnTopUp = findViewById(R.id.btnTopUp);
        btnBindCard = findViewById(R.id.btnBindCard);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        rvSpots = findViewById(R.id.rvSpots);
        progress = findViewById(R.id.progress);
        tvEmpty = findViewById(R.id.tvEmpty);

        adapter = new SpotsAdapter(spot -> openBooking(spot));
        rvSpots.setLayoutManager(new GridLayoutManager(this, 3));
        rvSpots.setAdapter(adapter);

        swipeRefresh.setOnRefreshListener(() -> loadSpots(true));

        btnMyBookings.setOnClickListener(v ->
                startActivity(new Intent(this, MyBookingsActivity.class)));
        btnTopUp.setOnClickListener(v ->
                startActivity(new Intent(this, TopUpActivity.class)));
        btnBindCard.setOnClickListener(v ->
                startActivity(new Intent(this, BindCardActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateHeader();
        loadSpots(false);
        handler.removeCallbacks(refreshTask);
        handler.postDelayed(refreshTask, REFRESH_INTERVAL_MS);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(refreshTask);
        super.onPause();
    }

    private void openBooking(SpotOut spot) {
        Intent intent = new Intent(this, SpotBookingActivity.class);
        intent.putExtra(SpotBookingActivity.EXTRA_SPOT_ID, spot.getId());
        intent.putExtra(SpotBookingActivity.EXTRA_SPOT_NAME, spot.getName());
        startActivity(intent);
    }

    private void updateHeader() {
        UserOut user = TokenStore.get().getUser();
        if (user == null) {
            return;
        }
        tvBalance.setText("Баланс: " + DateTimeUtils.formatMoney(user.getBalance()));
        tvUser.setText("Водитель: " + user.getLogin());
        btnBindCard.setVisibility(user.getRfidUid() == null ? View.VISIBLE : View.GONE);
    }

    private void loadSpots(boolean pulled) {
        if (pulled) {
            swipeRefresh.setRefreshing(true);
        } else if (adapter.getItemCount() == 0) {
            progress.setVisibility(View.VISIBLE);
        }

        spotRepository.getSpots(new ResultCallback<List<SpotOut>>() {
            @Override
            public void onSuccess(List<SpotOut> data) {
                finishLoading();
                adapter.submit(data);
                boolean empty = data == null || data.isEmpty();
                tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(ApiException error) {
                finishLoading();
                if (error.getType() == ApiError.UNAUTHORIZED) {
                    UiUtils.sessionExpired(MainActivity.this);
                } else {
                    UiUtils.toast(MainActivity.this, error.getMessage());
                }
            }
        });
    }

    private void finishLoading() {
        progress.setVisibility(View.GONE);
        swipeRefresh.setRefreshing(false);
    }
}
