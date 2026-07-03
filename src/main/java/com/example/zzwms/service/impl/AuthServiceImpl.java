package com.example.zzwms.service.impl;

import cn.hutool.json.JSONUtil;
import com.example.zzwms.dto.LoginDto;
import com.example.zzwms.entity.Role;
import com.example.zzwms.entity.User;
import com.example.zzwms.handler.BusinessException;
import com.example.zzwms.mapper.RoleMapper;
import com.example.zzwms.mapper.UserMapper;
import com.example.zzwms.service.AuthService;
import com.example.zzwms.utils.JwtTokenProvider;
import com.example.zzwms.vo.LoginVo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthServiceImpl(UserMapper userMapper, RoleMapper roleMapper,
                           PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public LoginVo login(LoginDto dto) {
        User user = userMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                        .eq(User::getUsername, dto.getUsername())
                        .eq(User::getStatus, 1));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw BusinessException.badRequest("用户名或密码错误");
        }

        Role role = roleMapper.selectById(user.getRoleId());
        List<String> permissions = Collections.emptyList();
        String roleCode = "";
        String roleName = "";
        if (role != null) {
            roleCode = role.getRoleCode();
            roleName = role.getRoleName();
            String permsJson = role.getPermissions();
            if (permsJson != null) {
                permissions = JSONUtil.toList(permsJson, String.class);
            }
        }

        String token = jwtTokenProvider.createToken(user.getId(), user.getUsername(), roleCode, permissions);

        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);

        LoginVo vo = new LoginVo();
        vo.setToken(token);
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRoleCode(roleCode);
        vo.setRoleName(roleName);
        vo.setPermissions(permissions);
        return vo;
    }
}
