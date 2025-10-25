package com.zy.hmrc.v1.controller;

import com.zy.hmrc.v1.service.HmrcService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/hmrc")
public class HmrcController {

    private final HmrcService hmrcService;
    private final String frontendUrl;

    public HmrcController(HmrcService hmrcService,
                          @Value("${app.frontend-url}") String frontendUrl) {
        this.hmrcService = hmrcService;
        this.frontendUrl = frontendUrl;
    }

    // Protected endpoint: requires Bearer token
    @PostMapping("/start-auth")
    public Map<String, String> startAuth(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject(); // Extract user ID from JWT
        String authUrl = hmrcService.buildAuthorizationUrl(userId);
        return Map.of("authUrl", authUrl);
    }

    // Public endpoint: no authentication required (permitted in SecurityConfig)
    @GetMapping("/callback")
    public void callback(@RequestParam("code") String code,
                         @RequestParam("state") String state,
                         jakarta.servlet.http.HttpServletResponse response) {
        String userId = hmrcService.handleCallback(code, state);
        // Redirect back to frontend (you can add userId as a query param if needed)
        try {
            response.sendRedirect(frontendUrl + "/dashboard");
        } catch (Exception e) {
            throw new RuntimeException("Redirect failed", e);
        }
    }
}
