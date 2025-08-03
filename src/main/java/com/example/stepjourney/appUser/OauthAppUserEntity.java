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
public class OauthAppUserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long appUserId;
    private String firstName;
    private String lastName;
    @Column(unique = true)
    private String userEmail;
    private String imageUrl;
    @ManyToMany(fetch = FetchType.EAGER)
    private Collection<UserRole> userRoles = new LinkedHashSet<>();
    private boolean isRegistrationFinished;
    private boolean isActive;

    public static OauthAppUserEntity createUserFromGooglePrincipal(GooglePrincipal googlePrincipal) {
        return new OauthAppUserEntity(
                null,
                googlePrincipal.getFirstName(),
                googlePrincipal.getLastName(),
                googlePrincipal.getEmail(),
                googlePrincipal.getPictureUrl(),
                new LinkedHashSet<>(),
                false,
                false
        );
    }
}
