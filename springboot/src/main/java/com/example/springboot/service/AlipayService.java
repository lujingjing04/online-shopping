package com.example.springboot.service;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.example.springboot.config.AlipayConfig;
import com.example.springboot.entity.Orders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 支付宝支付服务
 */
@Service
public class AlipayService {

    @Autowired
    private AlipayConfig alipayConfig;

    /**
     * 创建支付宝支付订单
     * @param orders 订单信息
     * @return 支付表单HTML
     */
    public String createPayOrder(Orders orders) throws AlipayApiException {
        // 创建AlipayClient
        AlipayClient alipayClient = new DefaultAlipayClient(
                alipayConfig.getServerUrl(),
                alipayConfig.getAppId(),
                alipayConfig.getAppPrivateKey(),
                "json",
                "UTF-8",
                alipayConfig.getAlipayPublicKey(),
                alipayConfig.getSignType()
        );

        // 创建请求对象
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        
        // 设置异步回调地址
        request.setNotifyUrl(alipayConfig.getNotifyUrl());
        // 设置同步回调地址
        request.setReturnUrl(alipayConfig.getReturnUrl());

        // 设置业务参数
        AlipayTradePagePayModel model = new AlipayTradePagePayModel();
        model.setOutTradeNo(orders.getOrderNo()); // 商户订单号
        model.setTotalAmount(String.valueOf(orders.getPrice())); // 订单总金额
        model.setSubject(orders.getName()); // 订单标题
        model.setBody("商品名称：" + orders.getName() + "，数量：" + orders.getNums()); // 订单描述
        model.setProductCode("FAST_INSTANT_TRADE_PAY"); // 产品码，固定值

        request.setBizModel(model);

        // 发起请求
        AlipayTradePagePayResponse response = alipayClient.pageExecute(request);
        
        if (response.isSuccess()) {
            return response.getBody(); // 返回支付表单HTML
        } else {
            throw new AlipayApiException("创建支付订单失败：" + response.getMsg());
        }
    }
}
