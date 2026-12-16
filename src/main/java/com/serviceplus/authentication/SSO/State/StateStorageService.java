package com.serviceplus.authentication.SSO.State;

public interface StateStorageService {

    void save(String state, String codeVerifier);

    String getCodeVerifier(String state);

    void remove(String state);
}
