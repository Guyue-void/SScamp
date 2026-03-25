package com.delta.deltaforce.controller;

import com.delta.deltaforce.constant.StatusConstants;
import com.delta.deltaforce.entity.Account;
import com.delta.deltaforce.entity.Order;
import com.delta.deltaforce.entity.User;
import com.delta.deltaforce.repository.AccountRepository;
import com.delta.deltaforce.repository.OrderRepository;
import com.delta.deltaforce.repository.UserRepository;
import com.delta.deltaforce.service.AlipayService;
import com.delta.deltaforce.service.PaymentSessionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/payment")
@CrossOrigin(origins = "http://localhost:5175")
public class PaymentController {

    @Autowired
    private AlipayService alipayService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PaymentSessionService paymentSessionService;

    @PostMapping("/create-order")
    public ResponseEntity<Map<String, Object>> createRentalOrder(
            @RequestParam Long accountId,
            @RequestParam Integer rentalDays,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        System.out.println("=== 收到创建订单请求 ===");
        Map<String, Object> response = new HashMap<>();

        try {
            Long userId = validateTokenAndGetUserId(authHeader);
            if (userId == null) {
                response.put("success", false);
                response.put("message", "未登录或token无效");
                return ResponseEntity.status(401).body(response);
            }

            Optional<Account> accountOptional = accountRepository.findById(accountId);
            if (accountOptional.isEmpty()) {
                response.put("success", false);
                response.put("message", "账号不存在");
                return ResponseEntity.status(404).body(response);
            }

            Account account = accountOptional.get();
            if ("已租出".equals(account.getStatus())) {
                response.put("success", false);
                response.put("message", "该账号已被租用");
                return ResponseEntity.badRequest().body(response);
            }

            BigDecimal dailyPrice = account.getPrice();
            BigDecimal totalAmount = dailyPrice.multiply(BigDecimal.valueOf(rentalDays));
            String orderNo = alipayService.generateOrderNo();

            PaymentSessionService.PaymentSession session = paymentSessionService.createPaymentSession(
                    orderNo, accountId, userId, dailyPrice, rentalDays, totalAmount
            );

            String subject = "租用账号：" + account.getTitle();
            String body = String.format("租用%s天，总计¥%s", rentalDays, totalAmount);

            String payPage = alipayService.createPayPage(orderNo, totalAmount, subject, body, session.getSessionId());

            response.put("success", true);
            Map<String, Object> data = new HashMap<>();
            data.put("orderNo", orderNo);
            data.put("totalAmount", totalAmount);
            data.put("payPage", payPage);
            data.put("sessionId", session.getSessionId());
            data.put("expiresAt", session.getExpiresAt());

            response.put("data", data);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/alipay-return")
    public String alipayReturn(@RequestParam String sessionId) {
        return "<!DOCTYPE html><html><head><meta charset='UTF-8'><script>window.location.href = 'http://localhost:5175/payment-success';</script></head><body><h3>支付处理中...</h3></body></html>";
    }

    @GetMapping("/my-orders")
    public ResponseEntity<Map<String, Object>> getMyOrders(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        Map<String, Object> response = new HashMap<>();
        try {
            Long userId = validateTokenAndGetUserId(authHeader);
            if (userId == null) {
                response.put("success", false);
                response.put("message", "未登录或token无效");
                return ResponseEntity.status(401).body(response);
            }

            PageRequest pageRequest = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<Order> orderPage;

            if (status != null && !status.isEmpty()) {
                if ("rented_in".equals(type)) {
                    orderPage = orderRepository.findByRenterIdAndStatus(userId, status, pageRequest);
                } else if ("rented_out".equals(type)) {
                    orderPage = orderRepository.findByOwnerIdAndStatus(userId, status, pageRequest);
                } else {
                    orderPage = orderRepository.findByUserIdAndStatus(userId, status, pageRequest);
                }
            } else {
                if ("rented_in".equals(type)) {
                    orderPage = orderRepository.findByRenterId(userId, pageRequest);
                } else if ("rented_out".equals(type)) {
                    orderPage = orderRepository.findByOwnerId(userId, pageRequest);
                } else {
                    orderPage = orderRepository.findByUserId(userId, pageRequest);
                }
            }

            List<Map<String, Object>> orderList = new ArrayList<>();
            for (Order order : orderPage.getContent()) {
                Map<String, Object> orderMap = new HashMap<>();
                orderMap.put("id", order.getId());
                orderMap.put("orderNo", order.getOrderNo());
                orderMap.put("dailyPrice", order.getDailyPrice());
                orderMap.put("rentalDays", order.getRentalDays());
                orderMap.put("totalAmount", order.getTotalAmount());
                orderMap.put("status", order.getStatus());
                orderMap.put("startTime", order.getStartTime());
                orderMap.put("endTime", order.getEndTime());
                orderMap.put("createdAt", order.getCreatedAt());

                Account account = accountRepository.findById(order.getAccountId()).orElse(null);
                if (account != null) {
                    Map<String, Object> accountMap = new HashMap<>();
                    accountMap.put("id", account.getId());
                    accountMap.put("title", account.getTitle());
                    accountMap.put("gameLevel", account.getGameLevel());
                    orderMap.put("account", accountMap);
                }

                if (order.getRenterId().equals(userId)) {
                    orderMap.put("type", "rented_in");
                    User owner = userRepository.findById(order.getOwnerId()).orElse(null);
                    if (owner != null) {
                        Map<String, Object> userMap = new HashMap<>();
                        userMap.put("id", owner.getId());
                        userMap.put("username", owner.getUsername());
                        userMap.put("nickname", owner.getNickname());
                        orderMap.put("otherUser", userMap);
                    }
                } else {
                    orderMap.put("type", "rented_out");
                    User renter = userRepository.findById(order.getRenterId()).orElse(null);
                    if (renter != null) {
                        Map<String, Object> userMap = new HashMap<>();
                        userMap.put("id", renter.getId());
                        userMap.put("username", renter.getUsername());
                        userMap.put("nickname", renter.getNickname());
                        orderMap.put("otherUser", userMap);
                    }
                }

                orderList.add(orderMap);
            }

            Map<String, Long> stats = new HashMap<>();
            stats.put("total", orderPage.getTotalElements());
            stats.put("pending", orderRepository.countByUserIdAndStatus(userId, StatusConstants.ORDER_PENDING));
            stats.put("active", orderRepository.countByUserIdAndStatus(userId, StatusConstants.ORDER_ACTIVE));
            stats.put("completed", orderRepository.countByUserIdAndStatus(userId, StatusConstants.ORDER_COMPLETED));
            stats.put("cancelled", orderRepository.countByUserIdAndStatus(userId, StatusConstants.ORDER_CANCELLED));

            response.put("success", true);
            response.put("data", orderList);
            response.put("stats", stats);
            response.put("currentPage", page);
            response.put("totalPages", orderPage.getTotalPages());
            response.put("totalElements", orderPage.getTotalElements());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "获取订单失败：" + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @PostMapping("/alipay-notify")
    public String alipayNotify(HttpServletRequest request) {
        try {
            Map<String, String> params = new HashMap<>();
            Enumeration<String> parameterNames = request.getParameterNames();
            while (parameterNames.hasMoreElements()) {
                String paramName = parameterNames.nextElement();
                params.put(paramName, request.getParameter(paramName));
            }

            if (!alipayService.verifyNotify(params)) {
                return "failure";
            }

            String outTradeNo = params.get("out_trade_no");
            String tradeStatus = params.get("trade_status");

            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {

                if (orderRepository.findByOrderNo(outTradeNo).isPresent()) {
                    return "success";
                }

                PaymentSessionService.PaymentSession session = paymentSessionService.getPaymentSessionByOrderNo(outTradeNo);

                if (session == null || session.getExpiresAt().isBefore(LocalDateTime.now())) {
                    System.err.println("[警告] 收到支付通知，但本地会话已过期: " + outTradeNo);
                    return "failure";
                }

                paymentSessionService.handleSuccessfulPayment(session.getSessionId(), outTradeNo);
            }

            return "success";
        } catch (Exception e) {
            e.printStackTrace();
            return "failure";
        }
    }

    private Long validateTokenAndGetUserId(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) return null;
        String token = authHeader.substring(7);
        if (!token.startsWith("delta_token_")) return null;
        try {
            String[] parts = token.substring(12).split("_");
            return Long.parseLong(parts[0]);
        } catch (Exception e) {
            return null;
        }
    }
}