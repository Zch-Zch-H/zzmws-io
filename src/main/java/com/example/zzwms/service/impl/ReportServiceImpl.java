package com.example.zzwms.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.zzwms.entity.Material;
import com.example.zzwms.entity.User;
import com.example.zzwms.mapper.*;
import com.example.zzwms.service.ReportService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {

    private final InboundMapper inboundMapper;
    private final InboundDetailMapper inboundDetailMapper;
    private final OutboundMapper outboundMapper;
    private final OutboundDetailMapper outboundDetailMapper;
    private final StockMapper stockMapper;
    private final MaterialMapper materialMapper;
    private final UserMapper userMapper;

    public ReportServiceImpl(InboundMapper inboundMapper, InboundDetailMapper inboundDetailMapper,
                             OutboundMapper outboundMapper, OutboundDetailMapper outboundDetailMapper,
                             StockMapper stockMapper, MaterialMapper materialMapper, UserMapper userMapper) {
        this.inboundMapper = inboundMapper;
        this.inboundDetailMapper = inboundDetailMapper;
        this.outboundMapper = outboundMapper;
        this.outboundDetailMapper = outboundDetailMapper;
        this.stockMapper = stockMapper;
        this.materialMapper = materialMapper;
        this.userMapper = userMapper;
    }

    @Override
    public List<Map<String, Object>> inventoryLedger(LocalDate startDate, LocalDate endDate, String category, String materialCode) {
        // 查询物料列表
        List<Material> materials = materialMapper.selectList(
                new LambdaQueryWrapper<Material>()
                        .eq(StrUtil.isNotBlank(category), Material::getCategory, category)
                        .like(StrUtil.isNotBlank(materialCode), Material::getMaterialCode, materialCode)
        );

        // 当前库存汇总
        List<Map<String, Object>> stockList = stockMapper.selectAllGroupByMaterial();
        Map<Long, BigDecimal> stockMap = new HashMap<>();
        for (Map<String, Object> s : stockList) {
            stockMap.put(toLong(s.get("material_id")), toDecimal(s.get("total_qty")));
        }

        // 期间入库汇总
        List<Map<String, Object>> inboundSum = inboundDetailMapper.sumInboundByDateRange(startDate, endDate);
        Map<Long, BigDecimal> inboundMap = new HashMap<>();
        for (Map<String, Object> s : inboundSum) {
            inboundMap.put(toLong(s.get("material_id")), toDecimal(s.get("total_qty")));
        }

        // 期间出库汇总
        List<Map<String, Object>> outboundSum = outboundDetailMapper.sumOutboundByDateRange(startDate, endDate);
        Map<Long, BigDecimal> outboundMap = new HashMap<>();
        for (Map<String, Object> s : outboundSum) {
            outboundMap.put(toLong(s.get("material_id")), toDecimal(s.get("total_qty")));
        }

        // 组装台账
        List<Map<String, Object>> result = new ArrayList<>();
        for (Material m : materials) {
            BigDecimal curStock = stockMap.getOrDefault(m.getId(), BigDecimal.ZERO);
            BigDecimal inQty = inboundMap.getOrDefault(m.getId(), BigDecimal.ZERO);
            BigDecimal outQty = outboundMap.getOrDefault(m.getId(), BigDecimal.ZERO);
            BigDecimal beginQty = curStock.subtract(inQty).add(outQty);
            if (beginQty.compareTo(BigDecimal.ZERO) < 0) beginQty = BigDecimal.ZERO;

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("materialCode", m.getMaterialCode());
            row.put("materialName", m.getName());
            row.put("spec", m.getSpec());
            row.put("unit", m.getUnit());
            row.put("category", m.getCategory());
            row.put("beginQuantity", beginQty);
            row.put("inQuantity", inQty);
            row.put("outQuantity", outQty);
            row.put("endQuantity", curStock);
            result.add(row);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> transactionFlow(LocalDate startDate, LocalDate endDate, List<String> types, String materialCode) {
        List<Map<String, Object>> flowItems = new ArrayList<>();

        // 入库流水
        List<Map<String, Object>> ins = inboundDetailMapper.queryInboundDetails(startDate, endDate);
        for (Map<String, Object> item : ins) {
            renameKey(item, "inbound_no", "orderNo");
            renameKey(item, "order_type", "orderType");
            item.putIfAbsent("orderType", "INBOUND");
            flowItems.add(item);
        }

        // 出库流水
        List<Map<String, Object>> outs = outboundDetailMapper.queryOutboundDetails(startDate, endDate);
        for (Map<String, Object> item : outs) {
            renameKey(item, "outbound_no", "orderNo");
            renameKey(item, "order_type", "orderType");
            item.putIfAbsent("orderType", "OUTBOUND");
            flowItems.add(item);
        }

        // 过滤类型
        if (types != null && !types.isEmpty()) {
            flowItems = flowItems.stream()
                    .filter(item -> types.contains(item.get("orderType")))
                    .collect(Collectors.toList());
        }

        // 过滤物料
        if (StrUtil.isNotBlank(materialCode)) {
            flowItems = flowItems.stream()
                    .filter(item -> materialCode.equals(item.get("material_code")))
                    .collect(Collectors.toList());
        }

        // 填充操作人名称
        Set<Long> operatorIds = flowItems.stream()
                .map(item -> toLong(item.get("operator_id")))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (!operatorIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(new ArrayList<>(operatorIds));
            Map<Long, String> userMap = users.stream()
                    .collect(Collectors.toMap(User::getId, u -> u.getRealName() != null ? u.getRealName() : u.getUsername(), (a, b) -> a));
            for (Map<String, Object> item : flowItems) {
                Long uid = toLong(item.get("operator_id"));
                item.put("createBy", userMap.getOrDefault(uid, String.valueOf(uid)));
            }
        }

        // 按时间倒序
        flowItems.sort((a, b) -> {
            String ta = String.valueOf(a.getOrDefault("create_time", ""));
            String tb = String.valueOf(b.getOrDefault("create_time", ""));
            return tb.compareTo(ta);
        });

        // 重命名输出字段
        String[][] fieldMap = {
                {"create_time", "createTime"},
                {"material_code", "materialCode"},
                {"material_name", "materialName"},
                {"batch_no", "batchNo"},
                {"location_name", "locationName"},
        };
        for (Map<String, Object> item : flowItems) {
            for (String[] fm : fieldMap) renameKey(item, fm[0], fm[1]);
            // handle quantity
            if (item.containsKey("quantity") && item.get("quantity") instanceof BigDecimal) {
                item.put("quantity", ((BigDecimal) item.get("quantity")).stripTrailingZeros().toPlainString());
            }
        }

        return flowItems;
    }

    @Override
    public List<Map<String, Object>> rdConsumption(LocalDate startDate, LocalDate endDate, String project) {
        List<Map<String, Object>> list = outboundDetailMapper.queryOutboundDetailsByType("RD", startDate, endDate);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Map<String, Object> item : list) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("project", item.get("rd_project"));
            row.put("purpose", item.get("remark") != null ? item.get("remark") : "-");
            row.put("materialCode", item.get("material_code"));
            row.put("materialName", item.get("material_name"));
            row.put("quantity", toDecimal(item.get("quantity")).stripTrailingZeros().toPlainString());
            row.put("unitPrice", "-");
            row.put("totalAmount", "-");
            result.add(row);
        }

        // 按项目筛选
        if (StrUtil.isNotBlank(project)) {
            result = result.stream()
                    .filter(r -> project.equals(r.get("project")))
                    .collect(Collectors.toList());
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> sampleUsage(LocalDate startDate, LocalDate endDate, String customerName) {
        List<Map<String, Object>> list = outboundDetailMapper.queryOutboundDetailsByType("SAMPLE", startDate, endDate);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Map<String, Object> item : list) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("customer", item.get("sample_customer"));
            row.put("purpose", item.get("remark") != null ? item.get("remark") : "-");
            row.put("materialName", item.get("material_name"));
            row.put("quantity", toDecimal(item.get("quantity")).stripTrailingZeros().toPlainString());
            row.put("isReturned", item.get("returnable") != null && "1".equals(String.valueOf(item.get("returnable"))) ? "是" : "否");
            result.add(row);
        }

        // 按客户筛选
        if (StrUtil.isNotBlank(customerName)) {
            result = result.stream()
                    .filter(r -> customerName.equals(r.get("customer")))
                    .collect(Collectors.toList());
        }
        return result;
    }

    // --- helpers ---

    private Long toLong(Object val) {
        if (val == null) return null;
        if (val instanceof Number) return ((Number) val).longValue();
        try { return Long.valueOf(String.valueOf(val)); } catch (Exception e) { return null; }
    }

    private BigDecimal toDecimal(Object val) {
        if (val == null) return BigDecimal.ZERO;
        if (val instanceof BigDecimal) return (BigDecimal) val;
        try { return new BigDecimal(String.valueOf(val)); } catch (Exception e) { return BigDecimal.ZERO; }
    }

    private void renameKey(Map<String, Object> map, String oldKey, String newKey) {
        if (map.containsKey(oldKey)) {
            map.put(newKey, map.remove(oldKey));
        }
    }
}