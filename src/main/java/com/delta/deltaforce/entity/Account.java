package com.delta.deltaforce.entity;

import com.delta.deltaforce.constant.StatusConstants;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "account_info")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    private String title;

    @Column(name = "game_account")
    private String gameAccount;

    @Column(name = "game_password")
    private String gamePassword;

    private BigDecimal price;

    @Column(name = "game_level")
    private Integer gameLevel;

    private String description;

    @Column(name = "image_urls")
    private String imageUrls;

    private String tags;

    @Column(name = "create_time")
    private LocalDateTime createTime = LocalDateTime.now();

    // 修改：使用数据库兼容的中文状态
    @Column(name = "status", length = 20)
    private String status = StatusConstants.ACCOUNT_AVAILABLE;

    // Getter 和 Setter 方法
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getGameAccount() { return gameAccount; }
    public void setGameAccount(String gameAccount) { this.gameAccount = gameAccount; }

    public String getGamePassword() { return gamePassword; }
    public void setGamePassword(String gamePassword) { this.gamePassword = gamePassword; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getGameLevel() { return gameLevel; }
    public void setGameLevel(Integer gameLevel) { this.gameLevel = gameLevel; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrls() { return imageUrls; }
    public void setImageUrls(String imageUrls) { this.imageUrls = imageUrls; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}