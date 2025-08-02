package com.example.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.entity.User;

public interface UserRepository extends JpaRepository<User, Integer> {

    // メールアドレスでユーザー検索
    User findByEmail(String email);

    // ★ サブスクリプションIDでユーザー検索 ← ここを追加
    User findBySubscriptionId(String subscriptionId);

    // 名前またはふりがなであいまい検索（ページネーション対応）
    Page<User> findByNameLikeOrFuriganaLike(String nameKeyword, String furiganaKeyword, Pageable pageable);

    // 名前、ふりがな、メールアドレスのいずれかであいまい検索（ページネーション対応）
    Page<User> findByNameLikeOrFuriganaLikeOrEmailLike(String name, String furigana, String email, Pageable pageable);

    // 名前でユーザー検索
    User findByName(String name);
}
