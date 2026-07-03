package com.example.zzwms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.zzwms.entity.OutboundDetail;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface OutboundDetailMapper extends BaseMapper<OutboundDetail> {

    @Select("SELECT d.material_id, SUM(d.quantity) AS total_qty " +
            "FROM outbound_detail d JOIN outbound h ON d.outbound_id = h.id AND h.deleted = 0 " +
            "WHERE h.status = 'APPROVED' AND d.deleted = 0 " +
            "AND h.outbound_date BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY d.material_id")
    List<Map<String, Object>> sumOutboundByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Select("SELECT d.material_id, d.barcode, d.batch_no, d.quantity, d.location_id, d.create_time, " +
            "h.outbound_no, h.type AS order_type, h.operator_id, " +
            "m.material_code, m.name AS material_name, l.name AS location_name " +
            "FROM outbound_detail d " +
            "JOIN outbound h ON d.outbound_id = h.id AND h.deleted = 0 " +
            "LEFT JOIN material m ON d.material_id = m.id " +
            "LEFT JOIN location l ON d.location_id = l.id " +
            "WHERE h.status = 'APPROVED' AND d.deleted = 0 " +
            "AND h.outbound_date BETWEEN #{startDate} AND #{endDate} " +
            "ORDER BY d.create_time DESC")
    List<Map<String, Object>> queryOutboundDetails(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Select("SELECT d.material_id, d.barcode, d.batch_no, d.quantity, d.location_id, d.create_time, " +
            "h.outbound_no, h.type AS order_type, h.operator_id, h.rd_project, h.sample_customer, h.returnable, " +
            "m.material_code, m.name AS material_name " +
            "FROM outbound_detail d " +
            "JOIN outbound h ON d.outbound_id = h.id AND h.deleted = 0 " +
            "LEFT JOIN material m ON d.material_id = m.id " +
            "WHERE h.status = 'APPROVED' AND d.deleted = 0 " +
            "AND h.type = #{type} AND h.outbound_date BETWEEN #{startDate} AND #{endDate} " +
            "ORDER BY d.create_time DESC")
    List<Map<String, Object>> queryOutboundDetailsByType(@Param("type") String type,
                                                          @Param("startDate") LocalDate startDate,
                                                          @Param("endDate") LocalDate endDate);

    @Select("SELECT d.material_id, SUM(d.quantity) AS total_qty, COUNT(DISTINCT h.id) AS order_count " +
            "FROM outbound_detail d JOIN outbound h ON d.outbound_id = h.id AND h.deleted = 0 " +
            "WHERE h.status = 'APPROVED' AND d.deleted = 0 AND h.type = #{type} " +
            "AND h.outbound_date BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY d.material_id")
    List<Map<String, Object>> sumOutboundByTypeAndDate(@Param("type") String type,
                                                        @Param("startDate") LocalDate startDate,
                                                        @Param("endDate") LocalDate endDate);
}
