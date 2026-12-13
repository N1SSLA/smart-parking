package com.smartparking.app.data.network;

import com.smartparking.app.data.prefs.TokenStore;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthInterceptor implements Interceptor {

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        String path = request.url().encodedPath();
        boolean isAuthEndpoint = path.contains("/auth/register") || path.contains("/auth/login");

        if (!isAuthEndpoint) {
            String token = TokenStore.get().getToken();
            if (token != null && !token.isEmpty()) {
                request = request.newBuilder()
                        .header("Authorization", "Bearer " + token)
                        .build();
            }
        }
        return chain.proceed(request);
    }
}
