package com.smartparking.app.data.network;

import com.smartparking.app.data.dto.BookingCreate;
import com.smartparking.app.data.dto.BookingOut;
import com.smartparking.app.data.dto.CardIn;
import com.smartparking.app.data.dto.LoginIn;
import com.smartparking.app.data.dto.RegisterIn;
import com.smartparking.app.data.dto.SpotBookingOut;
import com.smartparking.app.data.dto.SpotOut;
import com.smartparking.app.data.dto.TokenOut;
import com.smartparking.app.data.dto.TopUpIn;
import com.smartparking.app.data.dto.UserOut;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ApiService {

    @POST("api/v1/auth/register")
    Call<UserOut> register(@Body RegisterIn body);

    @POST("api/v1/auth/login")
    Call<TokenOut> login(@Body LoginIn body);

    @POST("api/v1/auth/me/card")
    Call<UserOut> bindCard(@Body CardIn body);

    @POST("api/v1/auth/me/topup")
    Call<UserOut> topUp(@Body TopUpIn body);

    @GET("api/v1/spots")
    Call<List<SpotOut>> getSpots();

    @GET("api/v1/spots/{spot_id}/bookings")
    Call<List<SpotBookingOut>> getSpotBookings(@Path("spot_id") int spotId);

    @POST("api/v1/bookings")
    Call<BookingOut> createBooking(@Body BookingCreate body);

    @POST("api/v1/bookings/{booking_id}/cancel")
    Call<BookingOut> cancelBooking(@Path("booking_id") int bookingId);

    @GET("api/v1/bookings/my")
    Call<List<BookingOut>> getMyBookings();
}
