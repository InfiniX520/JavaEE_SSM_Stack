package com.pleps.plepsbackend.controller;

import com.pleps.plepsbackend.common.Result;
import com.pleps.plepsbackend.dto.request.LoginDTO;
import com.pleps.plepsbackend.dto.request.PasswordChangeDTO;
import com.pleps.plepsbackend.dto.request.ProfileUpdateDTO;
import com.pleps.plepsbackend.dto.request.RegisterDTO;
import com.pleps.plepsbackend.dto.response.LoginVO;
import com.pleps.plepsbackend.dto.response.UserVO;
import com.pleps.plepsbackend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 * 处理用户注册、登录、获取用户信息、更新资料、修改密码
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 用户注册
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public Result<UserVO> register(@RequestBody @Valid RegisterDTO dto) {
        UserVO user = userService.register(dto);
        return Result.success(user);
    }

    /**
     * 用户登录
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Valid LoginDTO dto) {
        LoginVO loginVO = userService.login(dto);
        return Result.success(loginVO);
    }

    /**
     * 获取当前用户信息
     * GET /api/auth/info
     */
    @GetMapping("/info")
    public Result<UserVO> getCurrentUser(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        UserVO user = userService.getCurrentUser(userId);
        return Result.success(user);
    }

    /**
     * 更新用户资料
     * PUT /api/auth/profile
     */
    @PutMapping("/profile")
    public Result<UserVO> updateProfile(@RequestBody ProfileUpdateDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        UserVO user = userService.updateProfile(userId, dto);
        return Result.success(user);
    }

    /**
     * 修改密码
     * PUT /api/auth/password
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody @Valid PasswordChangeDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        userService.changePassword(userId, dto);
        return Result.success();
    }
}
