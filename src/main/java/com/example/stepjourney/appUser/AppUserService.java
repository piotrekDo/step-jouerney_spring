package com.example.stepjourney.appUser;


import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.example.stepjourney.security.GooglePrincipal;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AppUserService implements UserDetailsService {

    private final AppUserRepository appUserRepository;
    private final UserRoleRepository userRoleRepository;


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return new UserDetailsAdapter(appUserRepository.findByUserEmailIgnoreCase(username)
                .orElseThrow(() -> new NoSuchElementException("No user found with username " + username)));
    }

    public OauthAppUserEntity registerNewUser(GooglePrincipal googlePrincipal) {
        OauthAppUserEntity userFromGooglePrincipal = OauthAppUserEntity.createUserFromGooglePrincipal(googlePrincipal);
        LinkedList<UserRole> roles = new LinkedList<>();
        UserRole userRole = userRoleRepository.findByRoleNameIgnoreCase("user")
                .orElseThrow(() -> new NoSuchElementException("No user role found"));
        roles.add(userRole);
        userFromGooglePrincipal.setUserRoles(roles);
        return appUserRepository.save(userFromGooglePrincipal);
    }

}
