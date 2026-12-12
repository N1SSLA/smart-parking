package com.smartparking.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.smartparking.app.R;
import com.smartparking.app.data.dto.TokenOut;
import com.smartparking.app.data.dto.UserOut;
import com.smartparking.app.data.network.ApiException;
import com.smartparking.app.data.network.ResultCallback;
import com.smartparking.app.data.prefs.TokenStore;
import com.smartparking.app.data.repo.AuthRepository;
import com.smartparking.app.util.UiUtils;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etLogin;
    private TextInputEditText etPassword;
    private MaterialButton btnLogin;
    private MaterialButton btnRegister;
    private View progress;

    private final AuthRepository authRepository = new AuthRepository();
    private boolean loading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etLogin = findViewById(R.id.etLogin);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        progress = findViewById(R.id.progress);

        btnLogin.setOnClickListener(v -> submit(false));
        btnRegister.setOnClickListener(v -> submit(true));
    }

    private void submit(boolean register) {
        String login = textOf(etLogin);
        String password = textOf(etPassword);

        if (login.length() < 3) {
            etLogin.setError("Логин — минимум 3 символа");
            return;
        }
        if (password.length() < 4) {
            etPassword.setError("Пароль — минимум 4 символа");
            return;
        }
        if (register) {
            if (login.length() > 50) {
                etLogin.setError("Логин — не более 50 символов");
                return;
            }
            if (password.length() > 128) {
                etPassword.setError("Пароль — не более 128 символов");
                return;
            }
            doRegister(login, password);
        } else {
            doLogin(login, password);
        }
    }

    private void doRegister(String login, String password) {
        setLoading(true);
        authRepository.register(login, password, new ResultCallback<UserOut>() {
            @Override
            public void onSuccess(UserOut data) {
                UiUtils.toast(LoginActivity.this, "Регистрация успешна");
                doLogin(login, password);
            }

            @Override
            public void onError(ApiException error) {
                setLoading(false);
                UiUtils.toast(LoginActivity.this, error.getMessage());
            }
        });
    }

    private void doLogin(String login, String password) {
        setLoading(true);
        authRepository.login(login, password, new ResultCallback<TokenOut>() {
            @Override
            public void onSuccess(TokenOut data) {
                setLoading(false);
                if (data == null || data.getAccessToken() == null) {
                    UiUtils.toast(LoginActivity.this, "Не удалось получить токен");
                    return;
                }
                TokenStore.get().saveAuth(data);
                goToMain();
            }

            @Override
            public void onError(ApiException error) {
                setLoading(false);
                UiUtils.toast(LoginActivity.this, error.getMessage());
            }
        });
    }

    private void goToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void setLoading(boolean value) {
        loading = value;
        progress.setVisibility(value ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!value);
        btnRegister.setEnabled(!value);
    }

    private static String textOf(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }

    @SuppressWarnings("unused")
    private boolean isLoading() {
        return loading;
    }
}
