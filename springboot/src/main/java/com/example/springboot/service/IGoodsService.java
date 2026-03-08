package com.example.springboot.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.springboot.entity.Goods;

import cn.hutool.json.JSONObject;

public interface IGoodsService {

    /**
      * 新增
      */
    void save(Goods goods);

    /**
      * 修改
      */
    void update(Goods goods);

    /**
      * 删除
      */
    void remove(Integer id);

    /**
      * 查询全部数据
      */
    List<Goods> selectAll();

    /**
      * 根据ID查询数据
      */
    Goods selectById(Integer id);

    /**
      * 分页查询数据
      */
    IPage<Goods> selectPage(Integer pageNum, Integer pageSize, String name);

    /**
     * 新品上架
     */
    List<Goods> times();

    /**
     * 热销商品
     */
    List<Goods> sales();
    IPage<Goods> selectPageType(Integer pageNum, Integer pageSize, String name, Integer typeId);

    List<JSONObject> echarts();
}
