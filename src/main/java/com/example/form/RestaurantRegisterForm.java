package com.example.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RestaurantRegisterForm {

    @NotBlank(message = "店舗名を入力してください。")
    private String name;

    private MultipartFile imageFile;

    @NotBlank(message = "店舗の説明を入力してください。")
    private String description;

    @NotNull(message = "カテゴリを選択してください。")
    private Integer categoryId;

    @NotBlank(message = "営業時間を入力してください。")
    private String businessHours;

    @NotBlank(message = "価格帯を入力してください。")
    private String priceRange;

    @NotBlank(message = "郵便番号を入力してください。")
    @Pattern(regexp = "^\\d{3}-\\d{4}$", message = "郵便番号はXXX-XXXXの形式で入力してください。")
    private String postalCode;

    @NotBlank(message = "住所を入力してください。")
    private String address;

    @NotBlank(message = "電話番号を入力してください。")
    @Pattern(regexp = "^0\\d{1,4}-\\d{1,4}-\\d{4}$", message = "電話番号は正しい形式で入力してください。")
    private String phoneNumber;

    @NotBlank(message = "定休日を入力してください。")
    private String regularHoliday;
}
