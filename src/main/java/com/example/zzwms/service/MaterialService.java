package com.example.zzwms.service;

import com.example.zzwms.dto.MaterialDto;
import com.example.zzwms.entity.Material;
import com.example.zzwms.vo.PageResult;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface MaterialService {
    PageResult<Material> page(int pageNum, int pageSize, String materialCode, String name, String category);
    List<Material> list();
    Material getById(Long id);
    Material getByBarcode(String barcode);
    void create(MaterialDto dto);
    void update(Long id, MaterialDto dto);
    void delete(Long id);
    String importExcel(MultipartFile file);
    void exportExcel(String materialCode, String name, String category, HttpServletResponse response);
}
