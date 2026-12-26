package com.fasttakeout.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasttakeout.common.BusinessException;
import com.fasttakeout.common.RedisKeys;
import com.fasttakeout.dto.AdminLoginRequest;
import com.fasttakeout.dto.UserLoginRequest;
import com.fasttakeout.entity.SysEmployee;
import com.fasttakeout.entity.User;
import com.fasttakeout.mapper.SysEmployeeMapper;
import com.fasttakeout.mapper.UserMapper;
import com.fasttakeout.util.JwtUtil;
import com.fasttakeout.vo.LoginResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysEmployeeMapper employeeMapper;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final StringRedisTemplate stringRedisTemplate;

    @Value("${app.auth.return-dev-sms-code:true}")
    private boolean returnDevSmsCode;

    public LoginResponse adminLogin(AdminLoginRequest request) {
        SysEmployee employee = employeeMapper.selectOne(
                new LambdaQueryWrapper<SysEmployee>().eq(SysEmployee::getUsername, request.getUsername())
        );
        if (employee == null || !passwordEncoder.matches(request.getPassword(), employee.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (employee.getStatus() == null || employee.getStatus() != 1) {
            throw new BusinessException("该管理员账号已被禁用");
        }

        String token = jwtUtil.createToken(employee.getId(), employee.getRole(), employee.getName());
        stringRedisTemplate.opsForValue().set(
                RedisKeys.ADMIN_TOKEN_PREFIX + token,
                String.valueOf(employee.getId()),
                RedisKeys.LOGIN_TOKEN_TTL
        );

        return LoginResponse.builder()
                .id(employee.getId())
                .name(employee.getName())
                .role(employee.getRole())
                .token(token)
                .build();
    }

    public void adminLogout(String authHeader) {
        String token = extractBearerToken(authHeader);
        if (StringUtils.hasText(token)) {
            stringRedisTemplate.delete(RedisKeys.ADMIN_TOKEN_PREFIX + token);
        }
    }

    public String sendUserSmsCode(String phone) {
        String code = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));
        stringRedisTemplate.opsForValue().set(
                RedisKeys.SMS_CODE_PREFIX + phone,
                code,
                RedisKeys.SMS_CODE_TTL
        );
        log.info("【模拟短信发送】手机号: {}, 验证码: {} (5分钟内有效)", phone, code);
        return returnDevSmsCode ? code : null;
    }

    public LoginResponse userLogin(UserLoginRequest request) {
        String codeKey = RedisKeys.SMS_CODE_PREFIX + request.getPhone();
        String cachedCode = stringRedisTemplate.opsForValue().get(codeKey);
        if (!StringUtils.hasText(cachedCode) || !cachedCode.equals(request.getCode().trim())) {
            throw new BusinessException("验证码错误或已过期");
        }
        // 验证码一次性消费
        stringRedisTemplate.delete(codeKey);

        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getPhone, request.getPhone())
        );
        if (user == null) {
            user = new User();
            user.setPhone(request.getPhone());
            user.setNickname("极速食客_" + request.getPhone().substring(7));
            user.setStatus(1);
            userMapper.insert(user);
        } else if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("该用户账号已被禁用");
        }

        String token = jwtUtil.createToken(user.getId(), "USER", user.getNickname());
        stringRedisTemplate.opsForValue().set(
                RedisKeys.USER_TOKEN_PREFIX + token,
                String.valueOf(user.getId()),
                RedisKeys.LOGIN_TOKEN_TTL
        );

        return LoginResponse.builder()
                .id(user.getId())
                .name(user.getNickname())
                .role("USER")
                .token(token)
                .build();
    }

    public void userLogout(String authHeader) {
        String token = extractBearerToken(authHeader);
        if (StringUtils.hasText(token)) {
            stringRedisTemplate.delete(RedisKeys.USER_TOKEN_PREFIX + token);
        }
    }

    private String extractBearerToken(String authHeader) {
        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7).trim();
        }
        return null;
    }
}
