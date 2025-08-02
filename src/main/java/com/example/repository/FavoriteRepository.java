package com.example.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.entity.Favorite;
import com.example.entity.Restaurant;
import com.example.entity.User;

public interface FavoriteRepository extends JpaRepository<Favorite, Integer> {

    // ユーザーと店舗の組み合わせが存在するか
    boolean existsByUserAndRestaurant(User user, Restaurant restaurant);

    // ユーザーと店舗の組み合わせを削除
    void deleteByUserAndRestaurant(User user, Restaurant restaurant);

    // 指定ユーザーのお気に入りリスト（全件）
    List<Favorite> findByUser(User user);

    // ✅ 指定ユーザーのお気に入りリスト（ページング）
    Page<Favorite> findByUser(User user, Pageable pageable);
}
