package com.serviceplus.authentication.SSO.Mapper;

import com.serviceplus.authentication.SSO.Dto.CommonUserProfiler;
import com.serviceplus.authentication.SSO.Dto.CommonVerification;
import com.serviceplus.authentication.SSO.Dto.JanParichayUserProfile;
import com.serviceplus.authentication.SSO.Provider.SSOProvider;
import org.bouncycastle.jcajce.provider.symmetric.DES;
import org.springframework.stereotype.Component;

import static com.serviceplus.authentication.util.Utility.isEmpty;

@Component
public class JanParichayUserProfileMapper implements UserProfileMapper<JanParichayUserProfile> {

    @Override
    public SSOProvider getProvider() {
        return SSOProvider.JANPARICHAY;
    }

    @Override
    public CommonUserProfiler map(JanParichayUserProfile response) {

        CommonUserProfiler profile = new CommonUserProfiler();

        profile.setSsoProvider(SSOProvider.JANPARICHAY.name());
        profile.setIssuer(response.getIssuer());
        profile.setFirstName(response.getFirstName());
        profile.setLastName(response.getLastName());
        profile.setFullName(response.getFullName());
        profile.setIssueUserId(response.getVerificationIds().getUserId());
        profile.setProviderAccountId(response.getVerificationIds().getUserId());
        profile.setSsoProviderId(response.getVerificationIds().getUserId());

        if(isEmpty(response.getFullName())){
            profile.setFullName(response.getFirstName());
        }

        CommonVerification cm = new CommonVerification();
        cm.setCscId(response.getVerificationIds().getCsc());
        cm.setEmail(response.getVerificationIds().getEmail());
        cm.setMobile(response.getVerificationIds().getMobile());
        cm.setServicePlusId(response.getVerificationIds().getServiceplus());

        profile.setVerification(cm);

        return profile;
    }
}
