package com.example.zzwms.dto.report;

import lombok.Data;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

@Data
public class SampleUsageDto {
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;
    private String customerName;
}
