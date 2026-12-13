package com.smartparking.app.data.dto;

public class RegisterIn {
    private final String login;
    private final String password;

    public RegisterIn(String login, String password) {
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
