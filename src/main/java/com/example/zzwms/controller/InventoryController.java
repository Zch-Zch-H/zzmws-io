package com.example.zzwms.controller;

import com.example.zzwms.dto.inventory.InventoryTaskDto;
import com.example.zzwms.entity.InventoryResult;
import com.example.zzwms.entity.InventoryTask;
import com.example.zzwms.service.InventoryService;
import com.example.zzwms.vo.PageResult;
import com.example.zzwms.vo.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

@Api(tags = "盘点管理")
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) { this.inventoryService = inventoryService; }

    @ApiOperation("创建盘点任务")
    @PostMapping("/task")
    @PreAuthorize("hasAuthority('inventory.create') or hasRole('admin')")
    public R<InventoryTask> createTask(@Valid @RequestBody InventoryTaskDto dto) {
        return R.ok(inventoryService.createTask(dto));
    }

    @ApiOperation("盘点任务列表")
    @GetMapping("/task/page")
    public R<PageResult<InventoryTask>> taskPage(@RequestParam(defaultValue = "1") int pageNum,
                                                  @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(inventoryService.page(pageNum, pageSize));
    }

    @ApiOperation("盘点任务详情")
    @GetMapping("/task/{taskId}")
    public R<InventoryTask> taskDetail(@PathVariable Long taskId) {
        return R.ok(inventoryService.getById(taskId));
    }

    @ApiOperation("导出盘点表")
    @GetMapping("/task/{taskId}/export")
    public void exportTask(@PathVariable Long taskId, HttpServletResponse response) {
        inventoryService.exportTask(taskId, response);
    }

    @ApiOperation("导入实盘结果")
    @PostMapping("/task/{taskId}/import")
    @PreAuthorize("hasAuthority('inventory.create') or hasRole('admin')")
    public R<Void> importResult(@PathVariable Long taskId, @RequestParam("file") MultipartFile file) {
        inventoryService.importResult(taskId, file);
        return R.ok();
    }

    @ApiOperation("查看差异明细")
    @GetMapping("/task/{taskId}/differences")
    public R<List<InventoryResult>> differences(@PathVariable Long taskId) {
        return R.ok(inventoryService.getDifferences(taskId));
    }

    @ApiOperation("确认调整")
    @PostMapping("/task/{taskId}/confirm")
    @PreAuthorize("hasAuthority('inventory.confirm') or hasRole('admin')")
    public R<Void> confirm(@PathVariable Long taskId) {
        inventoryService.confirmAdjustment(taskId);
        return R.ok();
    }

    @ApiOperation("删除盘点任务")
    @DeleteMapping("/task/{id}")
    @PreAuthorize("hasAuthority('inventory.create') or hasRole('admin')")
    public R<Void> deleteTask(@PathVariable Long id) {
        inventoryService.deleteTask(id);
        return R.ok();
    }

}