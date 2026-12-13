package com.smartparking.app.data.dto;

import com.google.gson.annotations.SerializedName;

public class UserOut {
    private long id;
    private String login;
    private double balance;
    @SerializedName("rfid_uid")
    private String rfidUid;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public String getRfidUid() {
        return rfidUid;
    }

    public void setRfidUid(String rfidUid) {
        this.rfidUid = rfidUid;
    }
}
