package com.example.session10_ex02.controller;

import com.example.session10_ex02.model.dto.CreateAccountDto;
import com.example.session10_ex02.model.dto.CreateOrderDto;
import com.example.session10_ex02.model.dto.PaymentRequestDto;
import com.example.session10_ex02.service.IOrderService;
import com.example.session10_ex02.service.IPaymentService;
import com.example.session10_ex02.service.IUserAccountService;
import com.example.session10_ex02.service.IUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final IUserService userService;
    private final IUserAccountService userAccountService;
    private final IOrderService orderService;
    private final IPaymentService paymentService;

    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestParam String username, @RequestParam String email) {
        return userService.createUser(username, email);
    }

    @PostMapping("/accounts")
    public ResponseEntity<?> createAccount(@Valid @RequestBody CreateAccountDto createAccountDto,
                                           BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            bindingResult.getFieldErrors().forEach(error ->
                    log.warn("Validation error - Field: {}, Message: {}",
                            error.getField(), error.getDefaultMessage())
            );
        }
        return userAccountService.createAccount(createAccountDto);
    }

    @PostMapping("/orders")
    public ResponseEntity<?> createOrder(@Valid @RequestBody CreateOrderDto createOrderDto,
                                         BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            bindingResult.getFieldErrors().forEach(error ->
                    log.warn("Validation error - Field: {}, Message: {}",
                            error.getField(), error.getDefaultMessage())
            );
        }
        return orderService.createOrder(createOrderDto);
    }

    @PostMapping("/pay")
    public ResponseEntity<?> processPayment(@Valid @RequestBody PaymentRequestDto paymentRequestDto,
                                            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            bindingResult.getFieldErrors().forEach(error ->
                    log.warn("Validation error - Field: {}, Message: {}",
                            error.getField(), error.getDefaultMessage())
            );
        }
        return paymentService.processPayment(paymentRequestDto);
    }
}
