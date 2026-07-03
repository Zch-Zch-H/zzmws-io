package com.example.zzwms.service;

import com.example.zzwms.dto.SupplierDto;
import com.example.zzwms.entity.Supplier;
import com.example.zzwms.vo.PageResult;
import java.util.List;

public interface SupplierService {
    PageResult<Supplier> page(int pageNum, int pageSize, String code, String name);
    Supplier getById(Long id);
    void create(SupplierDto dto);
    void update(Long id, SupplierDto dto);
    void delete(Long id);
    List<Supplier> list();
}
