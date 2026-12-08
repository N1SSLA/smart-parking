package com.smartparking.app.data.network;

import com.google.gson.Gson;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RetrofitCallback<T> implements Callback<T> {
    private final ResultCallback<T> callback;
    private final Gson gson = new Gson();

    public RetrofitCallback(ResultCallback<T> callback) {
        this.callback = callback;
    }

    @Override
    public void onResponse(Call<T> call, Response<T> response) {
        if (response.isSuccessful()) {
            callback.onSuccess(response.body());
        } else {
            callback.onError(ApiErrorMapper.fromResponse(response, gson));
        }
    }

    @Override
    public void onFailure(Call<T> call, Throwable t) {
        callback.onError(ApiException.network());
    }
}
