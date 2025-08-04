package com.example.stepjourney.security;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth/google")
@RequiredArgsConstructor
public class GoogleAuthController {

    private final OauthLoginService loginService;

    @GetMapping("/callback")
    public ResponseEntity<?> handleExpoGoCallback(@RequestParam("code") String code) {
        return loginService.processExpoGoCallback(code);
    }

//    @PostMapping("/exchange")
//    public ResponseEntity<?> exchangeCodeForToken(@RequestBody TokenExchangeRequest request) {
//        RestTemplate restTemplate = new RestTemplate();
//
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
//
//        String body = "grant_type=authorization_code"
//                + "&code=" + request.code()
//                + "&redirect_uri=" + request.redirectUri()
//                + "&client_id=" + clientId
//                + "&client_secret=" + clientSecret
//                + "&code_verifier=" + request.codeVerifier();
//
//        HttpEntity<String> entity = new HttpEntity<>(body, headers);
//
//        try {
//            ResponseEntity<Map> response = restTemplate.exchange(
//                    "https://oauth2.googleapis.com/token",
//                    HttpMethod.POST,
//                    entity,
//                    Map.class
//            );
//
//            Map<String, Object> tokenResponse = response.getBody();
//            String idToken = (String) tokenResponse.get("id_token");
//            String accessToken = (String) tokenResponse.get("access_token");
//
//            // Tu możesz np. zweryfikować idToken (np. biblioteka google-id-token-verifier) albo odpytac userinfo
//            return ResponseEntity.ok(Map.of(
//                    "access_token", accessToken,
//                    "id_token", idToken
//            ));
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token exchange failed: " + e.getMessage());
//        }
//    }
//
//    public record TokenExchangeRequest(
//            String code,
//            String codeVerifier,
//            String redirectUri
//    ) {}
//
//    private Map<String, Object> decodeIdToken(String idToken) {
//        String[] parts = idToken.split("\\.");
//        Base64.Decoder decoder = Base64.getUrlDecoder();
//        String payloadJson = new String(decoder.decode(parts[1]));
//        try {
//            ObjectMapper mapper = new ObjectMapper();
//            return mapper.readValue(payloadJson, new TypeReference<>() {});
//        } catch (Exception e) {
//            throw new RuntimeException("Invalid ID Token", e);
//        }
//    }
}
