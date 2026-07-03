package com.example.zzwms.dto.report;

import lombok.Data;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.List;

@Data
public class TransactionFlowDto {
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;
    private List<String> types;
    private String materialCode;
}
