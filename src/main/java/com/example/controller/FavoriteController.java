package com.example.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.entity.Favorite;
import com.example.entity.Restaurant;
import com.example.entity.User;
import com.example.security.UserDetailsImpl;
import com.example.service.FavoriteService;
import com.example.service.RestaurantService;

@Controller
@RequestMapping("/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;
    private final RestaurantService restaurantService;

    public FavoriteController(FavoriteService favoriteService, RestaurantService restaurantService) {
        this.favoriteService = favoriteService;
        this.restaurantService = restaurantService;
    }

    // お気に入り一覧（ページネーション対応）
    @GetMapping
    public String favorites(@AuthenticationPrincipal UserDetailsImpl userDetails,
                            @PageableDefault(page = 0, size = 5) Pageable pageable,
                            Model model) {

        User user = userDetails.getUser();
        Page<Favorite> favoritesPage = favoriteService.getFavoritesPageByUser(user, pageable);

        model.addAttribute("favorites", favoritesPage);
        return "favorites/list";
    }

    // お気に入り追加（有料会員限定）
    @PostMapping("/add/{restaurantId}")
    public String addFavorite(@PathVariable Integer restaurantId,
                              @AuthenticationPrincipal UserDetailsImpl userDetails,
                              RedirectAttributes redirectAttributes) {

        User loginUser = userDetails.getUser();

        // 有料会員チェック
        boolean isPremium = loginUser.getRoles().stream()
            .anyMatch(role -> "PREMIUM".equalsIgnoreCase(role.getName()));

        if (!isPremium) {
            redirectAttributes.addFlashAttribute("errorMessage", "お気に入り登録は有料会員限定の機能です。");
            return "redirect:/restaurants/" + restaurantId;
        }

        Restaurant restaurant = restaurantService.findById(restaurantId);
        favoriteService.addFavorite(loginUser, restaurant);

        return "redirect:/restaurants/" + restaurantId;
    }

    // お気に入り削除（有料会員限定）
    @PostMapping("/remove/{restaurantId}")
    public String removeFavorite(@PathVariable Integer restaurantId,
                                 @AuthenticationPrincipal UserDetailsImpl userDetails,
                                 RedirectAttributes redirectAttributes) {

        User loginUser = userDetails.getUser();

        // 有料会員チェック
        boolean isPremium = loginUser.getRoles().stream()
            .anyMatch(role -> "PREMIUM".equalsIgnoreCase(role.getName()));

        if (!isPremium) {
            redirectAttributes.addFlashAttribute("errorMessage", "お気に入り解除は有料会員限定の機能です。");
            return "redirect:/restaurants/" + restaurantId;
        }

        Restaurant restaurant = restaurantService.findById(restaurantId);
        favoriteService.removeFavorite(loginUser, restaurant);

        return "redirect:/restaurants/" + restaurantId;
    }
}
