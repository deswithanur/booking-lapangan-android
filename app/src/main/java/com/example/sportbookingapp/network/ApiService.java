package com.example.sportbookingapp.network;

import com.google.gson.JsonObject;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    @FormUrlEncoded
    @POST("login")
    Call<JsonObject> login(
            @Field("email") String email,
            @Field("password") String password
    );

    @FormUrlEncoded
    @POST("register")
    Call<JsonObject> register(
            @Field("name") String name,
            @Field("email") String email,
            @Field("phone") String phone,
            @Field("password") String password
    );

    @GET("courts")
    Call<JsonObject> getCourts(@Query("sport") String sport);

    @GET("courts/{id}/slots")
    Call<JsonObject> getSlots(
            @Path("id") int courtId,
            @Query("date") String date
    );

    @FormUrlEncoded
    @POST("bookings")
    Call<JsonObject> createBooking(
            @Field("court_id") int courtId,
            @Field("booking_date") String date,
            @Field("start_hour") int startHour,
            @Field("duration") int duration,
            @Field("pay_method") String payMethod
    );

    @GET("my-tickets")
    Call<JsonObject> getMyTickets();
}