package com.delta.deltaforce.service;

import com.alipay.easysdk.factory.Factory;
import com.alipay.easysdk.kernel.Config;
import com.alipay.easysdk.payment.page.models.AlipayTradePagePayResponse;
import com.delta.deltaforce.config.AlipayConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;  // ✅ 添加这个导入

@Service
public class AlipayService {

    @Autowired
    private AlipayConfig alipayConfig;

    @PostConstruct
    public void init() {
        try {
            Config config = new Config();
            config.protocol = "https";
            config.gatewayHost = extractHostFromUrl(alipayConfig.getGatewayUrl());
            config.signType = "RSA2";
            config.appId = alipayConfig.getAppId();
            config.merchantPrivateKey = alipayConfig.getPrivateKey();
            config.alipayPublicKey = alipayConfig.getAlipayPublicKey();
            config.notifyUrl = alipayConfig.getNotifyUrl();

            // ❌ 注意：支付宝EasySDK 2.x的Config类没有returnUrl字段
            // 不要设置 config.returnUrl

            System.out.println("[AlipayService] SDK 初始化配置:");
            System.out.println("  - gatewayHost: " + config.gatewayHost);
            System.out.println("  - notifyUrl: " + config.notifyUrl);
            System.out.println("  - appId: " + config.appId);
            System.out.println("  - returnUrl: " + alipayConfig.getReturnUrl() + " (不在Config中配置)");

            Factory.setOptions(config);
            System.out.println("[AlipayService] 支付宝 SDK 初始化成功。");

        } catch (Exception e) {
            System.err.println("[AlipayService] 支付宝 SDK 初始化失败!");
            e.printStackTrace();
            throw new RuntimeException("支付宝 SDK 初始化失败", e);
        }
    }

    private String extractHostFromUrl(String url) throws URISyntaxException {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("网关 URL 不能为空");
        }
        URI uri = new URI(url);
        return uri.getHost();
    }

    /**
     * 创建支付宝支付页面
     */
    public String createPayPage(String orderNo, BigDecimal amount, String subject, String body,
                                String sessionId) {
        try {
            System.out.println("[AlipayService] 创建支付页面，订单号: " + orderNo + ", 金额: " + amount);

            // 获取returnUrl
            String returnUrl = alipayConfig.getReturnUrl();
            System.out.println("[AlipayService] 配置的 returnUrl: " + returnUrl);

            // 如果有sessionId，附加到returnUrl
            if (sessionId != null && !sessionId.isEmpty()) {
                returnUrl += "?sessionId=" + sessionId;
                System.out.println("[AlipayService] 最终 returnUrl: " + returnUrl);
            }

            AlipayTradePagePayResponse response = Factory.Payment.Page()
                    .pay(subject, orderNo, amount.toString(), returnUrl);

            System.out.println("[AlipayService] 支付页面创建成功，订单号: " + orderNo);
            return response.getBody();

        } catch (Exception e) {
            System.err.println("[AlipayService] 创建支付页面失败! 订单号: " + orderNo);
            System.err.println("错误信息: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("调用支付宝支付接口失败: " + e.getMessage(), e);
        }
    }

    /**
     * 生成订单号
     */
    public String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        String random = String.format("%04d", (int)(Math.random() * 10000));
        return "DELTA" + timestamp + random;
    }

    /**
     * 验证支付宝异步通知的签名
     * ✅ 添加这个方法
     */
    public boolean verifyNotify(Map<String, String> params) {
        try {
            System.out.println("[AlipayService] 开始验证支付宝异步通知签名...");
            System.out.println("[AlipayService] 参数数量: " + params.size());

            // 支付宝EasySDK提供了验证签名的方法
            boolean isValid = Factory.Payment.Common().verifyNotify(params);

            if (isValid) {
                System.out.println("[AlipayService] 支付宝异步通知签名验证成功");
            } else {
                System.err.println("[AlipayService] 支付宝异步通知签名验证失败");
            }

            return isValid;

        } catch (Exception e) {
            System.err.println("[AlipayService] 验证签名时发生异常: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}