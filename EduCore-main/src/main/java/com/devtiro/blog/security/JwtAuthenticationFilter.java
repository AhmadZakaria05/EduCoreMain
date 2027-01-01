package com.devtiro.blog.security;

import com.devtiro.blog.repository.AdminUserRepository;
import com.devtiro.blog.service.impl.ServiceMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtTokenService tokens;
    private final AdminUserRepository admins;
    private final ServiceMapper mapper;

    public JwtAuthenticationFilter(JwtTokenService tokens, AdminUserRepository admins, ServiceMapper mapper) {
        this.tokens = tokens;
        this.admins = admins;
        this.mapper = mapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7).trim();
            if (!token.isEmpty()) {
                try {
                    Long adminId = tokens.verifyAndReadAdminId(token);
                    admins.findById(adminId).filter(admin -> admin.isActive()).ifPresent(admin -> {
                        var principal = mapper.admin(admin);
                        var authentication = new UsernamePasswordAuthenticationToken(
                                principal, null, List.of(new SimpleGrantedAuthority("ROLE_" + admin.getRole().name())));
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    });
                } catch (InvalidAccessTokenException ignored) {
                    SecurityContextHolder.clearContext();
                }
            }
        }
        chain.doFilter(request, response);
    }
}
