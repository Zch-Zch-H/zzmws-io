package com.example.zzwms.controller;

import com.example.zzwms.dto.CustomerDto;
import com.example.zzwms.entity.Customer;
import com.example.zzwms.service.CustomerService;
import com.example.zzwms.vo.PageResult;
import com.example.zzwms.vo.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;

@Api(tags = "客户管理")
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) { this.customerService = customerService; }

    @ApiOperation("分页查询客户")
    @GetMapping("/page")
    public R<PageResult<Customer>> page(@RequestParam(defaultValue = "1") int pageNum,
                                        @RequestParam(defaultValue = "20") int pageSize,
                                        String code, String name) {
        return R.ok(customerService.page(pageNum, pageSize, code, name));
    }

    @ApiOperation("获取所有客户")
    @GetMapping("/list")
    public R<List<Customer>> list() {
        return R.ok(customerService.list());
    }

    @ApiOperation("新增客户")
    @PostMapping
    @PreAuthorize("hasAuthority('customer.add') or hasRole('admin')")
    public R<Void> create(@Valid @RequestBody CustomerDto dto) {
        customerService.create(dto);
        return R.ok();
    }

    @ApiOperation("修改客户")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('customer.edit') or hasRole('admin')")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody CustomerDto dto) {
        customerService.update(id, dto);
        return R.ok();
    }

    @ApiOperation("删除客户")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('customer.delete') or hasRole('admin')")
    public R<Void> delete(@PathVariable Long id) {
        customerService.delete(id);
        return R.ok();
    }

    @ApiOperation("客户详情")
    @GetMapping("/{id}")
    public R<Customer> getById(@PathVariable Long id) {
        return R.ok(customerService.getById(id));
    }

}
