package com.serviceplus.authentication.Entity;

import java.util.Date;

import com.serviceplus.authentication.util.ApplicationConstants;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "login_details", schema = ApplicationConstants.SP_SCHEMA_NAME)
public class LoginDetails implements java.io.Serializable {
	private static final long serialVersionUID = 1L;

	@Column(name = "sign_no")
	private String signNo;
	
	@Column(name = "passwd")
	private String passwd;

	@Id
	@Column(name = "user_id")
	private Long userId;

	@Column(name = "spdi_status")
	private Integer spdiStatus;
	
	@Column(name = "c_date")
	private Date createdDate;
	
	transient String encUserId;
	
	public String getSignNo() {
		return signNo;
	}
	public void setSignNo(String signNo) {
		this.signNo = signNo;
	}
	public String getPasswd() {
		return passwd;
	}
	public void setPasswd(String passwd) {
		this.passwd = passwd;
	}
	public Long getUserId() {
		return userId;
	}
	public void setUserId(Long userId) {
		this.userId = userId;
	}
	public Integer getSpdiStatus() {
		return spdiStatus;
	}
	public void setSpdiStatus(Integer spdiStatus) {
		this.spdiStatus = spdiStatus;
	}
	public Date getCreatedDate() {
		return createdDate;
	}
	public void setCreatedDate(Date createdDate) {
		this.createdDate = createdDate;
	}
	public String getEncUserId() {
		return encUserId;
	}
	public void setEncUserId(String encUserId) {
		this.encUserId = encUserId;
	}
}
