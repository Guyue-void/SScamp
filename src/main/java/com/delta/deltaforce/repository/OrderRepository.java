package com.delta.deltaforce.repository;

import com.delta.deltaforce.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // 原有方法（保持不变）
    @Query("SELECT o, renter, owner, a FROM Order o " +
            "JOIN FETCH Account a ON o.accountId = a.id " +
            "LEFT JOIN User renter ON o.renterId = renter.id " +
            "LEFT JOIN User owner ON o.ownerId = owner.id " +
            "WHERE (o.renterId = :userId OR o.ownerId = :userId) " +
            "ORDER BY o.createdAt DESC")
    List<Object[]> findOrdersWithFullInfoByUserId(@Param("userId") Long userId);

    List<Order> findByRenterId(Long renterId);
    List<Order> findByStatusAndEndTimeBefore(String status, LocalDateTime now);
    List<Order> findByOwnerId(Long ownerId);
    Optional<Order> findByOrderNo(String orderNo);

    @Query("SELECT o FROM Order o WHERE o.renterId = :userId OR o.ownerId = :userId ORDER BY o.createdAt DESC")
    List<Order> findByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.renterId = :userId OR o.ownerId = :userId")
    Long countByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(o) FROM Order o WHERE (o.renterId = :userId OR o.ownerId = :userId) AND o.status = :status")
    Long countByUserIdAndStatus(@Param("userId") Long userId, @Param("status") String status);

    @Query("SELECT o FROM Order o WHERE (o.renterId = :userId OR o.ownerId = :userId) AND o.status = :status ORDER BY o.createdAt DESC")
    List<Order> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") String status);
    // 在 OrderRepository 中添加
    Optional<Order> findByRenterIdAndStatusAndAccountId(Long renterId, String status, Long accountId);
    // ==================== 新增分页方法 ====================
    Page<Order> findByRenterId(Long renterId, Pageable pageable);
    Page<Order> findByOwnerId(Long ownerId, Pageable pageable);
    Page<Order> findByRenterIdAndStatus(Long renterId, String status, Pageable pageable);
    Page<Order> findByOwnerIdAndStatus(Long ownerId, String status, Pageable pageable);

    // 注意：以下两个方法必须使用 @Query，因为 Order 中没有 userId 字段
    @Query("SELECT o FROM Order o WHERE o.renterId = :userId OR o.ownerId = :userId")
    Page<Order> findByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT o FROM Order o WHERE (o.renterId = :userId OR o.ownerId = :userId) AND o.status = :status")
    Page<Order> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") String status, Pageable pageable);
}