
package com.example.popularity.filter;

import com.example.popularity.util.JwtTokenProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtTokenProvider jwtTokenProvider;

    public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String token = extractToken(request);
        String requestURI = request.getRequestURI();
        log.info("Request URI: {}", requestURI);
        boolean isValidToken = token !=null && jwtTokenProvider.validateToken(token);
        if (isValidToken) {
            String email = jwtTokenProvider.getEmailFromToken(token);
            String role = jwtTokenProvider.getRoleFromToken(token);

            log.info("Authenticated user: email = {} role = {}", email, role);
            List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
            UserDetails userDetails = new User(email, "" ,authorities);
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } else if (token == null && !requestURI.startsWith("/auth")) {
            log.info("Didn't find token");
        } else if(!requestURI.startsWith("/auth")) {
            log.info("Invalid token");
        }

//        if (token != null && jwtTokenProvider.validateToken(token)) {
//            String email = jwtTokenProvider.getEmailFromToken(token);
//            String role = jwtTokenProvider.getRoleFromToken(token); // Extract the role
//
//            log.info("Authenticated User: Email = {}, Role = {}", email, role);
//
//            // Convert the role from JWT into a Spring Security GrantedAuthority
//            List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role)); // Add ROLE_ prefix
//
//            // Create a UserDetails object with the email and assigned roles
//            UserDetails userDetails = new User(email, "", authorities);
//
//            // Set authentication in the SecurityContext
//            UsernamePasswordAuthenticationToken authentication =
//                    new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
//
//            SecurityContextHolder.getContext().setAuthentication(authentication);
//        } else if(token == null && !requestURI.startsWith("/auth/login")) {
//            log.info("Didn't find token");
//        } else if(!jwtTokenProvider.validateToken(token) && !requestURI.startsWith("/auth/login")) {
//            log.info("Invalid token");
//        }

        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("token".equals(cookie.getName())) { // Ensure this matches your cookie name
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
}