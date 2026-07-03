package com.example.zzwms.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("inbound")
public class Inbound {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String inboundNo;
    private String type;
    private Long supplierId;
    private String productionOrderNo;
    private String sourceOutboundNo;
    private LocalDate inboundDate;
    private Long operatorId;
    private String status;
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
