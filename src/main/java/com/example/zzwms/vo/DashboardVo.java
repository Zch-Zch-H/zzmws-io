package com.example.zzwms.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class DashboardVo {
    private long todayInboundCount;
    private long todayOutboundCount;
    private long lowStockCount;
    private long expiringCount;
    private java.util.List<WarningItem> warnings;
    private java.util.List<PendingApprovalItem> pendingApprovals;
    private java.util.List<TrendItem> trend;

    @Data
    public static class WarningItem {
        private String type;
        private String materialCode;
        private String materialName;
        private String batchNo;
        private BigDecimal currentStock;
        private BigDecimal minStock;
        private BigDecimal safeStockMax;
        private Integer expiringDays;
    }

    @Data
    public static class PendingApprovalItem {
        private Long outboundId;
        private String orderNo;
        private String type;
        private String applicant;
        private String projectOrCustomer;
        private String applyTime;
    }

    @Data
    public static class TrendItem {
        private String date;
        private long inboundCount;
        private long outboundCount;
    }
}
