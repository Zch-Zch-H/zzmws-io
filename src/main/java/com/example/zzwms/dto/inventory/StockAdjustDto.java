package com.example.zzwms.dto.inventory;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class StockAdjustDto {
    @NotNull(message = "物料ID不能为空")
    private Long materialId;

    private String batchNo;

    private Long locationId;

    @NotBlank(message = "调整类型不能为空")
    private String adjustType;  // PROFIT(盘盈/入库)/LOSS(盘亏/出库)/CORRECTION(纠正)

    @NotNull(message = "调整数量不能为空")
    private BigDecimal quantity;

    private String reason;

    private String remark;
}