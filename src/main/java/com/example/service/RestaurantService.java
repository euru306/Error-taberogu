package com.example.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.entity.Restaurant;
import com.example.form.RestaurantEditForm;
import com.example.form.RestaurantRegisterForm;
import com.example.repository.RestaurantRepository;

@Service
public class RestaurantService {
    private final RestaurantRepository restaurantRepository;

    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    @Transactional(readOnly = true)
    public Restaurant findById(Integer id) {
        Optional<Restaurant> restaurantOpt = restaurantRepository.findById(id);
        return restaurantOpt.orElse(null);
    }

    @Transactional
    public void create(RestaurantRegisterForm form) {
        Restaurant restaurant = new Restaurant();
        MultipartFile imageFile = form.getImageFile();

        if (!imageFile.isEmpty()) {
            String imageName = imageFile.getOriginalFilename();
            String hashedImageName = generateNewFileName(imageName);
            Path filePath = Paths.get("src/main/resources/static/storage/" + hashedImageName);
            copyImageFile(imageFile, filePath);
            restaurant.setImage(hashedImageName);
        }

        restaurant.setName(form.getName());
        restaurant.setDescription(form.getDescription());
        restaurant.setPostalCode(form.getPostalCode());
        restaurant.setAddress(form.getAddress());
        restaurant.setPhoneNumber(form.getPhoneNumber());

        restaurantRepository.save(restaurant);
    }

    @Transactional
    public void update(RestaurantEditForm form) {
        Restaurant restaurant = restaurantRepository.getReferenceById(form.getId());
        MultipartFile imageFile = form.getImageFile();

        if (!imageFile.isEmpty()) {
            String imageName = imageFile.getOriginalFilename();
            String hashedImageName = generateNewFileName(imageName);
            Path filePath = Paths.get("src/main/resources/static/storage/" + hashedImageName);
            copyImageFile(imageFile, filePath);
            restaurant.setImage(hashedImageName);
        }

        restaurant.setName(form.getName());
        restaurant.setDescription(form.getDescription());
        restaurant.setPostalCode(form.getPostalCode());
        restaurant.setAddress(form.getAddress());
        restaurant.setPhoneNumber(form.getPhoneNumber());

        restaurantRepository.save(restaurant);
    }

    public String generateNewFileName(String fileName) {
        String[] fileNames = fileName.split("\\.");
        for (int i = 0; i < fileNames.length - 1; i++) {
            fileNames[i] = UUID.randomUUID().toString();
        }
        return String.join(".", fileNames);
    }

    public void copyImageFile(MultipartFile imageFile, Path filePath) {
        try {
            Files.copy(imageFile.getInputStream(), filePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // IDでレストランを取得
    public Optional<Restaurant> findRestaurantById(Integer id) {
        return restaurantRepository.findById(id);
    }
    
    //delete メソッド
    @Transactional
    public void delete(Restaurant restaurant) {
        restaurantRepository.delete(restaurant);
    }
    
    // 全件取得（ページング対応）
    @Transactional(readOnly = true)
    public Page<Restaurant> findAll(Pageable pageable) {
        return restaurantRepository.findAll(pageable);
    }

    // 名前で検索（ページング対応）
    public Page<Restaurant> searchRestaurants(String keyword, Pageable pageable) {
        return restaurantRepository.findByNameContaining(keyword, pageable);
    }
}
