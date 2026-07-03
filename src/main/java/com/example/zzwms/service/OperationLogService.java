package com.example.zzwms.service;

import com.example.zzwms.entity.OperationLog;
import com.example.zzwms.vo.PageResult;

public interface OperationLogService {
    void log(OperationLog operationLog);
    PageResult<OperationLog> page(int pageNum, int pageSize, String entityType, Long entityId);
}