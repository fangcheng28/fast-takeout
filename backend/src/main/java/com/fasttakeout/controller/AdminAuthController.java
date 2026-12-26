package com.fasttakeout.controller;

import com.fasttakeout.common.Result;
import com.fasttakeout.common.UserContext;
import com.fasttakeout.dto.AdminLoginRequest;
import com.fasttakeout.service.AuthService;
import com.fasttakeout.vo.LoginResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "商家管理端 - 认证")
@RestController
@RequestMapping("/api/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AuthService authService;

    @Operation(summary = "管理员账号密码登录")
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody AdminLoginRequest request) {
        return Result.ok(authService.adminLogin(request));
    }

    @Operation(summary = "获取当前登录管理员信息")
    @GetMapping("/me")
    public Result<UserContext.LoginUser> me() {
        return Result.ok(UserContext.get());
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        authService.adminLogout(authHeader);
        return Result.ok();
    }
}
