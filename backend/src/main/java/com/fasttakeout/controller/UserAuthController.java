package com.fasttakeout.controller;

import com.fasttakeout.common.Result;
import com.fasttakeout.common.UserContext;
import com.fasttakeout.dto.UserLoginRequest;
import com.fasttakeout.dto.UserSendCodeRequest;
import com.fasttakeout.service.AuthService;
import com.fasttakeout.vo.LoginResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "用户 H5 端 - 认证")
@RestController
@RequestMapping("/api/user/auth")
@RequiredArgsConstructor
public class UserAuthController {

    private final AuthService authService;

    @Operation(summary = "发送模拟短信验证码（存入 Redis 5 分钟）")
    @PostMapping("/send-code")
    public Result<Map<String, String>> sendCode(@Valid @RequestBody UserSendCodeRequest request) {
        String devCode = authService.sendUserSmsCode(request.getPhone());
        if (devCode != null) {
            return Result.ok(Map.of("devCode", devCode, "tip", "开发模式已直接返回验证码，正式环境请查短信"));
        }
        return Result.ok(Map.of("tip", "验证码已发送，5分钟内有效"));
    }

    @Operation(summary = "手机号验证码登录（新用户自动注册）")
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody UserLoginRequest request) {
        return Result.ok(authService.userLogin(request));
    }

    @Operation(summary = "获取当前登录用户信息")
    @GetMapping("/me")
    public Result<UserContext.LoginUser> me() {
        return Result.ok(UserContext.get());
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        authService.userLogout(authHeader);
        return Result.ok();
    }
}
