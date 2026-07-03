package com.example.zzwms.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("stock")
public class Stock {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long materialId;
    private String batchNo;
    private Long locationId;
    private java.math.BigDecimal quantity;
    private String status;
    private LocalDate expiryDate;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
