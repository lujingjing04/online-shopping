package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/**
 * 收货地址实体类
 */
@Data
@TableName("address")
public class Address {

    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer userId;  // 用户ID
    private String name;  // 收货人姓名
    private String phone;  // 收货人电话
    private String province;  // 省份
    private String city;  // 城市
    private String district;  // 区县
    private String detail;  // 详细地址
    private Boolean isDefault;  // 是否默认地址
    private String time;  // 创建时间
}
