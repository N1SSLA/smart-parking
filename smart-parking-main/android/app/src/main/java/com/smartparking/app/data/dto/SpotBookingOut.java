package com.smartparking.app.data.dto;

import com.google.gson.annotations.SerializedName;

public class SpotBookingOut {
    @SerializedName("start_time")
    private String startTime;
    @SerializedName("end_time")
    private String endTime;

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }
}
