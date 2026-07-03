package com.example.zzwms.dto;

import lombok.Data;

@Data
public class LocationDto {
    private Long id;
    private String locationCode;
    private String name;
    private Long parentId;
    private String area;
    private Integer status;
}
