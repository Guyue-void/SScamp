package com.delta.deltaforce.repository;

import com.delta.deltaforce.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    // 根据状态查询账号，按创建时间倒序排列
    List<Account> findByStatusOrderByCreateTimeDesc(String status);

    // 根据用户ID查询账号
    List<Account> findByUserIdOrderByCreateTimeDesc(Long userId);
}