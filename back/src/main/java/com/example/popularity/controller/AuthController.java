package com.example.popularity.controller;

import com.example.popularity.dto.UserDTO;
import com.example.popularity.model.CustomOAuth2User;
import com.example.popularity.model.User;
import com.example.popularity.service.UserService;
import com.example.popularity.util.JwtTokenProvider;
import com.google.common.net.HttpHeaders;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final JwtTokenProvider jwtTokenProvider;
    private  final UserService userService;

    @Value("${app.cookie.secure}")
    private boolean cookieSecure;

    @GetMapping("/login/google")
    public ResponseEntity<String > loginGoogleAuth(HttpServletResponse response) throws IOException {
        response.sendRedirect("/oauth2/authorization/google");
        return ResponseEntity.ok("Redirecting ..");
    }

    @GetMapping("/loginSuccess")
    public void loginSuccess(@AuthenticationPrincipal CustomOAuth2User customOAuth2User,
                             HttpServletResponse response
    ) throws IOException {
        String token = jwtTokenProvider.createToken(
                customOAuth2User.getEmail(),
                customOAuth2User.getUser().getRole().name()
        );
        // Create an HTTP-only cookie
        ResponseCookie cookie = ResponseCookie.from("token", token)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofDays(7))
                .build();


        // Add cookie to response
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        String redirectUrl = "http://localhost:5173/login/success";

        response.sendRedirect(redirectUrl);
    }

    @GetMapping("/loginFailure")
    public ResponseEntity<? > handleGoogleCancel(OAuth2AuthenticationToken oAuth2AuthenticationToken){
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create("http://localhost:5173/login/cancel")).build();
    }

    @GetMapping("/me")
    public ResponseEntity<UserDTO> getUserInfo(@CookieValue("token") String token) {
        String email = jwtTokenProvider.getEmailFromToken(token);
        User user = userService.findUserByEmail(email);

        return ResponseEntity.ok(new UserDTO(user));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response) {
        // Create a blank cookie with the same name and set expiration to 0
        Cookie cookie = new Cookie("token", null);
        cookie.setHttpOnly(true);
        cookie.setSecure(true); // If using HTTPS
        cookie.setPath("/");
        cookie.setMaxAge(0); // Deletes the cookie

        response.addCookie(cookie);
        return ResponseEntity.ok("Logged out successfully.");
    }
}
