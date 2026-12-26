package com.fasttakeout.common;

import java.time.Duration;

/**
 * 统一管理全项目 Redis Key 前缀与默认过期时间
 */
public final class RedisKeys {

    private RedisKeys() {
    }

    // 登录与验证码
    public static final String SMS_CODE_PREFIX = "takeout:auth:sms:";
    public static final Duration SMS_CODE_TTL = Duration.ofMinutes(5);

    public static final String ADMIN_TOKEN_PREFIX = "takeout:auth:token:admin:";
    public static final String USER_TOKEN_PREFIX = "takeout:auth:token:user:";
    public static final Duration LOGIN_TOKEN_TTL = Duration.ofHours(24);

    // 预留：Day 2 缓存 / Day 3 购物车 / Day 4 秒杀 / Day 6 GEO & 排行榜
    public static final String CACHE_SHOP_PREFIX = "takeout:cache:shop:";
    public static final String CACHE_DISH_LIST_PREFIX = "takeout:cache:dish:shop:";
    public static final String CART_PREFIX = "takeout:cart:user:";
    public static final String SECKILL_STOCK_PREFIX = "takeout:seckill:stock:";
    public static final String SECKILL_ORDER_PREFIX = "takeout:seckill:order:";
    public static final String SHOP_GEO_KEY = "takeout:shop:geo";
    public static final String DISH_RANK_KEY = "takeout:rank:dish:sales";
}
