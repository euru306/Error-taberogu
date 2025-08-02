package com.example.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.entity.Restaurant;
import com.example.repository.CategoryRepository;
import com.example.repository.RestaurantRepository;
import com.example.service.RestaurantService;

@Controller
@RequestMapping("/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final CategoryRepository categoryRepository;
    private final RestaurantRepository restaurantRepository;

    public RestaurantController(RestaurantService restaurantService, CategoryRepository categoryRepository,RestaurantRepository restaurantRepository) {
        this.restaurantService = restaurantService;
        this.categoryRepository = categoryRepository;
        this.restaurantRepository = restaurantRepository;
    }
    
    @GetMapping            
    public String index(Model model, @PageableDefault(page = 0, size = 10, sort = "id", direction = Direction.ASC) Pageable pageable, @RequestParam(name = "keyword", required = false) String keyword) {        
       Page<Restaurant> restaurantPage;
       
       if (keyword != null && !keyword.isEmpty()) {
    	   restaurantPage = restaurantRepository.findByNameLike("%" + keyword + "%", pageable);                
       } else {
    	   restaurantPage = restaurantRepository.findAll(pageable);
       }  
               
       model.addAttribute("restaurantPage", restaurantPage);   
       model.addAttribute("keyword", keyword);
       
       return "admin/restaurants/index";
    }

    
//    @GetMapping
//    public String index(
//        @RequestParam(name = "keyword", required = false) String keyword,
//        @PageableDefault(page = 0, size = 10, sort = "id", direction = Direction.ASC) Pageable pageable,
//        Model model
//    ) {
//        Page<Restaurant> restaurantPage;
//
//        if (keyword != null && !keyword.isEmpty()) {
//            restaurantPage = restaurantService.searchRestaurants(keyword, pageable);
//        } else {
//            restaurantPage = restaurantService.findAll(pageable);
//        }
//
//        model.addAttribute("restaurantPage", restaurantPage);
//        model.addAttribute("keyword", keyword);
//        
//        return "restaurants/index";
//    }
//
//
//    // レストラン新規登録フォーム表示
//    @GetMapping("/new")
//    public String newRestaurant(Model model) {
//        model.addAttribute("restaurantRegisterForm", new RestaurantRegisterForm());
//        model.addAttribute("categories", categoryRepository.findAll());
//        
//        return "restaurants/register";
//    }
//
//    // 登録処理
//    @PostMapping("/create")
//    public String createRestaurant(@ModelAttribute @Valid RestaurantRegisterForm form, BindingResult result, Model model) {
//        if (result.hasErrors()) {
//            model.addAttribute("categories", categoryRepository.findAll());
//            
//            return "restaurants/register";
//        }
//
//        restaurantService.create(form);
//        return "redirect:/"; // ホームへ戻る
//    }
//
//    // 詳細表示
//    @GetMapping("/{id}")
//    public String showRestaurant(@PathVariable Integer id, Model model) {
//        Optional<Restaurant> optionalRestaurant = restaurantService.findRestaurantById(id);
//        if (optionalRestaurant.isEmpty()) {
//            return "error/404";
//        }
//        model.addAttribute("restaurant", optionalRestaurant.get());
//        
//        return "restaurants/show";
//    }
//
//    // 編集フォーム表示
//    @GetMapping("/{id}/edit")
//    public String editRestaurant(@PathVariable Integer id, Model model) {
//        Optional<Restaurant> optionalRestaurant = restaurantService.findRestaurantById(id);
//        if (optionalRestaurant.isEmpty()) {
//            return "error/404";
//        }
//
//        Restaurant restaurant = optionalRestaurant.get();
//        RestaurantEditForm form = new RestaurantEditForm();
//        form.setId(restaurant.getId());
//        form.setName(restaurant.getName());
//        form.setDescription(restaurant.getDescription());
//        form.setPostalCode(restaurant.getPostalCode());
//        form.setAddress(restaurant.getAddress());
//        form.setPhoneNumber(restaurant.getPhoneNumber());
//        if (restaurant.getCategory() != null) {
//            form.setCategoryId(restaurant.getCategory().getId());
//        }
//
//        model.addAttribute("restaurantEditForm", form);
//        model.addAttribute("categories", categoryRepository.findAll());
//        
//        return "restaurants/edit";
//    }
//
//    // 更新処理
//    @PostMapping("/update")
//    public String updateRestaurant(@ModelAttribute @Valid RestaurantEditForm form, BindingResult result, Model model) {
//        if (result.hasErrors()) {
//            model.addAttribute("categories", categoryRepository.findAll());
//            return "restaurants/edit";
//        }
//
//        restaurantService.update(form);
//        return "redirect:/restaurants/" + form.getId(); // 詳細ページへリダイレクト
//    }
//
//    // 削除処理（任意）
//    @PostMapping("/{id}/delete")
//    public String deleteRestaurant(@PathVariable Integer id) {
//        Optional<Restaurant> optionalRestaurant = restaurantService.findRestaurantById(id);
//        optionalRestaurant.ifPresent(restaurant -> {
//            restaurantService.delete(restaurant); // delete メソッドが必要なら Service に追加
//        });
//        return "redirect:/";
//    }
}