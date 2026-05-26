package com.example.session10_ex02.service.impl;

import com.example.session10_ex02.model.dto.PaymentRequestDto;
import com.example.session10_ex02.model.entity.Order;
import com.example.session10_ex02.model.entity.UserAccount;
import com.example.session10_ex02.repository.IOrderRepository;
import com.example.session10_ex02.repository.IUserAccountRepository;
import com.example.session10_ex02.service.IPaymentService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentImpl implements IPaymentService {
    private final IOrderRepository orderRepository;
    private final IUserAccountRepository userAccountRepository;

    @Override
    @Transactional
    public ResponseEntity<?> processPayment(PaymentRequestDto paymentRequestDto) {
        log.info("Bắt đầ u xử lý thanh toán");
        log.info("Payment request: orderId={}, userId={}, amount={}",
                paymentRequestDto.getOrderId(), paymentRequestDto.getUserId(), paymentRequestDto.getAmount());

        try {
            if (paymentRequestDto.getAmount() == 9999.0) {
                log.error("Giả lập lỗi hệ thống");
                throw new RuntimeException("Đứt kết nối DB - Simulated database connection failure");
            }

            UserAccount userAccount = userAccountRepository.findByUserId(paymentRequestDto.getUserId()).orElse(null);
            if (userAccount == null) {
                log.warn("Không tìm thấy tài khoản thanh toán của userId={}", paymentRequestDto.getUserId());
                return new ResponseEntity<>("Không tìm thấy tài khoản thanh toán của người dùng", HttpStatus.NOT_FOUND);
            }

            Order order = orderRepository.findById(paymentRequestDto.getOrderId()).orElse(null);
            if (order == null) {
                log.warn("Không tìm thấy đơn hàng với orderId={}", paymentRequestDto.getOrderId());
                return new ResponseEntity<>("Không tìm thấy đơn hàng", HttpStatus.NOT_FOUND);
            }

            if (!order.getUser().getId().equals(paymentRequestDto.getUserId())) {
                log.warn("Vi phạm bao mật: UserId={} không phải chủ sở hữu của orderId={}",
                        paymentRequestDto.getUserId(), paymentRequestDto.getOrderId());
                return new ResponseEntity<>("Bạn không có quyền thanh toán cho đơn hàng này", HttpStatus.FORBIDDEN);
            }

            if ("PAID".equals(order.getStatus())) {
                log.warn("Đơn hàng orderId={} đã được thanh toán trước đó, không thể thanh toán lại",
                        paymentRequestDto.getOrderId());
                return new ResponseEntity<>("Đơn hàng đã được thanh toán", HttpStatus.CONFLICT);
            }

            if (userAccount.getBalance() < paymentRequestDto.getAmount()) {
                log.warn("Số dư không đủ: userId={}, balance={}, required={}",
                        paymentRequestDto.getUserId(), userAccount.getBalance(), paymentRequestDto.getAmount());
                return new ResponseEntity<>("Số dư tài khoản không đủ", HttpStatus.BAD_REQUEST);
            }

            log.info("Thực hiện trừ tiền: userId={}, oldBalance={}, amount={}",
                    paymentRequestDto.getUserId(), userAccount.getBalance(), paymentRequestDto.getAmount());
            userAccount.setBalance(userAccount.getBalance() - paymentRequestDto.getAmount());
            userAccountRepository.save(userAccount);

            log.info("Cập nhật trạng thái đơn hàng: orderId={}, oldStatus={}, newStatus=PAID",
                    paymentRequestDto.getOrderId(), order.getStatus());
            order.setStatus("PAID");
            orderRepository.save(order);

            log.info("Thanh toán thành công");
            log.info("Kết quả: userId={}, orderId={}, newBalance={}, orderStatus=PAID",
                    paymentRequestDto.getUserId(), paymentRequestDto.getOrderId(), userAccount.getBalance());

            String result = String.format("Thanh toán thành công! Số dư còn lại: %.2f", userAccount.getBalance());
            return new ResponseEntity<>(result, HttpStatus.OK);

        } catch (RuntimeException e) {
            log.error("Lỗi hệ thống trong quá trình thanh toán");
            log.error("Chi tiết lỗi: orderId={}, userId={}, amount={}, error={}",
                    paymentRequestDto.getOrderId(), paymentRequestDto.getUserId(),
                    paymentRequestDto.getAmount(), e.getMessage(), e);
            return new ResponseEntity<>("Lỗi hệ thống: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (Exception e) {
            log.error("Lỗi không xác định");
            log.error("Chi tiết lỗi: {}", e.getMessage(), e);
            return new ResponseEntity<>("Lỗi hệ thống: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}