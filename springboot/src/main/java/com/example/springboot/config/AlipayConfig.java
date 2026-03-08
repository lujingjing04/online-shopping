package com.example.springboot.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 支付宝配置类
 */
@Data
@Component
@ConfigurationProperties(prefix = "alipay")
public class AlipayConfig {
    
    /**
     * 应用ID
     */
    private String appId;
    
    /**
     * 应用私钥
     */
    private String appPrivateKey;
    
    /**
     * 支付宝公钥
     */
    private String alipayPublicKey;
    
    /**
     * 服务器地址（沙箱环境）
     */
    private String serverUrl;
    
    /**
     * 支付成功同步回调地址
     */
    private String returnUrl;
    
    /**
     * 支付成功异步回调地址
     */
    private String notifyUrl;
    
    /**
     * 签名方式
     */
    private String signType;
}

