package com.example.zzwms.service;

import com.example.zzwms.dto.outbound.ApproveDto;
import com.example.zzwms.dto.outbound.OutboundCreateDto;
import com.example.zzwms.entity.Outbound;
import com.example.zzwms.vo.OutboundDetailVo;
import com.example.zzwms.vo.PageResult;
import java.util.List;

public interface OutboundService {
    Outbound create(OutboundCreateDto dto, Long operatorId);
    PageResult<Outbound> page(int pageNum, int pageSize, String type, String outboundNo, String status);
    Outbound getDetail(Long id);
    void approve(ApproveDto dto, Long approverId);
    void update(Long id, OutboundCreateDto dto);
    void delete(Long id);
    void reject(Long id);
    List<OutboundDetailVo> getDetails(Long outboundId);
}