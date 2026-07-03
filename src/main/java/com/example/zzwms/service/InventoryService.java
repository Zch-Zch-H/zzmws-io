package com.example.zzwms.service;

import com.example.zzwms.dto.inventory.InventoryTaskDto;
import com.example.zzwms.entity.InventoryResult;
import com.example.zzwms.entity.InventoryTask;
import com.example.zzwms.vo.PageResult;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface InventoryService {
    InventoryTask createTask(InventoryTaskDto dto);
    void deleteTask(Long id);
    InventoryTask getById(Long id);
    void exportTask(Long taskId, HttpServletResponse response);
    void importResult(Long taskId, MultipartFile file);
    List<InventoryResult> getDifferences(Long taskId);
    void confirmAdjustment(Long taskId);
    PageResult<InventoryTask> page(int pageNum, int pageSize);
}