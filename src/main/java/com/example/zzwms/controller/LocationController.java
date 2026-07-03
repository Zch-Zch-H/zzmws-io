package com.example.zzwms.controller;

import com.example.zzwms.dto.LocationDto;
import com.example.zzwms.entity.Location;
import com.example.zzwms.service.LocationService;
import com.example.zzwms.vo.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Api(tags = "库位管理")
@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) { this.locationService = locationService; }

    @ApiOperation("获取库位树")
    @GetMapping("/tree")
    public R<List<Location>> tree() {
        return R.ok(locationService.getTree());
    }

    @ApiOperation("新增库位")
    @PostMapping
    @PreAuthorize("hasAuthority('location.add') or hasRole('admin')")
    public R<Void> create(@RequestBody LocationDto dto) {
        locationService.create(dto);
        return R.ok();
    }

    @ApiOperation("修改库位")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('location.edit') or hasRole('admin')")
    public R<Void> update(@PathVariable Long id, @RequestBody LocationDto dto) {
        locationService.update(id, dto);
        return R.ok();
    }

    @ApiOperation("删除库位")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('location.delete') or hasRole('admin')")
    public R<Void> delete(@PathVariable Long id) {
        locationService.delete(id);
        return R.ok();
    }

    @ApiOperation("库位详情")
    @GetMapping("/{id}")
    public R<Location> getById(@PathVariable Long id) {
        return R.ok(locationService.getById(id));
    }

    @ApiOperation("库位列表（扁平结构）")
    @GetMapping("/list")
    public R<List<Location>> list() {
        return R.ok(locationService.list());
    }

}
