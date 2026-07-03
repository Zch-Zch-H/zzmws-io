package com.example.zzwms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.zzwms.entity.OperationLog;
import com.example.zzwms.mapper.OperationLogMapper;
import com.example.zzwms.service.OperationLogService;
import com.example.zzwms.vo.PageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class OperationLogServiceImpl implements OperationLogService {

    private final OperationLogMapper operationLogMapper;

    public OperationLogServiceImpl(OperationLogMapper operationLogMapper) {
        this.operationLogMapper = operationLogMapper;
    }

    @Override
    public void log(OperationLog operationLog) {
        operationLogMapper.insert(operationLog);
    }

    @Override
    public PageResult<OperationLog> page(int pageNum, int pageSize, String entityType, Long entityId) {
        LambdaQueryWrapper<OperationLog> w = new LambdaQueryWrapper<OperationLog>()
                .eq(entityType != null, OperationLog::getEntityType, entityType)
                .eq(entityId != null, OperationLog::getEntityId, entityId)
                .orderByDesc(OperationLog::getCreateTime);
        Page<OperationLog> p = operationLogMapper.selectPage(new Page<>(pageNum, pageSize), w);
        return PageResult.of(p.getTotal(), pageNum, pageSize, p.getRecords());
    }
}