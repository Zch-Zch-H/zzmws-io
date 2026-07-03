package com.example.zzwms.vo;

import lombok.Data;
import java.util.List;

@Data
public class LoginVo {
    private String token;
    private Long userId;
    private String username;
    private String realName;
    private String roleCode;
    private String roleName;
    private List<String> permissions;
}
