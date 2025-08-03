package com.example.stepjourney.security;

import com.example.stepjourney.appUser.OauthAppUserEntity;
import com.example.stepjourney.appUser.AppUserRepository;
import com.example.stepjourney.appUser.AppUserService;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.example.stepjourney.security.SecurityConfig.API_VERSION;

@RestController
@RequestMapping(API_VERSION + "/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final GoogleOauth2LoginService loginService;
    private final AppUserRepository userRepository;
    private final AppUserService appUserService;
    private final JwtService jwtService;

    @PostMapping("/google")
    public ResponseEntity<?> loginWithGoogle(@RequestBody Map<String, String> body) {
        String idTokenString = body.get("idToken");

        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), new GsonFactory())
                .setAudience(List.of("1050965690976-lo8krpsetedhct7cmha64v75hqi3mpq2.apps.googleusercontent.com"))  // ważne!
                .build();

        try {
            GoogleIdToken idToken = verifier.verify(idTokenString);
            if (idToken == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid ID token");
            }
            Optional<GooglePrincipal> principalData = loginService.extractGooglePrincipalDataFromGoogleIdToken(idToken.getPayload());
            if (principalData.isEmpty()) {
                log.warn("Unsuccessful google principal extraction");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Google token verification failed");
            }
            GooglePrincipal googlePrincipal = principalData.get();

            OauthAppUserEntity oauthAppUserEntity;
            Optional<OauthAppUserEntity> userInDataBase = userRepository.findByUserEmailIgnoreCase(googlePrincipal.getEmail());
            oauthAppUserEntity = userInDataBase.orElseGet(() -> appUserService.registerNewUser(googlePrincipal));
            oauthAppUserEntity.setImageUrl(googlePrincipal.getPictureUrl());
            userRepository.save(oauthAppUserEntity);
            String jwtToken = jwtService.generateToken(oauthAppUserEntity);

            return ResponseEntity.ok(Map.of("token", jwtToken));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Google token verification failed");
        }
    }

}
