package com.example.session10_ex02.service;

import com.example.session10_ex02.model.dto.CreateAccountDto;
import org.springframework.http.ResponseEntity;

public interface IUserAccountService {
    ResponseEntity<?> createAccount(CreateAccountDto createAccountDto);
}
