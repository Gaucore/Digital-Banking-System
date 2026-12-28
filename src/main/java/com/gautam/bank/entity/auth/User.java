package com.gautam.bank.entity.auth;

import java.time.LocalDateTime;

import com.gautam.bank.entity.BaseEntity;
import com.gautam.bank.enums.UserRole;
import com.gautam.bank.enums.UserStatus;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @Column(nullable = false)
    private boolean enabled = true;

    private UserStatus status;

    @Column(name = "transaction_pin")
    private String transactionPin;

    // @Column(nullable = false, updatable = false)
    // private LocalDateTime createAt;
}
