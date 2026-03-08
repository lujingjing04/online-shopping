package com.example.springboot.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.Collect;
import com.example.springboot.entity.Goods;
import com.example.springboot.entity.Type;
import com.example.springboot.entity.User;
import com.example.springboot.mapper.CollectMapper;
import com.example.springboot.mapper.GoodsMapper;
import com.example.springboot.mapper.TypeMapper;
import com.example.springboot.mapper.UserMapper;
import com.example.springboot.service.IGoodsService;
import com.example.springboot.utils.TokenUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class GoodsServiceImpl implements IGoodsService {

    // 类中添加依赖注入（@Autowired或@Resource）
    @Autowired
    private CollectMapper collectMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private TypeMapper typeMapper;

    @Autowired
    private UserMapper userMapper;


    @Override
    public void save(Goods goods) {
        // 1. 校验当前用户是否存在
        User currentUser = TokenUtils.getCurrentUser();
        if (currentUser == null || currentUser.getId() == null) {
            throw new RuntimeException("未登录或登录状态失效，无法新增商品");
        }
        // 2. 校验商品名称不能为空
        if (!StringUtils.hasText(goods.getName())) {
            throw new RuntimeException("商品名称不能为空");
        }
        // 3. 校验分类ID不能为空且有效
        if (goods.getTypeId() == null) {
            throw new RuntimeException("商品分类ID不能为空");
        }
        Type type = typeMapper.selectById(goods.getTypeId());
        if (type == null) {
            throw new RuntimeException("关联的分类不存在（ID：" + goods.getTypeId() + "）");
        }
        // 4. 设置用户ID并保存
        goods.setUserId(currentUser.getId());
        goodsMapper.insert(goods);
    }

    @Override
    public void update(Goods goods) {
        if (goods.getId() == null) {
            throw new RuntimeException("商品ID不能为空，无法修改");
        }
        Goods oldGoods = goodsMapper.selectById(goods.getId());
        if (oldGoods == null) {
            throw new RuntimeException("该商品不存在，无法修改");
        }
        if (goods.getTypeId() != null) {
            Type type = typeMapper.selectById(goods.getTypeId());
            if (type == null) {
                throw new RuntimeException("关联的分类不存在（ID：" + goods.getTypeId() + "）");
            }
        }
        goodsMapper.updateById(goods);
    }

    @Override
    public void remove(Integer id) {
        if (id == null) {
            throw new RuntimeException("商品ID不能为空，无法删除");
        }
        Goods goods = goodsMapper.selectById(id);
        if (goods == null) {
            throw new RuntimeException("该商品不存在，无需删除");
        }
        goodsMapper.deleteById(id);
    }

    @Override
    public List<Goods> selectAll() {
        List<Goods> goodsList = goodsMapper.selectList(null);
        goodsList.forEach(this::setTypeAndUserName);
        return goodsList;
    }



    @Override
    public IPage<Goods> selectPage(Integer pageNum, Integer pageSize, String name) {
        Page<Goods> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            queryWrapper.like(Goods::getName, name);
        }

        Page<Goods> goodsPage = goodsMapper.selectPage(page, queryWrapper);
        // 重点：这里调用通用方法，加了null判断，不会空指针
        goodsPage.getRecords().forEach(this::setTypeAndUserName);
        return goodsPage;
    }

    /**
     * 核心通用方法：补充分类名/用户名，加全null校验
     * 这是解决空指针的关键！
     */
    private void setTypeAndUserName(Goods goods) {
        // 分类名：null则设为"未知分类"
        if (goods.getTypeId() != null) {
            Type type = typeMapper.selectById(goods.getTypeId());
            goods.setTypeName(type != null ? type.getName() : "未知分类");
        } else {
            goods.setTypeName("未分类");
        }
        // 用户名：null则设为"未知用户"
        if (goods.getUserId() != null) {
            User user = userMapper.selectById(goods.getUserId());
            goods.setUserName(user != null ? user.getName() : "未知用户");
        } else {
            goods.setUserName("匿名用户");
        }
    }
    @Override
    public List<Goods> times() {
        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<Goods>();
        queryWrapper.orderByDesc(Goods::getDate);
        return goodsMapper.selectList(queryWrapper).stream().limit(4).collect(Collectors.toList());
    }

    @Override
    public List<Goods> sales() {
        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<Goods>();
        queryWrapper.orderByDesc(Goods::getSales);
        return goodsMapper.selectList(queryWrapper).stream().limit(4).collect(Collectors.toList());
    }

    @Override
    public IPage<Goods> selectPageType(Integer pageNum, Integer pageSize, String name, Integer typeId) {
        Page<Goods> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StrUtil.isNotBlank(name), Goods::getName, name);
        queryWrapper.eq(typeId != 0, Goods::getTypeId, typeId);

        Page<Goods> goodsPage = goodsMapper.selectPage(page, queryWrapper);
        // 使用通用方法，避免空指针异常
        goodsPage.getRecords().forEach(this::setTypeAndUserName);
        return goodsPage;
    }
    public Goods selectById(Integer id) {
        Goods goods = goodsMapper.selectById(id);

        User user = TokenUtils.getCurrentUser();
        if (Objects.nonNull(user)){
            LambdaQueryWrapper<Collect> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Collect::getUserId, user.getId());
            queryWrapper.eq(Collect::getGoodsId,id);
            Collect one = collectMapper.selectOne(queryWrapper);
            if (Objects.isNull(one)){
                goods.setIsCollect(false);
            } else {
                goods.setIsCollect(true);
            }
        }
        return goods;
    }
    @Override
    public List<JSONObject> echarts() {
        // 1、查询出所有商品
        List<Goods> goods = goodsMapper.selectList(null);
        // 2、遍历商品
        List<JSONObject> list = new ArrayList<>();
        goods.stream().forEach(good -> {
            JSONObject jsonObject = new JSONObject();
            jsonObject.set("name",good.getName());
            jsonObject.set("value",good.getSales());

            list.add(jsonObject);
        });
        // 3、封装数据
        return list;
    }
}