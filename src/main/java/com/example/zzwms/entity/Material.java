package com.example.zzwms.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("material")
public class Material {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String materialCode;
    private String name;
    private String spec;
    private String unit;
    private String category;
    private String barcode;
    private java.math.BigDecimal safeStockMin;
    private java.math.BigDecimal safeStockMax;
    private Integer batchManaged;
    private Integer shelfLifeDays;
    private Long defaultLocationId;
    private String image;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
