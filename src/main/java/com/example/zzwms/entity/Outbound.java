package com.example.zzwms.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("outbound")
public class Outbound {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String outboundNo;
    private String type;
    private String productionOrderNo;
    private String salesOrderNo;
    private String rdProject;
    private String sampleCustomer;
    private Integer returnable;
    private Long applicantId;
    private Long approverId;
    private LocalDate outboundDate;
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
