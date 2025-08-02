package com.example.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.entity.Restaurant;
import com.example.entity.Review;
import com.example.entity.User;
import com.example.form.ReviewForm;
import com.example.repository.ReviewRepository;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    public Optional<Review> findReviewById(Integer id) {
        return reviewRepository.findById(id);
    }

    public List<Review> findTop6ReviewsByRestaurantOrderByCreatedAtDesc(Restaurant restaurant) {
        return reviewRepository.findTop6ByRestaurantOrderByCreatedAtDesc(restaurant);
    }

    public Review findReviewByRestaurantAndUser(Restaurant restaurant, User user) {
        return reviewRepository.findByRestaurantAndUser(restaurant, user);
    }

    public long countReviewsByRestaurant(Restaurant restaurant) {
        return reviewRepository.countByRestaurant(restaurant);
    }

    public Page<Review> findReviewsByRestaurantOrderByCreatedAtDesc(Restaurant restaurant, Pageable pageable) {
        return reviewRepository.findByRestaurantOrderByCreatedAtDesc(restaurant, pageable);
    }

    public boolean hasUserAlreadyReviewed(Restaurant restaurant, User user) {
        return reviewRepository.existsByRestaurantAndUser(restaurant, user);
    }

    @Transactional
    public void createReview(ReviewForm reviewForm, Restaurant restaurant, User user) {
        
    	if (user.getRoles().stream().noneMatch(role -> "PREMIUM".equalsIgnoreCase(role.getName()))) {
            throw new IllegalStateException("有料会員のみレビュー投稿可能です");
        }
    	
    	Review review = new Review();
        review.setRestaurant(restaurant);
        review.setUser(user);
        review.setRating(reviewForm.getScore());
        review.setComment(reviewForm.getContent());
        reviewRepository.save(review);
    }

    @Transactional
    public void updateReview(ReviewForm reviewForm, Review review) {
        review.setRating(reviewForm.getScore());
        review.setComment(reviewForm.getContent());
        reviewRepository.save(review);
    }

    @Transactional
    public void deleteReview(Review review) {
        reviewRepository.delete(review);
    }
}
