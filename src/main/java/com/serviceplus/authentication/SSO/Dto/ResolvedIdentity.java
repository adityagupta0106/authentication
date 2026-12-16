package com.serviceplus.authentication.SSO.Dto;

import com.serviceplus.authentication.SSO.Provider.SSOMappingType;

public class ResolvedIdentity {

    private String providerUserId;
    private SSOMappingType mappingType;

    public ResolvedIdentity() {
    }

    public ResolvedIdentity(String providerUserId, SSOMappingType mappingType) {
        this.providerUserId = providerUserId;
        this.mappingType = mappingType;
    }

    public String getProviderUserId() {
        return providerUserId;
    }

    public void setProviderUserId(String providerUserId) {
        this.providerUserId = providerUserId;
    }

    public SSOMappingType getMappingType() {
        return mappingType;
    }

    public void setMappingType(SSOMappingType mappingType) {
        this.mappingType = mappingType;
    }
}
