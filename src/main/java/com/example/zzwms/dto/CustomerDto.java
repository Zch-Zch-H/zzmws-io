package com.example.zzwms.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class CustomerDto {
    private Long id;
    @NotBlank(message = "客户编码不能为空")
    private String customerCode;
    @NotBlank(message = "客户名称不能为空")
    private String name;
    private String contact;
    private String phone;
    private String address;
    private Integer status;
}
