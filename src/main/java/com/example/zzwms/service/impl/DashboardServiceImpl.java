package com.example.zzwms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.zzwms.dto.outbound.ApproveDto;
import com.example.zzwms.entity.Inbound;
import com.example.zzwms.entity.Material;
import com.example.zzwms.entity.Outbound;
import com.example.zzwms.entity.Stock;
import com.example.zzwms.entity.User;
import com.example.zzwms.handler.BusinessException;
import com.example.zzwms.mapper.InboundMapper;
import com.example.zzwms.mapper.MaterialMapper;
import com.example.zzwms.mapper.OutboundMapper;
import com.example.zzwms.mapper.StockMapper;
import com.example.zzwms.mapper.UserMapper;
import com.example.zzwms.service.DashboardService;
import com.example.zzwms.service.OutboundService;
import com.example.zzwms.vo.DashboardVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class DashboardServiceImpl implements DashboardService {

    private final InboundMapper inboundMapper;
    private final OutboundMapper outboundMapper;
    private final OutboundService outboundService;
    private final MaterialMapper materialMapper;
    private final StockMapper stockMapper;
    private final UserMapper userMapper;

    public DashboardServiceImpl(InboundMapper inboundMapper, OutboundMapper outboundMapper,
                                OutboundService outboundService,
                                MaterialMapper materialMapper, StockMapper stockMapper,
                                UserMapper userMapper) {
        this.inboundMapper = inboundMapper;
        this.outboundMapper = outboundMapper;
        this.outboundService = outboundService;
        this.materialMapper = materialMapper;
        this.stockMapper = stockMapper;
        this.userMapper = userMapper;
    }

    @Override
    public DashboardVo getDashboard() {
        DashboardVo vo = new DashboardVo();
        LocalDate today = LocalDate.now();

        vo.setTodayInboundCount(inboundMapper.selectCount(
                new LambdaQueryWrapper<Inbound>().eq(Inbound::getInboundDate, today)));
        vo.setTodayOutboundCount(outboundMapper.selectCount(
                new LambdaQueryWrapper<Outbound>().eq(Outbound::getOutboundDate, today)));

        List<Material> allMaterials = materialMapper.selectList(null);
        int lowCount = 0;
        List<DashboardVo.WarningItem> warnings = new ArrayList<>();

        for (Material m : allMaterials) {
            BigDecimal totalQty = stockMapper.selectTotalByMaterialId(m.getId());
            if (totalQty == null) totalQty = BigDecimal.ZERO;
            if (m.getSafeStockMin() != null && totalQty.compareTo(m.getSafeStockMin()) < 0) {
                lowCount++;
                DashboardVo.WarningItem item = new DashboardVo.WarningItem();
                item.setType("LOW_STOCK");
                item.setMaterialCode(m.getMaterialCode());
                item.setMaterialName(m.getName());
                item.setCurrentStock(totalQty);
                item.setMinStock(m.getSafeStockMin());
                item.setSafeStockMax(m.getSafeStockMax());
                warnings.add(item);
            }
        }
        vo.setLowStockCount(lowCount);

        List<Stock> stocks = stockMapper.selectList(
                new LambdaQueryWrapper<Stock>()
                        .eq(Stock::getStatus, "QUALIFIED")
                        .isNotNull(Stock::getExpiryDate));
        Map<Long, Material> materialMap = allMaterials.stream()
                .collect(Collectors.toMap(Material::getId, m -> m, (a, b) -> a));
        int expiringCount = 0;
        for (Stock s : stocks) {
            if (s.getExpiryDate() != null) {
                long remaining = ChronoUnit.DAYS.between(today, s.getExpiryDate());
                if (remaining >= 0 && remaining <= 30) {
                    expiringCount++;
                    DashboardVo.WarningItem item = new DashboardVo.WarningItem();
                    item.setType("EXPIRING");
                    Material m = materialMap.get(s.getMaterialId());
                    if (m != null) {
                        item.setMaterialCode(m.getMaterialCode());
                        item.setMaterialName(m.getName());
                    }
                    item.setBatchNo(s.getBatchNo());
                    item.setExpiringDays((int) remaining);
                    warnings.add(item);
                }
            }
        }
        vo.setExpiringCount(expiringCount);
        vo.setWarnings(warnings);

        List<Outbound> pending = outboundMapper.selectList(
                new LambdaQueryWrapper<Outbound>()
                        .eq(Outbound::getStatus, "PENDING_APPROVAL")
                        .in(Outbound::getType, "RD", "SAMPLE")
                        .orderByDesc(Outbound::getCreateTime));
        List<DashboardVo.PendingApprovalItem> pendingItems = new ArrayList<>();
        for (Outbound o : pending) {
            DashboardVo.PendingApprovalItem item = new DashboardVo.PendingApprovalItem();
            item.setOutboundId(o.getId());
            item.setOrderNo(o.getOutboundNo());
            item.setType(o.getType());
            User applicant = userMapper.selectById(o.getApplicantId());
            item.setApplicant(applicant != null ? applicant.getRealName() : "");
            item.setProjectOrCustomer("RD".equals(o.getType()) ? o.getRdProject() : o.getSampleCustomer());
            item.setApplyTime(o.getCreateTime() != null ? o.getCreateTime().toString() : "");
            pendingItems.add(item);
        }
        vo.setPendingApprovals(pendingItems);

        return vo;
    }

    @Override
    public List<DashboardVo.TrendItem> getTrend(int days) {
        List<DashboardVo.TrendItem> trend = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            DashboardVo.TrendItem item = new DashboardVo.TrendItem();
            item.setDate(date.toString());
            item.setInboundCount(inboundMapper.selectCount(
                    new LambdaQueryWrapper<Inbound>().eq(Inbound::getInboundDate, date)));
            item.setOutboundCount(outboundMapper.selectCount(
                    new LambdaQueryWrapper<Outbound>().eq(Outbound::getOutboundDate, date)));
            trend.add(item);
        }
        return trend;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveOutbound(ApproveDto dto, Long approverId) {
        outboundService.approve(dto, approverId);
    }
}