package com.serviceplus.authentication.SSO.Resolver;

import com.serviceplus.authentication.SSO.Dto.CommonUserProfiler;
import com.serviceplus.authentication.SSO.Dto.ResolvedIdentity;
import com.serviceplus.authentication.SSO.Dto.JanParichayUserProfile;
import com.serviceplus.authentication.SSO.Provider.SSOProvider;

public interface IdentityResolver {

    SSOProvider getProvider();

    ResolvedIdentity resolve(CommonUserProfiler profile);
}