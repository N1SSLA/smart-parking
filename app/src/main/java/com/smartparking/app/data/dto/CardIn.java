package com.smartparking.app.data.dto;

import com.google.gson.annotations.SerializedName;

public class CardIn {
    @SerializedName("card_uid")
    private final String cardUid;

    public CardIn(String cardUid) {
        this.cardUid = cardUid;
    }

    public String getCardUid() {
        return cardUid;
    }
}
