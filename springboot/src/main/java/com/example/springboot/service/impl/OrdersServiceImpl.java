package com.example.springboot.service.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.Goods;
import com.example.springboot.entity.LogisticsTrack;
import com.example.springboot.entity.Orders;
import com.example.springboot.entity.User;
import com.example.springboot.mapper.GoodsMapper;
import com.example.springboot.mapper.OrdersMapper;
import com.example.springboot.mapper.UserMapper;
import com.example.springboot.mapper.exception.ServiceException;
import com.example.springboot.service.IOrdersService;
import com.example.springboot.utils.TokenUtils;

import cn.hutool.core.date.DateUtil;

@Service
public class OrdersServiceImpl implements IOrdersService {

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public void save(Orders orders) {
        // 1、判断商品是否存在 + 库存是否充足
        Goods goods = goodsMapper.selectById(orders.getGoodsId());
        if (goods == null) {
            throw new ServiceException("202", "商品不存在");
        }
        if (goods.getStore() < orders.getNums()) {
            throw new ServiceException("201", goods.getName() + "商品库存不足");
        }

        // 2、生成订单号（修复SimpleDateFormat格式错误：sss→ss）
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        orders.setOrderNo(sdf.format(new Date()));
        orders.setTime(DateUtil.now());
        ordersMapper.insert(orders);

        // 3、更新商品库存和销量
        goods.setStore(goods.getStore() - orders.getNums());
        goods.setSales(goods.getSales() + orders.getNums());
        goodsMapper.updateById(goods);
    }

    @Override
    public void update(Orders orders) {
        ordersMapper.updateById(orders);
    }

    @Override
    public void remove(Integer id) {
        ordersMapper.deleteById(id);
    }

    @Override
    public List<Orders> selectAll() {
        return ordersMapper.selectList(null);
    }

    @Override
    public Orders selectById(Integer id) {
        return ordersMapper.selectById(id);
    }

    @Override
    public Orders selectByOrderNo(String orderNo) {
        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Orders::getOrderNo, orderNo);
        return ordersMapper.selectOne(queryWrapper);
    }

    // 合并重复的selectPage方法，保留"区分用户/管理员查询"的逻辑
    @Override
    public IPage<Orders> selectPage(Integer pageNum, Integer pageSize, String name, String orderNo) {
        Page<Orders> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        // 模糊查询商品名称和订单号（空值不查询）
        if (name != null && !name.isEmpty()) {
            queryWrapper.like(Orders::getName, name);
        }
        if (orderNo != null && !orderNo.isEmpty()) {
            queryWrapper.like(Orders::getOrderNo, orderNo);
        }

        // 普通用户只能查自己的订单，管理员查全部
        User currentUser = TokenUtils.getCurrentUser();
        if (currentUser != null && "USER".equals(currentUser.getRole())) {
            queryWrapper.eq(Orders::getUserId, currentUser.getId());
        }

        Page<Orders> ordersPage = ordersMapper.selectPage(page, queryWrapper);
        // 填充商品和用户信息（避免空指针）
        ordersPage.getRecords().forEach(orders -> {
            if (orders.getGoodsId() != null) {
                orders.setGoods(goodsMapper.selectById(orders.getGoodsId()));
            }
            if (orders.getUserId() != null) {
                orders.setUser(userMapper.selectById(orders.getUserId()));
            }
        });
        return ordersPage;
    }

    // 修复pay方法语法+逻辑
    @Override
    public void pay(Orders orders) {
        // 1、校验参数
        if (orders == null || orders.getUserId() == null || orders.getId() == null) {
            throw new ServiceException("203", "订单参数异常");
        }

        // 2、查询用户和订单（避免空指针）
        User user = userMapper.selectById(orders.getUserId());
        if (user == null) {
            throw new ServiceException("204", "用户不存在");
        }
        Orders dbOrders = ordersMapper.selectById(orders.getId());
        if (dbOrders == null) {
            throw new ServiceException("205", "订单不存在");
        }
        // 防止重复支付
        if ("已支付".equals(dbOrders.getState())) {
            throw new ServiceException("206", "该订单已支付，无需重复操作");
        }

        // 3、判断余额是否充足（注意：订单金额应取数据库中的值，而非前端传的）
        double orderPrice = dbOrders.getPrice();
        if (user.getAccount() >= orderPrice) {
            // 4、更新订单状态为已支付
            dbOrders.setState("已支付");
            ordersMapper.updateById(dbOrders);

            // 5、扣减用户余额
            user.setAccount(user.getAccount() - orderPrice);
            userMapper.updateById(user);
        } else {
            throw new ServiceException("201", "余额不足，请充值~");
        }
    }

    /**
     * 发货功能（管理员操作）
     */
    @Override
    public void ship(Integer orderId, String logisticsNo, String logisticsCompany) {
        // 1、查询订单
        Orders orders = ordersMapper.selectById(orderId);
        if (orders == null) {
            throw new ServiceException("207", "订单不存在");
        }
        
        // 2、检查订单状态
        if (!"已支付".equals(orders.getState())) {
            throw new ServiceException("208", "只有已支付的订单才能发货");
        }
        
        // 3、更新订单信息
        orders.setState("已发货");
        orders.setLogisticsNo(logisticsNo);
        orders.setLogisticsCompany(logisticsCompany);
        orders.setShipTime(DateUtil.now());
        ordersMapper.updateById(orders);
    }

    /**
     * 查询物流轨迹（模拟）
     */
    @Override
    public List<LogisticsTrack> getLogisticsTrack(String orderNo) {
        Orders orders = ordersMapper.selectOne(
            new LambdaQueryWrapper<Orders>().eq(Orders::getOrderNo, orderNo)
        );
        
        if (orders == null) {
            throw new ServiceException("207", "订单不存在");
        }
        
        // 如果订单未发货，返回空列表
        if (orders.getLogisticsNo() == null || orders.getLogisticsNo().isEmpty()) {
            return new ArrayList<>();
        }
        
        // 模拟物流轨迹数据
        List<LogisticsTrack> tracks = new ArrayList<>();
        Random random = new Random();
        
        // 解析订单地址，获取省份和城市信息
        String userAddress = orders.getUserAddress() != null ? orders.getUserAddress() : "";
        String province = "";
        String city = "";
        String district = "";
        
        // 尝试从地址中提取省市区信息（格式：省份 城市 区县 详细地址）
        if (!userAddress.isEmpty()) {
            String[] parts = userAddress.split("\\s+");
            if (parts.length >= 1) province = parts[0];
            if (parts.length >= 2) city = parts[1];
            if (parts.length >= 3) district = parts[2];
        }
        
        // 根据省份设置发货地（简化处理，根据省份选择就近的物流中心）
        String shipProvince = "北京";
        String shipCity = "北京";
        double shipLng = 116.4074;  // 北京经度
        double shipLat = 39.9042;   // 北京纬度
        
        // 根据目的地省份选择发货地（如果目的地是南方，可以从上海发货；北方从北京发货）
        if (province.contains("广东") || province.contains("福建") || province.contains("浙江") || 
            province.contains("江苏") || province.contains("上海")) {
            shipProvince = "上海";
            shipCity = "上海";
            shipLng = 121.4737;
            shipLat = 31.2304;
        } else if (province.contains("四川") || province.contains("重庆") || province.contains("云南") ||
                   province.contains("贵州")) {
            shipProvince = "成都";
            shipCity = "成都";
            shipLng = 104.0668;
            shipLat = 30.5728;
        } else if (province.contains("湖北") || province.contains("湖南") || province.contains("江西")) {
            shipProvince = "武汉";
            shipCity = "武汉";
            shipLng = 114.3162;
            shipLat = 30.5810;
        }
        
        // 模拟起点（发货地）
        LogisticsTrack track1 = new LogisticsTrack();
        track1.setTime(orders.getShipTime() != null ? orders.getShipTime() : DateUtil.now());
        track1.setLocation(shipProvince + "市物流中心");
        track1.setStatus("已发货，正在等待揽收");
        track1.setLongitude(shipLng + (random.nextDouble() - 0.5) * 0.1);
        track1.setLatitude(shipLat + (random.nextDouble() - 0.5) * 0.1);
        tracks.add(track1);
        
        // 模拟中转站1 - 根据目的地选择中转站
        LogisticsTrack track2 = new LogisticsTrack();
        try {
            Date track1Date = DateUtil.parse(track1.getTime());
            track2.setTime(DateUtil.formatDateTime(DateUtil.offsetHour(track1Date, 2)));
        } catch (Exception e) {
            track2.setTime(DateUtil.formatDateTime(DateUtil.offsetHour(new Date(), 2)));
        }
        
        // 根据目的地省份选择中转站
        String transferCity = "天津";
        double transferLng = 117.2008;
        double transferLat = 39.0842;
        
        if (!province.isEmpty()) {
            if (province.contains("广东") || province.contains("福建")) {
                transferCity = "广州";
                transferLng = 113.2644;
                transferLat = 23.1291;
            } else if (province.contains("浙江") || province.contains("江苏")) {
                transferCity = "杭州";
                transferLng = 120.1551;
                transferLat = 30.2741;
            } else if (province.contains("四川") || province.contains("重庆")) {
                transferCity = "成都";
                transferLng = 104.0668;
                transferLat = 30.5728;
            } else if (province.contains("湖北") || province.contains("湖南")) {
                transferCity = "武汉";
                transferLng = 114.3162;
                transferLat = 30.5810;
            } else if (province.contains("山东")) {
                transferCity = "济南";
                transferLng = 117.0009;
                transferLat = 36.6758;
            } else if (province.contains("河南")) {
                transferCity = "郑州";
                transferLng = 113.6401;
                transferLat = 34.7566;
            }
        }
        
        track2.setLocation(transferCity + "市物流中转站");
        track2.setStatus("已到达中转站，正在分拣");
        track2.setLongitude(transferLng + (random.nextDouble() - 0.5) * 0.1);
        track2.setLatitude(transferLat + (random.nextDouble() - 0.5) * 0.1);
        tracks.add(track2);
        
        // 模拟中转站2 - 目的地城市物流中心
        LogisticsTrack track3 = new LogisticsTrack();
        try {
            Date track2Date = DateUtil.parse(track2.getTime());
            track3.setTime(DateUtil.formatDateTime(DateUtil.offsetHour(track2Date, 4)));
        } catch (Exception e) {
            track3.setTime(DateUtil.formatDateTime(DateUtil.offsetHour(new Date(), 6)));
        }
        
        // 根据实际地址设置目的地坐标（使用常见城市的坐标）
        double destLng = 116.4074;  // 默认北京
        double destLat = 39.9042;
        String destCityName = "目的地";
        
        if (!city.isEmpty()) {
            destCityName = city;
            // 常见城市坐标（简化处理）
            if (city.contains("北京")) {
                destLng = 116.4074; destLat = 39.9042;
            } else if (city.contains("上海")) {
                destLng = 121.4737; destLat = 31.2304;
            } else if (city.contains("广州")) {
                destLng = 113.2644; destLat = 23.1291;
            } else if (city.contains("深圳")) {
                destLng = 114.0579; destLat = 22.5431;
            } else if (city.contains("杭州")) {
                destLng = 120.1551; destLat = 30.2741;
            } else if (city.contains("南京")) {
                destLng = 118.7969; destLat = 32.0603;
            } else if (city.contains("成都")) {
                destLng = 104.0668; destLat = 30.5728;
            } else if (city.contains("武汉")) {
                destLng = 114.3162; destLat = 30.5810;
            } else if (city.contains("西安")) {
                destLng = 108.9398; destLat = 34.3416;
            } else if (city.contains("厦门")) {
                destLng = 118.1108; destLat = 24.4798;
            } else if (city.contains("福州")) {
                destLng = 119.2965; destLat = 26.0745;
            } else {
                // 其他城市使用省份中心坐标
                if (province.contains("广东")) {
                    destLng = 113.2644; destLat = 23.1291;
                } else if (province.contains("福建")) {
                    destLng = 119.2965; destLat = 26.0745;
                } else if (province.contains("浙江")) {
                    destLng = 120.1551; destLat = 30.2741;
                } else if (province.contains("江苏")) {
                    destLng = 118.7969; destLat = 32.0603;
                }
            }
        }
        
        track3.setLocation(destCityName + "物流中心");
        track3.setStatus("已到达目的地城市，正在派送");
        track3.setLongitude(destLng + (random.nextDouble() - 0.5) * 0.2);
        track3.setLatitude(destLat + (random.nextDouble() - 0.5) * 0.2);
        tracks.add(track3);
        
        // 如果订单状态是已发货，添加派送中状态
        if ("已发货".equals(orders.getState())) {
            LogisticsTrack track4 = new LogisticsTrack();
            try {
                Date track3Date = DateUtil.parse(track3.getTime());
                track4.setTime(DateUtil.formatDateTime(DateUtil.offsetHour(track3Date, 2)));
            } catch (Exception e) {
                track4.setTime(DateUtil.formatDateTime(DateUtil.offsetHour(new Date(), 8)));
            }
            track4.setLocation("派送中");
            track4.setStatus("快递员正在派送，请保持电话畅通");
            // 派送中位置在目的地附近
            track4.setLongitude(destLng + (random.nextDouble() - 0.5) * 0.05);
            track4.setLatitude(destLat + (random.nextDouble() - 0.5) * 0.05);
            tracks.add(track4);
        }
        
        return tracks;
    }
}