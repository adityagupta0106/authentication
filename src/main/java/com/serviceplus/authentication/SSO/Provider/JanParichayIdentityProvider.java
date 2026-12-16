package com.serviceplus.authentication.SSO.Provider;

import com.serviceplus.authentication.ExceptionHandler.SPRuntimeError;
import com.serviceplus.authentication.SSO.Clients.JanParichayClient;
import com.serviceplus.authentication.SSO.Dto.*;
import com.serviceplus.authentication.SSO.Mapper.UserProfileMapper;
import com.serviceplus.authentication.SSO.Mapper.UserProfileMapperRegistry;
import com.serviceplus.authentication.SSO.Resolver.IdentityResolver;
import com.serviceplus.authentication.SSO.State.StateStorageService;
import com.serviceplus.authentication.SSO.Utility.PKCEUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class JanParichayIdentityProvider implements IdentityProvider {

    private final JanParichayClient janParichayClient;
    private final PKCEUtil pkceUtil;
    private final StateStorageService stateStorageService;
    private final UserProfileMapperRegistry mapperRegistry;
    private final IdentityResolver identityResolver;

    public JanParichayIdentityProvider(JanParichayClient janParichayClient, PKCEUtil pkceUtil, StateStorageService stateStorageService, UserProfileMapperRegistry mapperRegistry, IdentityResolver identityResolver) {
        this.janParichayClient = janParichayClient;
        this.pkceUtil = pkceUtil;
        this.stateStorageService = stateStorageService;
        this.mapperRegistry = mapperRegistry;
        this.identityResolver = identityResolver;
    }

    @Override
    public SSOProvider getProvider() {
        return SSOProvider.JANPARICHAY;
    }

    @Override
    public AuthorizationRequest buildAuthorizationRequest(HttpServletRequest request) {

        String state = UUID.randomUUID().toString();

        String codeVerifier = pkceUtil.generateCodeVerifier();

        String codeChallenge = pkceUtil.generateCodeChallenge(codeVerifier);

        stateStorageService.save(state, codeVerifier);

        String authorizationUrl = janParichayClient.buildAuthorizationUrl(state, codeChallenge, request);

        return new AuthorizationRequest(authorizationUrl, state);
    }

    @Override
    public TokenResponse exchangeAuthorizationCode(String code, String state,HttpServletRequest request) {

        String codeVerifier = stateStorageService.getCodeVerifier(state);

        if (codeVerifier == null) {
            throw new SPRuntimeError("Invalid or expired state.", HttpStatus.BAD_REQUEST);
        }

        TokenResponse tokenResponse = janParichayClient.exchangeAuthorizationCode(code, codeVerifier,request);
        stateStorageService.remove(state);

        return tokenResponse;
    }

    @Override
    public CommonUserProfiler fetchUserProfile(String accessToken) {

        JanParichayUserProfile response = janParichayClient.fetchUserProfile(accessToken);
        UserProfileMapper<JanParichayUserProfile> mapper = mapperRegistry.getMapper(getProvider());

        return mapper.map(response);
    }

    @Override
    public void logout(String accessToken) {
        janParichayClient.logout(accessToken);
    }

    @Override
    public ResolvedIdentity resolveIdentity(CommonUserProfiler profile) {
        return identityResolver.resolve(profile);
    }
}