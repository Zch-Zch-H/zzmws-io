package com.example.zzwms.service;

import com.example.zzwms.dto.RoleDto;
import com.example.zzwms.entity.Role;
import java.util.List;

public interface RoleService {
    List<Role> list();
    void create(RoleDto dto);
    void update(Long id, RoleDto dto);
    void delete(Long id);
    Role getById(Long id);
    void savePermissions(Long roleId, List<String> permissionIds);
}