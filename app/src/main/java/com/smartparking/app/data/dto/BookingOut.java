package com.smartparking.app.data.dto;

import com.google.gson.annotations.SerializedName;

public class BookingOut {
    public static final String STATUS_PLAN = "plan";
    public static final String STATUS_IN_PROGRESS = "in_progress";
    public static final String STATUS_ARCHIVED = "archived";

    private int id;
    @SerializedName("spot_id")
    private int spotId;
    @SerializedName("spot_name")
    private String spotName;
    @SerializedName("start_time")
    private String startTime;
    @SerializedName("end_time")
    private String endTime;
    private String status;
    @SerializedName("actual_start_time")
    private String actualStartTime;
    @SerializedName("actual_end_time")
    private String actualEndTime;

    public int getId() {
        return id;
    }

    public int getSpotId() {
        return spotId;
    }

    public String getSpotName() {
        return spotName;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public String getStatus() {
        return status;
    }

    public String getActualStartTime() {
        return actualStartTime;
    }

    public String getActualEndTime() {
        return actualEndTime;
    }

    public boolean isPlan() {
        return STATUS_PLAN.equals(status);
    }
}
