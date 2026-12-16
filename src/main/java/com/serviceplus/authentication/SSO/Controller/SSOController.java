package com.serviceplus.authentication.SSO.Controller;

import com.serviceplus.authentication.SSO.Config.SsoProperties;
import com.serviceplus.authentication.SSO.Dto.AuthorizationRequest;
import com.serviceplus.authentication.SSO.Dto.CommonUserProfiler;
import com.serviceplus.authentication.SSO.Dto.TokenResponse;
import com.serviceplus.authentication.SSO.Dto.JanParichayUserProfile;
import com.serviceplus.authentication.SSO.Interface.SSOAuthenticationService;
import com.serviceplus.authentication.SSO.Provider.IdentityProvider;
import com.serviceplus.authentication.SSO.Provider.SSOProvider;
import com.serviceplus.authentication.SSO.Registry.IdentityProviderRegistry;
import com.serviceplus.authentication.dto.LoginResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static com.serviceplus.authentication.util.Utility.entityToString;

@RestController
@RequestMapping("/sso")
public class SSOController {

    private static final Logger log = LoggerFactory.getLogger("ssoLogin");

    private final IdentityProviderRegistry registry;
    private final SsoProperties ssoProperties;
    private final SSOAuthenticationService authenticationService;

    public SSOController(IdentityProviderRegistry registry, SsoProperties ssoProperties, SSOAuthenticationService authenticationService) {
        this.registry = registry;
        this.ssoProperties = ssoProperties;
        this.authenticationService = authenticationService;
    }

    @GetMapping("/login")
    public ResponseEntity<?> login(HttpServletRequest request) {

        SSOProvider provider = ssoProperties.getProvider();

        log.info("Received SSO login request. Provider={}", provider);

        IdentityProvider identityProvider = registry.getProvider(provider);

        AuthorizationRequest authorizationRequest = identityProvider.buildAuthorizationRequest(request);

        log.info("Authorization request generated successfully for Provider={}", provider);

        return ResponseEntity.ok(authorizationRequest);
    }

    @PostMapping("/auth/callback")
    public ResponseEntity<LoginResponse> callback(@RequestParam("code") String code,
                                                  @RequestParam("state") String state,
                                                  HttpServletRequest request,
                                                  HttpServletResponse response) {

        SSOProvider provider = ssoProperties.getProvider();

        log.info("Received OAuth callback. Provider={} state={}", provider,state);
        log.info("Validating authorization code and state.");

        IdentityProvider identityProvider = registry.getProvider(provider);

        TokenResponse tokenResponse = identityProvider.exchangeAuthorizationCode(code, state, request);

        log.info("Access token obtained successfully.");

        CommonUserProfiler profile = identityProvider.fetchUserProfile(tokenResponse.getAccessToken());

        log.info("User profile retrieved successfully. Issuer={}, UserId={}, Profile={}", profile.getIssuer(), profile.getIssueUserId(),entityToString(profile));

        LoginResponse loginResponse = authenticationService.authenticate(provider, profile, request, response);

        log.info("SSO authentication completed successfully for UserId={}", profile.getIssueUserId());

        return ResponseEntity.ok(loginResponse);
    }
}