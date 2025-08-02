package com.example.controller;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.entity.Restaurant;
import com.example.entity.Review;
import com.example.entity.User;
import com.example.form.ReviewForm;
import com.example.security.UserDetailsImpl;
import com.example.service.RestaurantService;
import com.example.service.ReviewService;

@Controller
@RequestMapping("/restaurants/{restaurantId}/reviews")
public class ReviewController {

    private final RestaurantService restaurantService;
    private final ReviewService reviewService;

    public ReviewController(RestaurantService restaurantService, ReviewService reviewService) {
        this.restaurantService = restaurantService;
        this.reviewService = reviewService;
    }

    @GetMapping
    public String index(
        @PathVariable Integer restaurantId,
        @PageableDefault(page = 0, size = 10) Pageable pageable,
        RedirectAttributes redirectAttributes,
        Model model) {

        Optional<Restaurant> optionalRestaurant = restaurantService.findRestaurantById(restaurantId);
        if (optionalRestaurant.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "店舗が存在しません。");
            return "redirect:/restaurants";
        }

        Restaurant restaurant = optionalRestaurant.get();
        Page<Review> reviewPage = reviewService.findReviewsByRestaurantOrderByCreatedAtDesc(restaurant, pageable);

        model.addAttribute("restaurant", restaurant);
        model.addAttribute("reviewPage", reviewPage);
        return "reviews/index";
    }

    @GetMapping("/register")
    public String register(
        @PathVariable Integer restaurantId,
        @AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
        RedirectAttributes redirectAttributes,
        Model model) {

        Optional<Restaurant> optionalRestaurant = restaurantService.findRestaurantById(restaurantId);
        if (optionalRestaurant.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "店舗が存在しません。");
            return "redirect:/restaurants";
        }

        Restaurant restaurant = optionalRestaurant.get();
        User user = userDetailsImpl.getUser();

        if (user.getRoles().stream().noneMatch(role -> "PREMIUM".equalsIgnoreCase(role.getName()))) {
            redirectAttributes.addFlashAttribute("errorMessage", "レビュー投稿は有料会員限定の機能です。");
            return "redirect:/restaurants/" + restaurantId;
        }

        if (reviewService.hasUserAlreadyReviewed(restaurant, user)) {
            redirectAttributes.addFlashAttribute("errorMessage", "この店舗にはすでにレビューを投稿しています。");
            return "redirect:/restaurants/" + restaurantId;
        }

        model.addAttribute("restaurant", restaurant);
        model.addAttribute("reviewForm", new ReviewForm());
        return "reviews/register";
    }

    @PostMapping("/create")
    public String create(
        @PathVariable Integer restaurantId,
        @ModelAttribute("reviewForm") @Validated ReviewForm reviewForm,
        BindingResult bindingResult,
        @AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
        RedirectAttributes redirectAttributes,
        Model model) {

        User user = userDetailsImpl.getUser();
        if (user.getRoles().stream().noneMatch(role -> "PREMIUM".equalsIgnoreCase(role.getName()))) {
            redirectAttributes.addFlashAttribute("errorMessage", "レビュー投稿は有料会員限定の機能です。");
            return "redirect:/restaurants/" + restaurantId;
        }

        Optional<Restaurant> optionalRestaurant = restaurantService.findRestaurantById(restaurantId);
        if (optionalRestaurant.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "店舗が存在しません。");
            return "redirect:/restaurants";
        }

        Restaurant restaurant = optionalRestaurant.get();

        if (bindingResult.hasErrors()) {
            model.addAttribute("restaurant", restaurant);
            return "reviews/register";
        }

        reviewService.createReview(reviewForm, restaurant, user);
        redirectAttributes.addFlashAttribute("successMessage", "レビューを投稿しました。");

        return "redirect:/restaurants/" + restaurantId;
    }

    @GetMapping("/{reviewId}/edit")
    public String edit(
        @PathVariable Integer restaurantId,
        @PathVariable Integer reviewId,
        @AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
        RedirectAttributes redirectAttributes,
        Model model) {

        Optional<Restaurant> optionalRestaurant = restaurantService.findRestaurantById(restaurantId);
        Optional<Review> optionalReview = reviewService.findReviewById(reviewId);

        if (optionalRestaurant.isEmpty() || optionalReview.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "指定されたページが見つかりません。");
            return "redirect:/restaurants";
        }

        Restaurant restaurant = optionalRestaurant.get();
        Review review = optionalReview.get();
        User user = userDetailsImpl.getUser();

        if (user.getRoles().stream().noneMatch(role -> "PREMIUM".equalsIgnoreCase(role.getName()))) {
            redirectAttributes.addFlashAttribute("errorMessage", "レビュー編集は有料会員限定の機能です。");
            return "redirect:/restaurants/" + restaurantId;
        }

        boolean isOwner = review.getUser().getId().equals(user.getId());
        boolean isAdmin = user.getRoles().stream().anyMatch(role -> role.getName().equals("ROLE_ADMIN"));

        if (!review.getRestaurant().equals(restaurant) || (!isOwner && !isAdmin)) {
            redirectAttributes.addFlashAttribute("errorMessage", "不正なアクセスです。");
            return "redirect:/restaurants/" + restaurantId;
        }

        ReviewForm reviewForm = new ReviewForm();
        reviewForm.setScore(review.getRating());
        reviewForm.setContent(review.getComment());

        model.addAttribute("restaurant", restaurant);
        model.addAttribute("review", review);
        model.addAttribute("reviewForm", reviewForm);

        return "reviews/edit";
    }

    @PostMapping("/{reviewId}/update")
    public String update(
        @PathVariable Integer restaurantId,
        @PathVariable Integer reviewId,
        @ModelAttribute @Validated ReviewForm reviewForm,
        BindingResult bindingResult,
        @AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
        RedirectAttributes redirectAttributes,
        Model model) {

        User user = userDetailsImpl.getUser();
        if (user.getRoles().stream().noneMatch(role -> "PREMIUM".equalsIgnoreCase(role.getName()))) {
            redirectAttributes.addFlashAttribute("errorMessage", "レビュー編集は有料会員限定の機能です。");
            return "redirect:/restaurants/" + restaurantId;
        }

        Optional<Restaurant> optionalRestaurant = restaurantService.findRestaurantById(restaurantId);
        Optional<Review> optionalReview = reviewService.findReviewById(reviewId);

        if (optionalRestaurant.isEmpty() || optionalReview.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "指定されたページが見つかりません。");
            return "redirect:/restaurants";
        }

        Restaurant restaurant = optionalRestaurant.get();
        Review review = optionalReview.get();

        boolean isOwner = review.getUser().getId().equals(user.getId());
        boolean isAdmin = user.getRoles().stream().anyMatch(role -> role.getName().equals("ROLE_ADMIN"));

        if (!review.getRestaurant().equals(restaurant) || (!isOwner && !isAdmin)) {
            redirectAttributes.addFlashAttribute("errorMessage", "不正なアクセスです。");
            return "redirect:/restaurants/" + restaurantId;
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("restaurant", restaurant);
            model.addAttribute("review", review);
            return "reviews/edit";
        }

        reviewService.updateReview(reviewForm, review);
        redirectAttributes.addFlashAttribute("successMessage", "レビューを編集しました。");

        return "redirect:/restaurants/" + restaurantId;
    }

    @PostMapping("/{reviewId}/delete")
    public String delete(
        @PathVariable Integer restaurantId,
        @PathVariable Integer reviewId,
        @AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
        RedirectAttributes redirectAttributes) {

        User user = userDetailsImpl.getUser();
        if (user.getRoles().stream().noneMatch(role -> "PREMIUM".equalsIgnoreCase(role.getName()))) {
            redirectAttributes.addFlashAttribute("errorMessage", "レビュー削除は有料会員限定の機能です。");
            return "redirect:/restaurants/" + restaurantId;
        }

        Optional<Restaurant> optionalRestaurant = restaurantService.findRestaurantById(restaurantId);
        Optional<Review> optionalReview = reviewService.findReviewById(reviewId);

        if (optionalRestaurant.isEmpty() || optionalReview.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "指定されたページが見つかりません。");
            return "redirect:/restaurants";
        }

        Restaurant restaurant = optionalRestaurant.get();
        Review review = optionalReview.get();

        boolean isOwner = review.getUser().getId().equals(user.getId());
        boolean isAdmin = user.getRoles().stream().anyMatch(role -> role.getName().equals("ROLE_ADMIN"));

        if (!review.getRestaurant().equals(restaurant) || (!isOwner && !isAdmin)) {
            redirectAttributes.addFlashAttribute("errorMessage", "不正なアクセスです。");
            return "redirect:/restaurants/" + restaurantId;
        }

        reviewService.deleteReview(review);
        redirectAttributes.addFlashAttribute("successMessage", "レビューを削除しました。");

        return "redirect:/restaurants/" + restaurantId;
    }
}

