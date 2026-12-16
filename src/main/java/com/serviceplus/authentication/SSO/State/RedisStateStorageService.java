package com.serviceplus.authentication.SSO.State;

import com.serviceplus.authentication.service.RedisService;
import org.springframework.stereotype.Service;

@Service
public class RedisStateStorageService implements StateStorageService {

    private static final String PREFIX = "SSO_STATE:";
    private static final Long STATE_KEY_EXPIRY_MINUTES = 30L;

    private final RedisService redisService;

    public RedisStateStorageService(RedisService redisService) {
        this.redisService = redisService;
    }

    @Override
    public void save(String state, String codeVerifier) {
        redisService.putValue(PREFIX + state, codeVerifier,STATE_KEY_EXPIRY_MINUTES);
    }

    @Override
    public String getCodeVerifier(String state) {
        return redisService.getValue(PREFIX + state);
    }

    @Override
    public void remove(String state) {
        redisService.revokeLoginKey(PREFIX + state);
    }
}
