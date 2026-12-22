-- ============================================================
-- 一致性/事务测试数据
-- 说明：
--   1. 使用固定的 99xxxx 前缀 id 和 TST_ 前缀订单号，避免污染业务数据
--   2. 每次执行前先清理旧测试数据
-- ============================================================

-- ---------- 清理 ----------
DELETE FROM task_waybill
WHERE task_id IN (9900000000000040, 9900000000000041, 9900000000000042, 9900000000000043);

DELETE FROM waybill
WHERE id IN (9900000000000050, 9900000000000051);

DELETE FROM transport_task
WHERE id IN (9900000000000040, 9900000000000041, 9900000000000042, 9900000000000043);

DELETE FROM courier_task
WHERE id IN (9900000000000001, 9900000000000002);

DELETE FROM truck
WHERE id IN (9900000000000030, 9900000000000031);

DELETE FROM driver
WHERE id IN (9900000000000020, 9900000000000021, 9900000000000022);

DELETE FROM user_order
WHERE id IN (
    'TST_ORDER_PICKUP_1',
    'TST_ORDER_DISPATCH_1',
    'TST_ORDER_START_1',
    'TST_ORDER_WAYSTATUS_1'
);

DELETE FROM message_outbox
WHERE biz_id LIKE 'TST_ORDER_%'
   OR biz_id IN (
       '9900000000000040',
       '9900000000000041',
       '9900000000000042',
       '9900000000000043'
   );

-- ---------- 用户订单 ----------
INSERT INTO user_order
(id, user_id, status,
 sender_organ_id, sender_name, sender_address, sender_phone,
 receiver_organ_id, receiver_name, receiver_phone, receiver_address,
 item_info, estimate_weight, estimate_volume, weight, volume)
VALUES
('TST_ORDER_PICKUP_1', 1, 1,
 2068882907082412035, '测试寄件人', '测试地址A', '13800138001',
 2068879663379767300, '测试收件人', '13800138002', '测试地址B',
 '取件测试物品', 1000, 2000, NULL, NULL),
('TST_ORDER_DISPATCH_1', 1, 1,
 2068882907082412035, '测试寄件人', '测试地址A', '13800138001',
 2068879663379767300, '测试收件人', '13800138002', '测试地址B',
 '派件测试物品', 1000, 2000, NULL, NULL),
('TST_ORDER_START_1', 1, 1,
 2068882907082412035, '测试寄件人', '测试地址A', '13800138001',
 2068879663379767300, '测试收件人', '13800138002', '测试地址B',
 '发车测试物品', 1000, 2000, 1000, 2000),
('TST_ORDER_WAYSTATUS_1', 1, 1,
 2068882907082412035, '测试寄件人', '测试地址A', '13800138001',
 2068879663379767300, '测试收件人', '13800138002', '测试地址B',
 '运单状态测试物品', 1000, 2000, 1000, 2000);

-- ---------- 快递员任务 ----------
-- task_type: 1-PICK_UP 2-DISPATCH；status: 1-PROCESSING 2-COMPLETED
INSERT INTO courier_task
(id, task_type, order_id, courier_id, name, phone, address, item_info,
 estimate_weight, estimate_volume, status)
VALUES
(9900000000000001, 1, 'TST_ORDER_PICKUP_1', 9900000000000010,
 '测试寄件人', '13800138001', '测试地址A', '取件测试物品', 1000, 2000, 1),
(9900000000000002, 2, 'TST_ORDER_DISPATCH_1', 9900000000000010,
 '测试收件人', '13800138002', '测试地址B', '派件测试物品', 1000, 2000, 1);

-- ---------- 司机 ----------
-- status: 1-RELAX 3-TRANSPORTING
INSERT INTO driver
(id, name, organ_id, status, phone, account)
VALUES
(9900000000000020, '测试司机20', 2068882907082412035, 1, '13900000020', 'tstdrv20'),
(9900000000000021, '测试司机21', 2068882907082412035, 3, '13900000021', 'tstdrv21'),
(9900000000000022, '测试司机22', 2068882907082412035, 3, '13900000022', 'tstdrv22');

-- ---------- 卡车 ----------
-- status: 1-RELAX 2-TRANSPORTING
INSERT INTO truck
(id, number, type, organ_id, weight, volume, status)
VALUES
(9900000000000030, 'TSTTRK030', 1, 2068882907082412035, 5000, 5000, 1),
(9900000000000031, 'TSTTRK031', 1, 2068882907082412035, 5000, 5000, 2);

-- ---------- 运输任务 ----------
-- status: 1-CREATED 2-PROCESSING 3-ARRIVED 4-COMPLETED
INSERT INTO transport_task
(id, task_no, driver_id, start_id, end_id, truck_id, status, weight, volume, is_deleted)
VALUES
-- arrive 测试：到站
(9900000000000040, 'TSTARRIVE01', 9900000000000020,
 2068882907082412035, 2068879663379767300, 9900000000000030, 2, 0, 0, 0),
-- startTransport 正常测试：带一个运单
(9900000000000041, 'TSTSTART01', 9900000000000020,
 2068882907082412035, 2068879663379767300, 9900000000000030, 1, 0, 0, 0),
-- comeBackRegistry 正常测试：有合法 truckId
(9900000000000042, 'TSTBACK01', 9900000000000022,
 2068882907082412035, 2068879663379767300, 9900000000000031, 3, 0, 0, 0),
-- comeBackRegistry 回滚测试：truckId 为空，触发 baseFeign 失败
(9900000000000043, 'TSTBACK02', 9900000000000021,
 2068882907082412035, 2068879663379767300, NULL, 3, 0, 0, 0);

-- ---------- 运单 ----------
-- status: 1-CREATED 3-IN_TRANSIT
INSERT INTO waybill
(id, order_id, start_organ_id, end_organ_id, current_organ_id, next_organ_id,
 weight, volume, status)
VALUES
(9900000000000050, 'TST_ORDER_START_1',
 2068882907082412035, 2068879663379767300,
 2068882907082412035, 2068879663379767300, 1000, 2000, 1),
(9900000000000051, 'TST_ORDER_WAYSTATUS_1',
 2068882907082412035, 2068879663379767300,
 2068882907082412035, 2068879663379767300, 1000, 2000, 1);

-- startTransport 测试任务关联一个运单
INSERT INTO task_waybill (task_id, waybill_id, load_time)
VALUES (9900000000000041, 9900000000000050, NOW());
