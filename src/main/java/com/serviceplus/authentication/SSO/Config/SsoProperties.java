package com.serviceplus.authentication.SSO.Config;

import com.serviceplus.authentication.SSO.Dto.OAuthProviderProperties;
import com.serviceplus.authentication.SSO.Provider.SSOProvider;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@ConfigurationProperties(prefix = "sso")
public class SsoProperties {

    /**
     * Default provider configured for the application.
     */
    private SSOProvider provider;

    /**
     * Provider specific configurations.
     * Example keys:
     *  - janparichay
     *  - digilocker
     */
    private Map<String, OAuthProviderProperties> providers = new HashMap<>();

    public SSOProvider getProvider() {
        return provider;
    }

    public void setProvider(SSOProvider provider) {
        this.provider = provider;
    }

    public Map<String, OAuthProviderProperties> getProviders() {
        return providers;
    }

    public void setProviders(Map<String, OAuthProviderProperties> providers) {
        this.providers = providers;
    }

    public OAuthProviderProperties getProviderProperties(SSOProvider provider) {
        return providers.get(provider.name().toLowerCase());
    }
}