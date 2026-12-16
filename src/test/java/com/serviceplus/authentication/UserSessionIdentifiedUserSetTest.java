//package com.serviceplus.authentication;
//
//import com.google.gson.Gson;
//import com.serviceplus.authentication.Entity.LoginDetails;
//import com.serviceplus.authentication.Entity.UserSessionObject;
//import com.serviceplus.authentication.ExceptionHandler.SPRuntimeError;
//import com.serviceplus.authentication.service.CallExternalEndpointService;
//import com.serviceplus.authentication.service.UserProfileService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.http.HttpMethod;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.test.util.ReflectionTestUtils;
//
//import java.io.*;
//import java.util.ArrayList;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.when;
//
//@ExtendWith(MockitoExtension.class)
//public class UserSessionIdentifiedUserSetTest {
//
//    @Mock
//    private CallExternalEndpointService<?> callExternalEndpointService;
//
//    @InjectMocks
//    private UserProfileService userProfileService;
//
//    private final Gson gson = new Gson();
//
//    @BeforeEach
//    void setUp() {
//        ReflectionTestUtils.setField(userProfileService, "USER_MANAGEMENT_SERVICE", "http://usermanagement");
//    }
//
//    @Test
//    void testUserManagementReturnsListOfIntegerIds_PopulatedCorrectly() {
//        String jsonResponse = "[113, 114, 115]";
//        ResponseEntity<String> responseEntity = new ResponseEntity<>(jsonResponse, HttpStatus.OK);
//
//        when(callExternalEndpointService.callExternalEndpoint(any(), eq(HttpMethod.GET), any(), any(), anyString(), any(), any()))
//                .thenReturn((ResponseEntity) responseEntity);
//
//        List<Integer> ids = userProfileService.fetchIdentifiedUserSetIds(101L, "tenant_uk");
//
//        assertNotNull(ids);
//        assertEquals(3, ids.size());
//        assertEquals(List.of(113, 114, 115), ids);
//
//        UserSessionObject session = new UserSessionObject();
//        session.setUserID(101L);
//        session.setSignNo("SP_101");
//        session.setIdentifiedUserSetIds(ids);
//
//        assertEquals(List.of(113, 114, 115), session.getIdentifiedUserSetIds());
//    }
//
//    @Test
//    void testIdentifiedUserSetIds_SurviveJavaSerializationAndDeserialization() throws Exception {
//        UserSessionObject original = new UserSessionObject();
//        original.setUserID(505L);
//        original.setSignNo("SIGN_505");
//        original.setTenantId("tenant_uk");
//        original.setIdentifiedUserSetIds(new ArrayList<>(List.of(113, 115)));
//
//        ByteArrayOutputStream baos = new ByteArrayOutputStream();
//        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
//            oos.writeObject(original);
//        }
//
//        UserSessionObject deserialized;
//        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
//            deserialized = (UserSessionObject) ois.readObject();
//        }
//
//        assertNotNull(deserialized);
//        assertEquals(505L, deserialized.getUserID());
//        assertEquals("SIGN_505", deserialized.getSignNo());
//        assertEquals("tenant_uk", deserialized.getTenantId());
//        assertEquals(List.of(113, 115), deserialized.getIdentifiedUserSetIds());
//    }
//
//    @Test
//    void testExistingSessionsWithoutNewField_RemainCompatible() {
//        // Simulating JSON session stored without identifiedUserSetIds field
//        String legacyJson = "{\"userID\":999,\"signNo\":\"LEGACY_USER\",\"tenantId\":\"tenant_uk\"}";
//        UserSessionObject session = gson.fromJson(legacyJson, UserSessionObject.class);
//
//        assertNotNull(session);
//        assertEquals(999L, session.getUserID());
//        assertEquals("LEGACY_USER", session.getSignNo());
//        // getIdentifiedUserSetIds should safely initialize to empty list and not throw NullPointerException
//        assertNotNull(session.getIdentifiedUserSetIds());
//        assertTrue(session.getIdentifiedUserSetIds().isEmpty());
//    }
//
//    @Test
//    void testSessionMerge_PreservesExistingAttributes() {
//        UserSessionObject session = new UserSessionObject();
//        session.setUserID(777L);
//        session.setSignNo("MERGE_USER");
//        session.setUserName("John Doe");
//        session.setTenantId("tenant_uk");
//        session.setIdentifiedUserSetIds(new ArrayList<>(List.of(113)));
//
//        // Updating or merging user sets
//        List<Integer> updatedIds = List.of(113, 114);
//        session.setIdentifiedUserSetIds(updatedIds);
//
//        // All existing fields remain untouched
//        assertEquals(777L, session.getUserID());
//        assertEquals("MERGE_USER", session.getSignNo());
//        assertEquals("John Doe", session.getUserName());
//        assertEquals("tenant_uk", session.getTenantId());
//        assertEquals(List.of(113, 114), session.getIdentifiedUserSetIds());
//    }
//
//    @Test
//    void testUserManagementApiFailure_FollowsFailClosedPolicy() {
//        when(callExternalEndpointService.callExternalEndpoint(any(), eq(HttpMethod.GET), any(), any(), anyString(), any(), any()))
//                .thenThrow(new RuntimeException("Connection timeout"));
//
//        SPRuntimeError ex = assertThrows(SPRuntimeError.class, () ->
//                userProfileService.fetchIdentifiedUserSetIds(101L, "tenant_uk"));
//
//        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, ex.getErrorCode());
//        assertTrue(ex.getMessage().contains("Failed to fetch identified user sets"));
//    }
//}
