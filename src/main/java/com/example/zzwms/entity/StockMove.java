package com.example.zzwms.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("stock_move")
public class StockMove {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long materialId;
    private String batchNo;
    private Long sourceLocationId;
    private Long targetLocationId;
    private java.math.BigDecimal quantity;
    private Long operatorId;
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
