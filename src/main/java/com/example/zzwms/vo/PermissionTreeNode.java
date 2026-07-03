package com.example.zzwms.vo;

import lombok.Data;
import java.util.List;

@Data
public class PermissionTreeNode {
    private String id;
    private String label;
    private String permission;
    private List<PermissionTreeNode> children;
}
