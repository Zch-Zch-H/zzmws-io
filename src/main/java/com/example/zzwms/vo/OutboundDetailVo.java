package com.example.zzwms.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OutboundDetailVo {
    private Long id;
    private Long outboundId;
    private Long materialId;
    private String barcode;
    private BigDecimal quantity;
    private String batchNo;
    private Long locationId;
    private LocalDateTime createTime;

    // joined fields
    private String materialCode;
    private String materialName;
    private String spec;
    private String unit;
    private String locationName;
    private String locationCode;
}