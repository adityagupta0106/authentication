package com.serviceplus.authentication.SSO.Service;

import com.serviceplus.authentication.Entity.LoginDetails;
import com.serviceplus.authentication.ExceptionHandler.SPRuntimeError;
import com.serviceplus.authentication.Repository.LoginRepository;
import com.serviceplus.authentication.SSO.Dto.*;
import com.serviceplus.authentication.SSO.Entity.SSOAuthenticationLog;
import com.serviceplus.authentication.SSO.Entity.UserSSOMapping;
import com.serviceplus.authentication.SSO.Interface.SSOAuthenticationService;
import com.serviceplus.authentication.SSO.Provider.AuthenticationStatus;
import com.serviceplus.authentication.SSO.Provider.IdentityProvider;
import com.serviceplus.authentication.SSO.Provider.SSOMappingType;
import com.serviceplus.authentication.SSO.Provider.SSOProvider;
import com.serviceplus.authentication.SSO.Registry.IdentityProviderRegistry;
import com.serviceplus.authentication.SSO.Repository.SSOAuthenticationLogRepository;
import com.serviceplus.authentication.SSO.Repository.UserSSOMappingRepository;
import com.serviceplus.authentication.dto.LoginResponse;
import com.serviceplus.authentication.dto.SessionManagerObject;
import com.serviceplus.authentication.service.SessionManager;
import com.serviceplus.authentication.service.UserProfileService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Date;

import static com.serviceplus.authentication.util.Utility.AESEncrypt;
import static com.serviceplus.authentication.util.Utility.entityToString;
import static java.util.Objects.isNull;

@Service
public class SSOAuthenticationServiceImpl implements SSOAuthenticationService {

    private static final Logger log = LoggerFactory.getLogger("ssoLogin");

    private final LoginRepository loginRepository;

    private final UserSSOMappingRepository mappingRepository;

    private final SSOAuthenticationLogRepository logRepository;

    private final SessionManager sessionManager;

    private final UserProfileService userProfileService;

    private final IdentityProviderRegistry identityProviderRegistry;

    @Value("${aesAuthKey}")
    private String aesAuthKey;

    public SSOAuthenticationServiceImpl(LoginRepository loginRepository, UserSSOMappingRepository mappingRepository, SSOAuthenticationLogRepository logRepository, SessionManager sessionManager,UserProfileService userProfileService, IdentityProviderRegistry identityProviderRegistry) {
        this.loginRepository = loginRepository;
        this.mappingRepository = mappingRepository;
        this.logRepository = logRepository;
        this.sessionManager = sessionManager;
        this.userProfileService = userProfileService;
        this.identityProviderRegistry = identityProviderRegistry;
    }

    @Override
    public LoginResponse authenticate(SSOProvider provider, CommonUserProfiler profile, HttpServletRequest request, HttpServletResponse response) {

        IdentityProvider identityProvider = identityProviderRegistry.getProvider(provider);

        ResolvedIdentity identity = identityProvider.resolveIdentity(profile);
        String tenantId = userProfileService.fetchTenantId(request); //request.getHeader("x-tenant-id");
        profile.setTenantId(tenantId);
        profile.setIdentity(identity.getMappingType().name());

        SSOAuthenticationLog log = saveLoginAttempt(provider, profile, identity, request);

        try {

            LoginDetails loginDetails = resolveUser(provider, identity, request,profile);
            loginDetails.setEncUserId(AESEncrypt(loginDetails.getUserId().toString(), aesAuthKey));

            SessionManagerObject session = sessionManager.createSession(request, loginDetails, response);

            updateSuccessLog(log, identity);

            return createLoginResponse(loginDetails, session);

        } catch (Exception ex) {
            ex.printStackTrace();
            updateFailureLog(log, ex);

            if(ex instanceof  SPRuntimeError){
                throw ex;
            }

            throw new SPRuntimeError("Something went wrong",HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private SSOAuthenticationLog  saveLoginAttempt(SSOProvider provider,
                                                  CommonUserProfiler profile,
                                                  ResolvedIdentity identity,
                                                  HttpServletRequest request) {

        SSOAuthenticationLog log = new SSOAuthenticationLog();

        log.setProvider(provider.name());
        log.setIssuer(profile.getIssuer());
        log.setProviderUserId(identity.getProviderUserId());
        log.setLoginType(identity.getMappingType().name());

        log.setAuthenticationStatus(AuthenticationStatus.INITIATED.name());
        log.setRequestTime(OffsetDateTime.now());
        try {
            log.setResponseJson(entityToString(profile));
        } catch (Exception ignored) {
        }

        String tenantId = profile.getTenantId();//request.getHeader("X-Tenant-Id");
        log.setTenantId(tenantId);

        return logRepository.save(log);
    }

    @Transactional
    private LoginDetails resolveUser(SSOProvider provider, ResolvedIdentity identity, HttpServletRequest request, CommonUserProfiler profile) {

        String tenantId = profile.getTenantId();

        LoginDetails usr = loginRepository.getUser(identity.getProviderUserId());

        if(!isNull(usr) &&  usr.getSpdiStatus() == 3){
            log.info("User already registered and active provider={}, providerUserId={}, internalUserId={}",
                    provider,
                    identity.getProviderUserId(),
                    usr.getUserId());

            return usr;
        }

        return switch (identity.getMappingType()) {

            case OFFICIAL -> updateOfficial(provider, tenantId, identity, profile,usr);

            case CSC, CITIZEN -> onboardUser(provider, tenantId, identity, profile);

            default -> throw new SPRuntimeError("Unsupported SSO Mapping",HttpStatus.BAD_REQUEST);
        };
    }

    private LoginDetails updateOfficial(SSOProvider provider,
                                        String tenantId,
                                        ResolvedIdentity identity,
                                        CommonUserProfiler profile,
                                        LoginDetails loginDetails) {

        log.info("Processing official user. provider={}, providerUserId={}", provider, identity.getProviderUserId());

        if (loginDetails == null) {
            throw new SPRuntimeError("Official user not found.", HttpStatus.NOT_FOUND);
        }

        log.info("Official user found. userId={}, status={}", loginDetails.getUserId(), loginDetails.getSpdiStatus());

        if (loginDetails.getSpdiStatus() == 0) {

            profile.setTenantId(tenantId);

            log.info("Calling User Management profile update API. userId={}", loginDetails.getUserId());
            profile.setIssueUserId(identity.getProviderUserId());

            UpdateOfficialProfileResponse response = userProfileService.updateOfficialProfile(profile);

            if (isNull(response) || Boolean.FALSE.equals(response.getSuccess())) {
                log.error("Official profile update failed. userId={}", loginDetails.getUserId());
                throw new SPRuntimeError("Official profile update failed.", HttpStatus.BAD_REQUEST);
            }

            loginDetails.setSpdiStatus(3);
            loginRepository.save(loginDetails);

            UserSSOMapping mapping = new UserSSOMapping();
            mapping.setTenantId(tenantId);
            mapping.setProvider(provider.name());
            mapping.setProviderUserId(identity.getProviderUserId());
            mapping.setInternalUserId(loginDetails.getUserId());
            mapping.setMappingType(identity.getMappingType().name());
            mapping.setCreatedOn(OffsetDateTime.now());
            mapping.setIssuer(profile.getIssuer());
            mapping.setProviderAccountId(profile.getProviderAccountId());

            mappingRepository.save(mapping);

            log.info("Official profile updated successfully. userId={}", loginDetails.getUserId());
        }

        return loginDetails;
    }

    private LoginDetails onboardUser(SSOProvider provider, String tenantId, ResolvedIdentity identity, CommonUserProfiler profile) {

        log.info("Starting citizen registration. provider={}, providerUserId={}, issuer={}, tenantId={}",
                provider,
                identity.getProviderUserId(),
                profile.getIssuer(),
                tenantId);

        profile.setTenantId(tenantId);
        profile.setIssueUserId(identity.getProviderUserId());
        RegisterCitizenResponse response = userProfileService.onboardUser(profile);

        log.info("User Management registration response: {}",entityToString(response));

        if (response == null || !response.isSuccess()) {
            log.error("Registration failed.");
            throw new SPRuntimeError("Registration failed.", HttpStatus.BAD_REQUEST);
        }

        log.info("Registered successfully in User Management. userId={}, signNo={}",
                response.getUserId(),
                response.getSignNo());

        LoginDetails loginDetails = new LoginDetails();
        loginDetails.setUserId(response.getUserId());
        loginDetails.setSignNo(response.getSignNo());
        loginDetails.setSpdiStatus(3);
        loginDetails.setCreatedDate(new Date());
        loginDetails.setPasswd(response.getPassword());

        loginRepository.save(loginDetails);

        log.info("LoginDetails created for citizen. UserId={}", loginDetails.getUserId());

        UserSSOMapping mapping = new UserSSOMapping();
        mapping.setTenantId(tenantId);
        mapping.setProvider(provider.name());
        mapping.setProviderUserId(identity.getProviderUserId());
        mapping.setInternalUserId(loginDetails.getUserId());
        mapping.setMappingType(identity.getMappingType().name());
        mapping.setCreatedOn(OffsetDateTime.now());
        mapping.setIssuer(profile.getIssuer());
        mapping.setProviderAccountId(profile.getProviderAccountId());

        mappingRepository.save(mapping);

        log.info("SSO mapping created for citizen. UserId={},providerId={}", loginDetails.getUserId(),profile.getIssueUserId());

        return loginDetails;
    }

    private LoginResponse createLoginResponse(LoginDetails loginDetails,
                                              SessionManagerObject session) {

        LoginResponse response = new LoginResponse();

        LoginResponse.Data data = new LoginResponse.Data();

        data.setMessage("Valid User");
        data.setStatus(loginDetails.getSpdiStatus());
        data.setUserId(loginDetails.getEncUserId());
        data.setToken(session.getAtk());
        data.setRoles(session.getRoles());
        data.setUserName(session.getUserName());

        response.setData(data);

        return response;
    }

    private void updateSuccessLog(SSOAuthenticationLog log, ResolvedIdentity identity) {

        log.setAuthenticationStatus(AuthenticationStatus.SUCCESS.name());
        log.setLoginType(identity.getMappingType().name());
        log.setProviderUserId(identity.getProviderUserId());
        log.setResponseTime(OffsetDateTime.now());
        log.setRemarks("Authentication Successful");

        logRepository.save(log);
    }

    private void updateFailureLog(SSOAuthenticationLog log,
                                  Exception exception) {

        log.setAuthenticationStatus(
                AuthenticationStatus.FAILED.name());

        log.setResponseTime(OffsetDateTime.now());

        log.setRemarks(exception.getMessage());

        logRepository.save(log);
    }

}