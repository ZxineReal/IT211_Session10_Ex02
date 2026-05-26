package com.example.session10_ex02.service.impl;

import com.example.session10_ex02.model.dto.CreateOrderDto;
import com.example.session10_ex02.model.entity.Order;
import com.example.session10_ex02.model.entity.User;
import com.example.session10_ex02.repository.IOrderRepository;
import com.example.session10_ex02.repository.IUserRepository;
import com.example.session10_ex02.service.IOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderImpl implements IOrderService {
    private final IOrderRepository orderRepository;
    private final IUserRepository userRepository;

    @Override
    public ResponseEntity<?> createOrder(CreateOrderDto createOrderDto) {
        log.info("Yêu cầu tạo đơn hàng mới: userId={}, totalAmount={}",
                createOrderDto.getUserId(), createOrderDto.getTotalAmount());

        try {
            User user = userRepository.findById(createOrderDto.getUserId()).orElse(null);
            if (user == null) {
                log.warn("Không tìm thấy user với id={} khi tạo đơn hàng", createOrderDto.getUserId());
                return new ResponseEntity<>("Không tìm thấy người dùng", HttpStatus.NOT_FOUND);
            }

            Order order = Order.builder()
                    .user(user)
                    .totalAmount(createOrderDto.getTotalAmount())
                    .status("PENDING")
                    .build();
            orderRepository.save(order);

            log.info("Tạo đơn hàng thành công: orderId={}, userId={}, totalAmount={}, status=PENDING",
                    order.getId(), createOrderDto.getUserId(), createOrderDto.getTotalAmount());
            return new ResponseEntity<>(order, HttpStatus.CREATED);

        } catch (Exception e) {
            log.error("Lỗi hệ thống khi tạo đơn hàng cho userId={}: {}",
                    createOrderDto.getUserId(), e.getMessage(), e);
            return new ResponseEntity<>("Lỗi hệ thống: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
