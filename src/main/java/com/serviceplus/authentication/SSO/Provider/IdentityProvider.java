package com.serviceplus.authentication.SSO.Provider;

import com.serviceplus.authentication.SSO.Dto.AuthorizationRequest;
import com.serviceplus.authentication.SSO.Dto.CommonUserProfiler;
import com.serviceplus.authentication.SSO.Dto.ResolvedIdentity;
import com.serviceplus.authentication.SSO.Dto.TokenResponse;
import jakarta.servlet.http.HttpServletRequest;

public interface IdentityProvider {

    /**
     * Returns the unique provider.
     * Example:
     * JANPARICHAY
     * DIGILOCKER
     */
    SSOProvider getProvider();

    /**
     * Creates the authorization request.
     */
    AuthorizationRequest buildAuthorizationRequest(HttpServletRequest request);

    /**
     * Exchanges the authorization code for access and refresh tokens.
     */
    TokenResponse exchangeAuthorizationCode(String code,
                                            String state,
                                            HttpServletRequest request);

    /**
     * Fetches the provider user profile and converts it
     * into the common UserProfile model.
     */
    CommonUserProfiler fetchUserProfile(String accessToken);

    /**
     * Resolves the common user profile into the internal identity
     * used by the authentication service.
     */
    ResolvedIdentity resolveIdentity(CommonUserProfiler profile);

    /**
     * Logs the user out from the provider.
     */
    void logout(String accessToken);
}