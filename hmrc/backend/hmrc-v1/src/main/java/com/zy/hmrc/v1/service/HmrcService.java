package com.zy.hmrc.v1.service;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.UUID;

@Service
public class HmrcService {

    private final AuthorizationStateStore stateStore;
    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    @Value("${hmrc.client-id}")
    private String clientId;

    @Value("${hmrc.redirect-uri}")
    private String redirectUri;

    @Value("${hmrc.authorization-uri}")
    private String authorizationUri;

    @Value("${hmrc.token-uri}")
    private String tokenUri;

    @Value("${hmrc.gov-test-scenario:default}")
    private String govTestScenario;

    public HmrcService(AuthorizationStateStore stateStore,
                       WebClient.Builder webClientBuilder,
                       ObjectMapper objectMapper) {
        this.stateStore = stateStore;
        this.webClient = webClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    public String buildAuthorizationUrl(String userId) {
        String state = UUID.randomUUID().toString();
        String codeVerifier = generateCodeVerifier();
        String codeChallenge = generateCodeChallenge(codeVerifier);

        // Store state with user context and PKCE secret
        stateStore.save(state, userId, codeVerifier, Duration.ofMinutes(10));

        return String.format(
                "%s?response_type=code&client_id=%s&redirect_uri=%s&state=%s&code_challenge=%s&code_challenge_method=S256",
                authorizationUri, clientId, redirectUri, state, codeChallenge
        );
    }

    public String handleCallback(String code, String state) {
        AuthorizationStateStore.StateData stateData = stateStore.getAndRemove(state);
        if (stateData == null) {
            throw new IllegalArgumentException("Invalid or expired state");
        }

        String accessToken = exchangeCodeForToken(code, stateData.codeVerifier());
        // TODO: Save accessToken linked to stateData.userId() in a persistent store
        System.out.println("Received HMRC access token for user: " + stateData.userId());

        return stateData.userId();
    }

    private String exchangeCodeForToken(String code, String codeVerifier) {
        String responseBody = webClient.post()
                .uri(tokenUri)
                .header("Gov-Test-Scenario", govTestScenario)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData("grant_type", "authorization_code")
                        .with("client_id", clientId)
                        .with("code", code)
                        .with("redirect_uri", redirectUri)
                        .with("code_verifier", codeVerifier)
                )
                .retrieve()
                .bodyToMono(String.class)
                .block();

        try {
            JsonNode root = objectMapper.readTree(responseBody);
            return root.get("access_token").asText();
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse token response", e);
        }
    }

    // --- PKCE Helper Methods ---
    private String generateCodeVerifier() {
        SecureRandom sr = new SecureRandom();
        byte[] code = new byte[32];
        sr.nextBytes(code);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(code);
    }

    private String generateCodeChallenge(String codeVerifier) {
        try {
            byte[] bytes = codeVerifier.getBytes(StandardCharsets.US_ASCII);
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(bytes);
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate code challenge", e);
        }
    }
}
