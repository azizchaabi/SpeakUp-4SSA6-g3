package tn.esprit.gateway;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    // Les deux chemins qui menent au service Evaluation
    private static final String[] EVALUATIONS = {"/api/evaluations/**", "/evaluation/api/evaluations/**"};

    @Bean
    SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchange -> exchange
                        .pathMatchers("/swagger-ui.html", "/swagger-ui/**", "/webjars/**",
                                "/v3/api-docs/**", "/*/v3/api-docs",
                                "/ai-speech-analysis/openapi.json", "/actuator/health").permitAll()
                        .pathMatchers(HttpMethod.GET, EVALUATIONS).hasAnyRole("user", "admin")
                        .pathMatchers(EVALUATIONS).hasRole("admin")
                        .anyExchange().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt ->
                        jwt.jwtAuthenticationConverter(jwtConverter())))
                .build();
    }

    // Transforme resource_access.apiGateway.roles en autorites ROLE_xxx
    private ReactiveJwtAuthenticationConverter jwtConverter() {
        ReactiveJwtAuthenticationConverter converter = new ReactiveJwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> access = jwt.getClaimAsMap("resource_access");
            if (access != null && access.get("apiGateway") instanceof Map<?, ?> client
                    && client.get("roles") instanceof List<?> roles) {
                return Flux.fromIterable(roles)
                        .<GrantedAuthority>map(role -> new SimpleGrantedAuthority("ROLE_" + role));
            }
            return Flux.empty();
        });
        return converter;
    }
}
