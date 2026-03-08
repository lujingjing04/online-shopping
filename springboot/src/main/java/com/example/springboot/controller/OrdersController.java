package com.example.springboot.controller;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alipay.api.AlipayApiException;
import com.alipay.api.internal.util.AlipaySignature;
import com.example.springboot.common.AuthAccess;
import com.example.springboot.common.Result;
import com.example.springboot.config.AlipayConfig;
import com.example.springboot.entity.Orders;
import com.example.springboot.service.AlipayService;
import com.example.springboot.service.IOrdersService;

import jakarta.servlet.http.HttpServletRequest;

@CrossOrigin
@RestController
@RequestMapping("/orders")
public class OrdersController {

    @Autowired
    private IOrdersService ordersService;

    @Autowired
    private AlipayService alipayService;

    @Autowired
    private AlipayConfig alipayConfig;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Orders orders){
        ordersService.save(orders);
        return Result.success();
   }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result update(@RequestBody Orders orders){
        ordersService.update(orders);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete")
    public Result delete(@RequestParam Integer id){
        ordersService.remove(id);
        return Result.success();
    }

    /**
     * 查询全部数据
     */
    @GetMapping("/selectAll")
    public Result selectAll(){
        return Result.success(ordersService.selectAll());
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById")
    public Result selectById(@RequestParam Integer id){
        return Result.success(ordersService.selectById(id));
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "") String name,
                             @RequestParam(defaultValue = "") String orderNo,
                             @RequestParam Integer pageNum,
                             @RequestParam Integer pageSize){
        return Result.success(ordersService.selectPage(pageNum,pageSize,name,orderNo));
    }
    /**
     * 支付接口（余额支付，保留原有功能）
     */
    @PostMapping("/pay")
    public Result pay(@RequestBody Orders orders){
        ordersService.pay(orders);
        return Result.success();
    }

    /**
     * 支付宝支付接口
     */
    @PostMapping("/alipay/pay")
    public Result alipayPay(@RequestBody Orders orders) {
        try {
            // 查询订单信息
            Orders dbOrders = ordersService.selectById(orders.getId());
            if (dbOrders == null) {
                return Result.error("订单不存在");
            }
            if ("已支付".equals(dbOrders.getState())) {
                return Result.error("该订单已支付，无需重复操作");
            }
            
            // 创建支付宝支付订单，返回支付表单HTML
            String payForm = alipayService.createPayOrder(dbOrders);
            return Result.success(payForm);
        } catch (AlipayApiException e) {
            return Result.error("创建支付订单失败：" + e.getMessage());
        }
    }

    /**
     * 支付宝同步回调接口（支付成功后跳转）
     */
    @AuthAccess
    @GetMapping("/alipay/return")
    public ResponseEntity<String> alipayReturn(HttpServletRequest request) {
        try {
            // 获取支付宝GET过来反馈信息
            Map<String, String> params = new HashMap<>();
            Map<String, String[]> requestParams = request.getParameterMap();
            for (Iterator<String> iter = requestParams.keySet().iterator(); iter.hasNext();) {
                String name = iter.next();
                String[] values = requestParams.get(name);
                String valueStr = "";
                for (int i = 0; i < values.length; i++) {
                    valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
                }
                params.put(name, valueStr);
            }

            // 验证签名
            boolean signVerified = AlipaySignature.rsaCheckV1(
                    params,
                    alipayConfig.getAlipayPublicKey(),
                    "UTF-8",
                    alipayConfig.getSignType()
            );

            if (signVerified) {
                // 商户订单号
                String outTradeNo = params.get("out_trade_no");
                // 支付宝交易号
                String tradeNo = params.get("trade_no");
                // 付款金额
                String totalAmount = params.get("total_amount");

                // 更新订单状态
                Orders orders = ordersService.selectByOrderNo(outTradeNo);
                if (orders != null && !"已支付".equals(orders.getState())) {
                    orders.setState("已支付");
                    ordersService.update(orders);
                }

                // 返回成功页面（前端可以跳转到订单页面）
                String html = "<!DOCTYPE html><html><head><meta charset='utf-8'><title>支付成功</title></head>" +
                        "<body style='text-align:center;padding:50px;font-family:Arial,sans-serif;'>" +
                        "<h1 style='color:#67C23A;'>支付成功！</h1>" +
                        "<p>订单号：" + outTradeNo + "</p>" +
                        "<p>交易号：" + tradeNo + "</p>" +
                        "<p>支付金额：" + totalAmount + "元</p>" +
                        "<p style='color:#909399;margin-top:30px;'>正在跳转到订单页面...</p>" +
                        "<p style='margin-top:20px;'><a href='http://localhost:8080/front/orders' style='color:#409EFF;text-decoration:none;font-size:16px;'>如果页面没有自动跳转，请点击这里</a></p>" +
                        "<script>" +
                        "(function(){" +
                        "  var targetUrl = 'http://localhost:8080/front/orders';" +
                        "  var countdown = 2;" +
                        "  var timer = setInterval(function(){" +
                        "    countdown--;" +
                        "    if(countdown <= 0){" +
                        "      clearInterval(timer);" +
                        "      try{" +
                        "        if(window.opener && !window.opener.closed){" +
                        "          window.opener.location.href = targetUrl;" +
                        "          window.close();" +
                        "          return;" +
                        "        }" +
                        "      }catch(e){" +
                        "        console.error('跳转失败:', e);" +
                        "      }" +
                        "      try{" +
                        "        if(window.top && window.top !== window){" +
                        "          window.top.location.href = targetUrl;" +
                        "          return;" +
                        "        }" +
                        "      }catch(e){" +
                        "        console.error('跳转失败:', e);" +
                        "      }" +
                        "      window.location.href = targetUrl;" +
                        "    }" +
                        "  }, 1000);" +
                        "})();" +
                        "</script>" +
                        "</body></html>";
                
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(new MediaType(MediaType.TEXT_HTML, StandardCharsets.UTF_8));
                return new ResponseEntity<>(html, headers, HttpStatus.OK);
            } else {
                String html = "<!DOCTYPE html><html><head><meta charset='utf-8'><title>支付失败</title></head>" +
                        "<body><h1>支付验证失败</h1></body></html>";
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(new MediaType(MediaType.TEXT_HTML, StandardCharsets.UTF_8));
                return new ResponseEntity<>(html, headers, HttpStatus.OK);
            }
        } catch (Exception e) {
            String html = "<!DOCTYPE html><html><head><meta charset='utf-8'><title>支付异常</title></head>" +
                    "<body><h1>支付处理异常：" + e.getMessage() + "</h1></body></html>";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(new MediaType(MediaType.TEXT_HTML, StandardCharsets.UTF_8));
            return new ResponseEntity<>(html, headers, HttpStatus.OK);
        }
    }

    /**
     * 支付宝异步回调接口（支付成功后通知）
     */
    @AuthAccess
    @PostMapping("/alipay/notify")
    public String alipayNotify(HttpServletRequest request) {
        try {
            // 获取支付宝POST过来反馈信息
            Map<String, String> params = new HashMap<>();
            Map<String, String[]> requestParams = request.getParameterMap();
            for (Iterator<String> iter = requestParams.keySet().iterator(); iter.hasNext();) {
                String name = iter.next();
                String[] values = requestParams.get(name);
                String valueStr = "";
                for (int i = 0; i < values.length; i++) {
                    valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
                }
                params.put(name, valueStr);
            }

            // 验证签名
            boolean signVerified = AlipaySignature.rsaCheckV1(
                    params,
                    alipayConfig.getAlipayPublicKey(),
                    "UTF-8",
                    alipayConfig.getSignType()
            );

            if (signVerified) {
                // 交易状态
                String tradeStatus = params.get("trade_status");
                
                if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                    // 商户订单号
                    String outTradeNo = params.get("out_trade_no");
                    
                    // 更新订单状态
                    Orders orders = ordersService.selectByOrderNo(outTradeNo);
                    if (orders != null && !"已支付".equals(orders.getState())) {
                        orders.setState("已支付");
                        ordersService.update(orders);
                    }
                }
                
                return "success"; // 返回success表示处理成功
            } else {
                return "fail"; // 签名验证失败
            }
        } catch (Exception e) {
            return "fail"; // 处理异常
        }
    }

    /**
     * 发货接口（管理员操作）
     */
    @PostMapping("/ship")
    public Result ship(@RequestParam Integer orderId,
                       @RequestParam String logisticsNo,
                       @RequestParam String logisticsCompany) {
        ordersService.ship(orderId, logisticsNo, logisticsCompany);
        return Result.success();
    }

    /**
     * 查询物流轨迹
     */
    @GetMapping("/logistics/track")
    public Result getLogisticsTrack(@RequestParam String orderNo) {
        return Result.success(ordersService.getLogisticsTrack(orderNo));
    }
}