package com.example.zzwms.controller;
import org.springframework.security.access.prepost.PreAuthorize;

import com.example.zzwms.dto.SupplierDto;
import com.example.zzwms.entity.Supplier;
import com.example.zzwms.service.SupplierService;
import com.example.zzwms.vo.PageResult;
import com.example.zzwms.vo.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;

@Api(tags = "供应商管理")
@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) { this.supplierService = supplierService; }

    @ApiOperation("分页查询供应商")
    @GetMapping("/page")
    public R<PageResult<Supplier>> page(@RequestParam(defaultValue = "1") int pageNum,
                                        @RequestParam(defaultValue = "20") int pageSize,
                                        String code, String name) {
        return R.ok(supplierService.page(pageNum, pageSize, code, name));
    }

    @ApiOperation("获取所有供应商")
    @GetMapping("/list")
    public R<List<Supplier>> list() {
        return R.ok(supplierService.list());
    }

    @ApiOperation("新增供应商")
    @PostMapping
    @PreAuthorize("hasAuthority('supplier.add') or hasRole('admin')")
    public R<Void> create(@Valid @RequestBody SupplierDto dto) {
        supplierService.create(dto);
        return R.ok();
    }

    @ApiOperation("修改供应商")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('supplier.edit') or hasRole('admin')")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody SupplierDto dto) {
        supplierService.update(id, dto);
        return R.ok();
    }

    @ApiOperation("删除供应商")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('supplier.delete') or hasRole('admin')")
    public R<Void> delete(@PathVariable Long id) {
        supplierService.delete(id);
        return R.ok();
    }

    @ApiOperation("供应商详情")
    @GetMapping("/{id}")
    public R<Supplier> getById(@PathVariable Long id) {
        return R.ok(supplierService.getById(id));
    }

}

