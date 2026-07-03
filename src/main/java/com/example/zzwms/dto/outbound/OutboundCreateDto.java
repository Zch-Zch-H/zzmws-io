package com.example.zzwms.dto.outbound;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class OutboundCreateDto {
    @NotBlank(message = "出库类型不能为空")
    private String type;
    private String productionOrderNo;
    private String salesOrderNo;
    private String rdProject;
    private String rdPurpose;
    private String sampleCustomer;
    private Integer returnable;
    private Long applicantId;
    @NotNull(message = "出库日期不能为空")
    private LocalDate outboundDate;
    private String remark;
    @NotEmpty(message = "出库明细不能为空")
    private List<OutboundDetailDto> details;

    @Data
    public static class OutboundDetailDto {
        @NotNull(message = "物料ID不能为空")
        private Long materialId;
        private String barcode;
        @NotNull(message = "数量不能为空")
        private BigDecimal quantity;
        private String batchNo;
        private Long locationId;
    }
}
