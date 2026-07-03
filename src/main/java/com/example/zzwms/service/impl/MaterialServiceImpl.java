package com.example.zzwms.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.zzwms.dto.MaterialDto;
import com.example.zzwms.entity.Material;
import com.example.zzwms.entity.Stock;
import com.example.zzwms.handler.BusinessException;
import com.example.zzwms.mapper.MaterialMapper;
import com.example.zzwms.mapper.StockMapper;
import com.example.zzwms.service.MaterialService;
import com.example.zzwms.vo.PageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

@Slf4j
@Service
public class MaterialServiceImpl implements MaterialService {

    private final MaterialMapper materialMapper;
    private final StockMapper stockMapper;

    public MaterialServiceImpl(MaterialMapper materialMapper, StockMapper stockMapper) {
        this.materialMapper = materialMapper;
        this.stockMapper = stockMapper;
    }

    @Override
    public PageResult<Material> page(int pageNum, int pageSize, String materialCode, String name, String category) {
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(materialCode)) wrapper.like(Material::getMaterialCode, materialCode);
        if (StrUtil.isNotBlank(name)) wrapper.like(Material::getName, name);
        if (StrUtil.isNotBlank(category)) wrapper.eq(Material::getCategory, category);
        wrapper.orderByDesc(Material::getCreateTime);

        Page<Material> page = materialMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getTotal(), pageNum, pageSize, page.getRecords());
    }

    @Override
    public List<Material> list() {
        return materialMapper.selectList(null);
    }

    @Override
    public Material getById(Long id) {
        Material m = materialMapper.selectById(id);
        if (m == null) throw BusinessException.notFound("物料不存在");
        return m;
    }

    @Override
    public Material getByBarcode(String barcode) {
        Material m = materialMapper.selectOne(new LambdaQueryWrapper<Material>().eq(Material::getBarcode, barcode));
        if (m == null) throw BusinessException.notFound("未找到该条形码对应的物料");
        return m;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(MaterialDto dto) {
        checkUnique(null, dto.getMaterialCode(), dto.getBarcode());
        Material m = new Material();
        copyProperties(dto, m);
        materialMapper.insert(m);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, MaterialDto dto) {
        Material existing = materialMapper.selectById(id);
        if (existing == null) throw BusinessException.notFound("物料不存在");
        checkUnique(id, dto.getMaterialCode(), dto.getBarcode());
        copyProperties(dto, existing);
        materialMapper.updateById(existing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Long count = stockMapper.selectCount(new LambdaQueryWrapper<Stock>().eq(Stock::getMaterialId, id));
        if (count > 0) throw BusinessException.badRequest("该物料存在库存记录，无法删除");
        materialMapper.deleteById(id);
    }

    @Override
    public String importExcel(MultipartFile file) {
        // TODO: 使用 EasyExcel 解析 Excel 并批量导入/更新物料
        return "导入功能待实现（需集成 EasyExcel）";
    }

    @Override
    public void exportExcel(String materialCode, String name, String category, HttpServletResponse response) {
        // TODO: 使用 EasyExcel 导出
    }

    private void checkUnique(Long excludeId, String materialCode, String barcode) {
        if (StrUtil.isNotBlank(materialCode)) {
            Material exist = materialMapper.selectOne(
                    new LambdaQueryWrapper<Material>().eq(Material::getMaterialCode, materialCode));
            if (exist != null && !exist.getId().equals(excludeId))
                throw BusinessException.conflict("物料编码已存在");
        }
        if (StrUtil.isNotBlank(barcode)) {
            Material exist = materialMapper.selectOne(
                    new LambdaQueryWrapper<Material>().eq(Material::getBarcode, barcode));
            if (exist != null && !exist.getId().equals(excludeId))
                throw BusinessException.conflict("条形码已存在");
        }
    }

    private void copyProperties(MaterialDto dto, Material m) {
        m.setMaterialCode(dto.getMaterialCode());
        m.setName(dto.getName());
        m.setSpec(dto.getSpec());
        m.setUnit(dto.getUnit());
        m.setCategory(dto.getCategory());
        m.setBarcode(dto.getBarcode());
        m.setSafeStockMin(dto.getSafeStockMin());
        m.setSafeStockMax(dto.getSafeStockMax());
        m.setBatchManaged(dto.getBatchManaged());
        m.setShelfLifeDays(dto.getShelfLifeDays());
        m.setDefaultLocationId(dto.getDefaultLocationId());
        m.setImage(dto.getImage());
        m.setStatus(dto.getStatus());
    }
}
