package com.serviceplus.authentication.ExternalApiClient;

import com.serviceplus.authentication.dto.IntegrationRequest;
import com.serviceplus.authentication.dto.IntegrationResponse;
import com.serviceplus.authentication.service.CallExternalEndpointService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

import static com.serviceplus.authentication.util.Utility.entityToString;
import static com.serviceplus.authentication.util.Utility.stringToEntity;

@Service
public class EsbClient {

    @Value("${splus.esb.service}")
    private String ESB_SERVICE;

    private final CallExternalEndpointService<Object> callExternalEndpointService;

    public EsbClient(CallExternalEndpointService<Object> callExternalEndpointService) {
        this.callExternalEndpointService = callExternalEndpointService;
    }

    public IntegrationResponse invoke(IntegrationRequest request) {

        try {

            String body = request == null ? null : entityToString(request);
            String url = ESB_SERVICE.concat("/b/invoke");

            ResponseEntity<?> response =
                    callExternalEndpointService.callExternalEndpoint(
                            IntegrationResponse.class,
                            HttpMethod.POST,
                            buildHeaders(),
                            new HashMap<>(),
                            url,
                            body,
                            MediaType.APPLICATION_JSON
                    );

            if (response.getBody() instanceof IntegrationResponse) {
                return (IntegrationResponse) response.getBody();
            }

            return (IntegrationResponse) stringToEntity((String)response.getBody(),IntegrationResponse.class);

        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke ESB", e);
        }
    }

    private Map<String, String> buildHeaders() {

        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", MediaType.APPLICATION_JSON_VALUE);
        return headers;
    }
}
