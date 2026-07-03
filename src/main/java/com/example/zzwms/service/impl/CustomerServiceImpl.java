package com.example.zzwms.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.zzwms.dto.CustomerDto;
import com.example.zzwms.entity.Customer;
import com.example.zzwms.handler.BusinessException;
import com.example.zzwms.mapper.CustomerMapper;
import com.example.zzwms.service.CustomerService;
import com.example.zzwms.vo.PageResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CustomerServiceImpl implements CustomerService {
    private final CustomerMapper customerMapper;
    public CustomerServiceImpl(CustomerMapper customerMapper) { this.customerMapper = customerMapper; }

    @Override
    public Customer getById(Long id) {
        Customer c = customerMapper.selectById(id);
        if (c == null) throw BusinessException.notFound("客户不存在");
        return c;
    }

    @Override
    public PageResult<Customer> page(int pageNum, int pageSize, String code, String name) {
        LambdaQueryWrapper<Customer> w = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(code)) w.like(Customer::getCustomerCode, code);
        if (StrUtil.isNotBlank(name)) w.like(Customer::getName, name);
        w.orderByDesc(Customer::getCreateTime);
        Page<Customer> p = customerMapper.selectPage(new Page<>(pageNum, pageSize), w);
        return PageResult.of(p.getTotal(), pageNum, pageSize, p.getRecords());
    }

    @Override @Transactional
    public void create(CustomerDto dto) {
        Customer c = new Customer(); copyProps(dto, c); customerMapper.insert(c);
    }

    @Override @Transactional
    public void update(Long id, CustomerDto dto) {
        Customer c = customerMapper.selectById(id);
        if (c == null) throw BusinessException.notFound("客户不存在");
        copyProps(dto, c); customerMapper.updateById(c);
    }

    @Override @Transactional
    public void delete(Long id) { customerMapper.deleteById(id); }

    @Override
    public List<Customer> list() { return customerMapper.selectList(null); }

    private void copyProps(CustomerDto dto, Customer c) {
        c.setCustomerCode(dto.getCustomerCode()); c.setName(dto.getName());
        c.setContact(dto.getContact()); c.setPhone(dto.getPhone());
        c.setAddress(dto.getAddress()); c.setStatus(dto.getStatus());
    }
}
