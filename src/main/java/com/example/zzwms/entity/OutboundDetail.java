package com.example.zzwms.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("outbound_detail")
public class OutboundDetail {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long outboundId;
    private Long materialId;
    private String barcode;
    private java.math.BigDecimal quantity;
    private String batchNo;
    private Long locationId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
