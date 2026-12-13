package com.smartparking.app.data.network;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;

import retrofit2.Response;

public final class ApiErrorMapper {
    private ApiErrorMapper() {
    }

    public static ApiException fromResponse(Response<?> response, Gson gson) {
        int code = response.code();
        String detail = null;
        if (response.errorBody() != null) {
            try {
                String raw = response.errorBody().string();
                detail = extractDetail(raw);
            } catch (IOException ignored) {
            }
        }
        ApiError type = mapType(code);
        String message = (detail != null && !detail.trim().isEmpty())
                ? detail
                : defaultMessage(code);
        return new ApiException(type, code, message);
    }

    private static ApiError mapType(int code) {
        switch (code) {
            case 400:
                return ApiError.BAD_REQUEST;
            case 401:
                return ApiError.UNAUTHORIZED;
            case 402:
                return ApiError.PAYMENT_REQUIRED;
            case 403:
                return ApiError.FORBIDDEN;
            case 404:
                return ApiError.NOT_FOUND;
            case 409:
                return ApiError.CONFLICT;
            case 422:
                return ApiError.VALIDATION;
            default:
                return code >= 500 ? ApiError.SERVER : ApiError.UNKNOWN;
        }
    }

    private static String defaultMessage(int code) {
        switch (code) {
            case 400:
                return "Некорректный запрос";
            case 401:
                return "Требуется авторизация";
            case 402:
                return "Недостаточно средств на балансе";
            case 403:
                return "Доступ запрещён";
            case 404:
                return "Не найдено";
            case 409:
                return "Конфликт данных";
            case 422:
                return "Ошибка валидации данных";
            default:
                return code >= 500 ? "Ошибка сервера" : "Неизвестная ошибка";
        }
    }

    private static String extractDetail(String raw) {
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        try {
            JsonElement root = JsonParser.parseString(raw);
            if (root.isJsonObject()) {
                JsonObject obj = root.getAsJsonObject();
                if (obj.has("detail")) {
                    JsonElement detail = obj.get("detail");
                    if (detail.isJsonPrimitive()) {
                        return detail.getAsString();
                    }
                    if (detail.isJsonArray() && detail.getAsJsonArray().size() > 0) {
                        JsonElement first = detail.getAsJsonArray().get(0);
                        if (first.isJsonObject() && first.getAsJsonObject().has("msg")) {
                            return first.getAsJsonObject().get("msg").getAsString();
                        }
                        return first.toString();
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return raw.length() > 300 ? raw.substring(0, 300) : raw;
    }
}
