package com.example.form;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import lombok.Data;

@Data
public class ReservationRegisterForm {

    // 飲食店ID（予約対象店舗）
    @NotNull(message = "店舗IDは必須です。")
    private Integer restaurantId;

    // 会員ID（予約したユーザー）
    @NotNull(message = "会員IDは必須です。")
    private Integer memberId;

    // 予約日時（例: 2025-08-01T19:00）
    @NotNull(message = "予約日時を入力してください。")
    @Future(message = "予約日時は未来の日付を指定してください。")
    private LocalDateTime reservationDateTime;

    // 予約人数
    @NotNull(message = "予約人数を入力してください。")
    @Min(value = 1, message = "予約人数は1人以上にしてください。")
    private Integer numberOfPeople;
}
