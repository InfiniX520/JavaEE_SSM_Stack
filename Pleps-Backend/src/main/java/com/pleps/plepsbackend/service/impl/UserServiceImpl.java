package com.pleps.plepsbackend.service.impl;

import com.pleps.plepsbackend.common.BusinessException;
import com.pleps.plepsbackend.dto.request.LoginDTO;
import com.pleps.plepsbackend.dto.request.PasswordChangeDTO;
import com.pleps.plepsbackend.dto.request.ProfileUpdateDTO;
import com.pleps.plepsbackend.dto.request.RegisterDTO;
import com.pleps.plepsbackend.dto.response.LoginVO;
import com.pleps.plepsbackend.dto.response.UserVO;
import com.pleps.plepsbackend.entity.User;
import com.pleps.plepsbackend.repository.UserRepository;
import com.pleps.plepsbackend.security.JwtUtil;
import com.pleps.plepsbackend.service.SettingsService;
import com.pleps.plepsbackend.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final SettingsService settingsService;

    public UserServiceImpl(UserRepository userRepository, 
                          PasswordEncoder passwordEncoder, 
                          JwtUtil jwtUtil,
                          SettingsService settingsService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.settingsService = settingsService;
    }

    @Override
    public UserVO register(RegisterDTO dto) {
        // 检查用户名是否存在
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new BusinessException(BusinessException.ErrorCode.USER_EXISTS);
        }
        // 检查邮箱是否存在
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException(BusinessException.ErrorCode.EMAIL_EXISTS);
        }

        // 创建用户
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));

        user = userRepository.save(user);

        // 初始化用户设置
        settingsService.initSettings(user.getId());

        return toUserVO(user);
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        // 查找用户
        User user = userRepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> new BusinessException(BusinessException.ErrorCode.USER_NOT_FOUND));

        // 验证密码
        if (!passwordEncoder.matches(dto.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(BusinessException.ErrorCode.PASSWORD_ERROR);
        }

        // 生成Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        return new LoginVO(token, toUserVO(user));
    }

    @Override
    public UserVO getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(BusinessException.ErrorCode.USER_NOT_FOUND));
        return toUserVO(user);
    }

    @Override
    public UserVO updateProfile(Long userId, ProfileUpdateDTO dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(BusinessException.ErrorCode.USER_NOT_FOUND));

        // 更新用户名（如果提供了新用户名）
        if (dto.getUsername() != null && !dto.getUsername().trim().isEmpty()) {
            String newUsername = dto.getUsername().trim();
            // 检查用户名是否被其他用户占用
            if (!newUsername.equals(user.getUsername()) &&
                userRepository.existsByUsername(newUsername)) {
                throw new BusinessException(BusinessException.ErrorCode.USER_EXISTS);
            }
            user.setUsername(newUsername);
        }

        // 更新邮箱（如果提供了新邮箱）
        // 注意：数据库 email 字段是 NOT NULL，不能设为空
        if (dto.getEmail() != null && !dto.getEmail().trim().isEmpty()) {
            String newEmail = dto.getEmail().trim();
            // 检查邮箱是否被其他用户占用
            if (!newEmail.equals(user.getEmail()) &&
                userRepository.existsByEmail(newEmail)) {
                throw new BusinessException(BusinessException.ErrorCode.EMAIL_EXISTS);
            }
            user.setEmail(newEmail);
        }

        userRepository.save(user);
        return toUserVO(user);
    }

    @Override
    public void changePassword(Long userId, PasswordChangeDTO dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(BusinessException.ErrorCode.USER_NOT_FOUND));

        // 验证当前密码
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPasswordHash())) {
            throw new BusinessException(BusinessException.ErrorCode.PASSWORD_ERROR);
        }

        // 更新密码
        user.setPasswordHash(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);
    }

    /**
     * User转UserVO
     */
    private UserVO toUserVO(User user) {
        return new UserVO(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getAvatar()
        );
    }
}
