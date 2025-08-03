package com.example.stepjourney.appUser;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AppUserRepository extends JpaRepository<OauthAppUserEntity, Long> {
    Optional<OauthAppUserEntity> findByUserEmailIgnoreCase(String userEmail);

    List<OauthAppUserEntity> findAllByUserRolesContaining(UserRole role);

}
