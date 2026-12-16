package com.serviceplus.authentication.service;

import com.serviceplus.authentication.Config.UserPreLoginSession;
import com.serviceplus.authentication.Entity.LoginDetails;
import com.serviceplus.authentication.dto.LoginDto;
import com.serviceplus.authentication.dto.LoginResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface LoginService {
	
	Object verifyLogin(LoginDto loginmodel,String seed,String captcha,HttpServletResponse srvResponse,HttpServletRequest request);

	LoginResponse.Data captureProfileDetails(LoginResponse.Data response,LoginDetails userDetails,HttpServletRequest request,HttpServletResponse srvResponse);
	
	String updatePreLoginSession(boolean captcha,boolean seed,String value,String sid);
	
	UserPreLoginSession fetchPreLoginSession(String sid);
}
