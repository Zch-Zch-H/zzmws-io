package com.example.zzwms.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class InboundDetailVo {
    private Long id;
    private Long inboundId;
    private Long materialId;
    private String barcode;
    private BigDecimal quantity;
    private String batchNo;
    private LocalDate productionDate;
    private LocalDate expiryDate;
    private Long locationId;
    private String qualityStatus;
    private LocalDateTime createTime;

    // joined fields
    private String materialCode;
    private String materialName;
    private String spec;
    private String unit;
    private String locationName;
    private String locationCode;
}