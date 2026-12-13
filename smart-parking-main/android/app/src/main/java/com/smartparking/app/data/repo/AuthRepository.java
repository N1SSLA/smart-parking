package com.smartparking.app.data.repo;

import com.smartparking.app.data.dto.CardIn;
import com.smartparking.app.data.dto.LoginIn;
import com.smartparking.app.data.dto.RegisterIn;
import com.smartparking.app.data.dto.TokenOut;
import com.smartparking.app.data.dto.TopUpIn;
import com.smartparking.app.data.dto.UserOut;
import com.smartparking.app.data.network.ApiClient;
import com.smartparking.app.data.network.ApiService;
import com.smartparking.app.data.network.ResultCallback;
import com.smartparking.app.data.network.RetrofitCallback;

public class AuthRepository {
    private final ApiService api = ApiClient.getApi();

    public void register(String login, String password, ResultCallback<UserOut> callback) {
        api.register(new RegisterIn(login, password)).enqueue(new RetrofitCallback<>(callback));
    }

    public void login(String login, String password, ResultCallback<TokenOut> callback) {
        api.login(new LoginIn(login, password)).enqueue(new RetrofitCallback<>(callback));
    }

    public void bindCard(String cardUid, ResultCallback<UserOut> callback) {
        api.bindCard(new CardIn(cardUid)).enqueue(new RetrofitCallback<>(callback));
    }

    public void topUp(double amount, ResultCallback<UserOut> callback) {
        api.topUp(new TopUpIn(amount)).enqueue(new RetrofitCallback<>(callback));
    }
}
