package com.example.springboot.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.springboot.entity.LogisticsTrack;
import com.example.springboot.entity.Orders;

public interface IOrdersService {

    /**
     * 新增
     */
    void save(Orders orders);

    /**
     * 修改
     */
    void update(Orders orders);

    /**
     * 删除
     */
    void remove(Integer id);

    /**
     * 查询全部数据
     */
    List<Orders> selectAll();

    /**
     * 根据ID查询
     */
    Orders selectById(Integer id);

    /**
     * 根据订单号查询
     */
    Orders selectByOrderNo(String orderNo);

    /**
     * 分页查询
     */
    IPage<Orders> selectPage(Integer pageNum, Integer pageSize, String name, String orderNo);

    /**
     * 支付功能
     */
    void pay(Orders orders);

    /**
     * 发货功能（管理员操作）
     */
    void ship(Integer orderId, String logisticsNo, String logisticsCompany);

    /**
     * 查询物流轨迹（模拟）
     */
    List<LogisticsTrack> getLogisticsTrack(String orderNo);
}