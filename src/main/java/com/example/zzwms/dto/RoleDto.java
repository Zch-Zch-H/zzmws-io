package com.example.zzwms.dto;

import lombok.Data;

@Data
public class RoleDto {
    private Long id;
    private String roleName;
    private String roleCode;
    private String description;
    private String permissions;
}
