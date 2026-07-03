package com.example.zzwms.controller;

import com.example.zzwms.dto.UserDto;
import com.example.zzwms.dto.ResetPasswordDto;
import com.example.zzwms.entity.User;
import com.example.zzwms.service.UserService;
import com.example.zzwms.vo.PageResult;
import java.util.List;
import com.example.zzwms.vo.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

@Api(tags = "用户管理")
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) { this.userService = userService; }

    @ApiOperation("分页查询用户")
    @GetMapping("/page")
    @PreAuthorize("hasRole('admin')")
    public R<PageResult<User>> page(@RequestParam(defaultValue = "1") int pageNum,
                                    @RequestParam(defaultValue = "20") int pageSize,
                                    String username) {
        return R.ok(userService.page(pageNum, pageSize, username));
    }

    @ApiOperation("当前用户信息")
    @GetMapping("/current")
    public R<User> currentUser(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return R.ok(userService.getById(userId));
    }

    @ApiOperation("新增用户")
    @PostMapping
    @PreAuthorize("hasRole('admin')")
    public R<Void> create(@Valid @RequestBody UserDto dto) {
        userService.create(dto);
        return R.ok();
    }

    @ApiOperation("修改用户")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody UserDto dto) {
        userService.update(id, dto);
        return R.ok();
    }

    @ApiOperation("删除用户")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public R<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return R.ok();
    }

    @ApiOperation("重置密码")
    @PutMapping("/reset-password")
    @PreAuthorize("hasRole('admin')")
    public R<Void> resetPassword(@Valid @RequestBody ResetPasswordDto dto) {
        userService.resetPassword(dto.getUserId(), dto.getNewPassword());
        return R.ok();
    }

    @ApiOperation("用户详情")
    @GetMapping("/{id}")
    public R<User> getById(@PathVariable Long id) {
        return R.ok(userService.getById(id));
    }

    @ApiOperation("用户下拉列表")
    @GetMapping("/list")
    public R<List<User>> list() {
        return R.ok(userService.list());
    }

}