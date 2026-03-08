package com.example.springboot.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.Comment;

public interface ICommentService extends IService<Comment> {

    /**
     * 根据商品ID查询评价列表（分页）
     */
    IPage<Comment> selectByGoodsId(Integer goodsId, Integer pageNum, Integer pageSize);

    /**
     * 根据订单ID查询评价
     */
    Comment selectByOrderId(Integer orderId);

    /**
     * 新增评价
     */
    void saveComment(Comment comment);

    /**
     * 根据商品ID查询平均评分
     */
    Double getAverageScore(Integer goodsId);
}
