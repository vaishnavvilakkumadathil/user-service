package com.booking.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    private String token;
    private UserResponse user;
    private long expiresIn;

    public LoginResponse(String token) {
        this.token = token;
    }
}
