package com.example.zzwms.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.zzwms.dto.SupplierDto;
import com.example.zzwms.entity.Supplier;
import com.example.zzwms.handler.BusinessException;
import com.example.zzwms.mapper.SupplierMapper;
import com.example.zzwms.service.SupplierService;
import com.example.zzwms.vo.PageResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class SupplierServiceImpl implements SupplierService {
    private final SupplierMapper supplierMapper;
    public SupplierServiceImpl(SupplierMapper supplierMapper) { this.supplierMapper = supplierMapper; }

    @Override
    public Supplier getById(Long id) {
        Supplier s = supplierMapper.selectById(id);
        if (s == null) throw BusinessException.notFound("供应商不存在");
        return s;
    }

    @Override
    public PageResult<Supplier> page(int pageNum, int pageSize, String code, String name) {
        LambdaQueryWrapper<Supplier> w = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(code)) w.like(Supplier::getSupplierCode, code);
        if (StrUtil.isNotBlank(name)) w.like(Supplier::getName, name);
        w.orderByDesc(Supplier::getCreateTime);
        Page<Supplier> p = supplierMapper.selectPage(new Page<>(pageNum, pageSize), w);
        return PageResult.of(p.getTotal(), pageNum, pageSize, p.getRecords());
    }

    @Override @Transactional
    public void create(SupplierDto dto) {
        Supplier s = new Supplier(); copyProps(dto, s); supplierMapper.insert(s);
    }

    @Override @Transactional
    public void update(Long id, SupplierDto dto) {
        Supplier s = supplierMapper.selectById(id);
        if (s == null) throw BusinessException.notFound("供应商不存在");
        copyProps(dto, s); supplierMapper.updateById(s);
    }

    @Override @Transactional
    public void delete(Long id) { supplierMapper.deleteById(id); }

    @Override
    public List<Supplier> list() { return supplierMapper.selectList(null); }

    private void copyProps(SupplierDto dto, Supplier s) {
        s.setSupplierCode(dto.getSupplierCode()); s.setName(dto.getName());
        s.setContact(dto.getContact()); s.setPhone(dto.getPhone());
        s.setAddress(dto.getAddress()); s.setStatus(dto.getStatus());
    }
}
