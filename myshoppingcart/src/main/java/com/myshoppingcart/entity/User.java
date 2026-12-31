package com.myshoppingcart.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;



@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(nullable = false, length = 100)
        private String fullName;

        @Column(nullable = false, unique = true, length = 150)
        private String email;

        @Column(nullable = false)
        private String password;

        @Column(length = 15)
        private String mobileNumber;

        @Column(nullable = false)
        private String role = "CUSTOMER";

        @Column(nullable = false)
        private Boolean active = true;

        @Column(updatable = false)
        private LocalDateTime createdAt;

        @PrePersist
        protected void onCreate() {
            createdAt = LocalDateTime.now();
        }
}
