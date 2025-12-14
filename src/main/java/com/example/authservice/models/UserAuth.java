package com.example.authservice.models;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "user_auth")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAuth {

    @Id
    @GeneratedValue
    private UUID authId;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Embedded
    @Builder.Default
    private StatisticsServer statistics = new StatisticsServer();

//    @OneToOne(mappedBy = "userAuth", cascade = CascadeType.ALL)
//    private StatisticsServer statistics;

    //    @OneToMany(mappedBy = "userAuth", cascade = CascadeType.ALL)

//    private List<AuthToken> tokens = new ArrayList<>();
    @OneToMany(
            mappedBy = "userAuth",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
    private List<RefreshToken> refreshTokens = new ArrayList<>();
}

