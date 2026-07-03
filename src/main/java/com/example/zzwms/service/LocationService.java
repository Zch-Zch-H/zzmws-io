package com.example.zzwms.service;

import com.example.zzwms.dto.LocationDto;
import com.example.zzwms.entity.Location;
import java.util.List;

public interface LocationService {
    List<Location> getTree();
    Location getById(Long id);
    List<Location> list();
    void create(LocationDto dto);
    void update(Long id, LocationDto dto);
    void delete(Long id);
}
