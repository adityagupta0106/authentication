package com.serviceplus.authentication.Controller;

import static com.serviceplus.authentication.util.Utility.isServicePlusInternalCall;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.serviceplus.authentication.Config.UserPreLoginSession;
import com.serviceplus.authentication.ExceptionHandler.SPRuntimeError;
import com.serviceplus.authentication.service.LoginService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/b")
public class PrivateApisController {

	@Autowired
	private LoginService loginService;
	
	@GetMapping("fetchCaptcha")
	public ResponseEntity<?> fetchCaptcha(@RequestParam String presid, HttpServletRequest request,HttpServletResponse srvResponse) {
		try {

			if(!isServicePlusInternalCall(request)) {
				throw new SPRuntimeError("Unauthorized Access", HttpStatus.UNAUTHORIZED);
			}
						
			UserPreLoginSession captchaSeed = loginService.fetchPreLoginSession(presid);

			return ResponseEntity.ok(captchaSeed);
		} catch (Exception e) {
			if(e instanceof SPRuntimeError)
				throw e;
			
			e.printStackTrace();
			throw new SPRuntimeError("Some Exception Occurred", HttpStatus.INTERNAL_SERVER_ERROR);						
		}
	}
}
