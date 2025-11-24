package com.example.Client_Service.Security;

import com.example.Client_Service.DTO.Role;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtUtils;
    private final String ACCESS_COOKIE = "accessToken";
    private final String REFRESH_COOKIE = "refreshToken";

    public JwtAuthenticationFilter(JwtService jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        System.out.println("=== JwtAuthenticationFilter ===");
        System.out.println("Request URL: " + request.getRequestURL());
        System.out.println("Request Method: " + request.getMethod());

        // Autoriser OPTIONS (CORS preflight)
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            System.out.println("OPTIONS request detected, skipping filter");
            filterChain.doFilter(request, response);
            return;
        }

        String accessToken = extractCookie(request, ACCESS_COOKIE);
        String refreshToken = extractCookie(request, REFRESH_COOKIE);

        System.out.println("Access token cookie: " + accessToken);
        System.out.println("Refresh token cookie: " + refreshToken);

        if (accessToken != null && jwtUtils.isTokenValid(accessToken)) {
            System.out.println("Access token is valid");
            authenticateWithToken(accessToken);
        } else if (refreshToken != null && jwtUtils.isTokenValid(refreshToken)) {
            System.out.println("Refresh token is valid, authenticating with refresh token");
            authenticateWithToken(refreshToken);
        } else {
            System.out.println("No valid token found, user will not be authenticated");
        }

        filterChain.doFilter(request, response);
    }


    private void authenticateWithToken(String token) {
        Claims claims;
        try {
            claims = jwtUtils.extractAllClaims(token);
        } catch (Exception e) {
            System.out.println("Failed to extract claims: " + e.getMessage());
            return;
        }

        Object userIdObj = claims.get("userId");
        Object rolesObj = claims.get("roles");
        String email = claims.getSubject();

        System.out.println("Token subject (email): " + email);
        System.out.println("Token userId: " + userIdObj);
        System.out.println("Token roles: " + rolesObj);

        if (userIdObj == null || rolesObj == null) {
            System.out.println("Token missing userId or roles");
            return;
        }

        Long userId;
        try {
            userId = Long.valueOf(userIdObj.toString());
        } catch (NumberFormatException e) {
            System.out.println("Invalid userId in token: " + userIdObj);
            return;
        }

        Set<Role> roles = ((List<?>) rolesObj).stream()
                .map(r -> new Role(r.toString()))
                .collect(Collectors.toSet());

        CustomUserDetails userDetails = new CustomUserDetails(userId, email, roles);
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

        SecurityContextHolder.getContext().setAuthentication(auth);
        System.out.println("User authenticated: " + email + " with roles " + roles);
    }

    private String extractCookie(HttpServletRequest request, String name) {
        if (request.getCookies() == null) return null;
        for (Cookie cookie : request.getCookies()) {
            if (cookie.getName().equals(name)) return cookie.getValue();
        }
        return null;
    }
}
