package com.example.zzwms.controller;

import com.example.zzwms.dto.outbound.ApproveDto;
import com.example.zzwms.dto.outbound.OutboundCreateDto;
import com.example.zzwms.entity.Outbound;
import com.example.zzwms.service.OutboundService;
import com.example.zzwms.vo.OutboundDetailVo;
import com.example.zzwms.vo.PageResult;
import java.util.List;
import com.example.zzwms.vo.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

@Api(tags = "出库管理")
@RestController
@RequestMapping("/api/outbound")
public class OutboundController {

    private final OutboundService outboundService;

    public OutboundController(OutboundService outboundService) { this.outboundService = outboundService; }

    @ApiOperation("创建出库单")
    @PostMapping
    @PreAuthorize("hasAuthority('outbound.create') or hasRole('admin')")
    public R<Outbound> create(@Valid @RequestBody OutboundCreateDto dto, Authentication auth) {
        Long operatorId = (Long) auth.getPrincipal();
        return R.ok(outboundService.create(dto, operatorId));
    }

    @ApiOperation("分页查询出库单")
    @GetMapping("/page")
    public R<PageResult<Outbound>> page(@RequestParam(defaultValue = "1") int pageNum,
                                        @RequestParam(defaultValue = "20") int pageSize,
                                        String type, String outboundNo, String status) {
        return R.ok(outboundService.page(pageNum, pageSize, type, outboundNo, status));
    }

    @ApiOperation("查询出库单详情")
    @GetMapping("/{id}")
    public R<Outbound> detail(@PathVariable Long id) {
        return R.ok(outboundService.getDetail(id));
    }

    @ApiOperation("审批出库单")
    @PutMapping("/approve")
    @PreAuthorize("hasAuthority('outbound.approve') or hasRole('admin')")
    public R<Void> approve(@Valid @RequestBody ApproveDto dto, Authentication auth) {
        Long approverId = (Long) auth.getPrincipal();
        outboundService.approve(dto, approverId);
        return R.ok();
    }

    @ApiOperation("修改出库单（草稿/待审批/已拒绝状态）")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('outbound.create') or hasRole('admin')")
    public R<Void> update(@PathVariable Long id, @RequestBody OutboundCreateDto dto) {
        outboundService.update(id, dto);
        return R.ok();
    }

    @ApiOperation("删除出库单（草稿/待审批/已拒绝状态）")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('outbound.create') or hasRole('admin')")
    public R<Void> delete(@PathVariable Long id) {
        outboundService.delete(id);
        return R.ok();
    }

    @ApiOperation("驳回出库单")
    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAuthority('outbound.approve') or hasRole('admin')")
    public R<Void> reject(@PathVariable Long id) {
        outboundService.reject(id);
        return R.ok();
    }

    @ApiOperation("出库单明细列表（含物料名称/库位名称）")
    @GetMapping("/{outboundId}/details")
    public R<List<OutboundDetailVo>> details(@PathVariable Long outboundId) {
        return R.ok(outboundService.getDetails(outboundId));
    }

}