package com.example.stepjourney.appUser;


import com.example.stepjourney.error.IllegalOperationException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.stepjourney.security.GooglePrincipal;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AppUserService implements UserDetailsService {

    private final AppUserRepository appUserRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return new UserDetailsAdapter(appUserRepository.findByUserEmailIgnoreCase(username)
                .orElseThrow(() -> new NoSuchElementException("No user found with username " + username)));
    }

    public AppUserEntity registerNewUserByGoogleOauth(GooglePrincipal googlePrincipal) {
        AppUserEntity userFromGooglePrincipal = AppUserEntity.createUserFromGooglePrincipal(googlePrincipal);
        appendUserRole(userFromGooglePrincipal);
        return appUserRepository.save(userFromGooglePrincipal);
    }

    public AppUserEntity registerNewUserByCredentials(AppUserRegisterDto dto) {
        appUserRepository.findByUserEmailIgnoreCase(dto.getUserEmail()).ifPresent(u -> {
            throw new IllegalOperationException("Another user already exists with email address " + dto.getUserEmail());
        });
        AppUserEntity userFromCredentials = AppUserEntity.createUserFromCredentials(dto);
        appendUserRole(userFromCredentials);
        userFromCredentials.setPassword(passwordEncoder.encode(dto.getPassword()));
        return appUserRepository.save(userFromCredentials);
    }

    private void appendUserRole(AppUserEntity entity) {
        LinkedList<UserRole> roles = new LinkedList<>();
        UserRole userRole = userRoleRepository.findByRoleNameIgnoreCase("user")
                .orElseThrow(() -> new NoSuchElementException("No user role found"));
        roles.add(userRole);
        entity.setUserRoles(roles);
    }
}
