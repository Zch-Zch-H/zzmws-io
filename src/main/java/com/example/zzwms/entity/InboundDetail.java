package com.example.zzwms.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("inbound_detail")
public class InboundDetail {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long inboundId;
    private Long materialId;
    private String barcode;
    private java.math.BigDecimal quantity;
    private String batchNo;
    private LocalDate productionDate;
    private LocalDate expiryDate;
    private Long locationId;
    private String qualityStatus;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
