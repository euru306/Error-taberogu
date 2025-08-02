package com.example.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.entity.Restaurant;
import com.example.entity.Review;
import com.example.entity.User;

public interface ReviewRepository extends JpaRepository<Review, Integer> {

    // 最新レビュー上位6件取得
    List<Review> findTop6ByRestaurantOrderByCreatedAtDesc(Restaurant restaurant);

    // 特定ユーザーのレビュー取得
    Review findByRestaurantAndUser(Restaurant restaurant, User user);

    // レビュー件数取得
    long countByRestaurant(Restaurant restaurant);

    // ページング付きレビュー一覧取得
    Page<Review> findByRestaurantOrderByCreatedAtDesc(Restaurant restaurant, Pageable pageable);

    // 特定ユーザーのレビュー存在確認
    boolean existsByRestaurantAndUser(Restaurant restaurant, User user);
}
