package com.example.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.entity.Favorite;
import com.example.entity.Restaurant;
import com.example.entity.User;
import com.example.repository.FavoriteRepository;

@Service
public class FavoriteService {
    private final FavoriteRepository favoriteRepository;

    public FavoriteService(FavoriteRepository favoriteRepository) {
        this.favoriteRepository = favoriteRepository;
    }

    @Transactional
    public void addFavorite(User user, Restaurant restaurant) {
        
    	if (user.getRoles().stream().noneMatch(role -> "PREMIUM".equalsIgnoreCase(role.getName()))) {
            throw new IllegalStateException("有料会員のみお気に入り登録可能です");
        }
    	
    	if (!favoriteRepository.existsByUserAndRestaurant(user, restaurant)) {
            Favorite favorite = new Favorite();
            favorite.setUser(user);
            favorite.setRestaurant(restaurant);
            favoriteRepository.save(favorite);
        }
    }

    @Transactional
    public void removeFavorite(User user, Restaurant restaurant) {
        favoriteRepository.deleteByUserAndRestaurant(user, restaurant);
    }

    public boolean isFavorite(User user, Restaurant restaurant) {
        return favoriteRepository.existsByUserAndRestaurant(user, restaurant);
    }

    public List<Favorite> getFavoritesByUser(User user) {
        return favoriteRepository.findByUser(user);
    }

    // ✅ 追加：ページネーション対応のメソッド
    public Page<Favorite> getFavoritesPageByUser(User user, Pageable pageable) {
        return favoriteRepository.findByUser(user, pageable);
    }
}
