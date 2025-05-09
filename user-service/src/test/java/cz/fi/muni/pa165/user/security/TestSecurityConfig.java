package cz.fi.muni.pa165.user.security;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.DefaultOAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@TestConfiguration
public class TestSecurityConfig {

    @Bean
    public OpaqueTokenIntrospector opaqueTokenIntrospector() {
        return token -> {
            List<String> scopes = Arrays.stream(token.split("\\s+"))
                    .filter(s -> !s.isBlank())
                    .toList();

            Map<String, Object> attributes = new HashMap<>();
            attributes.put("sub", "test-user");
            attributes.put("scope", String.join(" ", scopes));

            List<GrantedAuthority> authorities = scopes.stream()
                    .map(scope -> (GrantedAuthority) new SimpleGrantedAuthority("SCOPE_" + scope))
                    .toList();

            return new DefaultOAuth2AuthenticatedPrincipal(attributes, authorities);
        };
    }
}