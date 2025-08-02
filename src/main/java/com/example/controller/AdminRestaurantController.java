package com.example.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.entity.Category;
import com.example.entity.Restaurant;
import com.example.form.RestaurantEditForm;
import com.example.form.RestaurantRegisterForm;
import com.example.repository.CategoryRepository;
import com.example.repository.RestaurantRepository;
import com.example.service.RestaurantService;

@Controller
@RequestMapping("/admin/restaurants")
public class AdminRestaurantController {

    private final RestaurantRepository restaurantRepository;
    private final RestaurantService restaurantService;
    private final CategoryRepository categoryRepository;

    public AdminRestaurantController(RestaurantRepository restaurantRepository,
                                     RestaurantService restaurantService,
                                     CategoryRepository categoryRepository) {
        this.restaurantRepository = restaurantRepository;
        this.restaurantService = restaurantService;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public String index(Model model,
                        @PageableDefault(page = 0, size = 10, sort = "id", direction = Direction.ASC) Pageable pageable,
                        @RequestParam(name = "keyword", required = false) String keyword) {

        Page<Restaurant> restaurantPage = (keyword != null && !keyword.isEmpty())
                ? restaurantRepository.findByNameLike("%" + keyword + "%", pageable)
                : restaurantRepository.findAll(pageable);

        model.addAttribute("restaurantPage", restaurantPage);
        model.addAttribute("keyword", keyword);

        return "admin/restaurants/index";
    }

    @GetMapping("/{id}")
    public String show(@PathVariable Integer id, Model model) {
        Restaurant restaurant = restaurantRepository.getReferenceById(id);
        model.addAttribute("restaurant", restaurant);
        return "admin/restaurants/show";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("restaurantRegisterForm", new RestaurantRegisterForm());
        // 新規登録画面でもカテゴリ選択が必要なら渡す
        model.addAttribute("categoryList", categoryRepository.findAll());
        return "admin/restaurants/register";
    }

    @PostMapping("/create")
    public String create(@ModelAttribute @Validated RestaurantRegisterForm restaurantRegisterForm,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes,
                         Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("categoryList", categoryRepository.findAll());
            return "admin/restaurants/register";
        }

        restaurantService.create(restaurantRegisterForm);
        redirectAttributes.addFlashAttribute("successMessage", "レストランを登録しました。");
        return "redirect:/admin/restaurants";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Integer id, Model model) {
        Restaurant restaurant = restaurantRepository.getReferenceById(id);

        // フォームへセット（コンストラクタではなく setter で安全に詰める）
        RestaurantEditForm form = new RestaurantEditForm();
        form.setId(restaurant.getId());
        form.setName(restaurant.getName());
        // 画像は編集時アップロード想定のため null のまま
        form.setDescription(restaurant.getDescription());
        form.setPriceRange(restaurant.getPriceRange()); // ← String に合わせる
        form.setPostalCode(restaurant.getPostalCode());
        form.setAddress(restaurant.getAddress());
        form.setPhoneNumber(restaurant.getPhoneNumber());
        form.setCategoryId(restaurant.getCategory() != null ? restaurant.getCategory().getId() : null);

        model.addAttribute("restaurantEditForm", form);

        // カテゴリ選択肢
        List<Category> categoryList = categoryRepository.findAll();
        model.addAttribute("categoryList", categoryList);

        return "admin/restaurants/edit";
    }

    @PostMapping("/{id}/update")
    public String update(@ModelAttribute @Validated RestaurantEditForm restaurantEditForm,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes,
                         Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("categoryList", categoryRepository.findAll());
            return "admin/restaurants/edit";
        }

        Restaurant restaurant = restaurantRepository.getReferenceById(restaurantEditForm.getId());
        restaurant.setName(restaurantEditForm.getName());
        restaurant.setDescription(restaurantEditForm.getDescription());
        restaurant.setPriceRange(restaurantEditForm.getPriceRange()); // String
        restaurant.setPostalCode(restaurantEditForm.getPostalCode());
        restaurant.setAddress(restaurantEditForm.getAddress());
        restaurant.setPhoneNumber(restaurantEditForm.getPhoneNumber());

        // カテゴリをIDから紐付け
        if (restaurantEditForm.getCategoryId() != null) {
            Category category = categoryRepository.findById(restaurantEditForm.getCategoryId())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid category ID"));
          
        } else {
            restaurant.setCategory(null);
        }

        // 画像アップロードがあるならここで処理（省略）

        restaurantRepository.save(restaurant);

        redirectAttributes.addFlashAttribute("successMessage", "レストラン情報を編集しました。");
        return "redirect:/admin/restaurants";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        restaurantRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "レストランを削除しました。");
        return "redirect:/admin/restaurants";
    }
}

