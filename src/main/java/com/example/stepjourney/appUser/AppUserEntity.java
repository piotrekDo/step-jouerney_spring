package com.example.stepjourney.appUser;

import jakarta.persistence.*;
import lombok.*;
import com.example.stepjourney.security.GooglePrincipal;

import java.util.Collection;
import java.util.LinkedHashSet;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString
@EqualsAndHashCode(exclude = {"userRoles"})
public class AppUserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long appUserId;
    private String firstName;
    private String lastName;
    @Column(unique = true)
    private String userEmail;
    private String password;
    private String imageUrl;
    @ManyToMany(fetch = FetchType.EAGER)
    private Collection<UserRole> userRoles = new LinkedHashSet<>();
    private boolean isRegistrationFinished;
    private boolean isActive;

    public static AppUserEntity createUserFromGooglePrincipal(GooglePrincipal googlePrincipal) {
        return new AppUserEntity(
                null,
                googlePrincipal.getFirstName(),
                googlePrincipal.getLastName(),
                googlePrincipal.getEmail(),
                null,
                googlePrincipal.getPictureUrl(),
                new LinkedHashSet<>(),
                false,
                false
        );
    }

    public static AppUserEntity createUserFromCredentials(AppUserRegisterDto dto) {
        return new AppUserEntity(
                null,
                dto.getFirstName(),
                dto.getLastName(),
                dto.getUserEmail(),
                null,
                null,
                new LinkedHashSet<>(),
                false,
                false
        );
    }
}
