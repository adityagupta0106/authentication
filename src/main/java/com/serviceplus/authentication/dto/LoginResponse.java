package com.serviceplus.authentication.dto;

import java.util.List;
import java.util.Map;

import com.serviceplus.authentication.Entity.UserSessionObject;

public class LoginResponse {

	private Data data;
	
	public static class Data{
		private String userId;
		private String message;
		private String token;
		private Integer status;
		private List<UserSessionObject.Roles> roles;
		private String userName;
		
		public List<UserSessionObject.Roles> getRoles() {
			return roles;
		}
		public void setRoles(List<UserSessionObject.Roles> roles) {
			this.roles = roles;
		}
		
		public String getUserId() {
			return userId;
		}
		public void setUserId(String userId) {
			this.userId = userId;
		}
		public String getMessage() {
			return message;
		}
		public void setMessage(String message) {
			this.message = message;
		}
		public String getToken() {
			return token;
		}
		public void setToken(String token) {
			this.token = token;
		}
		public Integer getStatus() {
			return status;
		}
		public void setStatus(Integer status) {
			this.status = status;
		}
		public String getUserName() {
			return userName;
		}
		public void setUserName(String userName) {
			this.userName = userName;
		}
		
	}

	public Data getData() {
		return data;
	}

	public void setData(Data data) {
		this.data = data;
	}
	
	
}
