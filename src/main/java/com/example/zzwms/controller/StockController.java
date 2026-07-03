package com.example.zzwms.controller;

import com.example.zzwms.dto.inventory.StockAdjustDto;
import com.example.zzwms.dto.inventory.StockMoveDto;
import com.example.zzwms.entity.Stock;
import com.example.zzwms.service.StockService;
import com.example.zzwms.vo.PageResult;
import java.util.List;
import java.util.Map;
import com.example.zzwms.vo.R;
import com.example.zzwms.entity.StockMove;
import com.example.zzwms.vo.StockVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

@Api(tags = "库存管理")
@RestController
@RequestMapping("/api/stock")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) { this.stockService = stockService; }

    @ApiOperation("分页查询库存")
    @GetMapping("/page")
    public R<PageResult<StockVo>> page(@RequestParam(defaultValue = "1") int pageNum,
                                        @RequestParam(defaultValue = "20") int pageSize,
                                        Long materialId, String barcode, Long locationId, String status) {
        return R.ok(stockService.page(pageNum, pageSize, materialId, barcode, locationId, status));
    }

    @ApiOperation("库存移动")
    @PostMapping("/move")
    @PreAuthorize("hasAuthority('stock.move') or hasRole('admin')")
    public R<Void> move(@RequestBody StockMoveDto dto, Authentication auth) {
        Long operatorId = (Long) auth.getPrincipal();
        stockService.move(dto, operatorId);
        return R.ok();
    }

    @ApiOperation("库存调整（盘盈/盘亏/纠正）")
    @PostMapping("/adjust")
    @PreAuthorize("hasAuthority('stock.adjust') or hasRole('admin')")
    public R<Void> adjust(@Valid @RequestBody StockAdjustDto dto, Authentication auth) {
        Long operatorId = (Long) auth.getPrincipal();
        stockService.adjust(dto, operatorId);
        return R.ok();
    }

    @ApiOperation("导出库存")
    @GetMapping("/export")
    public void export(Long materialId, String barcode, Long locationId, String status, HttpServletResponse response) {
        stockService.exportExcel(materialId, barcode, locationId, status, response);
    }

    @ApiOperation("调拨记录分页")
    @GetMapping("/move/page")
    public R<PageResult<StockMove>> movePage(@RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(stockService.movePage(pageNum, pageSize));
    }

    @ApiOperation("库存详情")
    @GetMapping("/{id}")
    public R<StockVo> getById(@PathVariable Long id) {
        return R.ok(stockService.getStockById(id));
    }

    @ApiOperation("库存汇总（按分类/库区）")
    @GetMapping("/summary")
    public R<List<Map<String, Object>>> summary() {
        return R.ok(stockService.summary());
    }

    @ApiOperation("低库存预警")
    @GetMapping("/low-stock")
    public R<List<Map<String, Object>>> lowStock() {
        return R.ok(stockService.lowStock());
    }

    @ApiOperation("临期预警")
    @GetMapping("/expiring")
    public R<List<Map<String, Object>>> expiring(@RequestParam(defaultValue = "30") int days) {
        return R.ok(stockService.expiring(days));
    }

}