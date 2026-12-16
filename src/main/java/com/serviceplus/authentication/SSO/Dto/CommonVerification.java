package com.serviceplus.authentication.SSO.Dto;

public class CommonVerification {

    private String servicePlusId;
    private Long cscId;
    private String email;
    private String mobile;

    public String getServicePlusId() {
        return servicePlusId;
    }

    public void setServicePlusId(String servicePlusId) {
        this.servicePlusId = servicePlusId;
    }

    public Long getCscId() {
        return cscId;
    }

    public void setCscId(Long cscId) {
        this.cscId = cscId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }
}
