package com.example.form;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import lombok.Data;

@Data
public class ReservationInputForm {

    @NotNull(message = "来店日を選択してください。")
    @Future(message = "来店日は未来の日付を選んでください。")
    private LocalDate reservationDate;

    @NotNull(message = "来店時間を選択してください。")
    private LocalTime reservationTime;

    @NotNull(message = "人数を入力してください。")
    @Min(value = 1, message = "人数は1人以上にしてください。")
    private Integer numberOfPeople;

    // LocalDate + LocalTime → LocalDateTimeに変換
    public LocalDateTime getReservationDateTime() {
        if (reservationDate == null || reservationTime == null) {
            return null;
        }
        return LocalDateTime.of(reservationDate, reservationTime);
    }
}
