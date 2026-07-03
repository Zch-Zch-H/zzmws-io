package com.example.zzwms.dto.inventory;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class InventoryTaskDto {
    @NotBlank(message = "盘点类型不能为空")
    private String type;
    private String scopeValue;
}
