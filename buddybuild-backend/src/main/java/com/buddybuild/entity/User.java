package com.buddybuild.entity;

import com.buddybuild.enums.Role;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String fullName;

    private String bio;

    @Lob
    private String profilePicture;
    private String githubUrl;
    private String linkedinUrl;
    private String portfolioUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    @Builder.Default
    private boolean enabled = true;

    private String semester;
    private String section;
    private String resetToken;
    private LocalDateTime resetTokenExpiry;
    private LocalDateTime accountLockedUntil;
    private LocalDateTime deletedAt;

    @Column(nullable = false, columnDefinition = "int default 0")
    @Builder.Default
    private int failedLoginAttempts = 0;

    @Column(nullable = false, columnDefinition = "boolean default false")
    @Builder.Default
    private boolean accountLocked = false;

    @Column(nullable = false, columnDefinition = "boolean default false")
    @Builder.Default
    private boolean deleted = false;

    // A user can have many skills
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<StudentSkill> skills = new ArrayList<>();

    // A user can be in one team at a time
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;

    // Ratings received by this user
    @OneToMany(mappedBy = "ratee", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Rating> ratingsReceived = new ArrayList<>();

    // Ratings given by this user
    @OneToMany(mappedBy = "rater", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Rating> ratingsGiven = new ArrayList<>();

    // Project history
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    @Builder.Default
    private List<ProjectHistory> projectHistory = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
