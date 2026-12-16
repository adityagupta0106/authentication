package com.serviceplus.authentication.service.Implementation;

import static com.serviceplus.authentication.util.ApplicationConstants.PRESID_HEADER;
import static com.serviceplus.authentication.util.Utility.*;

import java.util.Date;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.serviceplus.authentication.Config.UserPreLoginSession;
import com.serviceplus.authentication.Entity.LoginDetails;
import com.serviceplus.authentication.ExceptionHandler.SPRuntimeError;
import com.serviceplus.authentication.Repository.LoginRepository;
import com.serviceplus.authentication.Repository.UserPreLoginSessionRepository;
import com.serviceplus.authentication.dto.LoginDto;
import com.serviceplus.authentication.dto.LoginResponse;
import com.serviceplus.authentication.dto.SessionManagerObject;
import com.serviceplus.authentication.service.LoginService;
import com.serviceplus.authentication.service.RedisService;
import com.serviceplus.authentication.service.SessionManager;
import com.serviceplus.authentication.service.UserProfileService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class LoginServiceImpl implements LoginService{

	private static final Logger AuthenticationLogger = LogManager.getLogger("AuthenticationLogger");
	
	@Autowired
	private LoginRepository loginRepository;
	
	@Autowired
	private RedisService redisService;
	
	@Autowired
	private UserProfileService userProfileService;
	
	@Autowired
	private SessionManager sessionManager;
	
	@Value("${aesAuthKey}")
	private String aesAuthKey;
	
	@Autowired
	private UserPreLoginSessionRepository userPreLoginSessionRepository;
	
	@Override
	public Object verifyLogin(LoginDto loginmodel,String seed,String captcha,HttpServletResponse srvResponse,HttpServletRequest request) {

		try {
			LoginResponse response  = new LoginResponse();
			String signNo = loginmodel.getUserName();
			String passwd = loginmodel.getPassword();
			String seedPasswd = loginmodel.getAuthString();
			String userCaptcha = loginmodel.getCaptcha();
			LoginResponse.Data data = new LoginResponse.Data();

//          authString!captcha!userName!password!userKey

//            String authString = loginmodel.getAuthString();
//            String[] split = authString.split("!");
//            String seedPasswd1 = split[0];
//            String userCaptcha1 = split[1];
//            String signNo1 = split[2];
//            String passwd1 = split[3];
//            String userKey = split[4];

            if(!captcha.equals(userCaptcha)) {
				AuthenticationLogger.info("Captcha validation failed for user {} ",signNo);
				throw new SPRuntimeError("Invalid Captcha",HttpStatus.BAD_REQUEST);
			}
			
			if(isEmpty(signNo) || isEmpty(passwd) || isEmpty(seedPasswd)) {
				throw new SPRuntimeError("All parameters required",HttpStatus.BAD_REQUEST);
			}

//            String userKeyServerSide =  SHA256(signNo1+seed);
//
//            if(!userKeyServerSide.equals(userKey)){
//                //throw new SPRuntimeError("Either username or password is incorrect",HttpStatus.UNAUTHORIZED);
//            }

			LoginDetails userDetails = loginRepository.getUser(signNo);
			
			if(userDetails == null || userDetails.getUserId() == null) {
				throw new SPRuntimeError("Either username or password is incorrect",HttpStatus.UNAUTHORIZED);
			}
			
			String dbPasswd = userDetails.getPasswd();
			String shaOriginalPasswd =  SHA256(passwd+seed);
			if(seedPasswd.equalsIgnoreCase(shaOriginalPasswd) && dbPasswd.equalsIgnoreCase(passwd)) {
				AuthenticationLogger.info("Authentication successful for user {} with status {}",signNo,userDetails.getSpdiStatus());

				Integer accountStatus = userDetails.getSpdiStatus();
				data.setStatus(accountStatus);
				String encuserName = AESEncrypt(userDetails.getUserId().toString(), aesAuthKey);
				
				if(accountStatus.intValue() == 0) {
					userDetails.setEncUserId(encuserName);
					data = captureProfileDetails(data,userDetails,request,srvResponse);
				}
				
				else if(accountStatus.intValue() == 1) {					
					userDetails.setEncUserId(encuserName);
					data = captureProfileDetails(data,userDetails,request,srvResponse);
				}
				
				else if(accountStatus.intValue() == 2) {
					// Change password
				}
				
				else if(accountStatus.intValue() == 3) {
				
					data.setMessage("Valid User");
					data.setUserId(encuserName);
					userDetails.setEncUserId(encuserName);
								
					SessionManagerObject session = sessionManager.createSession(request,userDetails,srvResponse);					
					data.setToken(session.getAtk());
					data.setRoles(session.getRoles());
					data.setUserName(session.getUserName());
					removePreSession(request);
					
				}
			}
			else {
				AuthenticationLogger.info("Authentication failed for user {} ",signNo);
				throw new SPRuntimeError("Either username or password is incorrect",HttpStatus.UNAUTHORIZED);
			}
		    response.setData(data);
		    return response;
		}
		catch(Exception e) {
			if(e instanceof SPRuntimeError) {
				throw e;
			}
			else {
				e.printStackTrace();
				throw new SPRuntimeError("Something went wrong",HttpStatus.INTERNAL_SERVER_ERROR);
			}
		}
	}

	@Override
	public LoginResponse.Data captureProfileDetails(LoginResponse.Data response,LoginDetails userDetails,HttpServletRequest request,HttpServletResponse srvResponse) {

		SessionManagerObject session = sessionManager.createSession(request,userDetails,srvResponse);
		//redisService.addNonActivatedUser(session.getAtk(), userDetails.getSignNo());

		response.setUserId(userDetails.getEncUserId());
		response.setMessage("Profile Details Required");
		response.setToken(session.getAtk());
		response.setUserName(session.getUserName());
        response.setRoles(session.getRoles());
		
		return response;
	}
	
	@Override
	public UserPreLoginSession fetchPreLoginSession(String sid) {
		UserPreLoginSession session = (UserPreLoginSession) redisService.fetchFromRedisCache(sid, UserPreLoginSession.class);
		return session;
	}
	
	@Override
	public String updatePreLoginSession(boolean captcha,boolean seed,String value,String sid) {
		UserPreLoginSession session =  isEmpty(sid) ? null : fetchPreLoginSession(sid);
		AuthenticationLogger.info("Session found for sid {} => {}  and captcha {} , seed {},value -> {}",sid,session != null,captcha,seed,value);
		
		if(session == null) {
			session = new UserPreLoginSession();
		    sid =  generateUUID();
		}
		
		session.setSid(sid);
		
		if(captcha) {
			session.setCaptchaCode(value);
		}
		else if(seed) {
			session.setSeed(value);
		}
		
		redisService.addToRedisCache(session, sid);
		return sid;
	}

	private void removePreSession(HttpServletRequest request) {
		String sid = request.getHeader(PRESID_HEADER);
		redisService.revokeLoginKey(sid);
	}
}
