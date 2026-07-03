package com.example.zzwms.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class UserDto {
    private Long id;
    @NotBlank(message = "用户名不能为空")
    private String username;
    private String password;
    private String realName;
    @NotNull(message = "角色不能为空")
    private Long roleId;
    private Integer status;
}
