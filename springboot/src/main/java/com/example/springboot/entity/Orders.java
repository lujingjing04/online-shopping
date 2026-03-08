package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

@Data
@TableName("orders")
public class Orders {

    @TableId(type= IdType.AUTO)
    private Integer id;
    private String name;
    private String orderNo;
    private Integer goodsId;
    private Double price;
    private Integer nums;
    private String userName;
    private String userPhone;
    private String userAddress;
    private String time;
    private String state;
    private Integer userId;
    
    // 物流相关字段
    private String logisticsNo;  // 物流单号
    private String logisticsCompany;  // 物流公司
    private String shipTime;  // 发货时间

    @TableField(exist = false)
    private Goods goods;

    @TableField(exist = false)
    private User user;
}