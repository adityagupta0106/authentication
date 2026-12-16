package com.serviceplus.authentication.SSO.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class JanParichayUserProfile {

    @JsonProperty("issuer")
    private String issuer;

    @JsonProperty("FirstName")
    private String firstName;

    @JsonProperty("LastName")
    private String lastName;

    @JsonProperty("FullName")
    private String fullName;

    @JsonProperty("EmailId")
    private String email;

    @JsonProperty("MobileNo")
    private String mobileNo;

    @JsonProperty("LoginId")
    private String loginId;

    @JsonProperty("UserId")
    private String userId;

    @JsonProperty("UserName")
    private String userName;

    @JsonProperty("Role")
    private String role;

    @JsonProperty("UserType")
    private String userType;

    @JsonProperty("ServiceId")
    private String serviceId;

    @JsonProperty("State")
    private String state;

    @JsonProperty("City")
    private String city;

    @JsonProperty("Country")
    private String country;

    @JsonProperty("Gender")
    private String gender;

    @JsonProperty("verificationIds")
    private VerificationIds verificationIds;

    @JsonProperty("serviceData")
    private Map<String, Object> serviceData;

    @JsonProperty("ParichayId")
    private String parichayId;

    @JsonProperty("ServicePlus")
    private String servicePlus;

    @JsonProperty("ProfilePic")
    private String profilePic;

    @JsonProperty("dob")
    private String dob;

    public static class VerificationIds {

        @JsonProperty("serviceplus")
        private String serviceplus;

        @JsonProperty("userid")
        private String userId;

        @JsonProperty("mobile")
        private String mobile;

        @JsonProperty("email")
        private String email;

        @JsonProperty("csc")
        private Long csc;

        public String getServiceplus() {
            return serviceplus;
        }

        public void setServiceplus(String serviceplus) {
            this.serviceplus = serviceplus;
        }

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getMobile() {
            return mobile;
        }

        public void setMobile(String mobile) {
            this.mobile = mobile;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public Long getCsc() {
            return csc;
        }

        public void setCsc(Long csc) {
            this.csc = csc;
        }
    }

    public String getMobileNo() {
        return mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public String getIssuer() {
        return issuer;
    }

    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getLoginId() {
        return loginId;
    }

    public void setLoginId(String loginId) {
        this.loginId = loginId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public String getServiceId() {
        return serviceId;
    }

    public void setServiceId(String serviceId) {
        this.serviceId = serviceId;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public VerificationIds getVerificationIds() {
        return verificationIds;
    }

    public void setVerificationIds(VerificationIds verificationIds) {
        this.verificationIds = verificationIds;
    }

    public Map<String, Object> getServiceData() {
        return serviceData;
    }

    public void setServiceData(Map<String, Object> serviceData) {
        this.serviceData = serviceData;
    }

    private String tenantId;

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }
}