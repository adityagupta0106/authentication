package com.serviceplus.authentication.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.lang.reflect.Type;
import com.google.gson.reflect.TypeToken;

import com.serviceplus.authentication.SSO.Dto.CommonUserProfiler;
import com.serviceplus.authentication.SSO.Dto.RegisterCitizenResponse;
import com.serviceplus.authentication.SSO.Dto.UpdateOfficialProfileResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.google.gson.Gson;
import com.serviceplus.authentication.Entity.LoginDetails;
import com.serviceplus.authentication.ExceptionHandler.SPRuntimeError;
import com.serviceplus.authentication.dto.FetchRoleResponseDto;
import com.serviceplus.authentication.dto.FetchRolesDto;
import com.serviceplus.authentication.dto.LoginResponse;
import com.serviceplus.authentication.dto.UserProfileApiDto;
import static com.serviceplus.authentication.util.ApplicationConstants.HOST_HEADER;
import static com.serviceplus.authentication.util.Utility.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class UserProfileService {
	
	@Autowired
	private CallExternalEndpointService<?> callExternalEndpointService;
	
	@Value("${splus.usermanagement.service}")
	private String USER_MANAGEMENT_SERVICE;
	
	@Value("${splus.instance.config.registry.service}")
	private String INTANCE_CONFIGURATION_REGISTRY_SERVICE;
	
	public UserProfileApiDto fetchProfileDetails(LoginResponse response, LoginDetails userDetails,
			HttpServletRequest request, HttpServletResponse srvResponse,String query,String sessionId) {
		
		try {
			String url = USER_MANAGEMENT_SERVICE + "/g/gapi";			
			String bodyContent = query;
			
			Map<String,String> headers = new HashMap<>();
			
			if(isEmpty(sessionId)) {
				headers = getServicePlusInternalRequestAuth();
			}
			else {
				headers.put("Atk", sessionId);
			}
			
			
			ResponseEntity<? extends Object> apiRes = callExternalEndpointService.callExternalEndpoint(String.class, 
															HttpMethod.POST, headers, new HashMap<>(), url, 
															bodyContent,MediaType.APPLICATION_JSON);
			
		    Gson gson = new Gson();
		    UserProfileApiDto user = gson.fromJson((String) apiRes.getBody(), UserProfileApiDto.class);
			return user;
			
		}
		catch(Exception e){
			e.printStackTrace();
			throw new SPRuntimeError("Something went wrong [UM-FP]", HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	public FetchRoleResponseDto getUserRoles(String encuserId) {
		
		try {
			String url = USER_MANAGEMENT_SERVICE.concat("/a/roles");
			FetchRolesDto dto = new FetchRolesDto(encuserId);
			
			ResponseEntity<? extends Object> apiResponse = callExternalEndpointService.callExternalEndpoint(
														String.class, HttpMethod.POST, getServicePlusInternalRequestAuth(), 
														new HashMap<>(), url,
														entityToString(dto), MediaType.APPLICATION_JSON);
				
			FetchRoleResponseDto roles = (FetchRoleResponseDto) stringToEntity((String) apiResponse.getBody(),
																FetchRoleResponseDto.class);

			return roles;
		} catch (Exception e) {
			e.printStackTrace();
			throw new SPRuntimeError("Something went wrong [UM-RL]", HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	public List<Integer> fetchIdentifiedUserSetIds(Long userId, String tenantId) {
		try {
			String url = USER_MANAGEMENT_SERVICE.concat("/a/identified-user-sets/user-ids?userId=")
					.concat(String.valueOf(userId));
			if (!isEmpty(tenantId)) {
				url = url.concat("&tenantId=").concat(tenantId);
			}

			ResponseEntity<? extends Object> apiResponse = callExternalEndpointService.callExternalEndpoint(
					String.class, HttpMethod.GET, getServicePlusInternalRequestAuth(),
					new HashMap<>(), url,
					null, MediaType.APPLICATION_JSON);

			if (apiResponse != null && apiResponse.getBody() != null) {
				Gson gson = new Gson();
				Type listType = new TypeToken<List<Integer>>() {}.getType();
				List<Integer> ids = gson.fromJson((String) apiResponse.getBody(), listType);
				return ids != null ? ids : new ArrayList<>();
			}
			return new ArrayList<>();
		} catch (Exception e) {
			e.printStackTrace();
			throw new SPRuntimeError("Failed to fetch identified user sets [UM-IUS]", HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	public String fetchTenantId(HttpServletRequest request) {

		try {
			String url = INTANCE_CONFIGURATION_REGISTRY_SERVICE.concat("/b/fetchTenantId");
			Map<String,String> headers = Map.of(HOST_HEADER,request.getHeader(HOST_HEADER));

			ResponseEntity<? extends Object> apiResponse = callExternalEndpointService.callExternalEndpoint(
												String.class, HttpMethod.GET, headers
												, new HashMap<>(), url,
												"", MediaType.APPLICATION_JSON);

			return (String) apiResponse.getBody();
		} catch (Exception e) {
			e.printStackTrace();
			throw new SPRuntimeError("Something went wrong [TN-01]", HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

    public String fetchConfiguration(HttpServletRequest request, String key) {

        try {

            String url = INTANCE_CONFIGURATION_REGISTRY_SERVICE.concat("/o/specific?keys={key}");

            Map<String, Object> params = Map.of("key", "JANPARICHAY");
            Map<String, String> headers = Map.of(HOST_HEADER, request.getHeader(HOST_HEADER));


            ResponseEntity<? extends Object> apiResponse =
                    callExternalEndpointService.callExternalEndpoint(
                            String.class,
                            HttpMethod.POST,
                            headers,
                            params,
                            url,
                            "",
                            MediaType.APPLICATION_JSON
                    );

            System.out.println((String) apiResponse.getBody());
            return (String) apiResponse.getBody();

        } catch (Exception e) {
            e.printStackTrace();
            throw new SPRuntimeError("Something went wrong [TN-CFG-01]", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public RegisterCitizenResponse onboardUser(CommonUserProfiler profile) {

        try {

            String url = USER_MANAGEMENT_SERVICE.concat("/b/onboard/sso/user");

            ResponseEntity<? extends Object> apiResponse =
                    callExternalEndpointService.callExternalEndpoint(
                            RegisterCitizenResponse.class,
                            HttpMethod.POST,
                            Collections.emptyMap(),
                            Collections.emptyMap(),
                            url,
                            entityToString(profile),
                            MediaType.APPLICATION_JSON
                    );

            return (RegisterCitizenResponse) apiResponse.getBody();

        } catch (Exception e) {
            e.printStackTrace();
            throw new SPRuntimeError("Something went wrong [SSO-CIT-01]", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public UpdateOfficialProfileResponse updateOfficialProfile(CommonUserProfiler profile) {

        try {

            String url = USER_MANAGEMENT_SERVICE.concat("/b/official/updateProfile");

            ResponseEntity<?> apiResponse = callExternalEndpointService.callExternalEndpoint(
                                                    UpdateOfficialProfileResponse.class,
                                                    HttpMethod.POST,
                                                    Collections.emptyMap(),
                                                    Collections.emptyMap(),
                                                    url,
                                                    entityToString(profile),
                                                    MediaType.APPLICATION_JSON
                                            );

            return (UpdateOfficialProfileResponse) apiResponse.getBody();

        } catch (Exception e) {
            e.printStackTrace();
            throw new SPRuntimeError("Something went wrong [SSO-CIT-02]", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
