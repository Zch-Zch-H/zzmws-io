package com.example.zzwms.service;

import com.example.zzwms.dto.outbound.ApproveDto;
import com.example.zzwms.vo.DashboardVo;
import java.util.List;

public interface DashboardService {
    DashboardVo getDashboard();
    List<DashboardVo.TrendItem> getTrend(int days);
    void approveOutbound(ApproveDto dto, Long approverId);
}
