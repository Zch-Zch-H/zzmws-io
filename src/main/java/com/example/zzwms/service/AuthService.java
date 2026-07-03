package com.example.zzwms.service;

import com.example.zzwms.dto.LoginDto;
import com.example.zzwms.vo.LoginVo;

public interface AuthService {
    LoginVo login(LoginDto dto);
}
