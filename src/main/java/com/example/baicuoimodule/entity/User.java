package com.example.baicuoimodule.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "Users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer id;

    @Column(name = "username",length = 50,nullable = false,unique = true)
    private String username;

    @Column(name = "password_hash",nullable = false)
    private String password;

    @Column(name = "email",length = 100,unique = true,nullable = false)
    private String email;

    @Column(name = "fullname",length = 100,nullable = false)
    private String fullname;

    @Enumerated(EnumType.STRING)
    @Column(name = "role",nullable = false)
    @Builder.Default
    private Role role = Role.STUDENT;

    @Column(name = "is_active",nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @OneToMany(mappedBy = "teacher")
    private List<Course> courses;

    @Column(name = "create_at",nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "update_at",nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
