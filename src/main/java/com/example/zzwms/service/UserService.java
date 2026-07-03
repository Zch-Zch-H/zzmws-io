package com.example.zzwms.service;

import com.example.zzwms.dto.UserDto;
import com.example.zzwms.entity.User;
import com.example.zzwms.vo.PageResult;
import java.util.List;

public interface UserService {
    PageResult<User> page(int pageNum, int pageSize, String username);
    User getById(Long id);
    List<User> list();
    void create(UserDto dto);
    void update(Long id, UserDto dto);
    void delete(Long id);
    void resetPassword(Long userId, String newPassword);
}
