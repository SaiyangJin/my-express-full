#!/usr/bin/env bash
# ============================================================
# 一致性测试脚本
# 前置条件：
#   - MySQL / RabbitMQ / Redis / Seata 已启动
#   - base/oms/courier/driver/transport 五个服务已启动并注册到 Nacos
#   - 数据库 message_outbox 已是新结构（biz_id/exchange/routing_key/status...）
#
# 用法：
#   bash scripts/consistency/run-consistency-tests.sh
# ============================================================

set -u

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/../.." && pwd)"

MYSQL_CONTAINER="${MYSQL_CONTAINER:-my-express-mysql}"
MYSQL_USER="${MYSQL_USER:-root}"
MYSQL_PWD="${MYSQL_PWD:-root}"
MYSQL_DB="${MYSQL_DB:-my-express-user}"

COURIER_BASE="${COURIER_BASE:-http://127.0.0.1:8093}"
DRIVER_BASE="${DRIVER_BASE:-http://127.0.0.1:8094}"
OMS_BASE="${OMS_BASE:-http://127.0.0.1:8095}"
TRANSPORT_BASE="${TRANSPORT_BASE:-http://127.0.0.1:8098}"
BASE_BASE="${BASE_BASE:-http://127.0.0.1:8107}"
RESP_FILE="$SCRIPT_DIR/.tst_resp.$$"

PASS_COUNT=0
FAIL_COUNT=0
FAILED_NAMES=()

# ---------- 工具函数 ----------

mysql_exec() {
  docker exec -i "$MYSQL_CONTAINER" mysql -u"$MYSQL_USER" -p"$MYSQL_PWD" \
    --default-character-set=utf8mb4 -N -B "$MYSQL_DB" -e "$1" 2>/dev/null
}

mysql_query() {
  mysql_exec "$1" | tr -d '\r' | head -n 1
}

assert_eq() {
  local actual="$1"
  local expected="$2"
  local label="$3"
  if [ "$actual" = "$expected" ]; then
    echo "  [PASS] $label (actual=$actual)"
    PASS_COUNT=$((PASS_COUNT + 1))
  else
    echo "  [FAIL] $label (expected=$expected, actual=$actual)"
    FAIL_COUNT=$((FAIL_COUNT + 1))
    FAILED_NAMES+=("$label")
  fi
}

# 等待 outbox 行变为已发送状态 1
wait_outbox_sent() {
  local biz_id="$1"
  local exchange="$2"
  local routing_key="$3"
  local i
  for i in $(seq 1 30); do
    local status
    status="$(mysql_query "SELECT status FROM message_outbox WHERE biz_id='${biz_id}' AND exchange='${exchange}' AND routing_key='${routing_key}' LIMIT 1")"
    if [ "$status" = "1" ]; then
      echo "$status"
      return 0
    fi
    sleep 1
  done
  mysql_query "SELECT IFNULL(MAX(status), -1) FROM message_outbox WHERE biz_id='${biz_id}' AND exchange='${exchange}' AND routing_key='${routing_key}'"
}

wait_order_status() {
  local order_id="$1"
  local expect_status="$2"
  local i
  for i in $(seq 1 30); do
    local st
    st="$(mysql_query "SELECT status FROM user_order WHERE id='${order_id}'")"
    if [ "$st" = "$expect_status" ]; then
      echo "$st"
      return 0
    fi
    sleep 1
  done
  mysql_query "SELECT IFNULL(MAX(status), -1) FROM user_order WHERE id='${order_id}'"
}

base_info_header() {
  local id="$1"
  local json="{\"id\":${id},\"account\":\"test\",\"name\":\"test\",\"phone\":\"13800138000\"}"
  local b64
  b64="$(printf '%s' "$json" | base64 | tr -d '\n')"
  echo "base-info: $b64"
}

call_api() {
  # 用法: call_api METHOD URL [BODY] [BASE_INFO_ID]
  local method="$1"
  local url="$2"
  local body="${3:-}"
  local info_id="${4:-}"

  local headers=(-H "Content-Type: application/json")
  if [ -n "$info_id" ]; then
    headers+=(-H "$(base_info_header "$info_id")")
  fi

  if [ -n "$body" ]; then
    curl -s -S -m 20 -o "$RESP_FILE" -w '%{http_code}' \
      -X "$method" "${headers[@]}" -d "$body" "$url"
  else
    curl -s -S -m 20 -o "$RESP_FILE" -w '%{http_code}' \
      -X "$method" "${headers[@]}" "$url"
  fi
}

print_resp() {
  if [ -f "$RESP_FILE" ]; then
    echo "  response: $(cat "$RESP_FILE")"
    rm -f "$RESP_FILE"
  fi
}

# ---------- 0. 检查基础设施 ----------

echo "=== 0. 检查基础设施 ==="
if ! docker ps --format '{{.Names}}' | grep -q "^${MYSQL_CONTAINER}$"; then
  echo "MySQL 容器 ${MYSQL_CONTAINER} 未运行"
  exit 1
fi

for url in "$COURIER_BASE/courier/available" "$DRIVER_BASE/driver/task/has?taskId=1" \
           "$TRANSPORT_BASE/transport/getWaybillBatch?waybillIdList=1" "$OMS_BASE/order/TST_CHECK" \
           "$BASE_BASE/base/truck/undispatched/1"; do
  code="$(curl -s -m 5 -o /dev/null -w '%{http_code}' "$url" || true)"
  if [ "$code" = "000" ]; then
    echo "服务未启动或不可达: $url"
    exit 1
  fi
done
echo "  [OK] 基础设施可访问"

# ---------- 1. 导入测试数据 ----------

echo "=== 1. 导入测试数据 ==="
docker exec -i "$MYSQL_CONTAINER" mysql -u"$MYSQL_USER" -p"$MYSQL_PWD" \
  --default-character-set=utf8mb4 "$MYSQL_DB" < "$SCRIPT_DIR/test-data.sql" 2>/dev/null
echo "  [OK] 测试数据已导入"

# ---------- 2. Outbox: sendDispatchTaskMsg ----------

echo "=== 2. Outbox: sendDispatchTaskMsg ==="
SEND_MSG_ORDER="TST_ORDER_SENDMSG_1"
SEND_MSG_JSON='{"name":"Test Receiver","orderId":"TST_ORDER_SENDMSG_1","phone":"13800138002","address":"Test Address B","itemInfo":"Test Item","longitude":116.4,"latitude":39.9,"taskType":1,"estimateWeight":1000,"estimateVolume":2000}'
code="$(call_api POST "$COURIER_BASE/courier/task/send-msg" "$SEND_MSG_JSON")"
print_resp
assert_eq "$code" "200" "sendDispatchTaskMsg HTTP 200"
assert_eq "$(mysql_query "SELECT COUNT(*) FROM message_outbox WHERE biz_id='TST_ORDER_SENDMSG_1:PICK_UP' AND exchange='courierTask.direct' AND routing_key='courierTask.create'")" "1" "outbox 写入 courierTask.create 记录"
assert_eq "$(wait_outbox_sent "TST_ORDER_SENDMSG_1:PICK_UP" "courierTask.direct" "courierTask.create")" "1" "outbox relay 已投递 courierTask.create"
echo "  [INFO] 等待 relay 期间若消息未被业务消费完，不影响本断言；消费者侧错误见服务日志"

# ---------- 3. Outbox: arrive ----------

echo "=== 3. Outbox: TransportTaskService.arrive ==="
ARRIVE_TASK_ID="9900000000000040"
code="$(call_api POST "$DRIVER_BASE/driver/task/arrive" \
  "{\"taskId\":${ARRIVE_TASK_ID},\"endCredList\":\"[\\\"arrive.jpg\\\"]\"}")"
print_resp
assert_eq "$code" "200" "arrive HTTP 200"
assert_eq "$(mysql_query "SELECT status FROM transport_task WHERE id=${ARRIVE_TASK_ID}")" "3" "arrive 后运输任务状态=ARRIVED(3)"
assert_eq "$(mysql_query "SELECT COUNT(*) FROM message_outbox WHERE biz_id='${ARRIVE_TASK_ID}' AND exchange='dispatch.direct' AND routing_key='dispatch.arriveFreightPlan'")" "1" "arrive 写入 arrival outbox 记录"
assert_eq "$(wait_outbox_sent "${ARRIVE_TASK_ID}" "dispatch.direct" "dispatch.arriveFreightPlan")" "1" "outbox relay 已投递 dispatch.arriveFreightPlan"

# ---------- 4. Outbox: pickUpAndCreateTransportInfo ----------

echo "=== 4. Outbox: CourierTaskService.pickUpAndCreateTransportInfo ==="
PICKUP_TASK_ID="9900000000000001"
PICKUP_COURIER_ID="9900000000000010"
PICKUP_ORDER_ID="TST_ORDER_PICKUP_1"
code="$(call_api POST "$COURIER_BASE/courier/task/pickup" \
  "{\"taskId\":${PICKUP_TASK_ID},\"credList\":[\"pickup.jpg\"],\"weight\":1200,\"volume\":3000}" "$PICKUP_COURIER_ID")"
print_resp
assert_eq "$code" "200" "pickUpAndCreateTransportInfo HTTP 200"
assert_eq "$(mysql_query "SELECT status FROM courier_task WHERE id=${PICKUP_TASK_ID}")" "2" "pickUp 后快递员任务状态=COMPLETED(2)"
assert_eq "$(mysql_query "SELECT COUNT(*) FROM message_outbox WHERE biz_id='${PICKUP_ORDER_ID}' AND exchange='order.direct' AND routing_key='order.statusUpdate'")" "1" "pickUp 写入 order.statusUpdate outbox 记录"
assert_eq "$(mysql_query "SELECT COUNT(*) FROM message_outbox WHERE biz_id='${PICKUP_ORDER_ID}' AND exchange='transport.direct' AND routing_key='transport.infoCreate'")" "1" "pickUp 写入 transport.infoCreate outbox 记录"
assert_eq "$(wait_outbox_sent "$PICKUP_ORDER_ID" "order.direct" "order.statusUpdate")" "1" "outbox relay 已投递 order.statusUpdate"
assert_eq "$(wait_outbox_sent "$PICKUP_ORDER_ID" "transport.direct" "transport.infoCreate")" "1" "outbox relay 已投递 transport.infoCreate"
assert_eq "$(wait_order_status "$PICKUP_ORDER_ID" 2)" "2" "oms 消费 order.statusUpdate 后订单状态=PROCESSING(2)"
assert_eq "$(mysql_query "SELECT CONCAT(IFNULL(weight,'NULL'),',',IFNULL(volume,'NULL')) FROM user_order WHERE id='${PICKUP_ORDER_ID}'")" "1200,3000" "oms 消费后订单重量/体积更新"

# ---------- 5. Seata: CourierTaskFlowService.dispatch ----------

echo "=== 5. Seata: CourierTaskFlowService.dispatch ==="
DISPATCH_TASK_ID="9900000000000002"
DISPATCH_COURIER_ID="9900000000000010"
DISPATCH_ORDER_ID="TST_ORDER_DISPATCH_1"
code="$(call_api POST "$COURIER_BASE/courier/task/dispatch" \
  "{\"taskId\":${DISPATCH_TASK_ID}}" "$DISPATCH_COURIER_ID")"
print_resp
assert_eq "$code" "200" "dispatch HTTP 200"
assert_eq "$(mysql_query "SELECT status FROM courier_task WHERE id=${DISPATCH_TASK_ID}")" "2" "dispatch 后快递员任务=COMPLETED(2)"
assert_eq "$(mysql_query "SELECT status FROM user_order WHERE id='${DISPATCH_ORDER_ID}'")" "4" "dispatch 后订单=COMPLETED(4)"

# ---------- 6. Seata: TransportTaskFlowService.startTransport ----------

echo "=== 6. Seata: TransportTaskFlowService.startTransport ==="
START_TASK_ID="9900000000000041"
START_DRIVER_ID="9900000000000020"
START_ORDER_ID="TST_ORDER_START_1"
START_WAYBILL_ID="9900000000000050"
code="$(call_api POST "$DRIVER_BASE/driver/task/start" \
  "{\"taskId\":${START_TASK_ID},\"startCredList\":\"[\\\"start.jpg\\\"]\"}" "$START_DRIVER_ID")"
print_resp
assert_eq "$code" "200" "startTransport HTTP 200"
assert_eq "$(mysql_query "SELECT status FROM transport_task WHERE id=${START_TASK_ID}")" "2" "startTransport 后运输任务=PROCESSING(2)"
assert_eq "$(mysql_query "SELECT status FROM driver WHERE id=${START_DRIVER_ID}")" "3" "startTransport 后司机=TRANSPORTING(3)"
assert_eq "$(mysql_query "SELECT status FROM waybill WHERE id=${START_WAYBILL_ID}")" "3" "startTransport 后运单=IN_TRANSIT(3)"
assert_eq "$(mysql_query "SELECT status FROM user_order WHERE id='${START_ORDER_ID}'")" "3" "startTransport 后订单=TRANSPORTING(3)"

# ---------- 7. Seata: WayBillFlowService.setWaybillStatusList ----------

echo "=== 7. Seata: WayBillFlowService.setWaybillStatusList ==="
WAYSTATUS_WAYBILL_ID="9900000000000051"
WAYSTATUS_ORDER_ID="TST_ORDER_WAYSTATUS_1"
code="$(call_api PUT "$TRANSPORT_BASE/transport/waybill/status?status=IN_TRANSIT" "[${WAYSTATUS_WAYBILL_ID}]")"
print_resp
assert_eq "$code" "200" "setWaybillStatusList HTTP 200"
assert_eq "$(mysql_query "SELECT status FROM waybill WHERE id=${WAYSTATUS_WAYBILL_ID}")" "3" "setWaybillStatusList 后运单=IN_TRANSIT(3)"
assert_eq "$(mysql_query "SELECT status FROM user_order WHERE id='${WAYSTATUS_ORDER_ID}'")" "3" "setWaybillStatusList 后订单=TRANSPORTING(3)"

# ---------- 8. Seata: TransportTaskFlowService.comeBackRegistry 正常提交 ----------

echo "=== 8. Seata: comeBackRegistry 正常提交 ==="
BACK_TASK_ID="9900000000000042"
BACK_DRIVER_ID="9900000000000022"
BACK_TRUCK_ID="9900000000000031"
code="$(call_api POST "$DRIVER_BASE/driver/task/comeback?taskId=${BACK_TASK_ID}" "" "$BACK_DRIVER_ID")"
print_resp
assert_eq "$code" "200" "comeBackRegistry HTTP 200"
assert_eq "$(mysql_query "SELECT status FROM transport_task WHERE id=${BACK_TASK_ID}")" "4" "comeBackRegistry 后运输任务=COMPLETED(4)"
assert_eq "$(mysql_query "SELECT status FROM driver WHERE id=${BACK_DRIVER_ID}")" "1" "comeBackRegistry 后司机=RELAX(1)"
assert_eq "$(mysql_query "SELECT status FROM truck WHERE id=${BACK_TRUCK_ID}")" "1" "comeBackRegistry 后卡车=RELAX(1)"

# ---------- 9. Seata: comeBackRegistry 远程失败回滚 ----------

echo "=== 9. Seata: comeBackRegistry 远程失败回滚 ==="
ROLLBACK_TASK_ID="9900000000000043"
ROLLBACK_DRIVER_ID="9900000000000021"
code="$(call_api POST "$DRIVER_BASE/driver/task/comeback?taskId=${ROLLBACK_TASK_ID}" "" "$ROLLBACK_DRIVER_ID")"
print_resp
sleep 1
assert_eq "$(mysql_query "SELECT status FROM transport_task WHERE id=${ROLLBACK_TASK_ID}")" "3" "回滚测试：运输任务仍为 ARRIVED(3)"
assert_eq "$(mysql_query "SELECT status FROM driver WHERE id=${ROLLBACK_DRIVER_ID}")" "3" "回滚测试：司机仍为 TRANSPORTING(3)"
echo "  [INFO] 该请求因 truckId 为空导致 baseFeign 失败，若 Seata 生效，driver 本地任务/司机状态应已回滚"

# ---------- 结果汇总 ----------

echo
echo "============================================================"
echo "测试完成：PASS=${PASS_COUNT}, FAIL=${FAIL_COUNT}"
if [ "$FAIL_COUNT" -ne 0 ]; then
  echo "失败项："
  for n in "${FAILED_NAMES[@]}"; do
    echo "  - $n"
  done
  echo "服务日志位置：${LOG_DIR:-/path/to/logs}"
  exit 1
fi
echo "全部通过"
