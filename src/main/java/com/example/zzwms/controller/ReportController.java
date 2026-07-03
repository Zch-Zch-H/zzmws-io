package com.example.zzwms.controller;

import com.example.zzwms.dto.report.RdConsumptionDto;
import com.example.zzwms.dto.report.SampleUsageDto;
import com.example.zzwms.dto.report.TransactionFlowDto;
import com.example.zzwms.dto.report.InventoryLedgerDto;
import com.example.zzwms.service.ReportService;
import com.example.zzwms.vo.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;

@Api(tags = "报表管理")
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) { this.reportService = reportService; }

    @ApiOperation("库存台账")
    @GetMapping("/inventory-ledger")
    @PreAuthorize("hasAuthority('report.view') or hasRole('admin')")
    public R<List<?>> inventoryLedger(@Valid InventoryLedgerDto dto) {
        return R.ok(reportService.inventoryLedger(dto.getStartDate(), dto.getEndDate(),
                dto.getCategory(), dto.getMaterialCode()));
    }

    @ApiOperation("出入库流水")
    @GetMapping("/transaction-flow")
    @PreAuthorize("hasAuthority('report.view') or hasRole('admin')")
    public R<List<?>> transactionFlow(@Valid TransactionFlowDto dto) {
        return R.ok(reportService.transactionFlow(dto.getStartDate(), dto.getEndDate(),
                dto.getTypes(), dto.getMaterialCode()));
    }

    @ApiOperation("研发消耗统计")
    @GetMapping("/rd-consumption")
    @PreAuthorize("hasAuthority('report.view') or hasRole('admin')")
    public R<List<?>> rdConsumption(@Valid RdConsumptionDto dto) {
        return R.ok(reportService.rdConsumption(dto.getStartDate(), dto.getEndDate(), dto.getProject()));
    }

    @ApiOperation("样品领用统计")
    @GetMapping("/sample-usage")
    @PreAuthorize("hasAuthority('report.view') or hasRole('admin')")
    public R<List<?>> sampleUsage(@Valid SampleUsageDto dto) {
        return R.ok(reportService.sampleUsage(dto.getStartDate(), dto.getEndDate(), dto.getCustomerName()));
    }
}
