package com.example.zzwms.dto.inbound;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class InboundCreateDto {
    @NotBlank(message = "入库类型不能为空")
    private String type;
    private Long supplierId;
    private String productionOrderNo;
    private String sourceOutboundNo;
    @NotNull(message = "入库日期不能为空")
    private LocalDate inboundDate;
    private String remark;
    @NotEmpty(message = "入库明细不能为空")
    private List<InboundDetailDto> details;

    @Data
    public static class InboundDetailDto {
        @NotNull(message = "物料ID不能为空")
        private Long materialId;
        private String barcode;
        @NotNull(message = "数量不能为空")
        private BigDecimal quantity;
        private String batchNo;
        private LocalDate productionDate;
        private LocalDate expiryDate;
        private Long locationId;
        private String qualityStatus;
    }
}
