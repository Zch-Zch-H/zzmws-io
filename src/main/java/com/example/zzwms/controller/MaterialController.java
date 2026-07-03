package com.example.zzwms.controller;

import com.example.zzwms.dto.MaterialDto;
import com.example.zzwms.entity.Material;
import com.example.zzwms.service.MaterialService;
import com.example.zzwms.vo.PageResult;
import java.util.List;
import com.example.zzwms.vo.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

@Api(tags = "物料管理")
@RestController
@RequestMapping("/api/materials")
public class MaterialController {

    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) { this.materialService = materialService; }

    @ApiOperation("分页查询物料")
    @GetMapping("/page")
    public R<PageResult<Material>> page(@RequestParam(defaultValue = "1") int pageNum,
                                        @RequestParam(defaultValue = "20") int pageSize,
                                        String materialCode, String name, String category) {
        return R.ok(materialService.page(pageNum, pageSize, materialCode, name, category));
    }

    @ApiOperation("根据ID查询物料")
    @GetMapping("/{id}")
    public R<Material> getById(@PathVariable Long id) {
        return R.ok(materialService.getById(id));
    }

    @ApiOperation("根据条码查询物料")
    @GetMapping("/barcode/{barcode}")
    public R<Material> getByBarcode(@PathVariable String barcode) {
        return R.ok(materialService.getByBarcode(barcode));
    }

    @ApiOperation("新增物料")
    @PostMapping
    @PreAuthorize("hasAuthority('materials.add') or hasRole('admin')")
    public R<Void> create(@Valid @RequestBody MaterialDto dto) {
        materialService.create(dto);
        return R.ok();
    }

    @ApiOperation("修改物料")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('materials.edit') or hasRole('admin')")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody MaterialDto dto) {
        materialService.update(id, dto);
        return R.ok();
    }

    @ApiOperation("删除物料")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('materials.delete') or hasRole('admin')")
    public R<Void> delete(@PathVariable Long id) {
        materialService.delete(id);
        return R.ok();
    }

    @ApiOperation("导入物料(Excel)")
    @PostMapping("/import")
    @PreAuthorize("hasAuthority('materials.add') or hasRole('admin')")
    public R<String> importExcel(@RequestParam("file") MultipartFile file) {
        return R.ok(materialService.importExcel(file));
    }

    @ApiOperation("导出物料(Excel)")
    @GetMapping("/export")
    public void export(String materialCode, String name, String category, HttpServletResponse response) {
        materialService.exportExcel(materialCode, name, category, response);
    }

    @ApiOperation("物料下拉列表")
    @GetMapping("/list")
    public R<List<Material>> list() {
        return R.ok(materialService.list());
    }

}
