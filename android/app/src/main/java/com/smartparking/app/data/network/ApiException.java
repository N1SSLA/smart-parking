package com.smartparking.app.data.network;

public class ApiException extends Exception {
    private final ApiError type;
    private final int code;

    public ApiException(ApiError type, int code, String message) {
        super(message);
        this.type = type;
        this.code = code;
    }

    public static ApiException network() {
        return new ApiException(ApiError.NETWORK, -1,
                "Нет соединения с сервером. Проверьте интернет.");
    }

    public ApiError getType() {
        return type;
    }

    public int getCode() {
        return code;
    }
}
