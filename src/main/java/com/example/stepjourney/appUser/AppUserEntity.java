package com.example.stepjourney.appUser;

import jakarta.persistence.*;
import lombok.*;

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
    private String password;
    private String firstName;
    private String lastName;
    @Column(unique = true)
    private String userEmail;
    @ManyToMany(fetch = FetchType.EAGER)
    private Collection<UserRole> userRoles = new LinkedHashSet<>();
    private boolean isRegistrationFinished;
    private boolean isActive;


}
