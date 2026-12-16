package com.serviceplus.authentication.service;

import java.util.List;

import com.serviceplus.authentication.Entity.LoginDetails;
import com.serviceplus.authentication.Entity.UserSessionObject;
import com.serviceplus.authentication.dto.SessionManagerObject;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface SessionManager {

	SessionManagerObject createSession(HttpServletRequest request,LoginDetails userDetails
			,HttpServletResponse response);
	
	SessionManagerObject generateAuthToken(LoginDetails userDetails,String uuid,List<UserSessionObject.Roles> roleList,
			String userIdentifier, HttpServletRequest request, HttpServletResponse response,String loggerAtk);
}
