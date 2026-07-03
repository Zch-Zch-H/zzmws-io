package com.example.zzwms.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class SupplierDto {
    private Long id;
    @NotBlank(message = "供应商编码不能为空")
    private String supplierCode;
    @NotBlank(message = "供应商名称不能为空")
    private String name;
    private String contact;
    private String phone;
    private String address;
    private Integer status;
}
