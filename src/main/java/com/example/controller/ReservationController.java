
package com.example.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.entity.Reservation;
import com.example.entity.Restaurant;
import com.example.entity.User;
import com.example.form.ReservationInputForm;
import com.example.form.ReservationRegisterForm;
import com.example.repository.ReservationRepository;
import com.example.repository.RestaurantRepository;
import com.example.security.UserDetailsImpl;
import com.example.service.ReservationService;

@Controller
public class ReservationController {

    private final ReservationRepository reservationRepository;
    private final RestaurantRepository restaurantRepository;
    private final ReservationService reservationService;

    public ReservationController(
        ReservationRepository reservationRepository,
        RestaurantRepository restaurantRepository,
        ReservationService reservationService
    ) {
        this.reservationRepository = reservationRepository;
        this.restaurantRepository = restaurantRepository;
        this.reservationService = reservationService;
    }

    // 予約一覧（マイページ）
    @GetMapping("/reservations")
    public String index(
        @AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
        @PageableDefault(page = 0, size = 10, sort = "id", direction = Direction.ASC) Pageable pageable,
        Model model
    ) {
        User user = userDetailsImpl.getUser();
        Page<Reservation> reservationPage = reservationRepository.findByUserOrderByCreatedAtDesc(user, pageable);
        model.addAttribute("reservationPage", reservationPage);
        return "reservations/index";
    }

    // 入力画面 → 確認画面へのリダイレクト
    @PostMapping("/restaurants/{id}/reservations/input")
    public String postInput(
        @PathVariable(name = "id") Integer id,
        @ModelAttribute @Validated ReservationInputForm reservationInputForm,
        BindingResult bindingResult,
        RedirectAttributes redirectAttributes,
        Model model
    ) {
        Restaurant restaurant = restaurantRepository.getReferenceById(id);

        if (bindingResult.hasErrors()) {
            model.addAttribute("restaurant", restaurant);
            model.addAttribute("errorMessage", "予約内容に不備があります。");
            return "restaurants/show";
        }

        redirectAttributes.addFlashAttribute("reservationInputForm", reservationInputForm);
        return "redirect:/restaurants/" + id + "/reservations/confirm";
    }

    // 確認画面表示
    @GetMapping("/restaurants/{id}/reservations/confirm")
    public String confirm(
        @PathVariable(name = "id") Integer id,
        @ModelAttribute ReservationInputForm reservationInputForm,
        @AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
        Model model
    ) {
        Restaurant restaurant = restaurantRepository.getReferenceById(id);
        User user = userDetailsImpl.getUser();

        // 予約日時を LocalDate + LocalTime から結合
        LocalDate date = reservationInputForm.getReservationDate();
        LocalTime time = reservationInputForm.getReservationTime();
        LocalDateTime reservationDateTime = LocalDateTime.of(date, time);

        ReservationRegisterForm reservationRegisterForm = new ReservationRegisterForm();
        reservationRegisterForm.setRestaurantId(restaurant.getId());
        reservationRegisterForm.setMemberId(user.getId());
        reservationRegisterForm.setReservationDateTime(reservationDateTime);
        reservationRegisterForm.setNumberOfPeople(reservationInputForm.getNumberOfPeople());

        model.addAttribute("restaurant", restaurant);
        model.addAttribute("reservationRegisterForm", reservationRegisterForm);

        return "reservations/confirm";
    }

    // 登録処理
    @PostMapping("/restaurants/{id}/reservations/create")
    public String create(@ModelAttribute @Validated ReservationRegisterForm reservationRegisterForm) {
        reservationService.create(reservationRegisterForm);
        return "redirect:/reservations?reserved";
    }
}
