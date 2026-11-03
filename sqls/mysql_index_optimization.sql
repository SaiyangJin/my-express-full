-- ============================================================
-- my-express MySQL 索引优化脚本
-- 数据库: my-express-user
-- 版本: MySQL 8.0+（address_book 使用了降序索引，需要 8.0+）
--
-- 执行前：
--   1. 备份数据库
--   2. 先在测试库/从库验证
--   3. 大表在低峰期执行
--   4. 每条语句单独执行，失败时好定位
--   5. DROP INDEX 前确认索引确实存在；第二次执行会报“索引不存在”
--
-- 原则：
--   - 只为高频、有明确 WHERE/ORDER BY 的查询加索引
--   - 联合索引遵循最左前缀
--   - 能覆盖就覆盖，减少回表
--   - 每个索引都有写入成本，不是越多越好
-- ============================================================

USE `my-express-user`;

-- ------------------------------------------------------------
-- 1. address_book
-- 查询: WHERE user_id = ? ORDER BY is_default DESC, update_time ASC
-- 问题: 旧索引是全 ASC，混合排序方向会导致 filesort
-- 方案: 降序索引，排序方向和 ORDER BY 对齐
-- ------------------------------------------------------------
-- 已处理：address_book 因 1813 孤儿表空间被重建，
-- 重建时已直接带上 idx_address_book_user_default_time 索引，本节跳过。
-- ALTER TABLE `address_book`
--     ADD INDEX `idx_address_book_user_default_time`
--         (`user_id`, `is_default` DESC, `update_time` ASC),
--     ALGORITHM=INPLACE, LOCK=NONE;
--
-- ALTER TABLE `address_book`
--     DROP INDEX `idx_userId_default_updateTime`,
--     ALGORITHM=INPLACE, LOCK=NONE;

-- ------------------------------------------------------------
-- 2. transport_task
-- 查询 A: WHERE is_deleted = 0 AND start_id = ?   （机构统计）
-- 查询 B: WHERE driver_id = ? AND status = ? AND is_deleted = 0 （司机任务分页）
-- ------------------------------------------------------------
ALTER TABLE `transport_task`
    ADD INDEX `idx_transport_task_start_deleted`
        (`start_id`, `is_deleted`),
    ALGORITHM=INPLACE, LOCK=NONE;

ALTER TABLE `transport_task`
    ADD INDEX `idx_transport_task_driver_status_deleted`
        (`driver_id`, `status`, `is_deleted`),
    ALGORITHM=INPLACE, LOCK=NONE;

-- ------------------------------------------------------------
-- 3. waybill
-- 查询 A: WHERE start_organ_id = ?                （机构统计）
-- 查询 B: WHERE order_id = ? [AND status = ?]      （幂等/按订单查运单）
-- 说明: idx_order_id 会被 idx_waybill_order_status 的最左前缀覆盖
-- ------------------------------------------------------------
ALTER TABLE `waybill`
    ADD INDEX `idx_waybill_start_organ` (`start_organ_id`),
    ALGORITHM=INPLACE, LOCK=NONE;

ALTER TABLE `waybill`
    ADD INDEX `idx_waybill_order_status` (`order_id`, `status`),
    ALGORITHM=INPLACE, LOCK=NONE;

ALTER TABLE `waybill`
    DROP INDEX `idx_order_id`,
    ALGORITHM=INPLACE, LOCK=NONE;

-- ------------------------------------------------------------
-- 4. driver
-- 查询 A: WHERE account = ?                       （登录）
-- 查询 B: WHERE organ_id = ? AND status = ? AND is_deleted = 0 （空闲司机）
-- ------------------------------------------------------------
ALTER TABLE `driver`
    ADD UNIQUE INDEX `uk_driver_account` (`account`),
    ALGORITHM=INPLACE, LOCK=NONE;

ALTER TABLE `driver`
    ADD INDEX `idx_driver_organ_status_deleted`
        (`organ_id`, `status`, `is_deleted`),
    ALGORITHM=INPLACE, LOCK=NONE;

-- ------------------------------------------------------------
-- 5. courier
-- 查询 A: WHERE organ_bid = ? AND delete_flag = 0  （机构统计）
-- 查询 B: COUNT(courier_task JOIN courier ON ct.courier_id = c.id WHERE c.organ_bid = ?)
-- 查询 C: WHERE on_duty = ? AND delete_flag = 0    （可用快递员）
-- 说明: on_duty 区分度低，索引可能不被优化器选中，属于可选优化
-- ------------------------------------------------------------
ALTER TABLE `courier`
    ADD INDEX `idx_courier_organ_delete`
        (`organ_bid`, `delete_flag`),
    ALGORITHM=INPLACE, LOCK=NONE;

ALTER TABLE `courier`
    ADD INDEX `idx_courier_on_duty_delete`
        (`on_duty`, `delete_flag`),
    ALGORITHM=INPLACE, LOCK=NONE;

-- ------------------------------------------------------------
-- 6. courier_task
-- 查询: WHERE courier_id = ? AND status = ? AND task_type = ?
-- 说明: 新索引覆盖旧的 (courier_id, status)
-- ------------------------------------------------------------
ALTER TABLE `courier_task`
    ADD INDEX `idx_courier_task_courier_status_type`
        (`courier_id`, `status`, `task_type`),
    ALGORITHM=INPLACE, LOCK=NONE;

ALTER TABLE `courier_task`
    DROP INDEX `idx_courier_status`,
    ALGORITHM=INPLACE, LOCK=NONE;

-- ------------------------------------------------------------
-- 7. truck
-- 查询 A: WHERE organ_id = ? AND status = ? AND is_deleted = 0 （找空闲卡车）
-- 查询 B: WHERE is_deleted = 0 ORDER BY create_time DESC       （卡车分页）
-- ------------------------------------------------------------
ALTER TABLE `truck`
    ADD INDEX `idx_truck_organ_status_deleted`
        (`organ_id`, `status`, `is_deleted`),
    ALGORITHM=INPLACE, LOCK=NONE;

ALTER TABLE `truck`
    ADD INDEX `idx_truck_deleted_create`
        (`is_deleted`, `create_time`),
    ALGORITHM=INPLACE, LOCK=NONE;

-- ------------------------------------------------------------
-- 8. user_order
-- 查询: WHERE user_id = ? [AND status = ?]
-- 提醒: OrderServiceImpl 里 AND/OR 优先级有 bug，先修代码再谈索引
-- ------------------------------------------------------------
ALTER TABLE `user_order`
    ADD INDEX `idx_user_order_user_status`
        (`user_id`, `status`),
    ALGORITHM=INPLACE, LOCK=NONE;

-- ------------------------------------------------------------
-- 9. user
-- 查询: WHERE account = ?   （登录）
-- ------------------------------------------------------------
ALTER TABLE `user`
    ADD UNIQUE INDEX `uk_user_account` (`account`),
    ALGORITHM=INPLACE, LOCK=NONE;

-- ------------------------------------------------------------
-- 10. admin
-- uk_account 已经覆盖 account 查询，idx_account 冗余
-- ------------------------------------------------------------
ALTER TABLE `admin`
    DROP INDEX `idx_account`,
    ALGORITHM=INPLACE, LOCK=NONE;

-- ------------------------------------------------------------
-- 11. task_waybill
-- uk_task_waybill(task_id, waybill_id) 已经覆盖 task_id 查询
-- ------------------------------------------------------------
ALTER TABLE `task_waybill`
    DROP INDEX `idx_task_id`,
    ALGORITHM=INPLACE, LOCK=NONE;

-- ------------------------------------------------------------
-- 12. freight_rule（可选，表很小）
-- 查询: WHERE rule_type = ? AND is_deleted = 0 LIMIT 1
-- ------------------------------------------------------------
ALTER TABLE `freight_rule`
    ADD INDEX `idx_freight_rule_type_deleted`
        (`rule_type`, `is_deleted`),
    ALGORITHM=INPLACE, LOCK=NONE;

ALTER TABLE `freight_rule`
    DROP INDEX `idx_rule_type`,
    ALGORITHM=INPLACE, LOCK=NONE;

-- ------------------------------------------------------------
-- 验证 SQL（执行后用 EXPLAIN ANALYZE 对比）
-- ------------------------------------------------------------
-- EXPLAIN ANALYZE
-- SELECT COUNT(*) FROM transport_task
-- WHERE is_deleted = 0 AND start_id = 2068882907082412035;
--
-- EXPLAIN ANALYZE
-- SELECT * FROM address_book
-- WHERE user_id = 1
-- ORDER BY is_default DESC, update_time ASC;
--
-- EXPLAIN ANALYZE
-- SELECT COUNT(*) FROM waybill WHERE start_organ_id = 2068882907082412035;
--
-- EXPLAIN ANALYZE
-- SELECT * FROM truck
-- WHERE organ_id = 2068882907082412035 AND status = 1
-- ORDER BY create_time DESC;
