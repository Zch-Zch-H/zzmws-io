package com.example.zzwms.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class StockVo {
    private Long id;
    private Long materialId;
    private String batchNo;
    private Long locationId;
    private BigDecimal quantity;
    private String status;
    private LocalDate expiryDate;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 物料关联信息
    private String materialCode;
    private String materialName;
    private String spec;
    private String unit;
    private String category;

    // 库位关联信息
    private String locationName;
    private String locationCode;
    private String area;
}
