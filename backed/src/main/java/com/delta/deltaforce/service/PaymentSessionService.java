package com.delta.deltaforce.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.delta.deltaforce.entity.Account;
import com.delta.deltaforce.entity.Order;
import com.delta.deltaforce.repository.AccountRepository;
import com.delta.deltaforce.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PaymentSessionService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private AccountRepository accountRepository;

    // 存储支付会话的临时存储
    private final Map<String, PaymentSession> paymentSessions = new ConcurrentHashMap<>();

    /**
     * 创建支付会话
     * 修改点：将有效期设置为5分钟
     */
    public PaymentSession createPaymentSession(String orderNo, Long accountId, Long userId,
                                               BigDecimal dailyPrice, Integer rentalDays, BigDecimal totalAmount) {
        String sessionId = UUID.randomUUID().toString();

        PaymentSession session = new PaymentSession();
        session.setSessionId(sessionId);
        session.setOrderNo(orderNo);
        session.setAccountId(accountId);
        session.setUserId(userId);
        session.setDailyPrice(dailyPrice);
        session.setRentalDays(rentalDays);
        session.setTotalAmount(totalAmount);
        session.setCreatedAt(LocalDateTime.now());
        // 设置为 5 分钟超时
        session.setExpiresAt(LocalDateTime.now().plusMinutes(5));

        paymentSessions.put(sessionId, session);
        return session;
    }

    /**
     * 根据会话ID获取支付会话
     */
    public PaymentSession getPaymentSession(String sessionId) {
        return paymentSessions.get(sessionId);
    }

    /**
     * 根据订单号获取支付会话
     */
    public PaymentSession getPaymentSessionByOrderNo(String orderNo) {
        for (PaymentSession session : paymentSessions.values()) {
            if (orderNo.equals(session.getOrderNo())) {
                return session;
            }
        }
        return null;
    }

    /**
     * 移除支付会话
     */
    public void removePaymentSession(String sessionId) {
        paymentSessions.remove(sessionId);
    }

    /**
     * 清理过期会话
     * 修改点：添加 @Scheduled 注解，每分钟执行一次自动清理
     */
    @Scheduled(fixedRate = 60000)
    public void cleanupExpiredSessions() {
        LocalDateTime now = LocalDateTime.now();
        int beforeSize = paymentSessions.size();

        paymentSessions.entrySet().removeIf(entry -> {
            boolean isExpired = entry.getValue().getExpiresAt().isBefore(now);
            if (isExpired) {
                System.out.println("[清理任务] 支付会话超时已移除: " + entry.getValue().getOrderNo());
            }
            return isExpired;
        });

        if (paymentSessions.size() < beforeSize) {
            System.out.println("[清理任务] 完成，当前活跃会话数: " + paymentSessions.size());
        }
    }

    /**
     * 支付成功处理：创建订单并更新账号状态
     */
    @Transactional
    public Order handleSuccessfulPayment(String sessionId, String orderNo) {
        PaymentSession session = getPaymentSession(sessionId);
        if (session == null) {
            session = getPaymentSessionByOrderNo(orderNo);
            if (session == null) {
                throw new RuntimeException("支付超时或会话不存在");
            }
        }

        // 额外的过期检查
        if (session.getExpiresAt().isBefore(LocalDateTime.now())) {
            removePaymentSession(session.getSessionId());
            throw new RuntimeException("支付已超时（超过5分钟限制）");
        }

        try {
            // 1. 创建订单
            Order order = new Order();
            order.setOrderNo(orderNo);
            order.setAccountId(session.getAccountId());
            order.setRenterId(session.getUserId());

            Account account = accountRepository.findById(session.getAccountId())
                    .orElseThrow(() -> new RuntimeException("账号不存在"));
            order.setOwnerId(account.getUserId());

            order.setDailyPrice(session.getDailyPrice());
            order.setRentalDays(session.getRentalDays());
            order.setTotalAmount(session.getTotalAmount());
            order.setStatus("active");
            order.setStartTime(LocalDateTime.now());
            order.setEndTime(LocalDateTime.now().plusDays(session.getRentalDays()));
            order.setCreatedAt(LocalDateTime.now());

            Order savedOrder = orderRepository.save(order);

            // 2. 更新账号状态
            account.setStatus("已租出");
            accountRepository.save(account);

            // 3. 清理会话
            removePaymentSession(session.getSessionId());

            return savedOrder;

        } catch (Exception e) {
            throw new RuntimeException("处理支付成功时失败: " + e.getMessage(), e);
        }
    }

    /**
     * 支付会话类
     */
    public static class PaymentSession {
        private String sessionId;
        private String orderNo;
        private Long accountId;
        private Long userId;
        private BigDecimal dailyPrice;
        private Integer rentalDays;
        private BigDecimal totalAmount;
        private LocalDateTime createdAt;
        private LocalDateTime expiresAt;

        public String getSessionId() { return sessionId; }
        public void setSessionId(String sessionId) { this.sessionId = sessionId; }
        public String getOrderNo() { return orderNo; }
        public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
        public Long getAccountId() { return accountId; }
        public void setAccountId(Long accountId) { this.accountId = accountId; }
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public BigDecimal getDailyPrice() { return dailyPrice; }
        public void setDailyPrice(BigDecimal dailyPrice) { this.dailyPrice = dailyPrice; }
        public Integer getRentalDays() { return rentalDays; }
        public void setRentalDays(Integer rentalDays) { this.rentalDays = rentalDays; }
        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
        public LocalDateTime getExpiresAt() { return expiresAt; }
        public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
    }
}