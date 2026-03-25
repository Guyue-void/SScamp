package com.delta.deltaforce.controller;

import com.delta.deltaforce.entity.User;
import com.delta.deltaforce.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@RestController
@RequestMapping("/api/account")
@CrossOrigin(origins = "http://localhost:5175",  //
        allowedHeaders = "*",  // 允许所有请求头
        methods = {RequestMethod.GET, RequestMethod.POST,
                RequestMethod.PUT, RequestMethod.DELETE,
                RequestMethod.OPTIONS},  // 明确包含OPTIONS方法
        allowCredentials = "true")  // 允许携带凭证
public class UserController {

    @Autowired
    private UserRepository userRepository;

    // 密码加密器
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // 获取项目根目录下的 uploads/avatars 文件夹绝对路径
    private final String AVATAR_UPLOAD_DIR = Paths.get(System.getProperty("user.dir"), "uploads", "avatars").toString();

    /**
     * 用户注册接口
     * 对应前端 UserRegister.vue 的注册功能
     * 请求路径：POST /api/account/register
     * 前端数据：{username, password, confirmPassword, phone}
     * 返回格式：{success, message, data: {id, username, phone}}
     */
    @PostMapping("/register")
    @Transactional
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> registerData) {
        Map<String, Object> response = new HashMap<>();

        System.out.println("=== 注册开始 ===");
        System.out.println("接收到的数据: " + registerData);

        try {
            String username = registerData.get("username");
            String password = registerData.get("password");
            String confirmPassword = registerData.get("confirmPassword");
            String phone = registerData.get("phone");
            String nickname = registerData.get("nickname"); // 可选字段

            System.out.println("解析参数: username=" + username + ", phone=" + phone + ", nickname=" + nickname);

            // 1. 参数验证
            if (!StringUtils.hasText(username) || !StringUtils.hasText(password) ||
                    !StringUtils.hasText(confirmPassword) || !StringUtils.hasText(phone)) {
                System.out.println("参数验证失败: 有参数为空");
                response.put("success", false);
                response.put("message", "请填写完整的注册信息");
                return ResponseEntity.badRequest().body(response);
            }

            // 2. 验证密码一致性
            if (!password.equals(confirmPassword)) {
                System.out.println("密码不一致: password=" + password + ", confirmPassword=" + confirmPassword);
                response.put("success", false);
                response.put("message", "两次输入的密码不一致");
                return ResponseEntity.badRequest().body(response);
            }

            // 3. 检查用户名是否已存在
            boolean usernameExists = userRepository.existsByUsername(username);
            System.out.println("用户名检查: " + username + " 是否存在? " + usernameExists);
            if (usernameExists) {
                response.put("success", false);
                response.put("message", "用户名已存在");
                return ResponseEntity.badRequest().body(response);
            }

            // 4. 检查手机号是否已存在
            boolean phoneExists = userRepository.existsByPhone(phone);
            System.out.println("手机号检查: " + phone + " 是否存在? " + phoneExists);
            if (phoneExists) {
                response.put("success", false);
                response.put("message", "手机号已注册");
                return ResponseEntity.badRequest().body(response);
            }

            // 5. 创建用户对象
            User newUser = new User();
            newUser.setUsername(username);

            // 6. 加密密码
            System.out.println("原始密码长度: " + password.length());
            String encodedPassword = passwordEncoder.encode(password);
            System.out.println("加密后密码长度: " + encodedPassword.length());
            System.out.println("加密后密码: " + encodedPassword);
            newUser.setPassword(encodedPassword);

            newUser.setPhone(phone);

            // 设置昵称，如果没有提供则使用用户名
            if (StringUtils.hasText(nickname)) {
                newUser.setNickname(nickname);
            } else {
                newUser.setNickname(username);
            }

            // 设置默认头像
            newUser.setAvatarUrl("/uploads/avatars/default-avatar.png");
            newUser.setEnabled(true);

            System.out.println("准备保存用户: " + newUser);

            // 7. 保存到数据库
            User savedUser = userRepository.save(newUser);
            System.out.println("保存完成，返回的用户ID: " + savedUser.getId());

            // 强制刷新到数据库
            userRepository.flush();
            System.out.println("已刷新到数据库");

            // 8. 验证保存结果
            if (savedUser.getId() == null) {
                System.out.println("保存失败，ID为null");
                throw new RuntimeException("用户保存失败，ID未生成");
            }

            // 9. 返回成功响应
            response.put("success", true);
            response.put("message", "注册成功");

            Map<String, Object> userData = new HashMap<>();
            userData.put("id", savedUser.getId());
            userData.put("username", savedUser.getUsername());
            userData.put("nickname", savedUser.getNickname());
            userData.put("phone", savedUser.getPhone());
            userData.put("avatarUrl", savedUser.getAvatarUrl());
            response.put("data", userData);

            System.out.println("=== 注册成功 ===");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("注册过程发生异常:");
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "注册失败：" + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 用户登录接口
     * 增强：返回更多用户信息，包括个人中心所需字段
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginData) {
        Map<String, Object> response = new HashMap<>();
        String username = loginData.get("username");
        String password = loginData.get("password");

        // 1. 参数验证
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            response.put("success", false);
            response.put("message", "请输入用户名和密码");
            return ResponseEntity.badRequest().body(response);
        }

        // 2. 查找用户
        Optional<User> userOptional = userRepository.findByUsername(username);

        // 3. 用户不存在
        if (userOptional.isEmpty()) {
            response.put("success", false);
            response.put("message", "用户不存在");
            return ResponseEntity.status(401).body(response);
        }

        User user = userOptional.get();

        // 4. 验证密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            response.put("success", false);
            response.put("message", "密码错误");
            return ResponseEntity.status(401).body(response);
        }

        // 5. 登录成功，生成token
        String token = "delta_token_" + user.getId() + "_" + System.currentTimeMillis();

        // 6. 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        // 7. 构建简化响应数据 - 移除邮箱和用户等级
        response.put("success", true);
        response.put("message", "登录成功");

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname() != null ? user.getNickname() : user.getUsername());
        data.put("phone", user.getPhone());
        data.put("avatarUrl", user.getAvatarUrl());
        data.put("createdAt", user.getCreatedAt());
        data.put("lastLoginTime", user.getLastLoginTime());

        // 计算注册天数
        if (user.getCreatedAt() != null) {
            long regDays = ChronoUnit.DAYS.between(user.getCreatedAt().toLocalDate(), LocalDateTime.now().toLocalDate());
            data.put("regDays", regDays);
        }

        response.put("data", data);
        return ResponseEntity.ok(response);
    }

    /**
     * 获取用户详细信息（个人中心使用）
     * 请求路径：GET /api/account/profile
     * 返回格式：包含所有个人信息的完整用户数据
     */
    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getUserProfile(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 验证token并获取用户ID
            Long userId = validateTokenAndGetUserId(authHeader);
            if (userId == null) {
                response.put("success", false);
                response.put("message", "未登录或token无效");
                return ResponseEntity.status(401).body(response);
            }

            // 查询用户信息
            Optional<User> userOptional = userRepository.findById(userId);
            if (userOptional.isEmpty()) {
                response.put("success", false);
                response.put("message", "用户不存在");
                return ResponseEntity.status(404).body(response);
            }

            User user = userOptional.get();

            // 构建简化的用户信息响应
            response.put("success", true);
            response.put("message", "获取成功");

            Map<String, Object> userData = new HashMap<>();
            userData.put("id", user.getId());
            userData.put("username", user.getUsername());
            userData.put("nickname", user.getNickname() != null ? user.getNickname() : user.getUsername());
            userData.put("phone", user.getPhone());
            userData.put("avatarUrl", user.getAvatarUrl());
            userData.put("createdAt", user.getCreatedAt());
            userData.put("updatedAt", user.getUpdatedAt());
            userData.put("lastLoginTime", user.getLastLoginTime());

            // 计算注册天数
            if (user.getCreatedAt() != null) {
                long regDays = ChronoUnit.DAYS.between(user.getCreatedAt().toLocalDate(), LocalDateTime.now().toLocalDate());
                userData.put("regDays", regDays);
            }

            response.put("data", userData);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("获取用户信息失败: " + e.getMessage());
            response.put("success", false);
            response.put("message", "获取用户信息失败");
            return ResponseEntity.status(500).body(response);
        }
    }


    /**
     * 更新用户个人信息
     * 请求路径：PUT /api/account/profile
     * 请求体：{nickname, email, phone} 等可更新字段
     */
    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateUserProfile(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody Map<String, Object> updateData) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 验证token并获取用户ID
            Long userId = validateTokenAndGetUserId(authHeader);
            if (userId == null) {
                response.put("success", false);
                response.put("message", "未登录或token无效");
                return ResponseEntity.status(401).body(response);
            }

            // 查询用户
            Optional<User> userOptional = userRepository.findById(userId);
            if (userOptional.isEmpty()) {
                response.put("success", false);
                response.put("message", "用户不存在");
                return ResponseEntity.status(404).body(response);
            }

            User user = userOptional.get();

            // 只更新昵称字段
            boolean hasUpdate = false;
            if (updateData.containsKey("nickname")) {
                String nickname = (String) updateData.get("nickname");
                if (StringUtils.hasText(nickname)) {
                    user.setNickname(nickname.trim());
                    hasUpdate = true;
                }
            }

            // 如果没有需要更新的字段
            if (!hasUpdate) {
                response.put("success", false);
                response.put("message", "没有提供有效的更新数据");
                return ResponseEntity.badRequest().body(response);
            }

            // 设置更新时间
            user.setUpdatedAt(LocalDateTime.now());

            // 保存到数据库
            userRepository.save(user);

            // 返回成功响应
            response.put("success", true);
            response.put("message", "个人信息更新成功");

            // 返回更新后的用户数据
            Map<String, Object> userData = new HashMap<>();
            userData.put("id", user.getId());
            userData.put("username", user.getUsername());
            userData.put("nickname", user.getNickname());
            userData.put("phone", user.getPhone());
            userData.put("avatarUrl", user.getAvatarUrl());

            response.put("data", userData);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("更新用户信息失败: " + e.getMessage());
            response.put("success", false);
            response.put("message", "更新个人信息失败");
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 上传用户头像
     * 请求路径：POST /api/account/avatar
     * 请求格式：multipart/form-data，字段名：avatar
     */
    @PostMapping("/avatar")
    public ResponseEntity<Map<String, Object>> uploadAvatar(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam("avatar") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 验证token并获取用户ID
            Long userId = validateTokenAndGetUserId(authHeader);
            if (userId == null) {
                response.put("success", false);
                response.put("message", "未登录或token无效");
                return ResponseEntity.status(401).body(response);
            }

            // 验证文件
            if (file.isEmpty()) {
                response.put("success", false);
                response.put("message", "请选择要上传的头像文件");
                return ResponseEntity.badRequest().body(response);
            }

            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null ||
                    (!contentType.equals("image/jpeg") &&
                            !contentType.equals("image/png") &&
                            !contentType.equals("image/gif") &&
                            !contentType.equals("image/webp"))) {
                response.put("success", false);
                response.put("message", "只支持 JPG, PNG, GIF 和 WebP 格式的图片");
                return ResponseEntity.badRequest().body(response);
            }

            // 验证文件大小（最大2MB）
            long fileSize = file.getSize();
            if (fileSize > 2 * 1024 * 1024) {
                response.put("success", false);
                response.put("message", "图片大小不能超过2MB");
                return ResponseEntity.badRequest().body(response);
            }

            // 查询用户
            Optional<User> userOptional = userRepository.findById(userId);
            if (userOptional.isEmpty()) {
                response.put("success", false);
                response.put("message", "用户不存在");
                return ResponseEntity.status(404).body(response);
            }

            User user = userOptional.get();

            // 确保上传目录存在
            File directory = new File(AVATAR_UPLOAD_DIR);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String fileName = "avatar_" + userId + "_" + System.currentTimeMillis() + fileExtension;
            File dest = new File(AVATAR_UPLOAD_DIR + File.separator + fileName);

            // 保存文件
            file.transferTo(dest);

            // 构建访问URL
            String avatarUrl = "/uploads/avatars/" + fileName;

            // 更新用户头像URL
            user.setAvatarUrl(avatarUrl);
            user.setUpdatedAt(LocalDateTime.now());
            userRepository.save(user);

            // 返回成功响应
            response.put("success", true);
            response.put("message", "头像上传成功");

            Map<String, Object> data = new HashMap<>();
            data.put("avatarUrl", avatarUrl);
            data.put("fileName", fileName);
            response.put("data", data);

            return ResponseEntity.ok(response);

        } catch (IOException e) {
            System.err.println("头像文件保存失败: " + e.getMessage());
            response.put("success", false);
            response.put("message", "头像文件保存失败");
            return ResponseEntity.status(500).body(response);
        } catch (Exception e) {
            System.err.println("上传头像失败: " + e.getMessage());
            response.put("success", false);
            response.put("message", "上传头像失败");
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 获取用户信息（兼容旧接口，返回基础信息）
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getUserInfo(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 验证token并获取用户ID
            Long userId = validateTokenAndGetUserId(authHeader);
            if (userId == null) {
                response.put("success", false);
                response.put("message", "未登录或token无效");
                return ResponseEntity.status(401).body(response);
            }

            // 查询用户
            Optional<User> userOptional = userRepository.findById(userId);
            if (userOptional.isEmpty()) {
                response.put("success", false);
                response.put("message", "用户不存在");
                return ResponseEntity.status(404).body(response);
            }

            User user = userOptional.get();

            // 构建响应数据
            response.put("success", true);
            response.put("message", "获取成功");

            Map<String, Object> userData = new HashMap<>();
            userData.put("id", user.getId());
            userData.put("username", user.getUsername());
            userData.put("nickname", user.getNickname() != null ? user.getNickname() : user.getUsername());
            userData.put("phone", user.getPhone());
            userData.put("avatarUrl", user.getAvatarUrl());
            userData.put("createdAt", user.getCreatedAt());
            response.put("data", userData);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取用户信息失败");
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 检查用户名是否可用
     */
    @GetMapping("/check-username")
    public ResponseEntity<Map<String, Object>> checkUsername(@RequestParam String username) {
        Map<String, Object> response = new HashMap<>();

        if (!StringUtils.hasText(username)) {
            response.put("success", false);
            response.put("message", "用户名不能为空");
            return ResponseEntity.badRequest().body(response);
        }

        boolean exists = userRepository.existsByUsername(username);

        response.put("success", true);
        response.put("message", exists ? "用户名已被占用" : "用户名可用");

        Map<String, Object> data = new HashMap<>();
        data.put("available", !exists);
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    /**
     * 检查手机号是否可用
     */
    @GetMapping("/check-phone")
    public ResponseEntity<Map<String, Object>> checkPhone(@RequestParam String phone) {
        Map<String, Object> response = new HashMap<>();

        if (!StringUtils.hasText(phone)) {
            response.put("success", false);
            response.put("message", "手机号不能为空");
            return ResponseEntity.badRequest().body(response);
        }

        if (!phone.matches("^1[3-9]\\d{9}$")) {
            response.put("success", false);
            response.put("message", "手机号格式不正确");
            return ResponseEntity.badRequest().body(response);
        }

        boolean exists = userRepository.existsByPhone(phone);

        response.put("success", true);
        response.put("message", exists ? "手机号已被注册" : "手机号可用");

        Map<String, Object> data = new HashMap<>();
        data.put("available", !exists);
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    /**
     * 工具方法：验证token并提取用户ID
     * 注意：这是一个简化的实现，生产环境应该使用JWT等更安全的方案
     */
    private Long validateTokenAndGetUserId(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }

        String token = authHeader.substring(7); // 去掉"Bearer "前缀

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

    // 以下为测试接口，保持原有功能
    @GetMapping("/test-register-path")
    public String testRegisterPath() {
        return "注册接口路径正确，可以通过 GET 方法访问";
    }

    @GetMapping("/test-password")
    public Map<String, Object> testPassword() {
        Map<String, Object> result = new HashMap<>();

        String rawPassword = "Test123456";
        String encoded = passwordEncoder.encode(rawPassword);
        boolean matches = passwordEncoder.matches(rawPassword, encoded);

        result.put("raw_password", rawPassword);
        result.put("encoded_password", encoded);
        result.put("encoded_length", encoded.length());
        result.put("matches", matches);

        return result;
    }

    @GetMapping("/db-check")
    public Map<String, Object> checkDatabase() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 测试连接
            long count = userRepository.count();
            result.put("connection", "OK");
            result.put("user_count", count);

            // 2. 测试插入
            User test = new User();
            test.setUsername("test_" + System.currentTimeMillis());
            test.setPassword("temp");
            test.setPhone("1380013" + (System.currentTimeMillis() % 10000));
            test.setEnabled(true);

            User saved = userRepository.save(test);
            boolean inserted = saved.getId() != null;
            result.put("insert_test", inserted ? "成功" : "失败");
            result.put("test_id", saved.getId());

            // 3. 立即查询验证
            if (inserted) {
                Optional<User> found = userRepository.findById(saved.getId());
                result.put("query_test", found.isPresent() ? "成功" : "失败");
                // 清理
                userRepository.deleteById(saved.getId());
            }

            result.put("success", true);
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            e.printStackTrace();
        }

        return result;
    }
}