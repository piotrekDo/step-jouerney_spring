package com.example.stepjourney.app;

import com.example.stepjourney.appUser.AppUserRepository;
import com.example.stepjourney.appUser.UserRole;
import com.example.stepjourney.appUser.UserRoleRepository;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class Initializer {
    private final UserRoleRepository userRoleRepository;
    private final AppUserRepository appUserRepository;

    @PostConstruct
    public void run() {

        UserRole userRole = userRoleRepository.save(new UserRole("user"));
        UserRole adminRole = userRoleRepository.save(new UserRole("admin"));
    }
}
