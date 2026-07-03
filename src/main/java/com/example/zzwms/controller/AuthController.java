package com.example.zzwms.controller;

import com.example.zzwms.dto.LoginDto;
import com.example.zzwms.service.AuthService;
import com.example.zzwms.vo.LoginVo;
import com.example.zzwms.vo.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

@Api(tags = "认证授权")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) { this.authService = authService; }

    @ApiOperation("登录")
    @PostMapping("/login")
    public R<LoginVo> login(@Valid @RequestBody LoginDto dto) {
        return R.ok(authService.login(dto));
    }

    @ApiOperation("登出")
    @PostMapping("/logout")
    public R<Void> logout() {
        // 前端清除token即可，后端可按需集成Redis黑名单
        return R.ok();
    }
}
