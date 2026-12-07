package com.smartparking.app.data.dto;

import com.google.gson.annotations.SerializedName;

public class BookingCreate {
    @SerializedName("spot_id")
    private final int spotId;
    private final String start;
    private final String end;

    public BookingCreate(int spotId, String start, String end) {
        this.spotId = spotId;
        this.start = start;
        this.end = end;
    }

    public int getSpotId() {
        return spotId;
    }

    public String getStart() {
        return start;
    }

    public String getEnd() {
        return end;
    }
}
