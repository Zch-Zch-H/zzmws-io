-- ============================
-- zzwms 数据库初始化脚本（含演示数据）
-- ============================
-- 使用前请先创建数据库:
--   CREATE DATABASE IF NOT EXISTS zzwms DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
--   USE zzwms;
-- 然后执行本脚本

-- =============================================
-- 第一部分：表结构
-- =============================================

CREATE TABLE IF NOT EXISTS `role` (
    `id` BIGINT NOT NULL PRIMARY KEY,
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码 admin/operator/viewer',
    `description` VARCHAR(255) DEFAULT NULL,
    `permissions` JSON DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码(BCrypt)',
    `real_name` VARCHAR(100) DEFAULT NULL COMMENT '真实姓名',
    `role_id` BIGINT DEFAULT NULL COMMENT '角色ID',
    `wx_openid` VARCHAR(100) DEFAULT NULL,
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    `last_login_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS `material` (
    `id` BIGINT NOT NULL PRIMARY KEY,
    `material_code` VARCHAR(100) NOT NULL COMMENT '物料编码',
    `name` VARCHAR(200) NOT NULL COMMENT '物料名称',
    `spec` VARCHAR(200) DEFAULT NULL COMMENT '规格型号',
    `unit` VARCHAR(20) DEFAULT NULL COMMENT '单位',
    `category` VARCHAR(100) DEFAULT NULL COMMENT '分类',
    `barcode` VARCHAR(100) DEFAULT NULL COMMENT '条形码',
    `safe_stock_min` DECIMAL(18,4) DEFAULT 0,
    `safe_stock_max` DECIMAL(18,4) DEFAULT 0,
    `batch_managed` TINYINT DEFAULT 0 COMMENT '是否启用批次管理',
    `shelf_life_days` INT DEFAULT 0,
    `default_location_id` BIGINT DEFAULT NULL,
    `image` VARCHAR(500) DEFAULT NULL,
    `status` TINYINT DEFAULT 1 COMMENT '1启用 0禁用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY `uk_material_code` (`material_code`),
    UNIQUE KEY `uk_barcode` (`barcode`),
    KEY `idx_category` (`category`),
    KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物料表';

CREATE TABLE IF NOT EXISTS `location` (
    `id` BIGINT NOT NULL PRIMARY KEY,
    `location_code` VARCHAR(100) NOT NULL COMMENT '库位编码',
    `name` VARCHAR(200) NOT NULL,
    `parent_id` BIGINT DEFAULT NULL,
    `area` VARCHAR(100) DEFAULT NULL COMMENT '库区标识',
    `status` TINYINT DEFAULT 1 COMMENT '1启用 0禁用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY `uk_location_code` (`location_code`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库位表';

CREATE TABLE IF NOT EXISTS `supplier` (
    `id` BIGINT NOT NULL PRIMARY KEY,
    `supplier_code` VARCHAR(100) NOT NULL,
    `name` VARCHAR(200) NOT NULL,
    `contact` VARCHAR(100) DEFAULT NULL,
    `phone` VARCHAR(50) DEFAULT NULL,
    `address` VARCHAR(500) DEFAULT NULL,
    `status` TINYINT DEFAULT 1,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY `uk_supplier_code` (`supplier_code`),
    KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

CREATE TABLE IF NOT EXISTS `customer` (
    `id` BIGINT NOT NULL PRIMARY KEY,
    `customer_code` VARCHAR(100) NOT NULL,
    `name` VARCHAR(200) NOT NULL,
    `contact` VARCHAR(100) DEFAULT NULL,
    `phone` VARCHAR(50) DEFAULT NULL,
    `address` VARCHAR(500) DEFAULT NULL,
    `status` TINYINT DEFAULT 1,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY `uk_customer_code` (`customer_code`),
    KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户表';
-- -------------------------------------------
-- 入库单、出库单、库存、盘点 表结构
-- -------------------------------------------

CREATE TABLE IF NOT EXISTS `inbound` (
    `id` BIGINT NOT NULL PRIMARY KEY,
    `inbound_no` VARCHAR(50) NOT NULL,
    `type` VARCHAR(20) NOT NULL COMMENT 'PURCHASE/PRODUCTION/RD_RETURN/SAMPLE_RETURN/OTHER',
    `supplier_id` BIGINT DEFAULT NULL,
    `production_order_no` VARCHAR(100) DEFAULT NULL,
    `source_outbound_no` VARCHAR(50) DEFAULT NULL,
    `inbound_date` DATE NOT NULL,
    `operator_id` BIGINT DEFAULT NULL,
    `status` VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    `remark` VARCHAR(500) DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY `uk_inbound_no` (`inbound_no`),
    KEY `idx_type` (`type`), KEY `idx_status` (`status`),
    KEY `idx_inbound_date` (`inbound_date`),
    KEY `idx_supplier_id` (`supplier_id`), KEY `idx_operator_id` (`operator_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入库单主表';

CREATE TABLE IF NOT EXISTS `inbound_detail` (
    `id` BIGINT NOT NULL PRIMARY KEY,
    `inbound_id` BIGINT NOT NULL,
    `material_id` BIGINT NOT NULL,
    `barcode` VARCHAR(100) DEFAULT NULL,
    `quantity` DECIMAL(18,4) NOT NULL,
    `batch_no` VARCHAR(100) DEFAULT NULL,
    `production_date` DATE DEFAULT NULL,
    `expiry_date` DATE DEFAULT NULL,
    `location_id` BIGINT DEFAULT NULL,
    `quality_status` VARCHAR(20) DEFAULT 'PENDING',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT NOT NULL DEFAULT 0,
    KEY `idx_inbound_id` (`inbound_id`),
    KEY `idx_material_id` (`material_id`), KEY `idx_location_id` (`location_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入库单明细表';

CREATE TABLE IF NOT EXISTS `outbound` (
    `id` BIGINT NOT NULL PRIMARY KEY,
    `outbound_no` VARCHAR(50) NOT NULL,
    `type` VARCHAR(20) NOT NULL COMMENT 'PRODUCTION/SALES/RD/SAMPLE/OTHER',
    `production_order_no` VARCHAR(100) DEFAULT NULL,
    `sales_order_no` VARCHAR(100) DEFAULT NULL,
    `rd_project` VARCHAR(200) DEFAULT NULL,
    `sample_customer` VARCHAR(200) DEFAULT NULL,
    `returnable` TINYINT DEFAULT 0,
    `applicant_id` BIGINT DEFAULT NULL,
    `approver_id` BIGINT DEFAULT NULL,
    `outbound_date` DATE NOT NULL,
    `operator_id` BIGINT DEFAULT NULL,
    `status` VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    `remark` VARCHAR(500) DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY `uk_outbound_no` (`outbound_no`),
    KEY `idx_type` (`type`), KEY `idx_status` (`status`),
    KEY `idx_outbound_date` (`outbound_date`),
    KEY `idx_applicant_id` (`applicant_id`), KEY `idx_approver_id` (`approver_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出库单主表';

CREATE TABLE IF NOT EXISTS `outbound_detail` (
    `id` BIGINT NOT NULL PRIMARY KEY,
    `outbound_id` BIGINT NOT NULL,
    `material_id` BIGINT NOT NULL,
    `barcode` VARCHAR(100) DEFAULT NULL,
    `quantity` DECIMAL(18,4) NOT NULL,
    `batch_no` VARCHAR(100) DEFAULT NULL,
    `location_id` BIGINT DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT NOT NULL DEFAULT 0,
    KEY `idx_outbound_id` (`outbound_id`),
    KEY `idx_material_id` (`material_id`), KEY `idx_location_id` (`location_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出库单明细表';

CREATE TABLE IF NOT EXISTS `stock` (
    `id` BIGINT NOT NULL PRIMARY KEY,
    `material_id` BIGINT NOT NULL,
    `batch_no` VARCHAR(100) DEFAULT NULL,
    `location_id` BIGINT NOT NULL,
    `quantity` DECIMAL(18,4) NOT NULL DEFAULT 0,
    `status` VARCHAR(20) NOT NULL DEFAULT 'QUALIFIED',
    `expiry_date` DATE DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY `uk_material_batch_location` (`material_id`, `batch_no`, `location_id`),
    KEY `idx_material_id` (`material_id`), KEY `idx_location_id` (`location_id`),
    KEY `idx_expiry_date` (`expiry_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

CREATE TABLE IF NOT EXISTS `stock_move` (
    `id` BIGINT NOT NULL PRIMARY KEY,
    `material_id` BIGINT NOT NULL,
    `batch_no` VARCHAR(100) DEFAULT NULL,
    `source_location_id` BIGINT DEFAULT NULL,
    `target_location_id` BIGINT NOT NULL,
    `quantity` DECIMAL(18,4) NOT NULL,
    `operator_id` BIGINT DEFAULT NULL,
    `remark` VARCHAR(500) DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY `idx_material_id` (`material_id`),
    KEY `idx_source_location` (`source_location_id`),
    KEY `idx_target_location` (`target_location_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存移动记录表';

CREATE TABLE IF NOT EXISTS `inventory_task` (
    `id` BIGINT NOT NULL PRIMARY KEY,
    `task_no` VARCHAR(50) NOT NULL,
    `type` VARCHAR(20) NOT NULL COMMENT 'FULL/AREA/CATEGORY',
    `scope_value` VARCHAR(500) DEFAULT NULL,
    `status` VARCHAR(20) NOT NULL DEFAULT 'CREATED',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY `uk_task_no` (`task_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='盘点任务表';

CREATE TABLE IF NOT EXISTS `inventory_result` (
    `id` BIGINT NOT NULL PRIMARY KEY,
    `task_id` BIGINT NOT NULL,
    `material_id` BIGINT NOT NULL,
    `barcode` VARCHAR(100) DEFAULT NULL,
    `location_id` BIGINT DEFAULT NULL,
    `batch_no` VARCHAR(100) DEFAULT NULL,
    `system_quantity` DECIMAL(18,4) DEFAULT 0,
    `actual_quantity` DECIMAL(18,4) DEFAULT 0,
    `diff_quantity` DECIMAL(18,4) DEFAULT 0,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY `idx_task_id` (`task_id`), KEY `idx_material_id` (`material_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='盘点结果表';
-- =============================================
-- 第二部分：基础数据
-- =============================================

-- 2.1 角色
INSERT IGNORE INTO `role` (`id`, `role_name`, `role_code`, `description`, `permissions`) VALUES
(1, '管理员',   'admin',   '系统管理员，拥有所有权限',                          '["*"]'),
(2, '操作员',   'operator', '日常操作人员',                                     '["materials.view","materials.add","materials.edit","inbound.create","inbound.view","outbound.create","outbound.view","stock.view","stock.move","inventory.create","inventory.view","report.view"]'),
(3, '只读用户', 'viewer',  '只可查看数据',                                      '["materials.view","inbound.view","outbound.view","stock.view","report.view"]');

-- 2.2 用户（密码 123456 的 BCrypt 密文）
INSERT IGNORE INTO `user` (`id`, `username`, `password`, `real_name`, `role_id`, `status`) VALUES
(1, 'admin',    '$2a$10$hYeYXeQgSHX/dOiwylnOYe8hM5FmUbFB5E5J/GhGiHiVfPhSGlRZe', '系统管理员',  1, 1),
(2, 'operator', '$2a$10$hYeYXeQgSHX/dOiwylnOYe8hM5FmUbFB5E5J/GhGiHiVfPhSGlRZe', '张三(操作员)', 2, 1),
(3, 'viewer',   '$2a$10$hYeYXeQgSHX/dOiwylnOYe8hM5FmUbFB5E5J/GhGiHiVfPhSGlRZe', '李四(只读)',   3, 1);

-- 2.3 库位
INSERT IGNORE INTO `location` (`id`, `location_code`, `name`, `parent_id`, `area`, `status`) VALUES
(1,  'RAW',       '原材料区',     NULL, '原材料区', 1),
(2,  'SEMI',      '半成品区',     NULL, '半成品区', 1),
(3,  'FINISHED',  '成品区',       NULL, '成品区',   1),
(4,  'QUARANTINE','待检区',       NULL, '待检区',   1),
(5,  'DEFECT',    '不良品区',     NULL, '不良品区', 1),
(6,  'SCRAP',     '报废区',       NULL, '报废区',   1),
(10, 'RAW-A01',   '原材料A货架01', 1, '原材料区', 1),
(11, 'RAW-A02',   '原材料A货架02', 1, '原材料区', 1),
(12, 'RAW-B01',   '原材料B货架01', 1, '原材料区', 1),
(20, 'SEMI-A01',  '半成品A货架01', 2, '半成品区', 1),
(21, 'SEMI-A02',  '半成品A货架02', 2, '半成品区', 1),
(30, 'FIN-A01',   '成品A货架01',   3, '成品区',   1),
(31, 'FIN-A02',   '成品A货架02',   3, '成品区',   1);

-- =============================================
-- 第三部分：演示业务数据
-- =============================================

-- 3.1 供应商
INSERT IGNORE INTO `supplier` (`id`, `supplier_code`, `name`, `contact`, `phone`, `address`) VALUES
(1001, 'SUP-001', '深圳华强电子有限公司',    '王经理', '0755-82888888', '深圳市福田区华强北路1001号'),
(1002, 'SUP-002', '东莞五金制品厂',          '李厂长', '0769-88668866', '东莞市长安镇工业路88号'),
(1003, 'SUP-003', '上海化学试剂有限公司',    '赵小姐', '021-62886666', '上海市浦东新区张江高科200号'),
(1004, 'SUP-004', '广州包装材料股份公司',    '陈总',   '020-38889999', '广州市黄埔区开发大道66号'),
(1005, 'SUP-005', '苏州精密仪器制造有限公司','刘工',   '0512-68686868', '苏州市工业园区星湖街328号'),
(1006, 'SUP-006', '北京科仪进出口有限公司',  '孙先生', '010-82345678', '北京市海淀区中关村大街99号');

-- 3.2 客户
INSERT IGNORE INTO `customer` (`id`, `customer_code`, `name`, `contact`, `phone`, `address`) VALUES
(2001, 'CUS-001', '杭州科技有限公司',     '周总',  '0571-88112233', '杭州市滨江区网商路699号'),
(2002, 'CUS-002', '成都智能设备有限公司', '吴总',  '028-86228888', '成都市高新区天府大道999号'),
(2003, 'CUS-003', '武汉精密制造有限公司', '郑工',  '027-87654321', '武汉市东湖高新区光谷大道88号'),
(2004, 'CUS-004', '南京新科技研究院',    '钱教授','025-83336666', '南京市玄武区北京东路77号'),
(2005, 'CUS-005', '重庆机电集团',        '杨经理', '023-68889999', '重庆市渝北区金渝大道66号');

-- 3.3 物料
INSERT IGNORE INTO `material` (`id`, `material_code`, `name`, `spec`, `unit`, `category`, `barcode`, `safe_stock_min`, `safe_stock_max`, `batch_managed`, `shelf_life_days`, `default_location_id`) VALUES
(3001, 'ELEC-001', '贴片电阻 10KΩ',  '0805 10KΩ ±1%',          '个', '电子元器件', '6901234567890', 1000, 10000, 0, 0, 10),
(3002, 'ELEC-002', '贴片电容 100nF', '0805 100nF X7R ±10%',    '个', '电子元器件', '6901234567891', 2000, 20000, 0, 0, 10),
(3003, 'ELEC-003', 'STM32F103C8T6',  'LQFP-48 ARM Cortex-M3',   '片', '电子元器件', '6901234567892', 50,   500,   1, 0, 10),
(3004, 'ELEC-004', 'AMS1117-3.3V',   'SOT-223 3.3V稳压器',       '个', '电子元器件', '6901234567893', 100,  1000,  0, 0, 10),
(3005, 'ELEC-005', 'USB Type-C母座', '16Pin 贴片式',             '个', '电子元器件', '6901234567894', 200,  2000,  0, 0, 10),
(3010, 'HW-001',   'M3×6 不锈钢螺丝','M3×6 304不锈钢十字盘头',    '颗', '五金件',     '6901234567895', 500,  5000,  0, 0, 12),
(3011, 'HW-002',   'M4×10 内六角螺丝','M4×10 12.9级内六角',     '颗', '五金件',     '6901234567896', 300,  3000,  0, 0, 12),
(3012, 'HW-003',   '6061铝合金板',    '3mm×200mm×300mm',         '块', '五金件',     '6901234567897', 10,   100,   1, 0, 12),
(3020, 'PKG-001',  '纸箱400×300×200','三层瓦楞纸箱',              '个', '包装材料',   '6901234567898', 50,   500,   0, 0, 11),
(3021, 'PKG-002',  '气泡膜',          '宽50cm 气泡直径1cm',       '米', '包装材料',   '6901234567899', 100,  1000,  0, 0, 11),
(3022, 'PKG-003',  'PE塑料袋200×300','透明 厚度0.05mm',          '个', '包装材料',   '6901234567900', 500,  5000,  0, 0, 11),
(3030, 'CHEM-001', '无水乙醇',        '分析纯 500ml/瓶',           '瓶', '化学品',     '6901234567901', 10,   100,   1, 1095, 20),
(3031, 'CHEM-002', '焊锡膏',          '有铅63/37 500g/罐',         '罐', '化学品',     '6901234567902', 5,    50,    1, 365,  20),
(3032, 'CHEM-003', '三防漆',          '透明 1L/罐',                '罐', '化学品',     '6901234567903', 3,    30,    1, 730,  20),
(3040, 'OFFICE-001','A4打印纸',       '70g 500张/包',              '包', '办公用品',   '6901234567904', 10,   100,   0, 0, 21),
(3041, 'OFFICE-002','中性笔',         '0.5mm 黑色',                '支', '办公用品',   '6901234567905', 50,   500,   0, 0, 21),
(3050, 'PROD-001', '智能温控器V2.0',  'WT-2000 220V/16A',          '台', '成品',       '6901234567906', 10,   100,   1, 0, 30),
(3051, 'PROD-002', '数据采集模块DAQ-1','8通道0-10V输入',           '台', '成品',       '6901234567907', 5,    50,    1, 0, 30),
(3052, 'PROD-003', '工业网关GW-100',  '4G/WiFi双模通讯',           '台', '成品',       '6901234567908', 5,    50,    1, 0, 30);

-- 3.4 库存记录
INSERT IGNORE INTO `stock` (`id`, `material_id`, `batch_no`, `location_id`, `quantity`, `status`, `expiry_date`) VALUES
(4001, 3001, '',         10,  5000, 'QUALIFIED', NULL),
(4002, 3002, '',         10,  8000, 'QUALIFIED', NULL),
(4003, 3003, 'BATCH-202501-A', 10, 200, 'QUALIFIED', NULL),
(4004, 3003, 'BATCH-202505-B', 10, 150, 'QUALIFIED', NULL),
(4005, 3004, '',         10,  600,  'QUALIFIED', NULL),
(4006, 3005, '',         10,  1000, 'QUALIFIED', NULL),
(4010, 3010, '',         12,  2000, 'QUALIFIED', NULL),
(4011, 3011, '',         12,  1500, 'QUALIFIED', NULL),
(4012, 3012, 'BATCH-AL-202503', 12, 50, 'QUALIFIED', NULL),
(4020, 3020, '',         11,  200,  'QUALIFIED', NULL),
(4021, 3021, '',         11,  300,  'QUALIFIED', NULL),
(4022, 3022, '',         11,  2000, 'QUALIFIED', NULL),
(4030, 3030, 'BATCH-ETOH-202505', 20, 30, 'QUALIFIED', '2028-05-01'),
(4031, 3030, 'BATCH-ETOH-202401', 20, 8,  'QUALIFIED', '2027-01-15'),
(4032, 3031, 'BATCH-SOLDER-202504', 20, 20, 'QUALIFIED', '2026-07-01'),
(4033, 3032, 'BATCH-CONF-202503', 20, 10, 'QUALIFIED', '2027-03-01'),
(4040, 3040, '',         21,  30,   'QUALIFIED', NULL),
(4041, 3041, '',         21,  200,  'QUALIFIED', NULL),
(4050, 3050, 'BATCH-WT-202601', 30, 30, 'QUALIFIED', NULL),
(4051, 3050, 'BATCH-WT-202605', 30, 15, 'FROZEN',    NULL),
(4052, 3051, 'BATCH-DAQ-202601', 30, 20, 'QUALIFIED', NULL),
(4053, 3052, 'BATCH-GW-202602', 30, 12, 'QUALIFIED', NULL),
(4060, 3001, '',         4,   500,  'QUALIFIED', NULL),
(4061, 3022, '',         4,   1000, 'QUALIFIED', NULL);

-- 3.5 入库单
INSERT IGNORE INTO `inbound` (`id`, `inbound_no`, `type`, `supplier_id`, `production_order_no`, `inbound_date`, `operator_id`, `status`, `remark`) VALUES
(5001, 'IN20260601001', 'PURCHASE',   1001, NULL,              '2026-06-01', 2, 'APPROVED',  '6月电子料采购'),
(5002, 'IN20260602001', 'PURCHASE',   1002, NULL,              '2026-06-02', 2, 'APPROVED',  '五金件采购'),
(5003, 'IN20260605001', 'PRODUCTION', NULL, 'WO-202606-001',  '2026-06-05', 2, 'APPROVED',  '工单WO-001成品入库'),
(5004, 'IN20260610001', 'PURCHASE',   1004, NULL,              '2026-06-10', 2, 'APPROVED',  '包装材料采购'),
(5005, 'IN20260612001', 'OTHER',      NULL, NULL,              '2026-06-12', 1, 'APPROVED',  '盘盈入库-办公用品'),
(5006, 'IN20260615001', 'PURCHASE',   1003, NULL,              '2026-06-15', 2, 'SUBMITTED', '化学品采购(待审核)');
INSERT IGNORE INTO `inbound_detail` (`id`, `inbound_id`, `material_id`, `barcode`, `quantity`, `batch_no`, `production_date`, `expiry_date`, `location_id`, `quality_status`) VALUES
(5101, 5001, 3001, '6901234567890', 2000, '',         NULL,        NULL, 10, 'QUALIFIED'),
(5102, 5001, 3002, '6901234567891', 3000, '',         NULL,        NULL, 10, 'QUALIFIED'),
(5103, 5001, 3003, '6901234567892', 100,  'BATCH-202505-B', '2025-05-01', NULL, 10, 'QUALIFIED'),
(5104, 5001, 3005, '6901234567894', 500,  '',         NULL,        NULL, 10, 'QUALIFIED'),
(5105, 5002, 3010, '6901234567895', 1000, '',         NULL,        NULL, 12, 'QUALIFIED'),
(5106, 5002, 3011, '6901234567896', 800,  '',         NULL,        NULL, 12, 'QUALIFIED'),
(5107, 5002, 3012, '6901234567897', 30,   'BATCH-AL-202503', '2025-03-01', NULL, 12, 'QUALIFIED'),
(5108, 5003, 3050, '6901234567906', 20,   'BATCH-WT-202605', '2026-06-05', NULL, 30, 'QUALIFIED'),
(5109, 5003, 3051, '6901234567907', 10,   'BATCH-DAQ-202601', '2026-06-05', NULL, 30, 'QUALIFIED'),
(5110, 5004, 3020, '6901234567898', 100,  '',         NULL,        NULL, 11, 'QUALIFIED'),
(5111, 5004, 3021, '6901234567899', 200,  '',         NULL,        NULL, 11, 'QUALIFIED'),
(5112, 5004, 3022, '6901234567900', 1000, '',         NULL,        NULL, 11, 'QUALIFIED'),
(5113, 5005, 3040, '6901234567904', 10,   '',         NULL,        NULL, 21, 'QUALIFIED'),
(5114, 5006, 3030, '6901234567901', 20,   'BATCH-ETOH-202606', '2026-06-15', '2029-06-15', 20, 'PENDING'),
(5115, 5006, 3031, '6901234567902', 10,   'BATCH-SOLDER-202606', '2026-06-15', '2027-06-15', 20, 'PENDING');

-- 3.6 出库单
INSERT IGNORE INTO `outbound` (`id`, `outbound_no`, `type`, `production_order_no`, `sales_order_no`, `rd_project`, `sample_customer`, `outbound_date`, `applicant_id`, `operator_id`, `status`, `remark`) VALUES
(6001, 'OUT20260602001', 'PRODUCTION', 'WO-202606-001', NULL, NULL, NULL, '2026-06-02', 2, 2, 'APPROVED',  '工单WO-001领料'),
(6002, 'OUT20260608001', 'SALES',      NULL, 'SO-202606-001', NULL, NULL, '2026-06-08', NULL, 2, 'APPROVED',  '销售订单SO-001发货'),
(6003, 'OUT20260614001', 'RD',         NULL, NULL, '新产品N-2000研发项目', NULL, '2026-06-14', 2, 2, 'PENDING_APPROVAL', '研发领料-样机试制'),
(6004, 'OUT20260615001', 'SAMPLE',     NULL, NULL, NULL, '杭州科技有限公司', '2026-06-15', 2, 2, 'PENDING_APPROVAL', '客户样品申请'),
(6005, 'OUT20260612001', 'OTHER',      NULL, NULL, NULL, NULL, '2026-06-12', NULL, 2, 'APPROVED',  '不良品报废');

INSERT IGNORE INTO `outbound_detail` (`id`, `outbound_id`, `material_id`, `barcode`, `quantity`, `batch_no`, `location_id`) VALUES
(6101, 6001, 3001, '6901234567890', 200, '', 10),
(6102, 6001, 3002, '6901234567891', 300, '', 10),
(6103, 6001, 3004, '6901234567893', 50,  '', 10),
(6104, 6001, 3010, '6901234567895', 100, '', 12),
(6105, 6002, 3050, '6901234567906', 5,   'BATCH-WT-202601', 30),
(6106, 6003, 3003, '6901234567892', 10,  'BATCH-202501-A', 10),
(6107, 6003, 3004, '6901234567893', 20,  '', 10),
(6108, 6003, 3005, '6901234567894', 30,  '', 10),
(6109, 6003, 3012, '6901234567897', 5,   'BATCH-AL-202503', 12),
(6110, 6004, 3051, '6901234567907', 2,   'BATCH-DAQ-202601', 30),
(6111, 6004, 3052, '6901234567908', 1,   'BATCH-GW-202602', 30),
(6112, 6005, 3002, '6901234567891', 50,  '', 10);

-- 3.7 盘点任务
INSERT IGNORE INTO `inventory_task` (`id`, `task_no`, `type`, `scope_value`, `status`) VALUES
(7001, 'INV20260601', 'FULL',  NULL,        'CONFIRMED'),
(7002, 'INV20260610', 'AREA', '成品区',     'IMPORTED'),
(7003, 'INV20260615', 'FULL', NULL,         'CREATED');

INSERT IGNORE INTO `inventory_result` (`id`, `task_id`, `material_id`, `barcode`, `location_id`, `batch_no`, `system_quantity`, `actual_quantity`, `diff_quantity`) VALUES
(7101, 7001, 3001, '6901234567890', 10, '',  5000, 4980, -20),
(7102, 7001, 3002, '6901234567891', 10, '',  8000, 8000, 0),
(7103, 7001, 3003, '6901234567892', 10, 'BATCH-202501-A', 200, 198, -2),
(7104, 7002, 3050, '6901234567906', 30, 'BATCH-WT-202601', 30, 28, -2),
(7105, 7002, 3051, '6901234567907', 30, 'BATCH-DAQ-202601', 20, 20, 0),
(7106, 7002, 3052, '6901234567908', 30, 'BATCH-GW-202602', 12, 13, 1);

-- 3.8 库存移动记录
INSERT IGNORE INTO `stock_move` (`id`, `material_id`, `batch_no`, `source_location_id`, `target_location_id`, `quantity`, `operator_id`, `remark`, `create_time`) VALUES
(8001, 3001, '',  10, 4,  500, 1, '转待检区复检',        '2026-06-10 09:30:00'),
(8002, 3022, '',  4,  11, 500, 1, '待检合格转回包材区', '2026-06-11 14:20:00'),
(8003, 3050, 'BATCH-WT-202605', 30, 5,  2, 1, '检验不合格转不良品', '2026-06-13 16:00:00');

-- =============================================
-- 完成
-- =============================================
SELECT CONCAT('初始化完成！共: ',
              (SELECT COUNT(*) FROM `role`), ' 角色, ',
              (SELECT COUNT(*) FROM `user`), ' 用户, ',
              (SELECT COUNT(*) FROM `location`), ' 库位, ',
              (SELECT COUNT(*) FROM `material`), ' 物料, ',
              (SELECT COUNT(*) FROM `supplier`), ' 供应商, ',
              (SELECT COUNT(*) FROM `customer`), ' 客户, ',
              (SELECT COUNT(*) FROM `stock`), ' 库存记录, ',
              (SELECT COUNT(*) FROM `inbound`), ' 入库单, ',
              (SELECT COUNT(*) FROM `outbound`), ' 出库单, ',
              (SELECT COUNT(*) FROM `inventory_task`), ' 盘点任务, ',
              (SELECT COUNT(*) FROM `stock_move`), ' 移动记录') AS init_summary;
-- ==================== 操作日志 ====================
CREATE TABLE IF NOT EXISTS `operation_log` (
    `id` bigint NOT NULL COMMENT '主键ID',
    `operator_id` bigint DEFAULT NULL COMMENT '操作人ID',
    `operator_name` varchar(50) DEFAULT NULL COMMENT '操作人姓名',
    `operation_type` varchar(30) NOT NULL COMMENT '操作类型: CREATE/UPDATE/DELETE/APPROVE/REJECT/ADJUST/MOVE/SUBMIT',
    `entity_type` varchar(30) NOT NULL COMMENT '实体类型: INBOUND/OUTBOUND/STOCK/MATERIAL/LOCATION/USER/ROLE/INVENTORY',
    `entity_id` bigint DEFAULT NULL COMMENT '实体ID',
    `content` text COMMENT '操作内容(JSON)',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`id`),
    KEY `idx_entity` (`entity_type`,`entity_id`),
    KEY `idx_operator` (`operator_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';