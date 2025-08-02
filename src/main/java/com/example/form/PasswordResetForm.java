package com.example.form;

import jakarta.validation.constraints.NotBlank;

import lombok.Data;

@Data
public class PasswordResetForm {

    @NotBlank
    private String token;  // URLパラメータで受け取ったトークンを保持

    @NotBlank(message = "パスワードは必須です。")
    private String password;

    @NotBlank(message = "パスワード（確認用）は必須です。")
    private String passwordConfirmation;
}
