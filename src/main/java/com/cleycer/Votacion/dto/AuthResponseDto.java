package com.cleycer.Votacion.dto;

public class AuthResponseDto {
    private String token;
    private String tokenType = "Bearer";
    private String email;
    private String rol;

    public AuthResponseDto() {
    }

    public AuthResponseDto(String token, String tokenType, String email, String rol) {
        this.token = token;
        this.tokenType = tokenType;
        this.email = email;
        this.rol = rol;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public String getEmail() {
        return email;
    }

    public String getRol() {
        return rol;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}
