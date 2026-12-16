package com.serviceplus.authentication.dto;

import java.util.List;

import com.serviceplus.authentication.Entity.UserSessionObject;

public class SessionManagerObject {

	private String userName;
	private String atk;
	private String authToken;
	private String refreshToken;
	private List<UserSessionObject.Roles> roles;
	
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public String getAtk() {
		return atk;
	}
	public void setAtk(String atk) {
		this.atk = atk;
	}
	public String getAuthToken() {
		return authToken;
	}
	public void setAuthToken(String authToken) {
		this.authToken = authToken;
	}
	public List<UserSessionObject.Roles> getRoles() {
		return roles;
	}
	public void setRoles(List<UserSessionObject.Roles> roles) {
		this.roles = roles;
	}
	public String getRefreshToken() {
		return refreshToken;
	}
	public void setRefreshToken(String refreshToken) {
		this.refreshToken = refreshToken;
	}
}
