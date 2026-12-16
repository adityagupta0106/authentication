package com.serviceplus.authentication.SSO.Interface;

import com.serviceplus.authentication.SSO.Dto.CommonUserProfiler;
import com.serviceplus.authentication.SSO.Dto.JanParichayUserProfile;
import com.serviceplus.authentication.SSO.Provider.SSOProvider;
import com.serviceplus.authentication.dto.LoginResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface SSOAuthenticationService {

    LoginResponse authenticate(SSOProvider provider, CommonUserProfiler profile, HttpServletRequest request, HttpServletResponse response);

}
