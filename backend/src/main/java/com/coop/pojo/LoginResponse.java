package com.coop.pojo;

/**
 * 登录响应：返回 Token + 用户信息
 */
public class LoginResponse {

    private String accessToken;
    private String refreshToken;
    private AuthUser user;

    public LoginResponse() {}

    public LoginResponse(String accessToken, String refreshToken, AuthUser user) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.user = user;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public AuthUser getUser() {
        return user;
    }

    public void setUser(AuthUser user) {
        this.user = user;
    }
}
