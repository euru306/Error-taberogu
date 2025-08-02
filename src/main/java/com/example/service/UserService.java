package com.example.service;

import java.util.HashSet;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.entity.Role;
import com.example.entity.User;
import com.example.form.SignupForm;
import com.example.form.UserEditForm;
import com.example.repository.RoleRepository;
import com.example.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ユーザー作成（新規登録）
    @Transactional
    public User create(SignupForm signupForm) {
        User user = new User();
        Role role = roleRepository.findByName("ROLE_GENERAL")
                .orElseThrow(() -> new RuntimeException("Role not found: ROLE_GENERAL"));

        user.setName(signupForm.getName());
        user.setFurigana(signupForm.getFurigana());
        user.setPhoneNumber(signupForm.getPhoneNumber());
        user.setEmail(signupForm.getEmail());
        user.setPassword(passwordEncoder.encode(signupForm.getPassword()));

        if (user.getRoles() == null) {
            user.setRoles(new HashSet<>());
        }
        user.getRoles().add(role);

        user.setEnabled(false);

        return userRepository.save(user);
    }

    // ユーザー更新（プロフィール編集）
    @Transactional
    public void update(UserEditForm userEditForm) {
        User user = userRepository.getReferenceById(userEditForm.getId());

        user.setName(userEditForm.getName());
        user.setFurigana(userEditForm.getFurigana());
        user.setPhoneNumber(userEditForm.getPhoneNumber());
        user.setEmail(userEditForm.getEmail());

        userRepository.save(user);
    }

    // メールアドレス登録済みチェック
    public boolean isEmailRegistered(String email) {
        User user = userRepository.findByEmail(email);
        return user != null;
    }

    // パスワード確認用チェック
    public boolean isSamePassword(String password, String passwordConfirmation) {
        return password.equals(passwordConfirmation);
    }

    // ユーザー有効化
    @Transactional
    public void enableUser(User user) {
        user.setEnabled(true);
        userRepository.save(user);
    }

    // メールアドレス変更チェック
    public boolean isEmailChanged(UserEditForm userEditForm) {
        User currentUser = userRepository.getReferenceById(userEditForm.getId());
        return !userEditForm.getEmail().equals(currentUser.getEmail());
    }

    // ★ Stripe連携用：有料会員に昇格（subscriptionId保存も）
    @Transactional
    public void promoteToPremium(String email, String subscriptionId) {
        User user = userRepository.findByEmail(email);
        if (user != null) {
            user.setPremium(true);
            user.setSubscriptionId(subscriptionId);
            userRepository.save(user);
        }
    }

    // ★ Stripe連携用：有料会員から降格（subscriptionIdクリア）
    @Transactional
    public void demoteFromPremium(String subscriptionId) {
        User user = userRepository.findBySubscriptionId(subscriptionId);
        if (user != null) {
            user.setPremium(false);
            user.setSubscriptionId(null);
            userRepository.save(user);
        }
    }
}
