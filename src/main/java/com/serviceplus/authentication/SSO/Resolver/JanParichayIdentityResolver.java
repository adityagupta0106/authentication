package com.serviceplus.authentication.SSO.Resolver;

import com.serviceplus.authentication.ExceptionHandler.SPRuntimeError;
import com.serviceplus.authentication.SSO.Dto.CommonUserProfiler;
import com.serviceplus.authentication.SSO.Dto.CommonVerification;
import com.serviceplus.authentication.SSO.Dto.ResolvedIdentity;
import com.serviceplus.authentication.SSO.Provider.SSOMappingType;
import com.serviceplus.authentication.SSO.Provider.SSOProvider;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class JanParichayIdentityResolver implements IdentityResolver {

    @Override
    public SSOProvider getProvider() {
        return SSOProvider.JANPARICHAY;
    }

    @Override
    public ResolvedIdentity resolve(CommonUserProfiler profile) {

        CommonVerification ids = profile.getVerification();

        if (ids == null) {
            throw new SPRuntimeError("Verification IDs not available.", HttpStatus.FAILED_DEPENDENCY);
        }

        if (ids.getCscId() != null) {
            return new ResolvedIdentity(String.valueOf(ids.getCscId()), SSOMappingType.CSC);
        }

        if (ids.getServicePlusId() != null && !ids.getServicePlusId().isBlank()) {
            return new ResolvedIdentity(ids.getServicePlusId(), SSOMappingType.OFFICIAL);
        }

        if (profile.getIssueUserId() != null && !profile.getIssueUserId().isBlank()) {
            return new ResolvedIdentity(profile.getIssueUserId(), SSOMappingType.CITIZEN);
        }

        throw new SPRuntimeError("Unable to resolve SSO identity.", HttpStatus.BAD_REQUEST);
    }

}
