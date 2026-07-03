package com.example.zzwms.service.impl;

import com.example.zzwms.dto.RoleDto;
import com.example.zzwms.entity.Role;
import com.example.zzwms.handler.BusinessException;
import com.example.zzwms.mapper.RoleMapper;
import com.example.zzwms.service.RoleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
public class RoleServiceImpl implements RoleService {

    private final RoleMapper roleMapper;

    public RoleServiceImpl(RoleMapper roleMapper) { this.roleMapper = roleMapper; }

    @Override
    public List<Role> list() {
        List<Role> roles = roleMapper.selectList(null);
        roles.forEach(this::populatePermissionList);
        return roles;
    }

    @Override
    @Transactional
    public void create(RoleDto dto) {
        Role r = new Role(); copyProps(dto, r); roleMapper.insert(r);
    }

    @Override
    @Transactional
    public void update(Long id, RoleDto dto) {
        Role r = roleMapper.selectById(id);
        if (r == null) throw BusinessException.notFound("角色不存在");
        copyProps(dto, r); roleMapper.updateById(r);
    }

    @Override
    @Transactional
    public void delete(Long id) { roleMapper.deleteById(id); }

    @Override
    public Role getById(Long id) {
        Role r = roleMapper.selectById(id);
        if (r != null) populatePermissionList(r);
        return r;
    }

    @Override
    @Transactional
    public void savePermissions(Long roleId, List<String> permissionIds) {
        Role r = roleMapper.selectById(roleId);
        if (r == null) throw BusinessException.notFound("角色不存在");
        String perms = permissionIds != null && !permissionIds.isEmpty()
                ? String.join(",", permissionIds)
                : "";
        r.setPermissions(perms);
        roleMapper.updateById(r);
        log.info("角色权限已更新: roleId={}, permissions={}", roleId, perms);
    }

    private void populatePermissionList(Role r) {
        if (r.getPermissions() != null && !r.getPermissions().isEmpty()) {
            r.setPermissionList(Arrays.asList(r.getPermissions().split(",")));
        } else {
            r.setPermissionList(new ArrayList<>());
        }
    }

    private void copyProps(RoleDto dto, Role r) {
        r.setRoleName(dto.getRoleName());
        r.setRoleCode(dto.getRoleCode());
        r.setDescription(dto.getDescription());
        r.setPermissions(dto.getPermissions());
    }
}