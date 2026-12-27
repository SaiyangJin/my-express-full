DROP TABLE IF EXISTS `truck`;
CREATE TABLE `truck` (
  `id` bigint NOT NULL COMMENT '主键ID',
  `number` varchar(20) NOT NULL COMMENT '车牌号',
  `next_organ_id` bigint DEFAULT NULL,
  `type` tinyint NOT NULL COMMENT '车辆类型: 1-微卡, 2-轻卡, 3-中卡, 4-重卡, 5-半挂车',
  `organ_id` bigint NOT NULL COMMENT '所属机构id',
  `weight` int NOT NULL DEFAULT '0' COMMENT '最大载重(g)',
  `volume` int NOT NULL DEFAULT '0' COMMENT '车厢体积(立方厘米)',
  `status` tinyint NOT NULL COMMENT '1待调度2运输中',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除: 0-未删除, 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_number` (`number`),
  KEY `idx_truck_organ_status_deleted` (`organ_id`,`status`,`is_deleted`),
  KEY `idx_truck_deleted_create` (`is_deleted`,`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='卡车/车辆信息表';
