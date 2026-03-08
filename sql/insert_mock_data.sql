-- 插入模拟商品和评价数据
-- 注意：执行前请确保已创建相关表（goods, type, orders, comment, user等）

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 1. 先插入一些商品分类（如果还没有，使用INSERT IGNORE避免重复）
INSERT IGNORE INTO `type` (`id`, `name`) VALUES
(1, '电子产品'),
(2, '食品饮料'),
(3, '服装鞋帽'),
(4, '家居用品'),
(5, '图书文具'),
(6, '美妆护肤'),
(7, '运动户外'),
(8, '汽车用品');

-- 2. 插入更多商品数据（假设user_id=1是管理员）
-- 注意：cover字段使用占位符，实际使用时需要替换为真实图片URL
-- 如果商品表已有数据，新插入的商品ID会从现有最大值+1开始
-- 如果商品名称已存在，使用INSERT IGNORE避免重复插入
INSERT INTO `goods` (`name`, `descr`, `content`, `cover`, `price`, `store`, `user_id`, `date`, `type_id`, `state`, `sales`) VALUES
('iPhone 15 Pro Max', '苹果最新旗舰手机，256GB存储', '<p>iPhone 15 Pro Max采用钛金属设计，配备A17 Pro芯片，支持5G网络，拥有出色的拍照和视频功能。</p>', 'http://localhost:9999/file/download/iphone.jpg', 8999.00, 50, 1, '2025-12-01', 1, '上架', 128),
('华为Mate 60 Pro', '华为旗舰手机，支持卫星通信', '<p>华为Mate 60 Pro搭载麒麟9000S芯片，支持卫星通信功能，拥有强大的拍照能力和长续航。</p>', 'http://localhost:9999/file/download/huawei.jpg', 6999.00, 80, 1, '2025-12-02', 1, '上架', 256),
('小米14 Ultra', '小米影像旗舰，徕卡认证', '<p>小米14 Ultra配备徕卡四摄系统，支持120W快充，拥有出色的影像表现。</p>', 'http://localhost:9999/file/download/xiaomi.jpg', 5999.00, 100, 1, '2025-12-03', 1, '上架', 189),
('MacBook Pro 16英寸', '苹果专业笔记本，M3 Pro芯片', '<p>MacBook Pro 16英寸配备M3 Pro芯片，拥有强大的性能和出色的显示效果，适合专业用户。</p>', 'http://localhost:9999/file/download/macbook.jpg', 19999.00, 30, 1, '2025-12-04', 1, '上架', 45),
('iPad Air', '苹果平板电脑，M2芯片', '<p>iPad Air配备M2芯片，支持Apple Pencil，适合学习和创作。</p>', 'http://localhost:9999/file/download/ipad.jpg', 4399.00, 60, 1, '2025-12-05', 1, '上架', 92),
('AirPods Pro 2', '苹果降噪耳机，空间音频', '<p>AirPods Pro 2支持主动降噪和空间音频，拥有出色的音质和续航。</p>', 'http://localhost:9999/file/download/airpods.jpg', 1899.00, 150, 1, '2025-12-06', 1, '上架', 312),
('三只松鼠每日坚果', '混合坚果礼盒装，营养丰富', '<p>三只松鼠每日坚果包含核桃、腰果、巴旦木等多种坚果，营养丰富，适合每日食用。</p>', 'http://localhost:9999/file/download/nuts.jpg', 89.00, 500, 1, '2025-12-07', 2, '上架', 856),
('良品铺子零食大礼包', '多种零食组合，适合聚会', '<p>良品铺子零食大礼包包含多种经典零食，适合聚会、办公室分享。</p>', 'http://localhost:9999/file/download/snacks.jpg', 128.00, 300, 1, '2025-12-08', 2, '上架', 642),
('百草味坚果礼盒', '高端坚果礼盒，送礼佳品', '<p>百草味坚果礼盒精选优质坚果，包装精美，适合送礼。</p>', 'http://localhost:9999/file/download/baicaowei.jpg', 168.00, 200, 1, '2025-12-09', 2, '上架', 423),
('Nike Air Max 270', '耐克运动鞋，舒适透气', '<p>Nike Air Max 270采用Air Max气垫技术，提供出色的缓震和舒适性。</p>', 'http://localhost:9999/file/download/nike.jpg', 899.00, 80, 1, '2025-12-10', 3, '上架', 234),
('Adidas Ultraboost 22', '阿迪达斯跑鞋，能量回弹', '<p>Adidas Ultraboost 22采用Boost中底技术，提供出色的能量回弹和舒适性。</p>', 'http://localhost:9999/file/download/adidas.jpg', 1299.00, 60, 1, '2025-12-11', 3, '上架', 156),
('优衣库基础款T恤', '纯棉T恤，多色可选', '<p>优衣库基础款T恤采用100%纯棉材质，舒适透气，多色可选。</p>', 'http://localhost:9999/file/download/uniqlo.jpg', 79.00, 500, 1, '2025-12-12', 3, '上架', 567),
('无印良品懒人沙发', '舒适懒人沙发，多色可选', '<p>无印良品懒人沙发采用优质填充物，舒适耐用，适合客厅、卧室使用。</p>', 'http://localhost:9999/file/download/muji.jpg', 599.00, 40, 1, '2025-12-13', 4, '上架', 89),
('宜家简约书桌', '北欧风格书桌，简约实用', '<p>宜家简约书桌采用环保材质，设计简约实用，适合学习和办公。</p>', 'http://localhost:9999/file/download/ikea.jpg', 399.00, 50, 1, '2025-12-14', 4, '上架', 123),
('Kindle Paperwhite', '亚马逊电子书阅读器', '<p>Kindle Paperwhite配备6.8英寸高清屏幕，支持防水，拥有出色的阅读体验。</p>', 'http://localhost:9999/file/download/kindle.jpg', 998.00, 70, 1, '2025-12-15', 5, '上架', 178),
('Apple Pencil 2', '苹果触控笔，支持压感', '<p>Apple Pencil 2支持压感和倾斜检测，适合绘画和笔记。</p>', 'http://localhost:9999/file/download/pencil.jpg', 999.00, 100, 1, '2025-12-16', 5, '上架', 267),
('雅诗兰黛小棕瓶', '抗衰老精华，经典产品', '<p>雅诗兰黛小棕瓶是经典抗衰老精华，适合25岁以上女性使用。</p>', 'http://localhost:9999/file/download/estee.jpg', 1080.00, 120, 1, '2025-12-17', 6, '上架', 345),
('兰蔻小黑瓶', '肌底精华，改善肤质', '<p>兰蔻小黑瓶是经典肌底精华，能够改善肤质，适合各种肌肤类型。</p>', 'http://localhost:9999/file/download/lancome.jpg', 1080.00, 100, 1, '2025-12-18', 6, '上架', 289),
('SK-II神仙水', '经典护肤精华，改善肌肤', '<p>SK-II神仙水是经典护肤精华，能够改善肌肤状态，适合各种肌肤类型。</p>', 'http://localhost:9999/file/download/sk2.jpg', 1590.00, 80, 1, '2025-12-19', 6, '上架', 198),
('Nike运动套装', '运动休闲套装，舒适透气', '<p>Nike运动套装采用优质面料，舒适透气，适合运动和日常穿着。</p>', 'http://localhost:9999/file/download/nike-suit.jpg', 599.00, 90, 1, '2025-12-20', 7, '上架', 234),
('Adidas运动背包', '大容量运动背包，多口袋设计', '<p>Adidas运动背包采用防水材质，大容量设计，适合运动和旅行。</p>', 'http://localhost:9999/file/download/adidas-bag.jpg', 299.00, 150, 1, '2025-12-21', 7, '上架', 412),
('汽车脚垫全包围', '专车专用，环保材质', '<p>汽车脚垫采用全包围设计，专车专用，环保材质，易于清洗。</p>', 'http://localhost:9999/file/download/car-mat.jpg', 199.00, 200, 1, '2025-12-22', 8, '上架', 567),
('车载空气净化器', '负离子净化，去除异味', '<p>车载空气净化器采用负离子技术，能够有效去除车内异味和有害物质。</p>', 'http://localhost:9999/file/download/car-air.jpg', 399.00, 60, 1, '2025-12-23', 8, '上架', 189);

-- 3. 为已有订单插入评价数据
-- 方法：使用子查询为已送达的订单自动添加评价
-- 注意：如果订单表中没有已送达的订单，可以先创建一些测试订单，或者使用下面的手动插入方式

-- 自动为已送达/已发货/已支付的订单添加评价（最多50条）
INSERT INTO `comment` (`order_id`, `goods_id`, `user_id`, `score`, `content`, `time`)
SELECT 
    o.id AS order_id,
    o.goods_id,
    o.user_id,
    CASE 
        WHEN (o.id % 10) < 3 THEN 5  -- 30%概率5分
        WHEN (o.id % 10) < 6 THEN 4  -- 30%概率4分
        WHEN (o.id % 10) < 8 THEN 3  -- 20%概率3分
        ELSE 2                        -- 20%概率2分
    END AS score,
    CASE 
        WHEN (o.id % 5) = 0 THEN '非常满意！商品质量很好，物流速度快，包装精美，值得推荐！'
        WHEN (o.id % 5) = 1 THEN '商品不错，性价比很高，使用体验很好，会继续购买。'
        WHEN (o.id % 5) = 2 THEN '整体满意，商品质量可以，就是物流稍微慢了点。'
        WHEN (o.id % 5) = 3 THEN '商品还可以，基本符合预期，价格合理。'
        ELSE '商品一般，有些地方还需要改进，但整体还可以接受。'
    END AS content,
    CASE 
        WHEN o.time IS NOT NULL AND o.time != '' THEN
            CONCAT(DATE_FORMAT(DATE_ADD(STR_TO_DATE(o.time, '%Y-%m-%d %H:%i:%s'), INTERVAL FLOOR((o.id % 3) + 1) DAY), '%Y-%m-%d'), ' ', LPAD(FLOOR(RAND() * 24), 2, '0'), ':', LPAD(FLOOR(RAND() * 60), 2, '0'), ':', LPAD(FLOOR(RAND() * 60), 2, '0'))
        ELSE
            DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s')
    END AS time
FROM `orders` o
WHERE o.state IN ('已送达', '已发货', '已支付')
  AND NOT EXISTS (
      SELECT 1 FROM `comment` c WHERE c.order_id = o.id
  )
LIMIT 50;

-- 如果上面的自动插入没有数据（因为没有符合条件的订单），可以使用以下手动插入方式
-- 注意：需要根据实际的订单ID和商品ID调整，或者先创建一些测试订单
-- 取消下面的注释并调整订单ID和商品ID后执行

/*
-- 手动插入评价数据（需要先确认订单ID）
-- 假设已有订单ID为1-10，对应商品ID为1-10
INSERT INTO `comment` (`order_id`, `goods_id`, `user_id`, `score`, `content`, `time`) VALUES
(1, 1, 2, 5, '非常满意！iPhone 15 Pro Max性能强大，拍照效果很棒，系统流畅，值得推荐！', '2025-12-11 10:30:00'),
(2, 2, 2, 4, '华为Mate 60 Pro整体不错，拍照功能强大，续航也很好。就是价格稍微贵了点。', '2025-12-12 11:30:00'),
(3, 3, 3, 5, '小米14 Ultra性价比很高，徕卡拍照效果确实不错，充电速度也很快，很满意！', '2025-12-13 12:30:00'),
(4, 4, 2, 5, 'MacBook Pro 16英寸非常棒，M3 Pro芯片性能强大，屏幕显示效果出色，适合专业工作。', '2025-12-14 13:30:00'),
(5, 5, 3, 4, 'iPad Air很不错，M2芯片性能足够，配合Apple Pencil使用体验很好。', '2025-12-15 14:30:00'),
(6, 6, 2, 5, 'AirPods Pro 2降噪效果很好，音质也不错，空间音频体验很棒，值得购买！', '2025-12-16 15:30:00'),
(7, 7, 3, 5, '三只松鼠每日坚果很好吃，坚果新鲜，包装精美，营养丰富，会继续购买！', '2025-12-17 16:30:00'),
(8, 8, 2, 4, '良品铺子零食大礼包种类丰富，味道不错，适合聚会分享。', '2025-12-18 17:30:00'),
(9, 9, 3, 5, '百草味坚果礼盒包装精美，坚果质量很好，适合送礼，非常满意！', '2025-12-19 18:30:00'),
(10, 10, 2, 4, 'Nike Air Max 270穿着舒适，缓震效果好，就是价格稍微贵了点。', '2025-12-20 19:30:00');
*/

SET FOREIGN_KEY_CHECKS = 1;
