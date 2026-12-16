package com.serviceplus.authentication.Config;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.serviceplus.authentication.util.ApplicationConstants;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "user_pre_login_session", schema = ApplicationConstants.SP_SCHEMA_NAME)
public class UserPreLoginSession {
	
	@Id
	@Column(name = "sid")
	@JsonIgnore
	private String sid;
	
	@Column(name = "captcha_code")
	private String captchaCode;
	
	@Column(name = "seed")
	private String seed;
	
	public String getSeed() {
		return seed;
	}

	public void setSeed(String seed) {
		this.seed = seed;
	}

	public String getCaptchaCode() {
		return captchaCode;
	}
	
	public void setCaptchaCode(String captchaCode) {
			this.captchaCode = captchaCode;
	}

	public String getSid() {
		return sid;
	}

	public void setSid(String sid) {
		this.sid = sid;
	}
}
