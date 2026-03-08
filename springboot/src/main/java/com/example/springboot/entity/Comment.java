package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/**
 * 商品评价实体类
 */
@Data
@TableName("comment")
public class Comment {

    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer orderId;  // 订单ID
    private Integer goodsId;  // 商品ID
    private Integer userId;  // 用户ID
    private Integer score;  // 评分（1-5分）
    private String content;  // 评论内容
    private String time;  // 评价时间

    @TableField(exist = false)
    private User user;  // 用户信息

    @TableField(exist = false)
    private Goods goods;  // 商品信息

    @TableField(exist = false)
    private Orders order;  // 订单信息
}
