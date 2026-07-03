package com.example.zzwms.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.zzwms.dto.inventory.InventoryTaskDto;
import com.example.zzwms.entity.*;
import com.example.zzwms.handler.BusinessException;
import com.example.zzwms.mapper.*;
import com.example.zzwms.service.InventoryService;
import com.example.zzwms.utils.OrderNoGenerator;
import com.example.zzwms.vo.PageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class InventoryServiceImpl implements InventoryService {

    private final InventoryTaskMapper inventoryTaskMapper;
    private final InventoryResultMapper inventoryResultMapper;
    private final StockMapper stockMapper;
    private final OrderNoGenerator orderNoGenerator;

    public InventoryServiceImpl(InventoryTaskMapper inventoryTaskMapper, InventoryResultMapper inventoryResultMapper,
                                StockMapper stockMapper, OrderNoGenerator orderNoGenerator) {
        this.inventoryTaskMapper = inventoryTaskMapper;
        this.inventoryResultMapper = inventoryResultMapper;
        this.stockMapper = stockMapper;
        this.orderNoGenerator = orderNoGenerator;
    }

    @Override
    @Transactional
    public InventoryTask createTask(InventoryTaskDto dto) {
        InventoryTask task = new InventoryTask();
        task.setTaskNo(orderNoGenerator.taskNo());
        task.setType(dto.getType());
        task.setScopeValue(dto.getScopeValue());
        task.setStatus("CREATED");
        inventoryTaskMapper.insert(task);
        return task;
    }

    @Override
    public InventoryTask getById(Long id) {
        InventoryTask task = inventoryTaskMapper.selectById(id);
        if (task == null) throw BusinessException.notFound("盘点任务不存在");
        return task;
    }

    @Override
    public void exportTask(Long taskId, HttpServletResponse response) {
        // TODO: EasyExcel export
    }

    @Override
    @Transactional
    public void importResult(Long taskId, MultipartFile file) {
        InventoryTask task = inventoryTaskMapper.selectById(taskId);
        if (task == null) throw BusinessException.notFound("盘点任务不存在");
        // TODO: parse Excel and create InventoryResult records, compare with system stock
        task.setStatus("IMPORTED");
        inventoryTaskMapper.updateById(task);
    }

    @Override
    public List<InventoryResult> getDifferences(Long taskId) {
        return inventoryResultMapper.selectList(
                new LambdaQueryWrapper<InventoryResult>().eq(InventoryResult::getTaskId, taskId));
    }

    @Override
    @Transactional
    public void confirmAdjustment(Long taskId) {
        InventoryTask task = inventoryTaskMapper.selectById(taskId);
        if (task == null) throw BusinessException.notFound("盘点任务不存在");

        List<InventoryResult> list = inventoryResultMapper.selectList(
                new LambdaQueryWrapper<InventoryResult>().eq(InventoryResult::getTaskId, taskId));
        for (InventoryResult r : list) {
            if (r.getDiffQuantity() == null || r.getDiffQuantity().compareTo(BigDecimal.ZERO) == 0) continue;

            Stock stock = stockMapper.selectOne(
                    new LambdaQueryWrapper<Stock>()
                            .eq(Stock::getMaterialId, r.getMaterialId())
                            .eq(Stock::getBatchNo, r.getBatchNo() != null ? r.getBatchNo() : "")
                            .eq(Stock::getLocationId, r.getLocationId()));
            if (stock != null) {
                stock.setQuantity(r.getActualQuantity());
                stockMapper.updateById(stock);
            } else if (r.getActualQuantity().compareTo(BigDecimal.ZERO) > 0) {
                Stock s = new Stock();
                s.setMaterialId(r.getMaterialId());
                s.setBatchNo(r.getBatchNo() != null ? r.getBatchNo() : "");
                s.setLocationId(r.getLocationId());
                s.setQuantity(r.getActualQuantity());
                s.setStatus("QUALIFIED");
                stockMapper.insert(s);
            }
        }
        task.setStatus("CONFIRMED");
        inventoryTaskMapper.updateById(task);
        log.info("盘点任务确认调整完成: taskId={}", taskId);
    }

    @Override
    public PageResult<InventoryTask> page(int pageNum, int pageSize) {
        Page<InventoryTask> p = inventoryTaskMapper.selectPage(
                new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<InventoryTask>().orderByDesc(InventoryTask::getCreateTime));
        return PageResult.of(p.getTotal(), pageNum, pageSize, p.getRecords());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTask(Long id) {
        InventoryTask task = inventoryTaskMapper.selectById(id);
        if (task == null) throw BusinessException.notFound("盘点任务不存在");
        if (!"CREATED".equals(task.getStatus())) throw BusinessException.badRequest("当前状态不可删除");
        inventoryTaskMapper.deleteById(id);
        log.info("盘点任务已删除: id={}", id);
    }

}