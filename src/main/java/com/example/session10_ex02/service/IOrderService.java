package com.example.session10_ex02.service;

import com.example.session10_ex02.model.dto.CreateOrderDto;
import org.springframework.http.ResponseEntity;

public interface IOrderService {
    ResponseEntity<?> createOrder(CreateOrderDto createOrderDto);
}