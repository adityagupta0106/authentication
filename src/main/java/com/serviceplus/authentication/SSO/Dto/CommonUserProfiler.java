package com.serviceplus.authentication.SSO.Dto;

public class CommonUserProfiler {

    private String ssoProvider;

    private String issuer;

    private String firstName;

    private String lastName;

    private String fullName;

    private String issueUserId;

    private String tenantId;

    private String  identity;

    transient private String providerAccountId;

    private String ssoProviderId;

    private CommonVerification verification;

    public String getIssuer() {
        return issuer;
    }

    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public CommonVerification getVerification() {
        return verification;
    }

    public void setVerification(CommonVerification verification) {
        this.verification = verification;
    }

    public String getIssueUserId() {
        return issueUserId;
    }

    public void setIssueUserId(String issueUserId) {
        this.issueUserId = issueUserId;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getSsoProvider() {
        return ssoProvider;
    }

    public void setSsoProvider(String ssoProvider) {
        this.ssoProvider = ssoProvider;
    }

    public String getIdentity() {
        return identity;
    }

    public void setIdentity(String identity) {
        this.identity = identity;
    }

    public String getProviderAccountId() {
        return providerAccountId;
    }

    public void setProviderAccountId(String providerAccountId) {
        this.providerAccountId = providerAccountId;
    }

    public String getSsoProviderId() {
        return ssoProviderId;
    }

    public void setSsoProviderId(String ssoProviderId) {
        this.ssoProviderId = ssoProviderId;
    }
}
