package com.pleps.plepsbackend.service;

import com.pleps.plepsbackend.dto.request.LoginDTO;
import com.pleps.plepsbackend.dto.request.PasswordChangeDTO;
import com.pleps.plepsbackend.dto.request.ProfileUpdateDTO;
import com.pleps.plepsbackend.dto.request.RegisterDTO;
import com.pleps.plepsbackend.dto.response.LoginVO;
import com.pleps.plepsbackend.dto.response.UserVO;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 用户注册
     * @param dto 注册信息
     * @return 用户信息
     */
    UserVO register(RegisterDTO dto);

    /**
     * 用户登录
     * @param dto 登录信息
     * @return 登录响应（含Token）
     */
    LoginVO login(LoginDTO dto);

    /**
     * 获取当前用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    UserVO getCurrentUser(Long userId);

    /**
     * 更新用户资料
     * @param userId 当前用户ID
     * @param dto 更新内容
     * @return 更新后的用户信息
     */
    UserVO updateProfile(Long userId, ProfileUpdateDTO dto);

    /**
     * 修改密码
     * @param userId 当前用户ID
     * @param dto 密码修改内容
     */
    void changePassword(Long userId, PasswordChangeDTO dto);
}
