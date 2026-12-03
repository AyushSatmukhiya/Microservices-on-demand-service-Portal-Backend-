package com.authuser.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false)
    private String password;

    private String phone;
    private String city;

    @JsonIgnore
    @Column(name = "auth_token", unique = true)
    private String authToken;
    
    @JsonIgnore
    @Column(name = "token_expiry")
    private LocalDateTime tokenExpiry;
    
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;
}