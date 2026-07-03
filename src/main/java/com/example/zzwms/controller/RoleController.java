package com.example.zzwms.controller;

import com.example.zzwms.dto.PermissionIdsDto;
import com.example.zzwms.dto.RoleDto;
import com.example.zzwms.entity.Role;
import com.example.zzwms.service.RoleService;
import com.example.zzwms.vo.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Api(tags = "角色管理")
@RestController
@RequestMapping("/api/roles")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) { this.roleService = roleService; }

    @ApiOperation("获取所有角色")
    @GetMapping("/list")
    @PreAuthorize("hasRole('admin')")
    public R<List<Role>> list() {
        return R.ok(roleService.list());
    }

    @ApiOperation("查询角色详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public R<Role> getById(@PathVariable Long id) {
        return R.ok(roleService.getById(id));
    }

    @ApiOperation("新增角色")
    @PostMapping
    @PreAuthorize("hasRole('admin')")
    public R<Void> create(@RequestBody RoleDto dto) {
        roleService.create(dto);
        return R.ok();
    }

    @ApiOperation("修改角色")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public R<Void> update(@PathVariable Long id, @RequestBody RoleDto dto) {
        roleService.update(id, dto);
        return R.ok();
    }

    @ApiOperation("删除角色")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public R<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return R.ok();
    }

    @ApiOperation("保存角色权限")
    @PutMapping("/{id}/permissions")
    @PreAuthorize("hasRole('admin')")
    public R<Void> savePermissions(@PathVariable Long id, @RequestBody PermissionIdsDto dto) {
        roleService.savePermissions(id, dto.getPermissionIds());
        return R.ok();
    }
}