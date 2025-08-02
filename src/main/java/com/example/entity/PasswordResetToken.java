package com.example.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

import lombok.Data;

@Entity
@Table(name = "password_reset_tokens")
@Data
public class PasswordResetToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token;

    // Userとの多対1（一対一でもOKですがUserは一人にトークン複数作ることは通常ない）
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "expiry_date", nullable = false)
    private LocalDateTime expiryDate;

    // 有効期限切れ判定用メソッド（必要に応じて）
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiryDate);
    }
}
