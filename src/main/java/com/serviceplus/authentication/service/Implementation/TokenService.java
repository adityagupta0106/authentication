package com.serviceplus.authentication.service.Implementation;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.serviceplus.authentication.Entity.UserSessionObject;
import com.serviceplus.authentication.dto.TokenBundleDto;
import com.serviceplus.authentication.service.CallExternalEndpointService;
import static com.serviceplus.authentication.util.ApplicationConstants.HEADER_CLIENT_IP;
import static com.serviceplus.authentication.util.ApplicationConstants.HEADER_USER_AGENT;
import static com.serviceplus.authentication.util.Utility.entityToString;
import static com.serviceplus.authentication.util.Utility.stringToEntity;

@Service
public class TokenService {

	private final CallExternalEndpointService<?> externalEndpointService;
	private final String authorizationServiceUrl;

	public TokenService(CallExternalEndpointService<?> externalEndpointService,
						@Value("${splus.authorization.service}") String authorizationServiceUrl) {
		this.externalEndpointService = externalEndpointService;
		this.authorizationServiceUrl = authorizationServiceUrl;
	}
	
	public String generateCsrfToken() {
		String url = authorizationServiceUrl.concat("/a/security/csrf-token");
		Map<String,String> headers = Map.of("for-login","true");

		ResponseEntity<? extends Object> apiResponse = externalEndpointService.callExternalEndpoint(
																				String.class, HttpMethod.GET, headers
																				, new HashMap<>(), url,
																				"", MediaType.APPLICATION_JSON);

		return (String) apiResponse.getBody();
	}
	
	public String generateUserAuthToken(String atk,Long userId) {
		String url = authorizationServiceUrl.concat("/b/createUserToken?atk={atk}&userId={userId}");
		Map<String,Object> params = Map.of("atk",atk,"userId",userId);

		ResponseEntity<? extends Object> apiResponse = externalEndpointService.callExternalEndpoint(
																				String.class, HttpMethod.GET, new HashMap<>()
																				, params, url,
																				"", MediaType.APPLICATION_JSON);

		return (String) apiResponse.getBody();
	}

	public TokenBundleDto createFullSession(UserSessionObject user, String clientIp, String userAgent) {
		try {
			String url = authorizationServiceUrl.concat("/b/createSession");
			Map<String, String> headers = new HashMap<>();
			if (clientIp != null && !clientIp.isBlank()) {
				headers.put(HEADER_CLIENT_IP, clientIp);
			}
			if (userAgent != null && !userAgent.isBlank()) {
				headers.put(HEADER_USER_AGENT, userAgent);
			}

			ResponseEntity<? extends Object> apiResponse = externalEndpointService.callExternalEndpoint(
					String.class, HttpMethod.POST, headers, new HashMap<>(), url,
					entityToString(user), MediaType.APPLICATION_JSON);

			if (apiResponse != null && apiResponse.getBody() != null) {
				return (TokenBundleDto) stringToEntity((String) apiResponse.getBody(), TokenBundleDto.class);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	public TokenBundleDto createFullSession(UserSessionObject user) {
		return createFullSession(user, null, null);
	}
}
