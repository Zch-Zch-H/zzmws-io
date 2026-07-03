package com.example.zzwms.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.zzwms.dto.inbound.InboundCreateDto;
import com.example.zzwms.entity.*;
import com.example.zzwms.handler.BusinessException;
import com.example.zzwms.mapper.*;
import com.example.zzwms.service.InboundService;
import com.example.zzwms.utils.OrderNoGenerator;
import com.example.zzwms.vo.InboundDetailVo;
import com.example.zzwms.vo.PageResult;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Slf4j
@Service
public class InboundServiceImpl implements InboundService {

    private final InboundMapper inboundMapper;
    private final InboundDetailMapper inboundDetailMapper;
    private final StockMapper stockMapper;
    private final MaterialMapper materialMapper;
    private final LocationMapper locationMapper;
    private final OrderNoGenerator orderNoGenerator;

    public InboundServiceImpl(InboundMapper inboundMapper, InboundDetailMapper inboundDetailMapper,
                              StockMapper stockMapper, MaterialMapper materialMapper,
                              LocationMapper locationMapper,
                              OrderNoGenerator orderNoGenerator) {
        this.inboundMapper = inboundMapper;
        this.inboundDetailMapper = inboundDetailMapper;
        this.stockMapper = stockMapper;
        this.materialMapper = materialMapper;
        this.locationMapper = locationMapper;
        this.orderNoGenerator = orderNoGenerator;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Inbound create(InboundCreateDto dto, Long operatorId) {
        Inbound inbound = new Inbound();
        inbound.setInboundNo(orderNoGenerator.inboundNo());
        inbound.setType(dto.getType());
        inbound.setSupplierId(dto.getSupplierId());
        inbound.setProductionOrderNo(dto.getProductionOrderNo());
        inbound.setSourceOutboundNo(dto.getSourceOutboundNo());
        inbound.setInboundDate(dto.getInboundDate() != null ? dto.getInboundDate() : LocalDate.now());
        inbound.setOperatorId(operatorId);
        inbound.setStatus("DRAFT");
        inbound.setRemark(dto.getRemark());
        inboundMapper.insert(inbound);

        for (InboundCreateDto.InboundDetailDto detail : dto.getDetails()) {
            InboundDetail entity = new InboundDetail();
            entity.setInboundId(inbound.getId());
            entity.setMaterialId(detail.getMaterialId());
            entity.setBarcode(detail.getBarcode());
            entity.setQuantity(detail.getQuantity());
            entity.setBatchNo(detail.getBatchNo());
            entity.setProductionDate(detail.getProductionDate());
            entity.setExpiryDate(detail.getExpiryDate());
            entity.setLocationId(detail.getLocationId());
            entity.setQualityStatus(detail.getQualityStatus() != null ? detail.getQualityStatus() : "PENDING");
            inboundDetailMapper.insert(entity);

            updateStock(detail.getMaterialId(), detail.getQuantity(), detail.getBatchNo(),
                    detail.getLocationId(), "QUALIFIED", detail.getExpiryDate());
        }

        log.info("入库单创建成功: {}, 类型: {}, 操作人: {}", inbound.getInboundNo(), dto.getType(), operatorId);
        return inbound;
    }

    private void updateStock(Long materialId, BigDecimal quantity, String batchNo,
                             Long locationId, String status, LocalDate expiryDate) {
        if (locationId == null) {
            Material m = materialMapper.selectById(materialId);
            if (m != null && m.getDefaultLocationId() != null) {
                locationId = m.getDefaultLocationId();
            }
        }
        if (locationId == null) throw BusinessException.badRequest("请指定库位");

        Stock existing = stockMapper.selectOne(
                new LambdaQueryWrapper<Stock>()
                        .eq(Stock::getMaterialId, materialId)
                        .eq(Stock::getBatchNo, batchNo != null ? batchNo : "")
                        .eq(Stock::getLocationId, locationId));
        if (existing != null) {
            existing.setQuantity(existing.getQuantity().add(quantity));
            stockMapper.updateById(existing);
        } else {
            Stock stock = new Stock();
            stock.setMaterialId(materialId);
            stock.setBatchNo(batchNo != null ? batchNo : "");
            stock.setLocationId(locationId);
            stock.setQuantity(quantity);
            stock.setStatus(status);
            stock.setExpiryDate(expiryDate);
            stockMapper.insert(stock);
        }
    }

    @Override
    public PageResult<Inbound> page(int pageNum, int pageSize, String type, String inboundNo, String status) {
        LambdaQueryWrapper<Inbound> w = new LambdaQueryWrapper<Inbound>()
                .eq(StrUtil.isNotBlank(type), Inbound::getType, type)
                .like(StrUtil.isNotBlank(inboundNo), Inbound::getInboundNo, inboundNo)
                .eq(StrUtil.isNotBlank(status), Inbound::getStatus, status)
                .orderByDesc(Inbound::getCreateTime);
        Page<Inbound> p = inboundMapper.selectPage(new Page<>(pageNum, pageSize), w);
        return PageResult.of(p.getTotal(), pageNum, pageSize, p.getRecords());
    }

    @Override
    public Inbound getDetail(Long id) {
        return inboundMapper.selectById(id);
    }

    @Override
    @Transactional
    public void submit(Long id) {
        Inbound inbound = inboundMapper.selectById(id);
        if (inbound == null) throw BusinessException.notFound("入库单不存在");
        if (!"DRAFT".equals(inbound.getStatus())) throw BusinessException.badRequest("当前状态不可提交");
        inbound.setStatus("SUBMITTED");
        inboundMapper.updateById(inbound);
    }

    @Override
    @Transactional
    public void approve(Long id) {
        Inbound inbound = inboundMapper.selectById(id);
        if (inbound == null) throw BusinessException.notFound("入库单不存在");
        if (!"SUBMITTED".equals(inbound.getStatus())) throw BusinessException.badRequest("当前状态不可审核");
        inbound.setStatus("APPROVED");
        inboundMapper.updateById(inbound);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, InboundCreateDto dto) {
        Inbound inbound = inboundMapper.selectById(id);
        if (inbound == null) throw BusinessException.notFound("入库单不存在");
        if (!"DRAFT".equals(inbound.getStatus())) throw BusinessException.badRequest("当前状态不可修改");
        inbound.setType(dto.getType());
        inbound.setSupplierId(dto.getSupplierId());
        inbound.setProductionOrderNo(dto.getProductionOrderNo());
        inbound.setSourceOutboundNo(dto.getSourceOutboundNo());
        inbound.setInboundDate(dto.getInboundDate() != null ? dto.getInboundDate() : inbound.getInboundDate());
        inbound.setRemark(dto.getRemark());
        inboundMapper.updateById(inbound);
        log.info("入库单已更新: id={}, no={}", id, inbound.getInboundNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Inbound inbound = inboundMapper.selectById(id);
        if (inbound == null) throw BusinessException.notFound("入库单不存在");
        if (!"DRAFT".equals(inbound.getStatus()) && !"SUBMITTED".equals(inbound.getStatus())) {
            throw BusinessException.badRequest("当前状态不可删除");
        }
        inboundMapper.deleteById(id);
        log.info("入库单已删除: id={}, no={}", id, inbound.getInboundNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long id) {
        Inbound inbound = inboundMapper.selectById(id);
        if (inbound == null) throw BusinessException.notFound("入库单不存在");
        if (!"SUBMITTED".equals(inbound.getStatus())) throw BusinessException.badRequest("当前状态不可驳回");
        inbound.setStatus("REJECTED");
        inboundMapper.updateById(inbound);
        log.info("入库单已驳回: id={}, no={}", id, inbound.getInboundNo());
    }

    @Override
    public List<InboundDetailVo> getDetails(Long inboundId) {
        List<InboundDetail> details = inboundDetailMapper.selectList(
                new LambdaQueryWrapper<InboundDetail>().eq(InboundDetail::getInboundId, inboundId));

        if (details.isEmpty()) return new ArrayList<>();

        // Load all materials and locations for joining
        List<Long> materialIds = details.stream().map(InboundDetail::getMaterialId).distinct().collect(Collectors.toList());
        List<Long> locationIds = details.stream().map(InboundDetail::getLocationId).distinct().collect(Collectors.toList());

        Map<Long, Material> materialMap = materialMapper.selectBatchIds(materialIds)
                .stream().collect(Collectors.toMap(Material::getId, m -> m, (a, b) -> a));
        Map<Long, Location> locationMap = locationMapper.selectBatchIds(locationIds)
                .stream().collect(Collectors.toMap(Location::getId, l -> l, (a, b) -> a));

        List<InboundDetailVo> result = new ArrayList<>();
        for (InboundDetail d : details) {
            InboundDetailVo vo = new InboundDetailVo();
            vo.setId(d.getId());
            vo.setInboundId(d.getInboundId());
            vo.setMaterialId(d.getMaterialId());
            vo.setBarcode(d.getBarcode());
            vo.setQuantity(d.getQuantity());
            vo.setBatchNo(d.getBatchNo());
            vo.setProductionDate(d.getProductionDate());
            vo.setExpiryDate(d.getExpiryDate());
            vo.setLocationId(d.getLocationId());
            vo.setQualityStatus(d.getQualityStatus());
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