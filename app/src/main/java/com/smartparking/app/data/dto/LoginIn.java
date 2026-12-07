package com.smartparking.app.data.dto;

public class LoginIn {
    private final String login;
    private final String password;

    public LoginIn(String login, String password) {
        this.login = login;
        this.password = password;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }
}
