package com.example.zzwms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.zzwms.dto.LocationDto;
import com.example.zzwms.entity.Location;
import com.example.zzwms.entity.Stock;
import com.example.zzwms.handler.BusinessException;
import com.example.zzwms.mapper.LocationMapper;
import com.example.zzwms.mapper.StockMapper;
import com.example.zzwms.service.LocationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class LocationServiceImpl implements LocationService {

    private final LocationMapper locationMapper;
    private final StockMapper stockMapper;

    public LocationServiceImpl(LocationMapper locationMapper, StockMapper stockMapper) {
        this.locationMapper = locationMapper;
        this.stockMapper = stockMapper;
    }

    @Override
    public Location getById(Long id) {
        Location l = locationMapper.selectById(id);
        if (l == null) throw BusinessException.notFound("库位不存在");
        return l;
    }

    @Override
    public List<Location> list() {
        return locationMapper.selectList(null);
    }

    @Override
    public List<Location> getTree() {
        List<Location> all = locationMapper.selectList(null);
        Map<Long, List<Location>> parentMap = all.stream()
                .filter(l -> l.getParentId() != null)
                .collect(Collectors.groupingBy(Location::getParentId));
        List<Location> roots = new ArrayList<>();
        for (Location l : all) {
            if (l.getParentId() == null) {
                setChildren(l, parentMap);
                roots.add(l);
            }
        }
        return roots;
    }

    private void setChildren(Location parent, Map<Long, List<Location>> parentMap) {
        List<Location> children = parentMap.getOrDefault(parent.getId(), new ArrayList<>());
        for (Location child : children) {
            setChildren(child, parentMap);
        }
        parent.setChildren(children);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(LocationDto dto) {
        Location l = new Location();
        l.setLocationCode(dto.getLocationCode());
        l.setName(dto.getName());
        l.setParentId(dto.getParentId());
        l.setArea(dto.getArea());
        l.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        locationMapper.insert(l);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, LocationDto dto) {
        Location l = locationMapper.selectById(id);
        if (l == null) throw BusinessException.notFound("库位不存在");
        l.setLocationCode(dto.getLocationCode());
        l.setName(dto.getName());
        l.setParentId(dto.getParentId());
        l.setArea(dto.getArea());
        l.setStatus(dto.getStatus());
        locationMapper.updateById(l);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Long childCount = locationMapper.selectCount(
                new LambdaQueryWrapper<Location>().eq(Location::getParentId, id));
        if (childCount > 0) throw BusinessException.badRequest("存在子库位，无法删除");
        Long stockCount = stockMapper.selectCount(
                new LambdaQueryWrapper<Stock>().eq(Stock::getLocationId, id));
        if (stockCount > 0) throw BusinessException.badRequest("该库位存在库存，无法删除");
        locationMapper.deleteById(id);
    }
}
