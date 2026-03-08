package com.example.springboot.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Comment;
import com.example.springboot.service.ICommentService;

@CrossOrigin
@RestController
@RequestMapping("/comment")
public class CommentController {

    @Autowired
    private ICommentService commentService;

    /**
     * 新增评价
     */
    @PostMapping("/add")
    public Result add(@RequestBody Comment comment) {
        commentService.saveComment(comment);
        return Result.success();
    }

    /**
     * 根据商品ID查询评价列表（分页）
     */
    @GetMapping("/selectByGoodsId")
    public Result selectByGoodsId(@RequestParam Integer goodsId,
                                  @RequestParam(defaultValue = "1") Integer pageNum,
                                  @RequestParam(defaultValue = "10") Integer pageSize) {
        IPage<Comment> page = commentService.selectByGoodsId(goodsId, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 根据订单ID查询评价
     */
    @GetMapping("/selectByOrderId")
    public Result selectByOrderId(@RequestParam Integer orderId) {
        Comment comment = commentService.selectByOrderId(orderId);
        return Result.success(comment);
    }

    /**
     * 根据商品ID查询平均评分
     */
    @GetMapping("/getAverageScore")
    public Result getAverageScore(@RequestParam Integer goodsId) {
        Double averageScore = commentService.getAverageScore(goodsId);
        return Result.success(averageScore);
    }
}
