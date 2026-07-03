package com.example.zzwms.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.zzwms.dto.inventory.StockAdjustDto;
import com.example.zzwms.dto.inventory.StockMoveDto;
import com.example.zzwms.entity.OperationLog;
import com.example.zzwms.entity.Stock;
import com.example.zzwms.entity.StockMove;
import com.example.zzwms.entity.Material;
import com.example.zzwms.entity.Location;
import com.example.zzwms.handler.BusinessException;
import com.example.zzwms.mapper.StockMapper;
import com.example.zzwms.mapper.StockMoveMapper;
import com.example.zzwms.mapper.MaterialMapper;
import com.example.zzwms.mapper.LocationMapper;
import com.example.zzwms.mapper.OperationLogMapper;
import com.example.zzwms.service.StockService;
import com.example.zzwms.vo.PageResult;
import com.example.zzwms.vo.StockVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class StockServiceImpl implements StockService {

    private final StockMapper stockMapper;
    private final StockMoveMapper stockMoveMapper;
    private final MaterialMapper materialMapper;
    private final LocationMapper locationMapper;
    private final OperationLogMapper operationLogMapper;

    public StockServiceImpl(StockMapper stockMapper, StockMoveMapper stockMoveMapper,
                            MaterialMapper materialMapper, LocationMapper locationMapper,
                            OperationLogMapper operationLogMapper) {
        this.stockMapper = stockMapper;
        this.stockMoveMapper = stockMoveMapper;
        this.materialMapper = materialMapper;
        this.locationMapper = locationMapper;
        this.operationLogMapper = operationLogMapper;
    }

    @Override
    public PageResult<StockVo> page(int pageNum, int pageSize, Long materialId, String barcode, Long locationId, String status) {
        LambdaQueryWrapper<Stock> w = new LambdaQueryWrapper<Stock>()
                .eq(materialId != null, Stock::getMaterialId, materialId)
                .eq(locationId != null, Stock::getLocationId, locationId)
                .eq(StrUtil.isNotBlank(status), Stock::getStatus, status)
                .orderByDesc(Stock::getUpdateTime);
        Page<Stock> p = stockMapper.selectPage(new Page<>(pageNum, pageSize), w);
        List<Stock> records = p.getRecords();

        List<Long> materialIds = records.stream().map(Stock::getMaterialId).distinct().collect(Collectors.toList());
        List<Long> locationIds = records.stream().map(Stock::getLocationId).distinct().collect(Collectors.toList());

        Map<Long, Material> materialMap = materialIds.isEmpty() ? java.util.Collections.emptyMap()
                : materialMapper.selectBatchIds(materialIds).stream().collect(Collectors.toMap(Material::getId, m -> m));
        Map<Long, Location> locationMap = locationIds.isEmpty() ? java.util.Collections.emptyMap()
                : locationMapper.selectBatchIds(locationIds).stream().collect(Collectors.toMap(Location::getId, l -> l));

        List<StockVo> voList = records.stream().map(s -> {
            StockVo vo = new StockVo();
            vo.setId(s.getId());
            vo.setMaterialId(s.getMaterialId());
            vo.setBatchNo(s.getBatchNo());
            vo.setLocationId(s.getLocationId());
            vo.setQuantity(s.getQuantity());
            vo.setStatus(s.getStatus());
            vo.setExpiryDate(s.getExpiryDate());
            vo.setCreateTime(s.getCreateTime());
            vo.setUpdateTime(s.getUpdateTime());

            Material mat = materialMap.get(s.getMaterialId());
            if (mat != null) {
                vo.setMaterialCode(mat.getMaterialCode());
                vo.setMaterialName(mat.getName());
                vo.setSpec(mat.getSpec());
                vo.setUnit(mat.getUnit());
                vo.setCategory(mat.getCategory());
            }

            Location loc = locationMap.get(s.getLocationId());
            if (loc != null) {
                vo.setLocationName(loc.getName());
                vo.setLocationCode(loc.getLocationCode());
                vo.setArea(loc.getArea());
            }
            return vo;
        }).collect(Collectors.toList());

        return PageResult.of(p.getTotal(), pageNum, pageSize, voList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(StockMoveDto dto, Long operatorId) {
        if (dto.getSourceLocationId().equals(dto.getTargetLocationId())) {
            throw BusinessException.badRequest("源库位和目标库位不能相同");
        }

        Stock source = stockMapper.selectOne(
                new LambdaQueryWrapper<Stock>()
                        .eq(Stock::getMaterialId, dto.getMaterialId())
                        .eq(Stock::getBatchNo, dto.getBatchNo() != null ? dto.getBatchNo() : "")
                        .eq(Stock::getLocationId, dto.getSourceLocationId()));
        if (source == null || source.getQuantity().compareTo(dto.getQuantity()) < 0) {
            throw BusinessException.badRequest("源库位库存不足");
        }
        source.setQuantity(source.getQuantity().subtract(dto.getQuantity()));
        stockMapper.updateById(source);

        Stock target = stockMapper.selectOne(
                new LambdaQueryWrapper<Stock>()
                        .eq(Stock::getMaterialId, dto.getMaterialId())
                        .eq(Stock::getBatchNo, dto.getBatchNo() != null ? dto.getBatchNo() : "")
                        .eq(Stock::getLocationId, dto.getTargetLocationId()));
        if (target != null) {
            target.setQuantity(target.getQuantity().add(dto.getQuantity()));
            stockMapper.updateById(target);
        } else {
            Stock newStock = new Stock();
            newStock.setMaterialId(dto.getMaterialId());
            newStock.setBatchNo(dto.getBatchNo() != null ? dto.getBatchNo() : "");
            newStock.setLocationId(dto.getTargetLocationId());
            newStock.setQuantity(dto.getQuantity());
            newStock.setStatus("QUALIFIED");
            if (source.getExpiryDate() != null) newStock.setExpiryDate(source.getExpiryDate());
            stockMapper.insert(newStock);
        }

        StockMove move = new StockMove();
        move.setMaterialId(dto.getMaterialId());
        move.setBatchNo(dto.getBatchNo());
        move.setSourceLocationId(dto.getSourceLocationId());
        move.setTargetLocationId(dto.getTargetLocationId());
        move.setQuantity(dto.getQuantity());
        move.setOperatorId(operatorId);
        move.setRemark(dto.getRemark());
        stockMoveMapper.insert(move);

        // 记录操作日志
        String content = String.format("{\"materialId\":%d,\"batchNo\":\"%s\",\"fromLocationId\":%d,\"toLocationId\":%d,\"quantity\":%s,\"remark\":\"%s\"}",
                dto.getMaterialId(), dto.getBatchNo() != null ? dto.getBatchNo() : "",
                dto.getSourceLocationId(), dto.getTargetLocationId(),
                dto.getQuantity().toPlainString(),
                dto.getRemark() != null ? dto.getRemark() : "");
        logOperation(operatorId, "MOVE", "STOCK", null, content);

        log.info("库存移动: materialId={}, batch={}, from={}, to={}, qty={}, operator={}",
                dto.getMaterialId(), dto.getBatchNo(), dto.getSourceLocationId(),
                dto.getTargetLocationId(), dto.getQuantity(), operatorId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjust(StockAdjustDto dto, Long operatorId) {
        Material material = materialMapper.selectById(dto.getMaterialId());
        if (material == null) throw BusinessException.notFound("物料不存在");

        // 确定库位：优先使用指定的，否则用物料的默认库位
        Long locationId = dto.getLocationId();
        if (locationId == null) {
            locationId = material.getDefaultLocationId();
        }
        if (locationId == null) throw BusinessException.badRequest("请指定库位或先设置物料的默认库位");

        Location location = locationMapper.selectById(locationId);
        if (location == null) throw BusinessException.notFound("库位不存在");

        // 查找现有库存记录
        String batchNo = dto.getBatchNo() != null ? dto.getBatchNo() : "";
        Stock stock = stockMapper.selectOne(
                new LambdaQueryWrapper<Stock>()
                        .eq(Stock::getMaterialId, dto.getMaterialId())
                        .eq(Stock::getBatchNo, batchNo)
                        .eq(Stock::getLocationId, locationId));

        BigDecimal oldQty = stock != null ? stock.getQuantity() : BigDecimal.ZERO;
        BigDecimal newQty;

        switch (dto.getAdjustType()) {
            case "PROFIT":
                // 盘盈：增加库存
                if (stock != null) {
                    stock.setQuantity(stock.getQuantity().add(dto.getQuantity()));
                    stockMapper.updateById(stock);
                } else {
                    stock = new Stock();
                    stock.setMaterialId(dto.getMaterialId());
                    stock.setBatchNo(batchNo);
                    stock.setLocationId(locationId);
                    stock.setQuantity(dto.getQuantity());
                    stock.setStatus("QUALIFIED");
                    stockMapper.insert(stock);
                }
                newQty = stock.getQuantity();
                break;
            case "LOSS":
                // 盘亏：减少库存
                if (stock == null || stock.getQuantity().compareTo(dto.getQuantity()) < 0) {
                    throw BusinessException.badRequest("库存不足，无法盘亏");
                }
                stock.setQuantity(stock.getQuantity().subtract(dto.getQuantity()));
                stockMapper.updateById(stock);
                newQty = stock.getQuantity();
                break;
            case "CORRECTION":
                // 纠正：直接设置为指定数量
                if (dto.getQuantity().compareTo(BigDecimal.ZERO) < 0) {
                    throw BusinessException.badRequest("纠正数量不能为负数");
                }
                if (stock != null) {
                    stock.setQuantity(dto.getQuantity());
                    stockMapper.updateById(stock);
                } else if (dto.getQuantity().compareTo(BigDecimal.ZERO) > 0) {
                    stock = new Stock();
                    stock.setMaterialId(dto.getMaterialId());
                    stock.setBatchNo(batchNo);
                    stock.setLocationId(locationId);
                    stock.setQuantity(dto.getQuantity());
                    stock.setStatus("QUALIFIED");
                    stockMapper.insert(stock);
                }
                newQty = dto.getQuantity();
                break;
            default:
                throw BusinessException.badRequest("无效的调整类型，支持: PROFIT/LOSS/CORRECTION");
        }

        // 记录操作日志
        String content = String.format(
                "{\"materialId\":%d,\"materialCode\":\"%s\",\"materialName\":\"%s\",\"batchNo\":\"%s\",\"locationId\":%d,\"adjustType\":\"%s\",\"oldQuantity\":%s,\"adjustQuantity\":%s,\"newQuantity\":%s,\"reason\":\"%s\",\"remark\":\"%s\"}",
                dto.getMaterialId(), material.getMaterialCode(), material.getName(),
                batchNo, locationId, dto.getAdjustType(),
                oldQty.toPlainString(), dto.getQuantity().toPlainString(), newQty.toPlainString(),
                dto.getReason() != null ? dto.getReason() : "",
                dto.getRemark() != null ? dto.getRemark() : "");
        logOperation(operatorId, "ADJUST", "STOCK", null, content);

        log.info("库存调整: type={}, materialId={}, batch={}, locationId={}, old={}, adjust={}, new={}, operator={}",
                dto.getAdjustType(), dto.getMaterialId(), batchNo, locationId,
                oldQty, dto.getQuantity(), newQty, operatorId);
    }

    private void logOperation(Long operatorId, String operationType, String entityType, Long entityId, String content) {
        OperationLog logEntry = new OperationLog();
        logEntry.setOperatorId(operatorId);
        logEntry.setOperatorName("");
        logEntry.setOperationType(operationType);
        logEntry.setEntityType(entityType);
        logEntry.setEntityId(entityId);
        logEntry.setContent(content);
        logEntry.setCreateTime(LocalDateTime.now());
        operationLogMapper.insert(logEntry);
    }

    @Override
    public void exportExcel(Long materialId, String barcode, Long locationId, String status, HttpServletResponse response) {
        // TODO: EasyExcel export
    }

    @Override
    public PageResult<StockMove> movePage(int pageNum, int pageSize) {
        Page<StockMove> p = stockMoveMapper.selectPage(
                new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<StockMove>().orderByDesc(StockMove::getCreateTime));
        return PageResult.of(p.getTotal(), pageNum, pageSize, p.getRecords());
    }

    @Override
    public StockVo getStockById(Long id) {
        Stock s = stockMapper.selectById(id);
        if (s == null) throw BusinessException.badRequest("库存记录不存在");
        StockVo vo = new StockVo();
        vo.setId(s.getId());
        vo.setMaterialId(s.getMaterialId());
        vo.setBatchNo(s.getBatchNo());
        vo.setLocationId(s.getLocationId());
        vo.setQuantity(s.getQuantity());
        vo.setStatus(s.getStatus());
        vo.setExpiryDate(s.getExpiryDate());
        vo.setCreateTime(s.getCreateTime());
        vo.setUpdateTime(s.getUpdateTime());

        Material mat = materialMapper.selectById(s.getMaterialId());
        if (mat != null) {
            vo.setMaterialCode(mat.getMaterialCode());
            vo.setMaterialName(mat.getName());
            vo.setSpec(mat.getSpec());
            vo.setUnit(mat.getUnit());
            vo.setCategory(mat.getCategory());
        }
        Location loc = locationMapper.selectById(s.getLocationId());
        if (loc != null) {
            vo.setLocationName(loc.getName());
            vo.setLocationCode(loc.getLocationCode());
            vo.setArea(loc.getArea());
        }
        return vo;
    }

    @Override
    public List<Map<String, Object>> summary() {
        return stockMapper.selectSummary();
    }

    @Override
    public List<Map<String, Object>> lowStock() {
        return stockMapper.selectLowStock();
    }

    @Override
    public List<Map<String, Object>> expiring(int withinDays) {
        return stockMapper.selectExpiring(withinDays);
    }
}