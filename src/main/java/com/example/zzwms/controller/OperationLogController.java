package com.example.zzwms.controller;

import com.example.zzwms.entity.OperationLog;
import com.example.zzwms.service.OperationLogService;
import com.example.zzwms.vo.PageResult;
import com.example.zzwms.vo.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

@Api(tags = "操作日志")
@RestController
@RequestMapping("/api/operation-logs")
public class OperationLogController {

    private final OperationLogService operationLogService;

    public OperationLogController(OperationLogService operationLogService) {
        this.operationLogService = operationLogService;
    }

    @ApiOperation("操作日志分页查询")
    @GetMapping("/page")
    public R<PageResult<OperationLog>> page(@RequestParam(defaultValue = "1") int pageNum,
                                            @RequestParam(defaultValue = "20") int pageSize,
                                            @RequestParam(required = false) String entityType,
                                            @RequestParam(required = false) Long entityId) {
        return R.ok(operationLogService.page(pageNum, pageSize, entityType, entityId));
    }
}