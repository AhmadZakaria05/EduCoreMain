package com.devtiro.blog.config;

import com.devtiro.blog.repository.AdminUserRepository;
import com.devtiro.blog.exception.ApiSecurityExceptionHandler;
import com.devtiro.blog.security.JwtAuthenticationFilter;
import com.devtiro.blog.security.JwtTokenService;
import com.devtiro.blog.service.impl.ServiceMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    public UserDetailsService userDetailsService(AdminUserRepository admins) {
        return email -> admins.findByEmailIgnoreCase(email)
                .map(admin -> User.builder()
                        .username(admin.getEmail())
                        .password(admin.getPasswordHash())
                        .authorities("ROLE_" + admin.getRole().name())
                        .disabled(!admin.isActive())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtTokenService tokens,
                                                   AdminUserRepository admins, ServiceMapper mapper,
                                                   ApiSecurityExceptionHandler securityExceptionHandler)
            throws Exception {
        JwtAuthenticationFilter jwtFilter = new JwtAuthenticationFilter(tokens, admins, mapper);
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(securityExceptionHandler)
                        .accessDeniedHandler(securityExceptionHandler))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/api/products", "/api/products/slug/**", "/api/categories",
                                "/api/cms/pages", "/api/cms/pages/**", "/api/faqs",
                                "/api/case-studies", "/api/case-studies/**",
                                "/api/impact-metrics", "/api/impact-metrics/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/requests", "/api/requests/track").permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
