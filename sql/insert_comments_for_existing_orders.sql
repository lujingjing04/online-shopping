-- 为现有订单插入评价数据
-- 使用方法：先查询订单ID，然后根据订单ID插入评价

SET NAMES utf8mb4;

-- 方法1：为所有已送达/已发货/已支付的订单自动添加评价
-- 注意：如果订单时间字段格式不是标准格式，可能需要调整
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
    CONCAT(DATE_FORMAT(NOW(), '%Y-%m-%d'), ' ', LPAD(FLOOR(RAND() * 24), 2, '0'), ':', LPAD(FLOOR(RAND() * 60), 2, '0'), ':', LPAD(FLOOR(RAND() * 60), 2, '0')) AS time
FROM `orders` o
WHERE o.state IN ('已送达', '已发货', '已支付')
  AND NOT EXISTS (
      SELECT 1 FROM `comment` c WHERE c.order_id = o.id
  )
LIMIT 50;  -- 最多插入50条评价

-- 方法2：如果上面的方法不工作，可以先查询订单ID，然后手动插入
-- 查询可评价的订单：
-- SELECT id, goods_id, user_id, name, state FROM orders WHERE state IN ('已送达', '已发货', '已支付') LIMIT 20;

-- 然后根据查询结果手动插入评价（示例）：
/*
INSERT INTO `comment` (`order_id`, `goods_id`, `user_id`, `score`, `content`, `time`) VALUES
-- 将下面的订单ID替换为实际查询到的订单ID
(1, 1, 2, 5, '非常满意！商品质量很好，物流速度快，包装精美，值得推荐！', '2025-12-11 10:30:00'),
(2, 2, 2, 4, '商品不错，性价比很高，使用体验很好，会继续购买。', '2025-12-12 11:30:00'),
(3, 3, 3, 5, '整体满意，商品质量可以，就是物流稍微慢了点。', '2025-12-13 12:30:00');
*/
