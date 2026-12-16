package com.serviceplus.authentication.SSO.Dto;

public class AuthorizationRequest {

    private String authenticationUrl;

    private String state;

    public AuthorizationRequest() {
    }

    public AuthorizationRequest(String authenticationUrl, String state) {
        this.authenticationUrl = authenticationUrl;
        this.state = state;
    }


    public String getAuthenticationUrl() {
        return authenticationUrl;
    }

    public void setAuthenticationUrl(String authenticationUrl) {
        this.authenticationUrl = authenticationUrl;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }
}
