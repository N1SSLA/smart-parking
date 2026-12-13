package com.smartparking.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.smartparking.app.R;
import com.smartparking.app.data.dto.UserOut;
import com.smartparking.app.data.network.ApiError;
import com.smartparking.app.data.network.ApiException;
import com.smartparking.app.data.network.ResultCallback;
import com.smartparking.app.data.prefs.TokenStore;
import com.smartparking.app.data.repo.AuthRepository;
import com.smartparking.app.util.DateTimeUtils;
import com.smartparking.app.util.UiUtils;

public class TopUpActivity extends AppCompatActivity {

    private TextView tvBalance;
    private TextInputEditText etAmount;
    private MaterialButton btnTopUp;
    private ProgressBar progress;

    private final AuthRepository authRepository = new AuthRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_topup);

        tvBalance = findViewById(R.id.tvBalance);
        etAmount = findViewById(R.id.etAmount);
        btnTopUp = findViewById(R.id.btnTopUp);
        progress = findViewById(R.id.progress);

        findViewById(R.id.btnQuick100).setOnClickListener(v -> etAmount.setText("100"));
        findViewById(R.id.btnQuick300).setOnClickListener(v -> etAmount.setText("300"));
        findViewById(R.id.btnQuick500).setOnClickListener(v -> etAmount.setText("500"));

        btnTopUp.setOnClickListener(v -> topUp());
        updateBalance();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateBalance();
    }

    private void updateBalance() {
        UserOut user = TokenStore.get().getUser();
        double balance = user == null ? 0 : user.getBalance();
        tvBalance.setText("Текущий баланс: " + DateTimeUtils.formatMoney(balance));
    }

    private void topUp() {
        String raw = etAmount.getText() == null ? "" : etAmount.getText().toString().trim();
        double amount;
        try {
            amount = Double.parseDouble(raw.replace(',', '.'));
        } catch (NumberFormatException e) {
            UiUtils.toast(this, "Введите корректную сумму");
            return;
        }
        if (amount <= 0 || amount > 10000) {
            UiUtils.toast(this, "Сумма должна быть от 1 до 10000 ₽");
            return;
        }

        setLoading(true);
        authRepository.topUp(amount, new ResultCallback<UserOut>() {
            @Override
            public void onSuccess(UserOut data) {
                setLoading(false);
                if (data != null) {
                    TokenStore.get().saveUser(data);
                }
                updateBalance();
                UiUtils.toast(TopUpActivity.this, "Баланс пополнен");
                finish();
            }

            @Override
            public void onError(ApiException error) {
                setLoading(false);
                if (error.getType() == ApiError.UNAUTHORIZED) {
                    UiUtils.sessionExpired(TopUpActivity.this);
                } else {
                    UiUtils.toast(TopUpActivity.this, error.getMessage());
                }
            }
        });
    }

    private void setLoading(boolean value) {
        progress.setVisibility(value ? View.VISIBLE : View.GONE);
        btnTopUp.setEnabled(!value);
    }
}
