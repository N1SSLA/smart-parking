package com.smartparking.app.data.repo;

import com.smartparking.app.data.dto.BookingCreate;
import com.smartparking.app.data.dto.BookingOut;
import com.smartparking.app.data.network.ApiClient;
import com.smartparking.app.data.network.ApiService;
import com.smartparking.app.data.network.ResultCallback;
import com.smartparking.app.data.network.RetrofitCallback;

import java.util.List;

public class BookingRepository {
    private final ApiService api = ApiClient.getApi();

    public void createBooking(int spotId, String startIso, String endIso,
                              ResultCallback<BookingOut> callback) {
        api.createBooking(new BookingCreate(spotId, startIso, endIso))
                .enqueue(new RetrofitCallback<>(callback));
    }

    public void cancelBooking(int bookingId, ResultCallback<BookingOut> callback) {
        api.cancelBooking(bookingId).enqueue(new RetrofitCallback<>(callback));
    }

    public void getMyBookings(ResultCallback<List<BookingOut>> callback) {
        api.getMyBookings().enqueue(new RetrofitCallback<>(callback));
    }
}
