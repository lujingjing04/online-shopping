-- 为orders表添加物流相关字段
-- 如果字段已存在，会报错，可以忽略

ALTER TABLE `orders` 
ADD COLUMN `logistics_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '物流单号' AFTER `user_id`,
ADD COLUMN `logistics_company` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '物流公司' AFTER `logistics_no`,
ADD COLUMN `ship_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '发货时间' AFTER `logistics_company`;
