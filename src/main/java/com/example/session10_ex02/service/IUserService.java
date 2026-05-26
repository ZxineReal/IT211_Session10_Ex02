package com.example.session10_ex02.service;

import org.springframework.http.ResponseEntity;

public interface IUserService {
    ResponseEntity<?> createUser(String username, String email);
}