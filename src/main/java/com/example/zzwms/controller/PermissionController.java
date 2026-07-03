package com.example.zzwms.controller;

import com.example.zzwms.vo.PermissionTreeNode;
import com.example.zzwms.vo.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@Api(tags = "权限管理")
@RestController
@RequestMapping("/api/permissions")
public class PermissionController {

    @ApiOperation("获取权限树")
    @GetMapping("/tree")
    @PreAuthorize("hasRole('admin')")
    public R<List<PermissionTreeNode>> tree() {
        List<PermissionTreeNode> tree = new ArrayList<>();

        // 1. 物料管理
        tree.add(buildNode("materials", "物料管理",
                leaf("materials.view", "查看物料"),
                leaf("materials.add", "新增物料"),
                leaf("materials.edit", "修改物料"),
                leaf("materials.delete", "删除物料")));

        // 2. 入库管理
        tree.add(buildNode("inbound", "入库管理",
                leaf("inbound.view", "查看入库单"),
                leaf("inbound.create", "创建入库单"),
                leaf("inbound.approve", "审核入库单")));

        // 3. 出库管理
        tree.add(buildNode("outbound", "出库管理",
                leaf("outbound.view", "查看出库单"),
                leaf("outbound.create", "创建出库单"),
                leaf("outbound.approve", "审批出库单")));

        // 4. 库存管理
        tree.add(buildNode("stock", "库存管理",
                leaf("stock.view", "查看库存"),
                leaf("stock.move", "库存移动")));

        // 5. 盘点管理
        tree.add(buildNode("inventory", "盘点管理",
                leaf("inventory.view", "查看盘点"),
                leaf("inventory.create", "创建盘点任务"),
                leaf("inventory.confirm", "确认调整")));

        // 6. 客户管理
        tree.add(buildNode("customer", "客户管理",
                leaf("customer.view", "查看客户"),
                leaf("customer.add", "新增客户"),
                leaf("customer.edit", "修改客户"),
                leaf("customer.delete", "删除客户")));

        // 7. 供应商管理
        tree.add(buildNode("supplier", "供应商管理",
                leaf("supplier.view", "查看供应商"),
                leaf("supplier.add", "新增供应商"),
                leaf("supplier.edit", "修改供应商"),
                leaf("supplier.delete", "删除供应商")));

        // 8. 库位管理
        tree.add(buildNode("location", "库位管理",
                leaf("location.view", "查看库位"),
                leaf("location.add", "新增库位"),
                leaf("location.edit", "修改库位"),
                leaf("location.delete", "删除库位")));

        // 9. 报表管理
        tree.add(buildNode("report", "报表管理",
                leaf("report.view", "查看报表")));

        return R.ok(tree);
    }

    private PermissionTreeNode leaf(String permission, String label) {
        PermissionTreeNode node = new PermissionTreeNode();
        node.setId(permission);
        node.setLabel(label);
        node.setPermission(permission);
        return node;
    }

    private PermissionTreeNode buildNode(String id, String label, PermissionTreeNode... children) {
        PermissionTreeNode node = new PermissionTreeNode();
        node.setId(id);
        node.setLabel(label);
        List<PermissionTreeNode> list = new ArrayList<>();
        for (PermissionTreeNode c : children) {
            list.add(c);
        }
        node.setChildren(list);
        return node;
    }
}
