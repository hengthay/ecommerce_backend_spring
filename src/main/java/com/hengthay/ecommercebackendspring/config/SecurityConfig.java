package com.hengthay.ecommercebackendspring.config;

import com.hengthay.ecommercebackendspring.auth.JwtAuthenticationFilter;
import com.hengthay.ecommercebackendspring.rateLimit.RateLimitFilter;
import com.hengthay.ecommercebackendspring.users.Role;
import lombok.AllArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;

@Configuration
@EnableWebSecurity
@AllArgsConstructor
public class SecurityConfig {

    private final UserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final RateLimitFilter rateLimitFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        var provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config
    ) {
        return config.getAuthenticationManager();
    }
    // Implement security filtering
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, ObjectMapper objectMapper) throws Exception {
        http
                .cors(cors -> cors.configure(http))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(c ->
                        c.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(c -> {
                    c.requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/uploads/**").permitAll();

                    c.requestMatchers(HttpMethod.POST, "/api/checkout/webhook").permitAll();

                    // dashboards
                    c.requestMatchers(HttpMethod.GET, "/api/dashboard/summary").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());
                    c.requestMatchers(HttpMethod.GET, "/api/dashboard/product-income").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());
                    c.requestMatchers(HttpMethod.GET, "/api/dashboard/category-income").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());
                    c.requestMatchers(HttpMethod.GET, "/api/dashboard/top-selling-products").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());

                    // auth endpoints
                    c.requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/refresh").permitAll();
                    c.requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated();

                    // Products endpoints
                    c.requestMatchers(HttpMethod.GET, "/api/products/all","/api/products/active", "/api/products/{id}").permitAll();
                    c.requestMatchers(HttpMethod.GET, "/api/products").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());
                    c.requestMatchers(HttpMethod.POST, "/api/products", "/api/products/{id}/restore").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());
                    c.requestMatchers(HttpMethod.PUT, "/api/products/{id}").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());
                    c.requestMatchers(HttpMethod.DELETE, "/api/products/{id}").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());

                    // Categories endpoints
                    c.requestMatchers(HttpMethod.GET, "/api/categories/all-status", "/api/categories/in-active").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());
                    c.requestMatchers(HttpMethod.GET, "/api/categories", "/api/categories/{id}").permitAll();
                    c.requestMatchers(HttpMethod.POST,"/api/categories").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());
                    c.requestMatchers(HttpMethod.PATCH,"/api/categories/{id}/restore").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());
                    c.requestMatchers(HttpMethod.PUT,"/api/categories/{id}").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());
                    c.requestMatchers(HttpMethod.DELETE,"/api/categories/{id}").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());

                    // User endpoints
                    c.requestMatchers(HttpMethod.POST, "/api/users").permitAll();
                    c.requestMatchers(HttpMethod.GET,"/api/users","/api/users/active", "/api/users/{id}").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());
                    c.requestMatchers(HttpMethod.POST,"/api/users/{id}/activate-user").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());
                    c.requestMatchers(HttpMethod.PATCH,"/api/users/{id}/role").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());

                    c.requestMatchers(HttpMethod.GET, "/api/profiles").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());

                    // Authenticated user-owned
                    c.requestMatchers(HttpMethod.PUT, "/api/users/{id}").authenticated();
                    c.requestMatchers(HttpMethod.DELETE, "/api/users/{id}").authenticated();
                    c.requestMatchers(HttpMethod.POST, "/api/users/{id}/change-password").authenticated();

                    // Carts and Orders endpoints
                    c.requestMatchers(HttpMethod.GET, "/api/carts").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());
                    c.requestMatchers(HttpMethod.DELETE, "/api/carts/{cartId}").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());
                    c.requestMatchers(HttpMethod.PATCH, "/api/{cartId}/reactivate").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());
                    c.requestMatchers(HttpMethod.GET, "/api/orders").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());
                    c.requestMatchers(HttpMethod.PATCH, "/api/orders/{orderId}").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());

                    // Addresses endpoints
                    c.requestMatchers(HttpMethod.GET, "/api/addresses").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());
                    c.requestMatchers(HttpMethod.PATCH, "/api/addresses/{id}/reactivate").hasAnyRole(Role.ADMIN.name(), Role.MANAGER.name());

                    c.anyRequest().authenticated();
                })
                // Apply rate limit before JWT authentication
                .addFilterBefore(
                        rateLimitFilter,
                        UsernamePasswordAuthenticationFilter.class
                )
                // Check token before access to endpoints
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                )
                // This exception use to handle user authenticated but does not have permission to access
                .exceptionHandling(c -> {
                    c.authenticationEntryPoint(((request, response, authException) -> {
                        response.setStatus(HttpStatus.UNAUTHORIZED.value());
                        response.setContentType("application/json");
                        ErrorDto error = new ErrorDto(401, "Unauthorized", null, Instant.now());
                        objectMapper.writeValue(response.getOutputStream(), error);
                    }));
                    c.accessDeniedHandler(((request, response, accessDeniedException) -> {
                        response.setStatus(HttpStatus.FORBIDDEN.value());
                        response.setContentType("application/json");
                        ErrorDto error = new ErrorDto(403, "Access denied", null, Instant.now());
                        objectMapper.writeValue(response.getOutputStream(), error);
                    }));
                });

        return http.build();
    }

    @Bean
    public FilterRegistrationBean<RateLimitFilter> rateLimitFilterRegistration(
            RateLimitFilter filter
    ) {
        FilterRegistrationBean<RateLimitFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }
}
