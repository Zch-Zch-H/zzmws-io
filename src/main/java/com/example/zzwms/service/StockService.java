package com.example.zzwms.service;

import com.example.zzwms.dto.inventory.StockAdjustDto;
import com.example.zzwms.dto.inventory.StockMoveDto;
import com.example.zzwms.entity.StockMove;
import com.example.zzwms.vo.StockVo;
import com.example.zzwms.vo.PageResult;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

public interface StockService {
    PageResult<StockVo> page(int pageNum, int pageSize, Long materialId, String barcode, Long locationId, String status);
    void move(StockMoveDto dto, Long operatorId);
    void adjust(StockAdjustDto dto, Long operatorId);
    void exportExcel(Long materialId, String barcode, Long locationId, String status, HttpServletResponse response);
    PageResult<StockMove> movePage(int pageNum, int pageSize);
    StockVo getStockById(Long id);
    List<Map<String, Object>> summary();
    List<Map<String, Object>> lowStock();
    List<Map<String, Object>> expiring(int withinDays);
}