package com.example.zzwms.service;

import com.example.zzwms.dto.inbound.InboundCreateDto;
import com.example.zzwms.entity.Inbound;
import com.example.zzwms.vo.InboundDetailVo;
import com.example.zzwms.vo.PageResult;
import java.util.List;

public interface InboundService {
    Inbound create(InboundCreateDto dto, Long operatorId);
    PageResult<Inbound> page(int pageNum, int pageSize, String type, String inboundNo, String status);
    Inbound getDetail(Long id);
    void submit(Long id);
    void approve(Long id);
    void update(Long id, InboundCreateDto dto);
    void delete(Long id);
    void reject(Long id);
    List<InboundDetailVo> getDetails(Long inboundId);
}