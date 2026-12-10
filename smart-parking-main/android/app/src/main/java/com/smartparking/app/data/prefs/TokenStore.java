package com.smartparking.app.data.prefs;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.smartparking.app.data.dto.TokenOut;
import com.smartparking.app.data.dto.UserOut;

public class TokenStore {
    private static final String PREF_NAME = "smart_parking_secure";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_LOGIN = "user_login";
    private static final String KEY_USER_BALANCE = "user_balance";
    private static final String KEY_USER_RFID = "user_rfid";

    private static TokenStore instance;

    private final SharedPreferences prefs;

    public static void init(Context context) {
        if (instance == null) {
            instance = new TokenStore(context.getApplicationContext());
        }
    }

    public static TokenStore get() {
        if (instance == null) {
            throw new IllegalStateException("TokenStore не инициализирован");
        }
        return instance;
    }

    private TokenStore(Context context) {
        SharedPreferences result;
        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
            result = EncryptedSharedPreferences.create(
                    context,
                    PREF_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
        } catch (Exception e) {
            result = context.getSharedPreferences(PREF_NAME + "_plain", Context.MODE_PRIVATE);
        }
        this.prefs = result;
    }

    public void saveAuth(TokenOut token) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_TOKEN, token.getAccessToken());
        editor.apply();
        if (token.getUser() != null) {
            saveUser(token.getUser());
        }
    }

    public void saveUser(UserOut user) {
        prefs.edit()
                .putLong(KEY_USER_ID, user.getId())
                .putString(KEY_USER_LOGIN, user.getLogin())
                .putString(KEY_USER_BALANCE, String.valueOf(user.getBalance()))
                .putString(KEY_USER_RFID, user.getRfidUid())
                .apply();
    }

    public void adjustBalance(double delta) {
        UserOut user = getUser();
        if (user == null) {
            return;
        }
        user.setBalance(user.getBalance() + delta);
        saveUser(user);
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public boolean isLoggedIn() {
        String token = getToken();
        return token != null && !token.isEmpty();
    }

    public UserOut getUser() {
        if (!prefs.contains(KEY_USER_LOGIN)) {
            return null;
        }
        UserOut user = new UserOut();
        user.setId(prefs.getLong(KEY_USER_ID, 0L));
        user.setLogin(prefs.getString(KEY_USER_LOGIN, ""));
        user.setBalance(parseBalance(prefs.getString(KEY_USER_BALANCE, "0")));
        user.setRfidUid(prefs.getString(KEY_USER_RFID, null));
        return user;
    }

    public void clear() {
        prefs.edit().clear().apply();
    }

    private static double parseBalance(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return 0d;
        }
    }
}
