package com.serviceplus.authentication.Controller;

import static com.serviceplus.authentication.util.GenerateLoginToken.getSalt;
import static com.serviceplus.authentication.util.KeyGenerator.generateKey;
import static com.serviceplus.authentication.util.Utility.isEmpty;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.serviceplus.authentication.Entity.UserSessionObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.serviceplus.authentication.Config.UserPreLoginSession;
import com.serviceplus.authentication.ExceptionHandler.SPRuntimeError;
import com.serviceplus.authentication.dto.LoginDto;
import com.serviceplus.authentication.service.LoginService;
import com.serviceplus.authentication.service.RedisService;
import com.serviceplus.authentication.util.Utility;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import static com.serviceplus.authentication.util.ApplicationConstants.*;

@RestController
public class LoginController {
	
	@Autowired
	private LoginService loginService;
	
	@Autowired
	private RedisService redisService;
	
	private static final Logger AuthenticationLogger = LogManager.getLogger("AuthenticationLogger");
	
	@PostMapping(value = "login",consumes = MediaType.APPLICATION_JSON_VALUE ,produces=MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> verifyLogin(@RequestBody LoginDto logindto,HttpServletRequest request,HttpServletResponse srvResponse) {
		
		String pre_sid = request.getHeader(PRESID_HEADER);
		String hostHeader = request.getHeader(HOST_HEADER);
		
		if(isEmpty(pre_sid) || isEmpty(hostHeader)) {
			throw new SPRuntimeError("Header missing",HttpStatus.BAD_REQUEST);
		}
		
		UserPreLoginSession preSession = loginService.fetchPreLoginSession(pre_sid);
		
		if(preSession == null || preSession.getCaptchaCode() == null || preSession.getSeed() == null) {
			throw new SPRuntimeError("Not a valid session login again",HttpStatus.BAD_REQUEST);
		}
		
		String seed = preSession.getSeed();
		String captcha = preSession.getCaptchaCode();
		AuthenticationLogger.info("Login initiated for user {} with presid {} seed {} and captcha {} ",logindto.getUserName(),pre_sid,seed,captcha);
		Object response = loginService.verifyLogin(logindto,seed,captcha,srvResponse,request);
		return ResponseEntity.ok(response);
		
	}

	@GetMapping("generateSeed")
	public ResponseEntity<?> generateSeed(HttpServletRequest request,HttpServletResponse srvResponse) {
		 
		Map<String,String> response = new HashMap<>();
		String pre_sid = request.getHeader(PRESID_HEADER);		
		String seed = getSalt();
        String sid = loginService.updatePreLoginSession(false, true, seed, pre_sid);
		response.put("seed", seed);
        response.put("Presid", sid);
		return ResponseEntity.ok(response);
	}
	
	@GetMapping("captcha")
	public ResponseEntity<?> generateCaptcha(HttpServletRequest request,HttpServletResponse srvResponse) {
		 
		Map<String,String> response = new HashMap<>();
		Map<String, String> map;
		try {
			String pre_sid = request.getHeader(PRESID_HEADER);
			
			map = Utility.generateCaptcha();
			String sid = loginService.updatePreLoginSession(true, false, map.entrySet().stream().findFirst().get().getKey(), pre_sid);
			response.put("captchaCode", map.entrySet().stream().findFirst().get().getValue());
			response.put("Presid", sid);
			return ResponseEntity.ok(response);
		} catch (IOException e) {
			e.printStackTrace();
			throw new SPRuntimeError("Some Exception Occurred", HttpStatus.INTERNAL_SERVER_ERROR);						
		}
	}
	
	@GetMapping("/a/captcha")
	public ResponseEntity<?> generateCaptchaForLoggedInUser(@RequestParam(required=false) String removeCaptcha, HttpServletRequest request,HttpServletResponse srvResponse) {
		 
		Map<String,String> response = new HashMap<>();
		Map<String, String> captchaMap;
		try {
            AuthenticationLogger.info("Generating Auth captcha");
			UserSessionObject userSessionDetails = Utility.getUserSessionDetails(request);
			String internalCall=request.getHeader("Internal-Call");
			if(userSessionDetails!=null) {
				if(internalCall!=null && removeCaptcha!=null && removeCaptcha.equals("remove")) {
					userSessionDetails.setCaptchaRequired(false);
					userSessionDetails.setCaptchaKey(null);
					redisService.addToRedisCache(userSessionDetails, userSessionDetails.getAtk());
					return ResponseEntity.ok(response);
				}
				if(internalCall!=null)
					userSessionDetails.setCaptchaRequired(true);
				captchaMap = Utility.generateCaptcha();
				userSessionDetails.setCaptchaKey(captchaMap.entrySet().stream().findFirst().get().getKey());
				redisService.addToRedisCache(userSessionDetails, userSessionDetails.getAtk());
				response.put("captchaCode", captchaMap.entrySet().stream().findFirst().get().getValue());
				return ResponseEntity.ok(response);
			}
			response.put("captchaCode", "");
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			e.printStackTrace();
			throw new SPRuntimeError("Some Exception Occurred", HttpStatus.INTERNAL_SERVER_ERROR);						
		}
	}
}
