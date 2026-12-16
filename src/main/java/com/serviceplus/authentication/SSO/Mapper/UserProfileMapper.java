package com.serviceplus.authentication.SSO.Mapper;

import com.serviceplus.authentication.SSO.Dto.CommonUserProfiler;
import com.serviceplus.authentication.SSO.Dto.JanParichayUserProfile;
import com.serviceplus.authentication.SSO.Provider.SSOProvider;

public interface UserProfileMapper<T> {

    SSOProvider getProvider();

    CommonUserProfiler map(T providerResponse);
}
