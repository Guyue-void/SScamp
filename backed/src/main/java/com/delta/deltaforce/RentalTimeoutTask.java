package com.delta.deltaforce;

import com.delta.deltaforce.constant.StatusConstants;
import com.delta.deltaforce.entity.Account;
import com.delta.deltaforce.entity.Order;
import com.delta.deltaforce.repository.AccountRepository;
import com.delta.deltaforce.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class RentalTimeoutTask {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private AccountRepository accountRepository;

    /**
     * 每分钟执行一次，检查数据库中的 end_time
     */
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void processExpiredOrders() {
        LocalDateTime now = LocalDateTime.now();

        // 1. 调用刚才在 Repository 定义的方法，直接从数据库筛选过期订单
        List<Order> expiredOrders = orderRepository.findByStatusAndEndTimeBefore(
                StatusConstants.ORDER_ACTIVE, now);

        if (expiredOrders.isEmpty()) {
            return;
        }

        System.out.println("[租期检查] 发现 " + expiredOrders.size() + " 个账号租期到期，正在收回...");

        for (Order order : expiredOrders) {
            try {
                // 2. 将订单状态改为“已完成”
                order.setStatus(StatusConstants.ORDER_COMPLETED);
                orderRepository.save(order);

                // 3. 根据订单里的 account_id，把对应的账号状态改回“待租出”
                accountRepository.findById(order.getAccountId()).ifPresent(account -> {
                    account.setStatus(StatusConstants.ACCOUNT_AVAILABLE);
                    accountRepository.save(account);
                    System.out.println("[租期检查] 订单: " + order.getOrderNo() + " 已过期，账号ID: " + account.getId() + " 已自动释放");
                });

            } catch (Exception e) {
                System.err.println("[租期检查] 处理订单 " + order.getOrderNo() + " 出错: " + e.getMessage());
            }
        }
    }
}