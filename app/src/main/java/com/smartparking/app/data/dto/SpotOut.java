package com.smartparking.app.data.dto;

import com.google.gson.annotations.SerializedName;

public class SpotOut {
    private int id;
    private String name;
    @SerializedName("is_occupied")
    private boolean occupied;

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isOccupied() {
        return occupied;
    }
}
