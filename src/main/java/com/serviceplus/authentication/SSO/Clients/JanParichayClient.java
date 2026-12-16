package com.serviceplus.authentication.SSO.Clients;

import com.serviceplus.authentication.ExternalApiClient.EsbClient;
import com.serviceplus.authentication.SSO.Dto.JanParichayTenantConfiguration;
import com.serviceplus.authentication.SSO.Dto.TokenResponse;
import com.serviceplus.authentication.SSO.Dto.JanParichayUserProfile;
import com.serviceplus.authentication.SSO.Properties.JanParichayProperties;
import com.serviceplus.authentication.SSO.Provider.SSOProvider;
import com.serviceplus.authentication.dto.IntegrationRequest;
import com.serviceplus.authentication.dto.IntegrationResponse;
import com.serviceplus.authentication.service.UserProfileService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.Map;

import static com.serviceplus.authentication.util.ApplicationConstants.HOST_HEADER;
import static com.serviceplus.authentication.util.Utility.entityToString;
import static com.serviceplus.authentication.util.Utility.stringToEntity;

@Component
public class JanParichayClient {

    private static final Logger log = LoggerFactory.getLogger("ssoLogin");

    private final WebClient webClient;
    private final JanParichayProperties properties;
    private final UserProfileService userProfileService;
    private final EsbClient esbClient;

    public JanParichayClient(WebClient webClient, JanParichayProperties properties, UserProfileService userProfileService, EsbClient esbClient) {
        this.webClient = webClient;
        this.properties = properties;
        this.userProfileService = userProfileService;
        this.esbClient = esbClient;
    }

    public String buildAuthorizationUrl(String state, String codeChallenge, HttpServletRequest request) {

        JanParichayTenantConfiguration tenantConfig = getTenantConfig(request);

        String clientId = tenantConfig.getData().getJanParichay().getClientId();
        String redirectUri = getRedirectURI(request.getHeader(HOST_HEADER));

        log.info("Building JanParichay authorization URL. clientId={}, redirectUri={} ,state={}", clientId, redirectUri,state);

        String url = UriComponentsBuilder
                .fromUriString(properties.getAuthorizeUrl())
                .queryParam("client_id", clientId)
                .queryParam("redirect_uri", redirectUri)
                .queryParam("response_type", "code")
                .queryParam("scope", properties.getScope())
                .queryParam("state", state)
                .queryParam("code_challenge", codeChallenge)
                .queryParam("code_challenge_method", "S256")
                .build()
                .toUriString();

        log.debug("Authorization URL generated successfully.");

        return url;
    }

    public TokenResponse exchangeAuthorizationCode(String code, String codeVerifier, HttpServletRequest request) {

        JanParichayTenantConfiguration tenantConfig = getTenantConfig(request);

        String clientId = tenantConfig.getData().getJanParichay().getClientId();

        String clientSecret = tenantConfig.getData().getJanParichay().getClientSecret();

        String redirectUri = getRedirectURI(request.getHeader(HOST_HEADER));

        Map<String, Object> form = new HashMap<>();

        form.put("grant_type", "authorization_code");
        form.put("client_id", clientId);
        form.put("client_secret", clientSecret);
        form.put("redirect_uri", redirectUri);
        form.put("code", code);
        form.put("code_verifier", codeVerifier);

        IntegrationRequest integrationRequest = new IntegrationRequest();

        integrationRequest.setProvider(SSOProvider.JANPARICHAY.name());
        integrationRequest.setOperation("TOKEN");
        integrationRequest.setUrl(properties.getTokenUrl());
        integrationRequest.setMethod(HttpMethod.POST.name());
        integrationRequest.setProtocol("REST");

        integrationRequest.setContentType(MediaType.APPLICATION_FORM_URLENCODED_VALUE);

        integrationRequest.setBody(form);

        log.info("Calling ESB for JanParichay token exchange. operation=TOKEN, endpoint={}", properties.getTokenUrl());

        IntegrationResponse integrationResponse = esbClient.invoke(integrationRequest);

        log.info("ESB response received for JanParichay token exchange.");

        TokenResponse tokenResponse = (TokenResponse) stringToEntity(integrationResponse.getBody().toString(), TokenResponse.class);

        log.info("JanParichay access token received successfully.");

        return tokenResponse;
    }

    public JanParichayUserProfile fetchUserProfile(String accessToken) {

        log.info("Fetching user profile from JanParichay through ESB.");
        log.info("User details endpoint={}", properties.getUserDetailsUrl());

        IntegrationRequest integrationRequest = new IntegrationRequest();

        integrationRequest.setProvider("JANPARICHAY");
        integrationRequest.setOperation("USER_DETAILS");
        integrationRequest.setUrl(properties.getUserDetailsUrl());
        integrationRequest.setMethod(HttpMethod.GET.name());
        integrationRequest.setProtocol("REST");
        integrationRequest.setContentType(MediaType.APPLICATION_FORM_URLENCODED_VALUE);

        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", accessToken);

        integrationRequest.setHeaders(headers);

        IntegrationResponse integrationResponse = esbClient.invoke(integrationRequest);

        log.info("ESB response received for JanParichay user profile.");

        JanParichayUserProfile userProfile = (JanParichayUserProfile) stringToEntity(integrationResponse.getBody().toString(), JanParichayUserProfile.class);

        log.info("User profile fetched successfully. issuer={}, userId={}", userProfile.getIssuer(), userProfile.getUserId());

        return userProfile;
    }

    public void logout(String accessToken) {

        log.info("Revoking JanParichay access token through ESB.");
        log.info("Revoke endpoint={}", properties.getRevokeUrl());

        IntegrationRequest integrationRequest = new IntegrationRequest();

        integrationRequest.setProvider("JANPARICHAY");
        integrationRequest.setOperation("REVOKE");
        integrationRequest.setUrl(properties.getRevokeUrl());
        integrationRequest.setMethod(HttpMethod.POST.name());
        integrationRequest.setProtocol("REST");
        integrationRequest.setContentType(MediaType.APPLICATION_JSON_VALUE);

        Map<String, String> headers = new HashMap<>();

        headers.put("Authorization", "Bearer " + accessToken);
        integrationRequest.setHeaders(headers);
        IntegrationResponse integrationResponse = esbClient.invoke(integrationRequest);
        log.info("JanParichay access token revoked successfully through ESB.");
    }


    private String getRedirectURI(String domain) {
        return "https://" + domain + properties.getRedirectUri();
    }

    private JanParichayTenantConfiguration getTenantConfig(HttpServletRequest request){
        return (JanParichayTenantConfiguration) stringToEntity(
                userProfileService.fetchConfiguration(
                        request,"JANARICHAY"),JanParichayTenantConfiguration.class
        );
    }
}