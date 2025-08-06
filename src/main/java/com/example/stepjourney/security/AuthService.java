package com.example.stepjourney.security;

import com.example.stepjourney.appUser.AppUserEntity;
import com.example.stepjourney.appUser.AppUserRegisterDto;
import com.example.stepjourney.appUser.AppUserRepository;
import com.example.stepjourney.appUser.AppUserService;
import com.example.stepjourney.error.IllegalOperationException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final BCryptPasswordEncoder passwordEncoder;
    @Value("${google.client-id}")
    private String clientId;

    @Value("${google.client-secret}")
    private String clientSecret;

    @Value("${google.redirect-uri}")
    private String redirectUri;

    private final RestTemplate restTemplate = new RestTemplate();
    private final AppUserRepository userRepository;
    private final AppUserService appUserService;
    private final JwtService jwtService;

    String processRegisterFromCredentials(AppUserRegisterDto register) {
        AppUserEntity appUserEntity = appUserService.registerNewUserByCredentials(register);
        return jwtService.generateToken(appUserEntity);
    }

    String processLoginFromCredentials(LoginByCredentialsRequest request) {
        AppUserEntity user = userRepository.findByUserEmailIgnoreCase(request.getUserEmail())
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalOperationException("Invalid credentials");
        }

        return jwtService.generateToken(user);

    }


    ResponseEntity<?> processExpoGoCallback(String code) {
        MultiValueMap<String, String> params = getGoogleOauth2Params(code);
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
        Map<String, Object> userInfo = decodeIdToken(idToken);
        GooglePrincipal googlePrincipal = extractGooglePrincipalData(userInfo);
        AppUserEntity appUserEntity;
        Optional<AppUserEntity> userInDataBase = userRepository.findByUserEmailIgnoreCase(googlePrincipal.getEmail());

        appUserEntity = userInDataBase.orElseGet(() -> appUserService.registerNewUserByGoogleOauth(googlePrincipal));

        appUserEntity.setImageUrl(googlePrincipal.getPictureUrl());
        System.out.println(appUserEntity);
        userRepository.save(appUserEntity);

        String jwtToken = jwtService.generateToken(appUserEntity);
        return ResponseEntity.ok(Map.of(
                "accessToken", jwtToken,
                "user", appUserEntity.getUserEmail(),
                "userId", appUserEntity.getAppUserId(),
                "imageUrl", appUserEntity.getImageUrl(),
                "active", appUserEntity.isActive(),
                "isRegistrationFinished", appUserEntity.isRegistrationFinished()));
    }

    private GooglePrincipal extractGooglePrincipalData(Map<String, Object> userInfo) {
        String firstName = (String) userInfo.get("given_name");
        String lastName = (String) userInfo.get("family_name");
        String pictureUrl = (String) userInfo.get("picture");
        String email = (String) userInfo.get("email");
        return new GooglePrincipal(firstName, lastName, pictureUrl, email, null, null);
    }

    private MultiValueMap<String, String> getGoogleOauth2Params(String code) {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("code", code);
        params.add("client_id", clientId);
        params.add("client_secret", clientSecret);
        params.add("redirect_uri", redirectUri);
        params.add("grant_type", "authorization_code");
        return params;
    }

    private Map<String, Object> decodeIdToken(String idToken) {
        String[] parts = idToken.split("\\.");
        Base64.Decoder decoder = Base64.getUrlDecoder();
        String payloadJson = new String(decoder.decode(parts[1]));
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(payloadJson, new TypeReference<>() {
            });
        } catch (Exception e) {
            throw new RuntimeException("Invalid ID Token", e);
        }
    }

}
