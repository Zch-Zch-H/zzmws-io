package com.example.zzwms.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.zzwms.dto.UserDto;
import com.example.zzwms.entity.User;
import com.example.zzwms.handler.BusinessException;
import com.example.zzwms.mapper.UserMapper;
import com.example.zzwms.service.UserService;
import com.example.zzwms.vo.PageResult;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User getById(Long id) {
        User u = userMapper.selectById(id);
        if (u == null) throw BusinessException.notFound("用户不存在");
        u.setPassword(null);
        return u;
    }

    @Override
    public List<User> list() {
        List<User> users = userMapper.selectList(null);
        users.forEach(u -> u.setPassword(null));
        return users;
    }

    @Override
    public PageResult<User> page(int pageNum, int pageSize, String username) {
        LambdaQueryWrapper<User> w = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(username)) w.like(User::getUsername, username);
        w.orderByDesc(User::getCreateTime);
        // 不返回密码
        w.select(User.class, i -> !"password".equals(i.getColumn()));
        Page<User> p = userMapper.selectPage(new Page<>(pageNum, pageSize), w);
        return PageResult.of(p.getTotal(), pageNum, pageSize, p.getRecords());
    }

    @Override
    @Transactional
    public void create(UserDto dto) {
        User existing = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));
        if (existing != null) throw BusinessException.conflict("用户名已存在");
        User u = new User();
        u.setUsername(dto.getUsername());
        u.setPassword(passwordEncoder.encode(dto.getPassword() != null ? dto.getPassword() : "123456"));
        u.setRealName(dto.getRealName());
        u.setRoleId(dto.getRoleId());
        u.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        userMapper.insert(u);
    }

    @Override
    @Transactional
    public void update(Long id, UserDto dto) {
        User u = userMapper.selectById(id);
        if (u == null) throw BusinessException.notFound("用户不存在");
        if (StrUtil.isNotBlank(dto.getPassword())) {
            u.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        u.setRealName(dto.getRealName());
        u.setRoleId(dto.getRoleId());
        u.setStatus(dto.getStatus());
        userMapper.updateById(u);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        userMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void resetPassword(Long userId, String newPassword) {
        User u = userMapper.selectById(userId);
        if (u == null) throw BusinessException.notFound("用户不存在");
        u.setPassword(passwordEncoder.encode(newPassword != null ? newPassword : "123456"));
        userMapper.updateById(u);
    }
}
