package com.serviceplus.authentication.service.Implementation;

import static com.serviceplus.authentication.util.ApplicationConstants.*;
import static com.serviceplus.authentication.util.Utility.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import com.serviceplus.authentication.dto.TokenBundleDto;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.serviceplus.authentication.Entity.LoginDetails;
import com.serviceplus.authentication.Entity.UserAuthModel;
import com.serviceplus.authentication.Entity.UserSessionObject;
import com.serviceplus.authentication.Entity.UserSessionObject.Roles;
import com.serviceplus.authentication.ExceptionHandler.SPRuntimeError;
import com.serviceplus.authentication.Repository.CustomQueryRepository;
import com.serviceplus.authentication.dto.FetchRoleResponseDto;
import com.serviceplus.authentication.dto.SessionManagerObject;
import com.serviceplus.authentication.dto.UserProfileApiDto;
import com.serviceplus.authentication.kafka.KafkaProducer;
import com.serviceplus.authentication.service.JWTService;
import com.serviceplus.authentication.service.RedisService;
import com.serviceplus.authentication.service.SessionManager;
import com.serviceplus.authentication.service.UserProfileService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class SessionManagerImpl implements SessionManager {

	private static final Logger AuthenticationLogger = LogManager.getLogger("AuthenticationLogger");
	
	private final RedisService redisService;
	private final String aesAuthKey;
	private final String cookieHttpsOnly;
	private final String cookieSameSite;
	private final String authMetaTopic;
	private final UserProfileService userProfileService;
	private final CustomQueryRepository customQueryRepository;
	private final KafkaProducer kafkaProducer;
	private final TokenService tokenService;

	public SessionManagerImpl(
			RedisService redisService,
			@Value("${aesAuthKey}") String aesAuthKey,
			@Value("${auth.cookie.https:true}") String cookieHttpsOnly,
			@Value("${auth.cookie.sameSite:none}") String cookieSameSite,
			@Value("${auth.meta.topic:authMetaTopic}") String authMetaTopic,
			UserProfileService userProfileService,
			CustomQueryRepository customQueryRepository,
			KafkaProducer kafkaProducer,
			TokenService tokenService) {
		this.redisService = redisService;
		this.aesAuthKey = aesAuthKey;
		this.cookieHttpsOnly = cookieHttpsOnly;
		this.cookieSameSite = cookieSameSite;
		this.authMetaTopic = authMetaTopic;
		this.userProfileService = userProfileService;
		this.customQueryRepository = customQueryRepository;
		this.kafkaProducer = kafkaProducer;
		this.tokenService = tokenService;
	}
	
	@Override
	public SessionManagerObject createSession(HttpServletRequest request, LoginDetails userDetails,
											 HttpServletResponse response) {
		
		try {
			String userIdentifier = createUserIdentifier(request);		
			String atk = generateUUID();
            String cryptoAtk = SHA256(atk);

			AuthenticationLogger.info("[atk: {}] Creating session for user {}", cryptoAtk, userDetails.getSignNo());
			
			FetchRoleResponseDto roles = userProfileService.getUserRoles(userDetails.getEncUserId());
			List<Roles> role = roles.getData().getRoles();
			AuthenticationLogger.info("[atk: {}] Roles for user {} are {}", cryptoAtk, userDetails.getSignNo(), role.toString());
	
			SessionManagerObject session = generateAuthToken(userDetails, atk, role, userIdentifier, request, response,cryptoAtk);
			session.setAtk(cryptoAtk);
			session.setRoles(role);
			
			return session;
		}
		catch(Exception e) {
			AuthenticationLogger.info("Exception occurred while creating session for user {} with error {}", userDetails.getSignNo(), e.getMessage());
			e.printStackTrace();
			throw e;
		}
	}
	
	@Override
	public SessionManagerObject generateAuthToken(LoginDetails userDetails, String uuid, List<UserSessionObject.Roles> roleList,
												 String userIdentifier, HttpServletRequest request, HttpServletResponse response,String loggerAtk) {

		SessionManagerObject session = new SessionManagerObject();
		
		try {

			AuthenticationLogger.info("[atk: {}] Creating jwt for user {}", loggerAtk, userDetails.getSignNo());
			String jwt = "";

            String query = fetchProfileApiBody(
                    userDetails.getEncUserId(),
                    "u_userName u_emailId u_clcId u_clcName "
                            + "u_mobileNo u_designationId "
                            + "u_cugType u_approvalRequired "
                            + "ul_entityId ul_locationId "
                            + "ul_entityLevelId ul_locationName "
                            + "ul_entityLevelName ul_categoryId");

            UserProfileApiDto userProfile = userProfileService.fetchProfileDetails(null, userDetails, request, response, query, "");
			AuthenticationLogger.info("[atk: {}] Profile fetched for user {} with profile details {}", loggerAtk, userDetails.getSignNo(), userProfile.getData().getProfile().toString());

			String csrfToken = tokenService.generateCsrfToken();
			response.setHeader(CSRF_HEADER_KEY, csrfToken);
			String tenantId = userProfileService.fetchTenantId(request);
            Optional<Roles> instanceUser = roleList.stream().filter(r -> r.getRoleId() == INSTANCE_ADMIN_USER_ROLE).findFirst();
            boolean instanceAdmin = instanceUser.isPresent();
			
			if(isEmpty(tenantId)) {
				if(!instanceAdmin) {
				  throw new SPRuntimeError("Tenant configuration missing", HttpStatus.FAILED_DEPENDENCY);
				}
			}
			
			saveAuthToken(jwt, uuid, userDetails, userIdentifier, userProfile, csrfToken, tenantId);

            UserSessionObject user = getSessionObject(
                                            jwt,
                                            userDetails.getUserId(),
                                            uuid,
                                            roleList,
                                            userDetails.getSignNo(),
                                            userProfile.getData().getProfile().getU_clcId(),
                                            userIdentifier,
                                            userProfile.getData().getProfile().getU_emailId(),
                                            new Date(),
                                            userProfile.getData().getProfile().getUl_locationId(),
                                            userProfile.getData().getProfile().getUl_entityId(),
                                            userProfile.getData().getProfile().getUl_locationName(),
                                            userProfile.getData().getProfile().getU_clcName(),
                                            userProfile.getData().getProfile().getU_mobileNo(),
                                            userProfile.getData().getProfile().getU_userName(),
                                            userProfile.getData().getProfile().getU_designationId(),
                                            userProfile.getData().getProfile().getUl_entityLevelId(),
                                            userProfile.getData().getProfile().getUl_entityLevelName(),
                                            csrfToken,
                                            tenantId,
                                            userProfile.getData().getProfile().getUl_categoryId(),
                                            userDetails.getSpdiStatus(),
                                            userProfile.getData().getProfile().getU_approvalRequired(),
                                            userProfile.getData().getProfile().getU_cugType(),
                                            instanceAdmin
                                    );
			
			List<Integer> identifiedUserSetIds = userProfileService.fetchIdentifiedUserSetIds(userDetails.getUserId(), tenantId);
			user.setIdentifiedUserSetIds(identifiedUserSetIds != null ? identifiedUserSetIds : new ArrayList<>());
			AuthenticationLogger.info("[atk: {}] Identified user sets for user {}: {}", loggerAtk, userDetails.getSignNo(), user.getIdentifiedUserSetIds());

			//redisService.addToRedisCache(user, uuid);
			//AuthenticationLogger.info("[atk: {}] Session data added to cache for user {}", loggerAtk, userDetails.getSignNo());

			// Request full dual-token session from Authorization Service
			String clientIp = getClientIpAddr(request);
			String userAgent = request.getHeader(HEADER_USER_AGENT);
			TokenBundleDto bundle = tokenService.createFullSession(user, clientIp, userAgent);
			String finalToken;
			boolean secure = isEmpty(cookieHttpsOnly) || Boolean.parseBoolean(cookieHttpsOnly);
			String sameSite = isEmpty(cookieSameSite) ? "none" : cookieSameSite;

            finalToken = bundle.getAccessToken();

            int accessAge = bundle.getExpiresIn() != null ? (int) (bundle.getExpiresIn() / 1000) : 900;
            int refreshAccessAge = bundle.getRefreshExpiresIn() != null ? (int) (bundle.getRefreshExpiresIn() / 1000) : 86400;

            response.addCookie(createCookie(AUTH_TOKEN_KEY, finalToken, true, secure, sameSite, "/", refreshAccessAge));

            if (bundle.getRefreshToken() != null) {
                response.addCookie(createCookie(REFRESH_COOKIE_NAME, bundle.getRefreshToken(), true, secure, sameSite, "/", refreshAccessAge));
            }
            if (bundle.getCsrfToken() != null) {
                response.setHeader(CSRF_HEADER_KEY, bundle.getCsrfToken());
            }

            AuthenticationLogger.info("[atk: {}] Dual-token session created successfully via Authorization Service for user {}", loggerAtk, userDetails.getSignNo());

			session.setAuthToken(finalToken);
			session.setUserName(userProfile.getData().getProfile().getU_userName());

		}
		catch(Exception e) {
			e.printStackTrace();
			AuthenticationLogger.info("[atk: {}] Exception occurred while creating token for user {} with error {}", loggerAtk, userDetails.getSignNo(), e.getMessage());
			throw e;
		}
		
		return session;
	}

	private UserAuthModel saveAuthToken(String jwt, String uuid, LoginDetails userDetails, String userIdentifier,
			UserProfileApiDto userProfile, String passkey, String tenantId) {
		UserAuthModel uam = new UserAuthModel();
        UserAuthModel.Id id = new UserAuthModel.Id();
        id.setUuid(uuid);
		uam.setUserId(userDetails.getUserId());
		uam.setCreationDate(new Date());
		uam.setLastCheckTime(new Date());
		uam.setSignNo(userDetails.getSignNo());
		uam.setStateId(userProfile.getData().getProfile().getU_clcId());
		uam.setUserIdentifier(userIdentifier);
		uam.setEmail(userProfile.getData().getProfile().getU_emailId());
		uam.setTenantId(tenantId);
        uam.setId(id);
		
		customQueryRepository.mergeEntity(uam);
		return uam;
	}
}
