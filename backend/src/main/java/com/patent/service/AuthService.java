package com.patent.service;

import cn.hutool.crypto.digest.BCrypt;
import com.patent.common.ErrorCode;
import com.patent.dto.LoginDTO;
import com.patent.dto.UserDTO;
import com.patent.entity.User;
import com.patent.exception.BusinessException;
import com.patent.repository.UserRepository;
import com.patent.util.JwtUtil;
import com.patent.util.ValidationUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class AuthService {

    private static final int MAX_USERNAME_LENGTH = 50;
    private static final int MAX_PASSWORD_LENGTH = 100;
    private static final int MAX_REALNAME_LENGTH = 50;
    private static final int MAX_EMAIL_LENGTH = 100;
    private static final int MAX_PHONE_LENGTH = 20;
    private static final int MIN_PASSWORD_LENGTH = 6;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    public Map<String, Object> login(LoginDTO loginDTO) {
        ValidationUtils.hasText(loginDTO.getUsername(), ErrorCode.PARAM_ERROR.getCode(), "用户名不能为空");
        ValidationUtils.hasText(loginDTO.getPassword(), ErrorCode.PARAM_ERROR.getCode(), "密码不能为空");

        User user = userRepository.findByUsername(loginDTO.getUsername())
                .orElseThrow(() -> new BusinessException(ErrorCode.USERNAME_OR_PASSWORD_ERROR));

        if (!user.getEnabled()) {
            throw new BusinessException(ErrorCode.USER_DISABLED);
        }

        if (!BCrypt.checkpw(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.USERNAME_OR_PASSWORD_ERROR);
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", toUserDTO(user));

        log.info("用户登录成功: username={}", user.getUsername());
        return result;
    }

    @Transactional
    public UserDTO register(User user) {
        validateUserForRegister(user);

        if (userRepository.existsByUsername(user.getUsername())) {
            throw new BusinessException(ErrorCode.USERNAME_EXISTS);
        }

        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new BusinessException(ErrorCode.EMAIL_EXISTS);
        }

        user.setPassword(BCrypt.hashpw(user.getPassword()));
        
        if (user.getRole() == null) {
            user.setRole("REVIEWER");
        }

        User savedUser = userRepository.save(user);
        log.info("用户注册成功: username={}", savedUser.getUsername());
        return toUserDTO(savedUser);
    }

    public UserDTO getCurrentUser(String username) {
        ValidationUtils.hasText(username, "用户名不能为空");
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        return toUserDTO(user);
    }

    private void validateUserForRegister(User user) {
        ValidationUtils.hasText(user.getUsername(), "用户名不能为空");
        ValidationUtils.hasText(user.getPassword(), "密码不能为空");
        ValidationUtils.hasText(user.getRealName(), "真实姓名不能为空");
        ValidationUtils.hasText(user.getEmail(), "邮箱不能为空");

        ValidationUtils.maxLength(user.getUsername(), MAX_USERNAME_LENGTH, "用户名");
        ValidationUtils.minLength(user.getPassword(), MIN_PASSWORD_LENGTH, "密码");
        ValidationUtils.maxLength(user.getPassword(), MAX_PASSWORD_LENGTH, "密码");
        ValidationUtils.maxLength(user.getRealName(), MAX_REALNAME_LENGTH, "真实姓名");
        ValidationUtils.maxLength(user.getEmail(), MAX_EMAIL_LENGTH, "邮箱");
        ValidationUtils.maxLength(user.getPhone(), MAX_PHONE_LENGTH, "手机号");

        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        if (user.getEmail() != null && !user.getEmail().matches(emailRegex)) {
            throw new BusinessException(ErrorCode.PARAM_FORMAT_ERROR, "邮箱格式不正确");
        }
    }

    private UserDTO toUserDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRealName(user.getRealName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setRole(user.getRole());
        dto.setEnabled(user.getEnabled());
        dto.setCreateTime(user.getCreateTime());
        dto.setUpdateTime(user.getUpdateTime());
        return dto;
    }
}
