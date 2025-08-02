package com.example.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.entity.Restaurant;
import com.example.repository.RestaurantRepository;

@Controller
public class HomeController {
    private final RestaurantRepository restaurantRepository;        
    
    public HomeController(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;            
    }    
    
    @GetMapping("/")
    
    public String index(Model model) {
        List<Restaurant> newRestaurant = restaurantRepository.findTop10ByOrderByCreatedAtDesc();
        model.addAttribute("newRestaurants", newRestaurant);        
        
        return "index";
    }   
}