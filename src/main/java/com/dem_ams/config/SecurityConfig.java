package com.dem_ams.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@Configuration
public class SecurityConfig {

    private static final Logger logger = Logger.getLogger(SecurityConfig.class.getName());

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    String issuerUri;

    @Autowired
    CustomUserDetailsService customUserDetailsService;

    // this one is my friend

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
            if (realmAccess == null || !(realmAccess.get("roles") instanceof Collection<?> roles)) {
                return List.of();
            }
            List<GrantedAuthority> rolesToReturn = roles.stream()
                    .map(role -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + role))
                    .toList();
            logger.info("Roles: " + rolesToReturn);
            return rolesToReturn;
        });

        return converter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(request -> request
//                    // probably not a good thing to do, but it should work
//                    .requestMatchers(HttpMethod.POST, "/api/payments/**").hasRole("ADMIN")
//                    .requestMatchers(HttpMethod.PUT, "/api/payments/**").hasRole("ADMIN")
//                    .requestMatchers(HttpMethod.GET, "/api/payments/**").hasRole("ADMIN")
//                    .requestMatchers(HttpMethod.DELETE, "/api/payments/**").hasRole("ADMIN")
//                    .requestMatchers("/api/tenants/me/**").hasRole("TENANT")
//                    .requestMatchers("/api/tenants/**").hasAnyRole("ADMIN", "TENANT")
//                    .requestMatchers("/api/users/**").authenticated()
//                    .requestMatchers("/api/addresses/**").authenticated()
//                    .requestMatchers("/api/landlords/**").hasAnyRole("ADMIN", "LANDLORD")
//                    // TODO: use hasAuthority for invoices instead
//                    .requestMatchers("/api/invoices/**").hasAnyRole("ADMIN", "LANDLORD")
//                    .requestMatchers(HttpMethod.POST, "/api/properties/**").hasRole("ADMIN")
//                    .requestMatchers(HttpMethod.PUT, "/api/properties/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.GET, "/api/properties/**").hasAnyRole("admin", "user")
//                    .requestMatchers(HttpMethod.DELETE, "/api/properties/**").hasRole("ADMIN")
//                    .requestMatchers("/api/leases/**").hasAnyRole("ADMIN", "LANDLORD")
                    .anyRequest().authenticated())
                .csrf(AbstractHttpConfigurer::disable)
                .oauth2ResourceServer((oauth2) -> oauth2
                        .jwt((jwt) -> jwt
                                .jwtAuthenticationConverter(jwtAuthenticationConverter()))
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                );
        return http.build();
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        return JwtDecoders.fromIssuerLocation(issuerUri);
    }

    @Bean
    PasswordEncoder passwordEncoder() {
//        wont work if db user passwords dont have bcrypt prefixes
//        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
//        return new BCryptPasswordEncoder();
        String idForEncode = "bcrypt";
        Map encoders = new HashMap<>();
        encoders.put(idForEncode, new BCryptPasswordEncoder());
        encoders.put("noop", NoOpPasswordEncoder.getInstance());

        PasswordEncoder passwordEncoder =
                new DelegatingPasswordEncoder(idForEncode, encoders);
        return passwordEncoder;
    }
}
