package com.example.stepjourney.security;

import com.example.stepjourney.appUser.AppUserRegisterDto;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    @Value("${google.client-id}")
    private String clientId;

    @Value("${google.client-secret}")
    private String clientSecret;

    @Value("${google.redirect-uri}")
    private String redirectUri;

    private final RestTemplate restTemplate = new RestTemplate();

    private final AuthService authService;


    @PostMapping("/credentials/register")
    String registerNewUserByCredentials(@RequestBody AppUserRegisterDto register) {
        return authService.processRegisterFromCredentials(register);
    }

    @PostMapping("/credentials/login")
        String loginByCredentials(@RequestBody @Valid LoginByCredentialsRequest request) {
            return authService.processLoginFromCredentials(request);
    }

    @GetMapping("/google/callback")
    public ResponseEntity<?> handleExpoGoCallback(@RequestParam("code") String code) {
        // 1. Wymiana code na tokeny
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("code", code);
        params.add("client_id", clientId);
        params.add("client_secret", clientSecret);
        params.add("redirect_uri", redirectUri);
        params.add("grant_type", "authorization_code");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(
            "https://oauth2.googleapis.com/token", request, Map.class
        );

        if (!response.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Token exchange failed");
        }

        String idToken = (String) response.getBody().get("id_token");

        // 2. Dekodowanie ID token (opcjonalne)
        Map<String, Object> userInfo = decodeIdToken(idToken);

        // 3. Możesz też stworzyć swój własny JWT
        return ResponseEntity.ok(Map.of(
            "userInfo", userInfo,
            "googleIdToken", idToken
        ));
    }

    @PostMapping("/google/exchange")
    public ResponseEntity<?> exchangeCodeForToken(@RequestBody TokenExchangeRequest request) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        String body = "grant_type=authorization_code"
                + "&code=" + request.code()
                + "&redirect_uri=" + request.redirectUri()
                + "&client_id=" + clientId
                + "&client_secret=" + clientSecret
                + "&code_verifier=" + request.codeVerifier();

        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    "https://oauth2.googleapis.com/token",
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            Map<String, Object> tokenResponse = response.getBody();
            String idToken = (String) tokenResponse.get("id_token");
            String accessToken = (String) tokenResponse.get("access_token");

            // Tu możesz np. zweryfikować idToken (np. biblioteka google-id-token-verifier) albo odpytac userinfo
            return ResponseEntity.ok(Map.of(
                    "access_token", accessToken,
                    "id_token", idToken
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token exchange failed: " + e.getMessage());
        }
    }

    public record TokenExchangeRequest(
            String code,
            String codeVerifier,
            String redirectUri
    ) {}

    private Map<String, Object> decodeIdToken(String idToken) {
        String[] parts = idToken.split("\\.");
        Base64.Decoder decoder = Base64.getUrlDecoder();
        String payloadJson = new String(decoder.decode(parts[1]));
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(payloadJson, new TypeReference<>() {});
        } catch (Exception e) {
            throw new RuntimeException("Invalid ID Token", e);
        }
    }
}
