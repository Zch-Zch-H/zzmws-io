package com.example.zzwms.service;

import java.time.LocalDate;
import java.util.List;

public interface ReportService {
    List<?> inventoryLedger(LocalDate startDate, LocalDate endDate, String category, String materialCode);
    List<?> transactionFlow(LocalDate startDate, LocalDate endDate, List<String> types, String materialCode);
    List<?> rdConsumption(LocalDate startDate, LocalDate endDate, String project);
    List<?> sampleUsage(LocalDate startDate, LocalDate endDate, String customerName);
}
