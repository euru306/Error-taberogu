package com.example.controller;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.service.StripeService;

@Controller
public class SubscriptionController {

    @Autowired
    private StripeService subscriptionService;

    @GetMapping("/subscribe")
    public void subscribe(HttpServletResponse response) {
        try {
            String url = subscriptionService.createCheckoutSession(
                "http://localhost:8080/subscription/success",
                "http://localhost:8080/subscription/cancel",
                "price_1RogwhCv427D6dK1hticqwpS" // 取得したPrice ID
            );
            response.sendRedirect(url);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @GetMapping("/subscription/success")
    public String success() {
        return "subscription_success";
    }

    @GetMapping("/subscription/cancel")
    public String cancel() {
        return "subscription_cancel";
    }
}
