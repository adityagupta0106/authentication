package com.serviceplus.authentication.SSO.Config;

import com.serviceplus.authentication.SSO.Dto.JanParichayTenantConfiguration;
import jakarta.servlet.http.HttpServletRequest;

public interface SSOConfigurationService {

    SSOConfiguration getConfiguration(Integer tenantId);

    JanParichayTenantConfiguration getConfiguration(HttpServletRequest request);

}
