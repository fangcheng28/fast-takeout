-- ============================================================
-- Fast Takeout (极速外卖) 数据库初始化脚本
-- 适用版本：MySQL 8.0+
-- ============================================================

CREATE DATABASE IF NOT EXISTS `fast_takeout`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE `fast_takeout`;

-- 1. 商家/后台管理员表
CREATE TABLE IF NOT EXISTS `sys_employee` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username` VARCHAR(32) NOT NULL COMMENT '登录用户名',
    `name` VARCHAR(32) NOT NULL COMMENT '姓名',
    `password` VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密密码',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `role` VARCHAR(20) NOT NULL DEFAULT 'ADMIN' COMMENT '角色: ADMIN/STAFF',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0禁用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商家管理员表';

-- 2. C端用户表
CREATE TABLE IF NOT EXISTS `t_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
    `nickname` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '昵称',
    `avatar` VARCHAR(255) DEFAULT '' COMMENT '头像',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1正常 0禁用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='C端用户表';

-- 3. 店铺表（含经纬度，支持 Day 6 Redis GEO 附近商家）
CREATE TABLE IF NOT EXISTS `t_shop` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name` VARCHAR(64) NOT NULL COMMENT '店铺名称',
    `category` VARCHAR(32) NOT NULL DEFAULT '中餐' COMMENT '主营品类',
    `address` VARCHAR(255) NOT NULL COMMENT '详细地址',
    `longitude` DECIMAL(10, 6) NOT NULL COMMENT '经度',
    `latitude` DECIMAL(10, 6) NOT NULL COMMENT '纬度',
    `avg_price` DECIMAL(10, 2) NOT NULL DEFAULT 25.00 COMMENT '人均消费',
    `delivery_fee` DECIMAL(10, 2) NOT NULL DEFAULT 3.00 COMMENT '配送费',
    `min_order_amount` DECIMAL(10, 2) NOT NULL DEFAULT 15.00 COMMENT '起送价',
    `score` DECIMAL(2, 1) NOT NULL DEFAULT 4.8 COMMENT '评分',
    `monthly_sales` INT NOT NULL DEFAULT 0 COMMENT '月销量',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '营业状态: 1营业中 0休息中',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺表';

-- 4. 菜品分类表
CREATE TABLE IF NOT EXISTS `t_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `shop_id` BIGINT NOT NULL COMMENT '所属店铺ID',
    `name` VARCHAR(32) NOT NULL COMMENT '分类名称',
    `sort` INT NOT NULL DEFAULT 0 COMMENT '排序',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0禁用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_shop_sort` (`shop_id`, `sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品分类表';

-- 5. 菜品表（含 sales，支持 Day 6 Redis ZSet 销量榜）
CREATE TABLE IF NOT EXISTS `t_dish` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `shop_id` BIGINT NOT NULL COMMENT '所属店铺ID',
    `category_id` BIGINT NOT NULL COMMENT '分类ID',
    `name` VARCHAR(64) NOT NULL COMMENT '菜品名称',
    `price` DECIMAL(10, 2) NOT NULL COMMENT '单价',
    `image` VARCHAR(255) DEFAULT '' COMMENT '图片URL',
    `description` VARCHAR(255) DEFAULT '' COMMENT '描述',
    `sales` INT NOT NULL DEFAULT 0 COMMENT '累计销量',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '售卖状态: 1起售 0停售',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_shop_category` (`shop_id`, `category_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品表';

-- 6. 优惠券/秒杀券表（支持 Day 4/5 优惠券秒杀 + 分布式锁 + Redis Stream）
CREATE TABLE IF NOT EXISTS `t_coupon` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `shop_id` BIGINT DEFAULT NULL COMMENT '店铺ID（NULL表示平台通用神券）',
    `title` VARCHAR(64) NOT NULL COMMENT '优惠券标题',
    `sub_title` VARCHAR(128) DEFAULT '' COMMENT '副标题/使用门槛说明',
    `pay_amount` DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '购买支付金额（0表示免费领）',
    `discount_amount` DECIMAL(10, 2) NOT NULL COMMENT '抵扣金额',
    `min_spend` DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '满减门槛',
    `type` TINYINT NOT NULL DEFAULT 1 COMMENT '类型: 0普通券 1限量秒杀券',
    `stock` INT NOT NULL DEFAULT 0 COMMENT '剩余库存',
    `begin_time` DATETIME NOT NULL COMMENT '秒杀/生效开始时间',
    `end_time` DATETIME NOT NULL COMMENT '秒杀/生效结束时间',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1上架 0下架',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_type_status` (`type`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- 7. 优惠券秒杀/领取订单表（唯一索引兜底一人一单）
CREATE TABLE IF NOT EXISTS `t_coupon_order` (
    `id` BIGINT NOT NULL COMMENT '订单ID（全局唯一ID）',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `coupon_id` BIGINT NOT NULL COMMENT '优惠券ID',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0未使用 1已使用 2已过期',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_coupon` (`user_id`, `coupon_id`),
    KEY `idx_user_status` (`user_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券订单表';

-- 8. 收货地址表
CREATE TABLE IF NOT EXISTS `t_address_book` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `consignee` VARCHAR(32) NOT NULL COMMENT '收货人',
    `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
    `detail` VARCHAR(255) NOT NULL COMMENT '详细地址',
    `label` VARCHAR(16) DEFAULT '家' COMMENT '标签: 家/公司/学校',
    `is_default` TINYINT NOT NULL DEFAULT 0 COMMENT '是否默认: 1是 0否',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';

-- 9. 外卖订单表（支持 Day 3 闭环 + Day 5 延迟队列超时关单）
CREATE TABLE IF NOT EXISTS `t_orders` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_no` VARCHAR(32) NOT NULL COMMENT '业务订单号',
    `user_id` BIGINT NOT NULL COMMENT '下单用户ID',
    `shop_id` BIGINT NOT NULL COMMENT '店铺ID',
    `shop_name` VARCHAR(64) NOT NULL COMMENT '店铺名称快照',
    `coupon_order_id` BIGINT DEFAULT NULL COMMENT '使用的优惠券订单ID',
    `total_amount` DECIMAL(10, 2) NOT NULL COMMENT '菜品总金额',
    `discount_amount` DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '优惠减免金额',
    `pay_amount` DECIMAL(10, 2) NOT NULL COMMENT '实付金额',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1待付款 2待接单 3制作中/已接单 4派送中 5已完成 6已取消',
    `consignee` VARCHAR(32) NOT NULL COMMENT '收货人',
    `phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
    `address` VARCHAR(255) NOT NULL COMMENT '收货地址',
    `remark` VARCHAR(255) DEFAULT '' COMMENT '订单备注',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `cancel_reason` VARCHAR(128) DEFAULT NULL COMMENT '取消原因',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_status` (`user_id`, `status`),
    KEY `idx_shop_status` (`shop_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='外卖订单表';

-- 10. 订单明细表
CREATE TABLE IF NOT EXISTS `t_order_detail` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `dish_id` BIGINT NOT NULL COMMENT '菜品ID',
    `dish_name` VARCHAR(64) NOT NULL COMMENT '菜品名称快照',
    `dish_image` VARCHAR(255) DEFAULT '' COMMENT '菜品图片快照',
    `unit_price` DECIMAL(10, 2) NOT NULL COMMENT '单价快照',
    `quantity` INT NOT NULL COMMENT '数量',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- ============================================================
-- 演示初始数据（幂等插入）
-- 注：默认管理员 admin / 123456 由后端启动时的 DataInitializer 自动安全写入 BCrypt 密码
-- ============================================================

INSERT IGNORE INTO `t_shop` (`id`, `name`, `category`, `address`, `longitude`, `latitude`, `avg_price`, `delivery_fee`, `min_order_amount`, `score`, `monthly_sales`, `status`)
VALUES
(1, '极速川味小馆（中关村店）', '川湘菜', '北京市海淀区中关村大街18号', 116.316833, 39.983424, 32.00, 3.50, 20.00, 4.9, 1280, 1),
(2, '元气轻食沙拉（五道口店）', '轻食简餐', '北京市海淀区成府路28号', 116.337742, 39.992894, 28.00, 2.50, 18.00, 4.8, 860, 1),
(3, '炭火烧烤夜宵铺（知春路店）', '烧烤炸鸡', '北京市海淀区知春路65号', 116.340500, 39.976200, 45.00, 4.00, 30.00, 4.7, 640, 1);

INSERT IGNORE INTO `t_category` (`id`, `shop_id`, `name`, `sort`, `status`)
VALUES
(1, 1, '招牌热菜', 1, 1),
(2, 1, '主食饮品', 2, 1),
(3, 2, '能量沙拉', 1, 1);

INSERT IGNORE INTO `t_dish` (`id`, `shop_id`, `category_id`, `name`, `price`, `image`, `description`, `sales`, `status`)
VALUES
(1, 1, 1, '水煮牛肉（麻辣鲜嫩）', 42.00, '', '精选牛里脊配时令鲜蔬，现泼热油', 320, 1),
(2, 1, 1, '宫保鸡丁', 28.00, '', '经典酸甜微辣，酥脆花生米', 510, 1),
(3, 1, 2, '五常大米饭', 3.00, '', '粒粒分明，香糯可口', 980, 1),
(4, 2, 3, '牛油果鸡胸肉能量碗', 34.00, '', '低脂高蛋白，搭配焙煎芝麻酱', 410, 1);
