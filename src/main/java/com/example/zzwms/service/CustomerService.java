package com.example.zzwms.service;

import com.example.zzwms.dto.CustomerDto;
import com.example.zzwms.entity.Customer;
import com.example.zzwms.vo.PageResult;
import java.util.List;

public interface CustomerService {
    PageResult<Customer> page(int pageNum, int pageSize, String code, String name);
    Customer getById(Long id);
    void create(CustomerDto dto);
    void update(Long id, CustomerDto dto);
    void delete(Long id);
    List<Customer> list();
}
