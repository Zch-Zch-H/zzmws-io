package com.example.zzwms.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

@Data
public class MaterialDto {
    private Long id;
    @NotBlank(message = "物料编码不能为空")
    private String materialCode;
    @NotBlank(message = "物料名称不能为空")
    private String name;
    private String spec;
    private String unit;
    private String category;
    private String barcode;
    private BigDecimal safeStockMin;
    private BigDecimal safeStockMax;
    private Integer batchManaged;
    private Integer shelfLifeDays;
    private Long defaultLocationId;
    private String image;
    private Integer status;
}
