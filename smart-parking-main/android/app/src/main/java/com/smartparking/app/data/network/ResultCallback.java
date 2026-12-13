package com.smartparking.app.data.network;

public interface ResultCallback<T> {
    void onSuccess(T data);

    void onError(ApiException error);
}
