package com.example.springboot.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Comment;
import com.example.springboot.entity.Orders;
import com.example.springboot.entity.User;
import com.example.springboot.mapper.CommentMapper;
import com.example.springboot.mapper.GoodsMapper;
import com.example.springboot.mapper.OrdersMapper;
import com.example.springboot.mapper.UserMapper;
import com.example.springboot.mapper.exception.ServiceException;
import com.example.springboot.service.ICommentService;
import com.example.springboot.utils.TokenUtils;

import cn.hutool.core.date.DateUtil;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements ICommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private OrdersMapper ordersMapper;

    @Override
    public IPage<Comment> selectByGoodsId(Integer goodsId, Integer pageNum, Integer pageSize) {
        Page<Comment> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Comment::getGoodsId, goodsId);
        queryWrapper.orderByDesc(Comment::getTime);
        
        Page<Comment> commentPage = commentMapper.selectPage(page, queryWrapper);
        
        // 填充用户信息
        commentPage.getRecords().forEach(comment -> {
            if (comment.getUserId() != null) {
                comment.setUser(userMapper.selectById(comment.getUserId()));
            }
        });
        
        return commentPage;
    }

    @Override
    public Comment selectByOrderId(Integer orderId) {
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Comment::getOrderId, orderId);
        Comment comment = commentMapper.selectOne(queryWrapper);
        
        if (comment != null && comment.getUserId() != null) {
            comment.setUser(userMapper.selectById(comment.getUserId()));
        }
        
        return comment;
    }

    @Override
    public void saveComment(Comment comment) {
        User currentUser = TokenUtils.getCurrentUser();
        if (currentUser == null) {
            throw new ServiceException("请先登录");
        }
        
        // 验证订单是否存在且属于当前用户
        Orders order = ordersMapper.selectById(comment.getOrderId());
        if (order == null) {
            throw new ServiceException("订单不存在");
        }
        if (!order.getUserId().equals(currentUser.getId())) {
            throw new ServiceException("无权评价此订单");
        }
        
        // 检查订单状态（只有已支付或已送达的订单才能评价）
        if (!"已支付".equals(order.getState()) && !"已发货".equals(order.getState()) && !"已送达".equals(order.getState())) {
            throw new ServiceException("只有已支付或已送达的订单才能评价");
        }
        
        // 检查是否已经评价过
        Comment existingComment = this.selectByOrderId(comment.getOrderId());
        if (existingComment != null) {
            throw new ServiceException("该订单已评价，不能重复评价");
        }
        
        // 验证评分范围
        if (comment.getScore() == null || comment.getScore() < 1 || comment.getScore() > 5) {
            throw new ServiceException("评分必须在1-5分之间");
        }
        
        comment.setUserId(currentUser.getId());
        comment.setGoodsId(order.getGoodsId());
        comment.setTime(DateUtil.now());
        
        this.save(comment);
    }

    @Override
    public Double getAverageScore(Integer goodsId) {
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Comment::getGoodsId, goodsId);
        List<Comment> comments = commentMapper.selectList(queryWrapper);
        
        if (comments.isEmpty()) {
            return 0.0;
        }
        
        double totalScore = 0;
        for (Comment comment : comments) {
            totalScore += comment.getScore();
        }
        
        return totalScore / comments.size();
    }
}
