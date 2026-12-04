package com.peerlearn.analytics.config;

import com.peerlearn.analytics.security.CurrentUserProvider;
import com.peerlearn.analytics.security.HeaderCurrentUserProvider;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.annotation.RequestScope;

@Configuration
public class SecurityConfig {

    @Bean
    @RequestScope
    @ConditionalOnProperty(name = "analytics.security.mode", havingValue = "header", matchIfMissing = true)
    public CurrentUserProvider headerCurrentUserProvider(HttpServletRequest request) {
        return new HeaderCurrentUserProvider(request);
    }
}
