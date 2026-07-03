package com.example.zzwms.dto.inventory;

import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
public class StockMoveDto {
    @NotNull(message = "物料ID不能为空")
    private Long materialId;
    private String batchNo;
    @NotNull(message = "源库位不能为空")
    private Long sourceLocationId;
    @NotNull(message = "目标库位不能为空")
    private Long targetLocationId;
    @NotNull(message = "移动数量不能为空")
    private java.math.BigDecimal quantity;
    private String remark;
}
