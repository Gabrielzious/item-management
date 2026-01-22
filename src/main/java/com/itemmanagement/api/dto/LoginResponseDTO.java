package com.itemmanagement.api.dto;

import lombok.Getter;

@Getter
public class LoginResponseDTO {

    private String token;
    private String type = "Bearer";

    public LoginResponseDTO(String token) {
        this.token = token;
    }
}
