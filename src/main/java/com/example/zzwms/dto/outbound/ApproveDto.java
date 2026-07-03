package com.example.zzwms.dto.outbound;

import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
public class ApproveDto {
    @NotNull(message = "出库单ID不能为空")
    private Long outboundId;
    @NotNull(message = "审批结果不能为空")
    private Boolean approved;
    private String remark;
}
