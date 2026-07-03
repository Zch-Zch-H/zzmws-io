package com.example.zzwms.controller;

import com.example.zzwms.dto.outbound.ApproveDto;
import com.example.zzwms.service.DashboardService;
import com.example.zzwms.vo.DashboardVo;
import com.example.zzwms.vo.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Api(tags = "首页看板")
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) { this.dashboardService = dashboardService; }

    @ApiOperation("获取首页数据")
    @GetMapping
    public R<DashboardVo> dashboard() {
        return R.ok(dashboardService.getDashboard());
    }

    @ApiOperation("出入库趋势")
    @GetMapping("/trend")
    public R<List<DashboardVo.TrendItem>> trend(@RequestParam(defaultValue = "7") int days) {
        return R.ok(dashboardService.getTrend(days));
    }

    @ApiOperation("审批出库单")
    @PostMapping("/approve")
    @PreAuthorize("hasAuthority('outbound.approve') or hasRole('admin')")
    public R<Void> approve(@RequestBody ApproveDto dto, Authentication auth) {
        Long approverId = (Long) auth.getPrincipal();
        dashboardService.approveOutbound(dto, approverId);
        return R.ok();
    }
}
