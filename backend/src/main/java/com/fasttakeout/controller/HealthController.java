package com.fasttakeout.controller;

import com.fasttakeout.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@Tag(name = "系统健康检查")
@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
public class HealthController {

    private final JdbcTemplate jdbcTemplate;
    private final StringRedisTemplate stringRedisTemplate;

    @Operation(summary = "检查服务、MySQL 与 Redis 连通性")
    @GetMapping
    public Result<Map<String, Object>> health() {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("service", "UP");

        try {
            Integer one = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            status.put("mysql", Integer.valueOf(1).equals(one) ? "UP" : "DOWN");
        } catch (Exception e) {
            status.put("mysql", "DOWN: " + e.getMessage());
        }

        try {
            String pong = stringRedisTemplate.getConnectionFactory().getConnection().ping();
            status.put("redis", "PONG".equalsIgnoreCase(pong) ? "UP" : pong);
        } catch (Exception e) {
            status.put("redis", "DOWN: " + e.getMessage());
        }

        return Result.ok(status);
    }
}
