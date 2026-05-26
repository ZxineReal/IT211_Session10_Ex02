package com.example.session10_ex02.service.impl;

import com.example.session10_ex02.model.dto.CreateAccountDto;
import com.example.session10_ex02.model.entity.User;
import com.example.session10_ex02.model.entity.UserAccount;
import com.example.session10_ex02.repository.IUserAccountRepository;
import com.example.session10_ex02.repository.IUserRepository;
import com.example.session10_ex02.service.IUserAccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserAccountImpl implements IUserAccountService {
    private final IUserAccountRepository userAccountRepository;
    private final IUserRepository userRepository;

    @Override
    public ResponseEntity<?> createAccount(CreateAccountDto createAccountDto) {
        log.info("Yêu cầu tạo tài khoản thanh toán cho userId={}, balance={}",
                createAccountDto.getUserId(), createAccountDto.getBalance());

        try {
            User user = userRepository.findById(createAccountDto.getUserId()).orElse(null);
            if (user == null) {
                log.warn("Không tìm thấy user với id={}", createAccountDto.getUserId());
                return new ResponseEntity<>("Không tìm thấy người dùng", HttpStatus.NOT_FOUND);
            }

            if (userAccountRepository.findByUserId(createAccountDto.getUserId()).isPresent()) {
                log.warn("User id={} đã có tài khoản thanh toán", createAccountDto.getUserId());
                return new ResponseEntity<>("Người dùng đã có tài khoản thanh toán", HttpStatus.CONFLICT);
            }

            UserAccount userAccount = UserAccount.builder()
                    .user(user)
                    .balance(createAccountDto.getBalance())
                    .build();
            userAccountRepository.save(userAccount);

            log.info("Tạo tài khoản thành công cho userId={}, balance={}",
                    createAccountDto.getUserId(), createAccountDto.getBalance());
            return new ResponseEntity<>(userAccount, HttpStatus.CREATED);

        } catch (Exception e) {
            log.error("Lỗi hệ thống khi tạo tài khoản cho userId={}: {}",
                    createAccountDto.getUserId(), e.getMessage(), e);
            return new ResponseEntity<>("Lỗi hệ thống: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
