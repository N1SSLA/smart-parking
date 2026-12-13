package com.smartparking.app.data.repo;

import com.smartparking.app.data.dto.SpotBookingOut;
import com.smartparking.app.data.dto.SpotOut;
import com.smartparking.app.data.network.ApiClient;
import com.smartparking.app.data.network.ApiService;
import com.smartparking.app.data.network.ResultCallback;
import com.smartparking.app.data.network.RetrofitCallback;

import java.util.List;

public class SpotRepository {
    private final ApiService api = ApiClient.getApi();

    public void getSpots(ResultCallback<List<SpotOut>> callback) {
        api.getSpots().enqueue(new RetrofitCallback<>(callback));
    }

    public void getSpotBookings(int spotId, ResultCallback<List<SpotBookingOut>> callback) {
        api.getSpotBookings(spotId).enqueue(new RetrofitCallback<>(callback));
    }
}
