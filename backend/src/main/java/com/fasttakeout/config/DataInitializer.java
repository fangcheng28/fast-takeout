package com.fasttakeout.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasttakeout.entity.SysEmployee;
import com.fasttakeout.mapper.SysEmployeeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 启动时幂等初始化默认管理员账号（admin / 123456）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final SysEmployeeMapper employeeMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        try {
            SysEmployee existing = employeeMapper.selectOne(
                    new LambdaQueryWrapper<SysEmployee>().eq(SysEmployee::getUsername, "admin")
            );
            if (existing == null) {
                SysEmployee admin = new SysEmployee();
                admin.setUsername("admin");
                admin.setName("系统管理员");
                admin.setPassword(passwordEncoder.encode("123456"));
                admin.setPhone("13800000000");
                admin.setRole("ADMIN");
                admin.setStatus(1);
                employeeMapper.insert(admin);
                log.info("已自动初始化默认管理员账号: admin / 123456");
            }
        } catch (Exception e) {
            log.warn("默认管理员初始化跳过（请确认已执行 deploy/sql/init.sql）: {}", e.getMessage());
        }
    }
}
