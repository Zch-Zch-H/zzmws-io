package com.example.zzwms.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.zzwms.dto.outbound.ApproveDto;
import com.example.zzwms.dto.outbound.OutboundCreateDto;
import com.example.zzwms.entity.*;
import com.example.zzwms.handler.BusinessException;
import com.example.zzwms.mapper.*;
import com.example.zzwms.service.OutboundService;
import com.example.zzwms.utils.OrderNoGenerator;
import com.example.zzwms.vo.OutboundDetailVo;
import com.example.zzwms.vo.PageResult;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Slf4j
@Service
public class OutboundServiceImpl implements OutboundService {

    private final OutboundMapper outboundMapper;
    private final OutboundDetailMapper outboundDetailMapper;
    private final StockMapper stockMapper;
    private final MaterialMapper materialMapper;
    private final LocationMapper locationMapper;
    private final OrderNoGenerator orderNoGenerator;

    public OutboundServiceImpl(OutboundMapper outboundMapper, OutboundDetailMapper outboundDetailMapper,
                               StockMapper stockMapper, MaterialMapper materialMapper,
                               LocationMapper locationMapper,
                               OrderNoGenerator orderNoGenerator) {
        this.outboundMapper = outboundMapper;
        this.outboundDetailMapper = outboundDetailMapper;
        this.stockMapper = stockMapper;
        this.materialMapper = materialMapper;
        this.locationMapper = locationMapper;
        this.orderNoGenerator = orderNoGenerator;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Outbound create(OutboundCreateDto dto, Long operatorId) {
        boolean autoApprove = "PRODUCTION".equals(dto.getType()) || "SALES".equals(dto.getType()) || "OTHER".equals(dto.getType());

        Outbound outbound = new Outbound();
        outbound.setOutboundNo(orderNoGenerator.outboundNo());
        outbound.setType(dto.getType());
        outbound.setProductionOrderNo(dto.getProductionOrderNo());
        outbound.setSalesOrderNo(dto.getSalesOrderNo());
        outbound.setRdProject(dto.getRdProject());
        outbound.setSampleCustomer(dto.getSampleCustomer());
        outbound.setReturnable(dto.getReturnable());
        outbound.setApplicantId(dto.getApplicantId());
        outbound.setOutboundDate(dto.getOutboundDate() != null ? dto.getOutboundDate() : LocalDate.now());
        outbound.setOperatorId(operatorId);
        outbound.setStatus(autoApprove ? "APPROVED" : "PENDING_APPROVAL");
        outbound.setRemark(dto.getRemark());
        outboundMapper.insert(outbound);

        for (OutboundCreateDto.OutboundDetailDto detail : dto.getDetails()) {
            OutboundDetail entity = new OutboundDetail();
            entity.setOutboundId(outbound.getId());
            entity.setMaterialId(detail.getMaterialId());
            entity.setBarcode(detail.getBarcode());
            entity.setQuantity(detail.getQuantity());
            entity.setBatchNo(detail.getBatchNo());
            entity.setLocationId(detail.getLocationId());
            outboundDetailMapper.insert(entity);

            if (autoApprove) {
                deductStock(detail.getMaterialId(), detail.getQuantity(), detail.getBatchNo(), detail.getLocationId());
            }
        }

        log.info("出库单创建成功: {}, 类型: {}, 状态: {}, 操作人: {}",
                outbound.getOutboundNo(), dto.getType(), outbound.getStatus(), operatorId);
        return outbound;
    }

    private void deductStock(Long materialId, BigDecimal quantity, String batchNo, Long locationId) {
        LambdaQueryWrapper<Stock> wrapper = new LambdaQueryWrapper<Stock>()
                .eq(Stock::getMaterialId, materialId)
                .eq(Stock::getStatus, "QUALIFIED");
        if (StrUtil.isNotBlank(batchNo)) wrapper.eq(Stock::getBatchNo, batchNo);
        if (locationId != null) wrapper.eq(Stock::getLocationId, locationId);

        List<Stock> list = stockMapper.selectList(wrapper);
        if (list.isEmpty()) throw BusinessException.badRequest("库存不足: materialId=" + materialId);
        BigDecimal remaining = quantity;
        for (Stock stock : list) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) break;
            BigDecimal deduct = stock.getQuantity().min(remaining);
            stock.setQuantity(stock.getQuantity().subtract(deduct));
            stockMapper.updateById(stock);
            remaining = remaining.subtract(deduct);
        }
        if (remaining.compareTo(BigDecimal.ZERO) > 0) {
            throw BusinessException.badRequest("库存不足: materialId=" + materialId);
        }
    }

    @Override
    public PageResult<Outbound> page(int pageNum, int pageSize, String type, String outboundNo, String status) {
        LambdaQueryWrapper<Outbound> w = new LambdaQueryWrapper<Outbound>()
                .eq(StrUtil.isNotBlank(type), Outbound::getType, type)
                .like(StrUtil.isNotBlank(outboundNo), Outbound::getOutboundNo, outboundNo)
                .eq(StrUtil.isNotBlank(status), Outbound::getStatus, status)
                .orderByDesc(Outbound::getCreateTime);
        Page<Outbound> p = outboundMapper.selectPage(new Page<>(pageNum, pageSize), w);
        return PageResult.of(p.getTotal(), pageNum, pageSize, p.getRecords());
    }

    @Override
    public Outbound getDetail(Long id) {
        return outboundMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(ApproveDto dto, Long approverId) {
        Outbound outbound = outboundMapper.selectById(dto.getOutboundId());
        if (outbound == null) throw BusinessException.notFound("出库单不存在");
        if (!"PENDING_APPROVAL".equals(outbound.getStatus())) {
            throw BusinessException.badRequest("当前状态不可审批");
        }
        outbound.setApproverId(approverId);
        if (dto.getApproved()) {
            LambdaQueryWrapper<OutboundDetail> dw = new LambdaQueryWrapper<OutboundDetail>()
                    .eq(OutboundDetail::getOutboundId, outbound.getId());
            for (OutboundDetail detail : outboundDetailMapper.selectList(dw)) {
                deductStock(detail.getMaterialId(), detail.getQuantity(), detail.getBatchNo(), detail.getLocationId());
            }
            outbound.setStatus("APPROVED");
            log.info("出库单审批通过: {}", outbound.getOutboundNo());
        } else {
            outbound.setStatus("REJECTED");
            log.info("出库单已拒绝: {}", outbound.getOutboundNo());
        }
        outboundMapper.updateById(outbound);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, OutboundCreateDto dto) {
        Outbound outbound = outboundMapper.selectById(id);
        if (outbound == null) throw BusinessException.notFound("出库单不存在");
        String cur = outbound.getStatus();
        if (!"DRAFT".equals(cur) && !"PENDING_APPROVAL".equals(cur) && !"REJECTED".equals(cur)) {
            throw BusinessException.badRequest("当前状态不可修改");
        }
        outbound.setType(dto.getType());
        outbound.setProductionOrderNo(dto.getProductionOrderNo());
        outbound.setSalesOrderNo(dto.getSalesOrderNo());
        outbound.setRdProject(dto.getRdProject());
        outbound.setSampleCustomer(dto.getSampleCustomer());
        outbound.setReturnable(dto.getReturnable());
        outbound.setApplicantId(dto.getApplicantId());
        outbound.setOutboundDate(dto.getOutboundDate() != null ? dto.getOutboundDate() : outbound.getOutboundDate());
        outbound.setRemark(dto.getRemark());
        outboundMapper.updateById(outbound);
        log.info("出库单已更新: id={}, no={}", id, outbound.getOutboundNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Outbound outbound = outboundMapper.selectById(id);
        if (outbound == null) throw BusinessException.notFound("出库单不存在");
        String cur = outbound.getStatus();
        if (!"DRAFT".equals(cur) && !"PENDING_APPROVAL".equals(cur) && !"REJECTED".equals(cur)) {
            throw BusinessException.badRequest("当前状态不可删除");
        }
        outboundMapper.deleteById(id);
        log.info("出库单已删除: id={}, no={}", id, outbound.getOutboundNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long id) {
        Outbound outbound = outboundMapper.selectById(id);
        if (outbound == null) throw BusinessException.notFound("出库单不存在");
        if (!"PENDING_APPROVAL".equals(outbound.getStatus())) throw BusinessException.badRequest("当前状态不可驳回");
        outbound.setStatus("REJECTED");
        outboundMapper.updateById(outbound);
        log.info("出库单已驳回: id={}, no={}", id, outbound.getOutboundNo());
    }

    @Override
    public List<OutboundDetailVo> getDetails(Long outboundId) {
        List<OutboundDetail> details = outboundDetailMapper.selectList(
                new LambdaQueryWrapper<OutboundDetail>().eq(OutboundDetail::getOutboundId, outboundId));

        if (details.isEmpty()) return new ArrayList<>();

        List<Long> materialIds = details.stream().map(OutboundDetail::getMaterialId).distinct().collect(Collectors.toList());
        List<Long> locationIds = details.stream().map(OutboundDetail::getLocationId).distinct().collect(Collectors.toList());

        Map<Long, Material> materialMap = materialMapper.selectBatchIds(materialIds)
                .stream().collect(Collectors.toMap(Material::getId, m -> m, (a, b) -> a));
        Map<Long, Location> locationMap = locationMapper.selectBatchIds(locationIds)
                .stream().collect(Collectors.toMap(Location::getId, l -> l, (a, b) -> a));

        List<OutboundDetailVo> result = new ArrayList<>();
        for (OutboundDetail d : details) {
            OutboundDetailVo vo = new OutboundDetailVo();
            vo.setId(d.getId());
            vo.setOutboundId(d.getOutboundId());
            vo.setMaterialId(d.getMaterialId());
            vo.setBarcode(d.getBarcode());
            vo.setQuantity(d.getQuantity());
            vo.setBatchNo(d.getBatchNo());
            vo.setLocationId(d.getLocationId());
            vo.setCreateTime(d.getCreateTime());

            Material m = materialMap.get(d.getMaterialId());
            if (m != null) {
                vo.setMaterialCode(m.getMaterialCode());
                vo.setMaterialName(m.getName());
                vo.setSpec(m.getSpec());
                vo.setUnit(m.getUnit());
            }

            Location l = locationMap.get(d.getLocationId());
            if (l != null) {
                vo.setLocationName(l.getName());
                vo.setLocationCode(l.getLocationCode());
            }

            result.add(vo);
        }
        return result;
    }

}