package com.serviceplus.authentication.dto;

public class InitializeProfileDto {

	private String uid;
	private String email;
	private String mobileNo;
	private Integer loginPreference;
	private Integer designationId;
	
	public String getUid() {
		return uid;
	}
	public void setUid(String uid) {
		this.uid = uid;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getMobileNo() {
		return mobileNo;
	}
	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}
	public Integer getLoginPreference() {
		return loginPreference;
	}
	public void setLoginPreference(Integer loginPreference) {
		this.loginPreference = loginPreference;
	}
	public Integer getDesignationId() {
		return designationId;
	}
	public void setDesignationId(Integer designationId) {
		this.designationId = designationId;
	}
}
