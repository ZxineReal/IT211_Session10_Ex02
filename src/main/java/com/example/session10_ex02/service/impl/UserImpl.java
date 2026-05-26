package com.example.session10_ex02.service.impl;

import com.example.session10_ex02.model.entity.User;
import com.example.session10_ex02.repository.IUserRepository;
import com.example.session10_ex02.service.IUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserImpl implements IUserService {
    private final IUserRepository userRepository;

    @Override
    public ResponseEntity<?> createUser(String username, String email) {
        log.info("Yêu cầu tạo user mới: username={}, email={}", username, email);
        try {
            User user = User.builder()
                    .username(username)
                    .email(email)
                    .build();
            userRepository.save(user);
            log.info("Tạo user thành công: id={}, username={}", user.getId(), username);
            return new ResponseEntity<>(user, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("Lỗi hệ thống khi tạo user: {}", e.getMessage(), e);
            return new ResponseEntity<>("Lỗi hệ thống: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}