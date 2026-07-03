package com.example.zzwms.controller;

import com.example.zzwms.dto.inbound.InboundCreateDto;
import com.example.zzwms.entity.Inbound;
import com.example.zzwms.service.InboundService;
import com.example.zzwms.vo.InboundDetailVo;
import com.example.zzwms.vo.PageResult;
import java.util.List;
import com.example.zzwms.vo.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

@Api(tags = "入库管理")
@RestController
@RequestMapping("/api/inbound")
public class InboundController {

    private final InboundService inboundService;

    public InboundController(InboundService inboundService) { this.inboundService = inboundService; }

    @ApiOperation("创建入库单")
    @PostMapping
    @PreAuthorize("hasAuthority('inbound.create') or hasRole('admin')")
    public R<Inbound> create(@Valid @RequestBody InboundCreateDto dto, Authentication auth) {
        Long operatorId = (Long) auth.getPrincipal();
        return R.ok(inboundService.create(dto, operatorId));
    }

    @ApiOperation("分页查询入库单")
    @GetMapping("/page")
    public R<PageResult<Inbound>> page(@RequestParam(defaultValue = "1") int pageNum,
                                       @RequestParam(defaultValue = "20") int pageSize,
                                       String type, String inboundNo, String status) {
        return R.ok(inboundService.page(pageNum, pageSize, type, inboundNo, status));
    }

    @ApiOperation("查询入库单详情")
    @GetMapping("/{id}")
    public R<Inbound> detail(@PathVariable Long id) {
        return R.ok(inboundService.getDetail(id));
    }

    @ApiOperation("提交入库单")
    @PutMapping("/{id}/submit")
    @PreAuthorize("hasAuthority('inbound.create') or hasRole('admin')")
    public R<Void> submit(@PathVariable Long id) {
        inboundService.submit(id);
        return R.ok();
    }

    @ApiOperation("审核入库单")
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('inbound.approve') or hasRole('admin')")
    public R<Void> approve(@PathVariable Long id) {
        inboundService.approve(id);
        return R.ok();
    }

    @ApiOperation("修改入库单（草稿状态）")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('inbound.create') or hasRole('admin')")
    public R<Void> update(@PathVariable Long id, @RequestBody InboundCreateDto dto) {
        inboundService.update(id, dto);
        return R.ok();
    }

    @ApiOperation("删除入库单（草稿状态）")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('inbound.create') or hasRole('admin')")
    public R<Void> delete(@PathVariable Long id) {
        inboundService.delete(id);
        return R.ok();
    }

    @ApiOperation("驳回入库单")
    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAuthority('inbound.approve') or hasRole('admin')")
    public R<Void> reject(@PathVariable Long id) {
        inboundService.reject(id);
        return R.ok();
    }

    @ApiOperation("入库单明细列表（含物料名称/库位名称）")
    @GetMapping("/{inboundId}/details")
    public R<List<InboundDetailVo>> details(@PathVariable Long inboundId) {
        return R.ok(inboundService.getDetails(inboundId));
    }

}