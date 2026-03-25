package com.delta.deltaforce.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AlipayConfig {

    @Value("${alipay.appId}")
    private String appId;

    @Value("${alipay.privateKey}")
    private String privateKey;

    @Value("${alipay.publicKey}")
    private String alipayPublicKey;

    @Value("${alipay.notifyUrl}")
    private String notifyUrl;

    @Value("${alipay.returnUrl}")
    private String returnUrl;

    @Value("${alipay.gatewayUrl}")
    private String gatewayUrl;

    // Getter 方法
    public String getAppId() { return appId; }
    public String getPrivateKey() { return privateKey; }
    public String getAlipayPublicKey() { return alipayPublicKey; }
    public String getNotifyUrl() { return notifyUrl; }
    public String getReturnUrl() { return returnUrl; }
    public String getGatewayUrl() { return gatewayUrl; }
}