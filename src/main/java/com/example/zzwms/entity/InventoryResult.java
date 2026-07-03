package com.example.zzwms.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("inventory_result")
public class InventoryResult {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long taskId;
    private Long materialId;
    private String barcode;
    private Long locationId;
    private String batchNo;
    private java.math.BigDecimal systemQuantity;
    private java.math.BigDecimal actualQuantity;
    private java.math.BigDecimal diffQuantity;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
