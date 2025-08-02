package com.example.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.entity.Reservation;
import com.example.entity.Restaurant;
import com.example.entity.User;
import com.example.form.ReservationRegisterForm;
import com.example.repository.ReservationRepository;
import com.example.repository.RestaurantRepository;
import com.example.repository.UserRepository;


@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;  
    private final RestaurantRepository restaurantRepository;  
    private final UserRepository userRepository;  
    
    public ReservationService(ReservationRepository reservationRepository, RestaurantRepository restaurantRepository, UserRepository userRepository) {
        this.reservationRepository = reservationRepository;  
        this.restaurantRepository = restaurantRepository;  
        this.userRepository = userRepository;  
    }    
    
    @Transactional
    public void create(ReservationRegisterForm form) {
        Reservation reservation = new Reservation();

        Restaurant restaurant = restaurantRepository.getReferenceById(form.getRestaurantId());
        User user = userRepository.getReferenceById(form.getMemberId());

        reservation.setRestaurant(restaurant);
        reservation.setUser(user);
        reservation.setReservationDateTime(form.getReservationDateTime());
        reservation.setNumberOfPeople(form.getNumberOfPeople());

        reservationRepository.save(reservation);
    }

    }

    
    