package kz.persona.personachat.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

@Slf4j
public class FeignConfig {

    @Bean
    public BearerTokenRequestInterceptor bearerTokenRequestInterceptor() {
        return new BearerTokenRequestInterceptor();
    }

    public static class BearerTokenRequestInterceptor implements RequestInterceptor {

        @Override
        public void apply(RequestTemplate template) {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication instanceof JwtAuthenticationToken jwt) {
                String tokenValue = jwt.getToken().getTokenValue();
                if (tokenValue.contains("Bearer ")) {
                    tokenValue = tokenValue.substring(7);
                }
                template.header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenValue);
            }
        }
    }
}
