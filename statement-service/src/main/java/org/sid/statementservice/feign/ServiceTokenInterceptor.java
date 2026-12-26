package org.sid.statementservice.feign;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.stereotype.Component;

//le job tourne sans utilisateur connecte : on demande nous-memes un jeton client_credentials
@Component
public class ServiceTokenInterceptor implements RequestInterceptor {

    private static final String REGISTRATION_ID = "statement-service";

    private final OAuth2AuthorizedClientManager authorizedClientManager;

    public ServiceTokenInterceptor(OAuth2AuthorizedClientManager authorizedClientManager) {
        this.authorizedClientManager = authorizedClientManager;
    }

    @Override
    public void apply(RequestTemplate template) {
        OAuth2AuthorizeRequest request = OAuth2AuthorizeRequest.withClientRegistrationId(REGISTRATION_ID)
                .principal(REGISTRATION_ID)
                .build();
        OAuth2AuthorizedClient client = authorizedClientManager.authorize(request);
        if (client != null) {
            template.header("Authorization", "Bearer " + client.getAccessToken().getTokenValue());
        }
    }
}
