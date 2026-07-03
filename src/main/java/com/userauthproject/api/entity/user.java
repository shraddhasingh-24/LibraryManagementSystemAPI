package com.userauthproject.api.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.Column;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor

public class user {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        private String name;
        private String email;
        private String password;
        private String token;
        private boolean active;
        private Integer age;
        private String gender;
        private String dateOfBirth;
        @Column(name = "login_count")
        private Long loginCount = 0L;


    }

