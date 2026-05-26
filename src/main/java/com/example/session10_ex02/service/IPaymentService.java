package com.example.session10_ex02.service;

import com.example.session10_ex02.model.dto.PaymentRequestDto;
import org.springframework.http.ResponseEntity;

public interface IPaymentService {
    ResponseEntity<?> processPayment(PaymentRequestDto paymentRequestDto);
}