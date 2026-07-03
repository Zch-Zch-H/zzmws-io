package com.example.zzwms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.zzwms.entity.Stock;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface StockMapper extends BaseMapper<Stock> {

    @Select("SELECT COALESCE(SUM(quantity), 0) FROM stock WHERE material_id = #{materialId} AND deleted = 0")
    BigDecimal selectTotalByMaterialId(Long materialId);

    @Select("SELECT material_id, COALESCE(SUM(quantity), 0) AS total_qty FROM stock WHERE deleted = 0 GROUP BY material_id")
    List<Map<String, Object>> selectAllGroupByMaterial();

    @Select("SELECT m.category, l.area, COUNT(s.id) AS stockCount, COALESCE(SUM(s.quantity),0) AS totalQty " +
            "FROM stock s " +
            "LEFT JOIN material m ON s.material_id = m.id " +
            "LEFT JOIN location l ON s.location_id = l.id " +
            "WHERE s.deleted = 0 " +
            "GROUP BY m.category, l.area WITH ROLLUP")
    List<Map<String, Object>> selectSummary();

    @Select("SELECT m.id AS materialId, m.material_code AS materialCode, m.name AS materialName, " +
            "m.spec, m.unit, m.safe_stock_min AS safeMin, COALESCE(t.totalQty,0) AS currentQty " +
            "FROM material m " +
            "LEFT JOIN (SELECT material_id, SUM(quantity) AS totalQty FROM stock WHERE deleted = 0 AND status = 'QUALIFIED' GROUP BY material_id) t ON m.id = t.material_id " +
            "WHERE m.deleted = 0 AND (t.totalQty IS NULL OR t.totalQty < m.safe_stock_min)")
    List<Map<String, Object>> selectLowStock();

    @Select("SELECT s.id, s.material_id AS materialId, s.batch_no AS batchNo, s.quantity, " +
            "s.expiry_date AS expiryDate, l.name AS locationName, " +
            "m.material_code AS materialCode, m.name AS materialName, " +
            "DATEDIFF(s.expiry_date, CURDATE()) AS remainingDays " +
            "FROM stock s " +
            "LEFT JOIN material m ON s.material_id = m.id " +
            "LEFT JOIN location l ON s.location_id = l.id " +
            "WHERE s.deleted = 0 AND s.status = 'QUALIFIED' " +
            "AND s.expiry_date IS NOT NULL " +
            "AND s.expiry_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL #{withinDays} DAY) " +
            "ORDER BY s.expiry_date")
    List<Map<String, Object>> selectExpiring(@Param("withinDays") int withinDays);
}
