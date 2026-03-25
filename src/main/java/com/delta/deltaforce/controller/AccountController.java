package com.delta.deltaforce.controller;

import com.delta.deltaforce.constant.StatusConstants;
import com.delta.deltaforce.entity.Account;
import com.delta.deltaforce.entity.Order;
import com.delta.deltaforce.repository.AccountRepository;
import com.delta.deltaforce.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
// 添加必要的导入
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/accounts")
@CrossOrigin(origins = "*")
public class AccountController {

    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private OrderRepository orderRepository;
    // 获取项目根目录下的 uploads 文件夹绝对路径
    private final String UPLOAD_DIR = Paths.get(System.getProperty("user.dir"), "uploads").toString();

    /**
     * 获取账号列表（首页展示）
     */
    @GetMapping("/list")
    public List<Account> getAccountList() {
        // 只返回状态为 "待租出" 的账号
        return accountRepository.findByStatusOrderByCreateTimeDesc(StatusConstants.ACCOUNT_AVAILABLE);
    }

    /**
     * 获取详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getAccountDetail(@PathVariable Long id,
                                                                @RequestHeader(value = "Authorization", required = false) String authHeader) {

        Map<String, Object> response = new HashMap<>();
        Account account = accountRepository.findById(id).orElse(null);
        if (account == null) {
            response.put("success", false);
            response.put("message", "账号不存在");
            return ResponseEntity.status(404).body(response);
        }

        // 获取当前用户ID
        Long currentUserId = validateTokenAndGetUserId(authHeader);
        boolean canViewSensitive = false;

        if (currentUserId != null) {
            // 查询当前用户是否有该账号的活跃租赁订单（租客）
            Optional<Order> orders = orderRepository.findByRenterIdAndStatusAndAccountId(currentUserId,
                    StatusConstants.ORDER_ACTIVE, id);
            if (!orders.isEmpty()) {
                canViewSensitive = true;
            }
            // 或者发布者本人也可以查看
            if (account.getUserId().equals(currentUserId)) {
                canViewSensitive = true;
            }
        }

        // 构建返回数据
        Map<String, Object> accountData = new HashMap<>();
        accountData.put("id", account.getId());
        accountData.put("userId", account.getUserId());
        accountData.put("title", account.getTitle());
        accountData.put("price", account.getPrice());
        accountData.put("gameLevel", account.getGameLevel());
        accountData.put("description", account.getDescription());
        accountData.put("imageUrls", account.getImageUrls());
        accountData.put("tags", account.getTags());
        accountData.put("status", account.getStatus());
        accountData.put("createTime", account.getCreateTime());

        // 敏感信息：只有有权限的用户才返回
        if (canViewSensitive) {
            accountData.put("gameAccount", account.getGameAccount());
            accountData.put("gamePassword", account.getGamePassword());
        } else {
            accountData.put("gameAccount", null);
            accountData.put("gamePassword", null);
        }

        response.put("success", true);
        response.put("data", accountData);
        return ResponseEntity.ok(response);
    }
    @PutMapping("/{id}/off-shelf")
    public ResponseEntity<Map<String, Object>> offShelfAccount(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        Map<String, Object> response = new HashMap<>();
        try {
            Long userId = validateTokenAndGetUserId(authHeader);
            if (userId == null) {
                response.put("success", false);
                response.put("message", "未登录或token无效");
                return ResponseEntity.status(401).body(response);
            }

            Account account = accountRepository.findById(id).orElse(null);
            if (account == null) {
                response.put("success", false);
                response.put("message", "账号不存在");
                return ResponseEntity.status(404).body(response);
            }

            // 验证是否为发布者
            if (!account.getUserId().equals(userId)) {
                response.put("success", false);
                response.put("message", "无权操作此账号");
                return ResponseEntity.status(403).body(response);
            }

            // 验证当前状态是否允许下架
            if (!StatusConstants.ACCOUNT_AVAILABLE.equals(account.getStatus())) {
                response.put("success", false);
                response.put("message", "只有“待租出”的账号才能下架");
                return ResponseEntity.badRequest().body(response);
            }

            // 更新状态为“下架”
            account.setStatus(StatusConstants.ACCOUNT_UNAVAILABLE);
            accountRepository.save(account);

            response.put("success", true);
            response.put("message", "账号已下架");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "下架失败：" + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    @PostMapping("/publish")
    public ResponseEntity<Map<String, Object>> publishAccount(
            @RequestParam("title") String title,
            @RequestParam("price") Double price,
            @RequestParam("level") Integer level,
            @RequestParam("gameAccount") String gameAccount,
            @RequestParam("gamePassword") String gamePassword,
            @RequestParam("description") String description,
            @RequestParam(value = "tags", required = false) String tags,
            @RequestParam(value = "images", required = false) MultipartFile[] images,
            @RequestHeader(value = "Authorization", required = false) String authHeader) { // 添加认证头

        Map<String, Object> response = new HashMap<>();
        System.out.println("=== 开始发布账号 ===");

        try {
            // 1. 验证token并获取用户ID
            Long userId = validateTokenAndGetUserId(authHeader);
            if (userId == null) {
                response.put("success", false);
                response.put("message", "未登录或token无效");
                return ResponseEntity.status(401).body(response);
            }
            System.out.println("发布者用户ID: " + userId);

            // 2. 确保上传目录存在
            File directory = new File(UPLOAD_DIR);
            if (!directory.exists()) {
                boolean created = directory.mkdirs();
                System.out.println("创建上传目录: " + UPLOAD_DIR + " 结果: " + created);
            }

            // 3. 处理图片上传
            List<String> filePaths = new ArrayList<>();
            if (images != null && images.length > 0) {
                for (MultipartFile file : images) {
                    if (file.isEmpty()) continue;
                    String originalFilename = file.getOriginalFilename();
                    String fileExtension = originalFilename != null && originalFilename.contains(".")
                            ? originalFilename.substring(originalFilename.lastIndexOf("."))
                            : "";
                    String fileName = UUID.randomUUID().toString() + fileExtension;
                    File dest = new File(UPLOAD_DIR + File.separator + fileName);
                    System.out.println("保存图片到: " + dest.getAbsolutePath());
                    file.transferTo(dest);
                    filePaths.add("/uploads/" + fileName);
                }
            } else {
                System.out.println("没有上传图片");
            }

            // 4. 封装对象
            Account account = new Account();
            account.setTitle(title);
            account.setPrice(java.math.BigDecimal.valueOf(price));
            account.setGameLevel(level);
            account.setGameAccount(gameAccount);
            account.setGamePassword(gamePassword);
            account.setDescription(description);
            account.setTags(tags);
            account.setImageUrls(filePaths.isEmpty() ? null : String.join(",", filePaths));
            account.setUserId(userId); // 使用实际登录用户ID
            account.setStatus("待租出"); // 明确设置状态

            System.out.println("创建账号对象: " + account.getTitle() + ", 价格: " + account.getPrice());

            // 5. 保存到数据库
            try {
                Account savedAccount = accountRepository.save(account);
                System.out.println("账号保存成功，账号ID: " + savedAccount.getId());

                response.put("success", true);
                response.put("message", "上架成功！");
                response.put("accountId", savedAccount.getId());

            } catch (Exception e) {
                System.err.println("保存账号失败: " + e.getMessage());
                e.printStackTrace();
                response.put("success", false);
                response.put("message", "保存账号失败: " + e.getMessage());
                return ResponseEntity.status(500).body(response);
            }

            System.out.println("=== 账号发布完成 ===");
            return ResponseEntity.ok(response);

        } catch (IOException e) {
            System.err.println("文件上传失败: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "上传失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        } catch (Exception e) {
            System.err.println("系统错误: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "系统错误: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    /**
     * 工具方法：验证token并提取用户ID
     */
    private Long validateTokenAndGetUserId(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }

        String token = authHeader.substring(7);

        if (!token.startsWith("delta_token_")) {
            return null;
        }

        try {
            // token格式: delta_token_{userId}_{randomString}
            String tokenWithoutPrefix = token.substring("delta_token_".length());
            String[] parts = tokenWithoutPrefix.split("_");

            if (parts.length >= 1) {
                return Long.parseLong(parts[0]);
            }
        } catch (Exception e) {
            System.err.println("Token解析失败: " + e.getMessage());
        }

        return null;
    }
}
