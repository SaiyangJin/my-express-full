<template>
  <view class="container">
    <!-- 导航栏 -->
    <view class="nav-bar">
      <view
        v-for="(tab, index) in tabs"
        :key="index"
        class="nav-item"
        :class="{ active: currentPage === index }"
        @click="changePage(index)"
      >
        {{ tab.label }}
      </view>
    </view>

    <!-- 任务列表 -->
    <view class="list-container">
      <view v-for="item in taskList" :key="item.id" class="task-card">
        <!-- 任务编号和状态 -->
        <view class="task-header">
          <view class="task-no">任务号: {{ item.taskNo }}</view>
          <view class="task-status" :class="getStatusClass(currentPage)">
            {{ tabs[currentPage].label }}
          </view>
        </view>

        <!-- 起点信息 -->
        <view class="route-info">
          <view class="route-point">
            <view class="point-icon start">起</view>
            <view class="point-content">
              <view class="point-name">{{ item.startOrganVO.name }}</view>
              <view class="point-type">{{ getOrganType(item.startOrganVO.type) }}</view>
            </view>
          </view>

          <!-- 路线连接线 -->
          <view class="route-line">
            <view class="line-icon">→</view>
          </view>

          <!-- 终点信息 -->
          <view class="route-point">
            <view class="point-icon end">终</view>
            <view class="point-content">
              <view class="point-name">{{ item.endOrganVO.name }}</view>
              <view class="point-type">{{ getOrganType(item.endOrganVO.type) }}</view>
            </view>
          </view>
        </view>

        <!-- 任务详情 -->
        <view class="task-details">
          <view class="detail-row">
            <view class="detail-item">
              <text class="detail-label">计划发车:</text>
              <text class="detail-value">{{ formatTime(item.planLeavingTime) }}</text>
            </view>
            <view class="detail-item">
              <text class="detail-label">计划到达:</text>
              <text class="detail-value">{{ formatTime(item.planArrivingTime) }}</text>
            </view>
          </view>
          
          <view class="detail-row">
            <view class="detail-item">
              <text class="detail-label">货物重量:</text>
              <text class="detail-value">{{ formatWeight(item.weight) }}</text>
            </view>
            <view class="detail-item">
              <text class="detail-label">货物体积:</text>
              <text class="detail-value">{{ formatVolume(item.volume) }}</text>
            </view>
          </view>
        </view>

        <!-- 操作按钮 -->
        <view class="action-btn" @click="handleAction(item)">
          {{ currentStatus.buttonText }}
        </view>
      </view>

      <!-- 无数据提示 -->
      <view v-if="!loading && taskList.length === 0" class="no-data">
        <view class="no-data-icon">📦</view>
        <view class="no-data-text">暂无{{ tabs[currentPage].label }}任务</view>
      </view>

      <!-- 加载中提示 -->
      <view v-if="loading" class="loading-container">
        <view class="loading-spinner"></view>
        <view class="loading-text">加载中...</view>
      </view>
    </view>

    <!-- 数据统计 -->
    <view class="data-count">
      共 {{ count }} 条任务
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import request from '../../utils/request.js';

// Tab 配置
const tabs = [
  { label: '待出发', type: 1 },
  { label: '运输中', type: 2 },
  { label: '已到站', type: 3 },
];

const taskList = ref([]);
const count = ref(0);
const currentPage = ref(0);
const loading = ref(false);
const pageSize = 10;
const pageNum = 1;

// 状态映射
const statusMap = {
  0: { buttonText: '开始运输' },
  1: { buttonText: '确认到站' },
  2: { buttonText: '查看详情' }
};

const currentStatus = computed(() => {
  return statusMap[currentPage.value];
});

// 机构类型映射
const organTypeMap = {
  1: '转运中心',
  2: '分拣中心',
  3: '营业部'
};

onMounted(() => {
  changePage(0);
});

// 切换页面
const changePage = async (index) => {
  currentPage.value = index;
  taskList.value = [];
  count.value = 0;
  loading.value = true;

  try {
    const res = await request.get(`/driver/task/getPage?pageSize=${pageSize}&pageNum=${pageNum}&type=${tabs[index].type}`);

    const data = res.data?.data || res.data || {};
	console.log("current res is",res,"data is",data);
    count.value = data.count ?? 0;
    taskList.value = data.list ?? [];
  } catch (err) {
    console.error('获取任务列表失败:', err);
    uni.showToast({ 
      title: '加载失败', 
      icon: 'none',
      duration: 2000
    });
  } finally {
    loading.value = false;
  }
};

// 获取机构类型文本
const getOrganType = (type) => {
  return organTypeMap[type] || '未知';
};

// 获取状态样式类
const getStatusClass = (index) => {
  const classes = ['status-ready', 'status-transporting', 'status-arrived'];
  return classes[index];
};

// 格式化时间
const formatTime = (timeStr) => {
  if (!timeStr) return '-';
  const date = new Date(timeStr);
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  return `${month}-${day} ${hours}:${minutes}`;
};

// 格式化重量（转换为吨）
const formatWeight = (weight) => {
  if (!weight) return '0 kg';
  if (weight >= 1000) {
    return (weight / 1000).toFixed(2) + ' 吨';
  }
  return weight + ' kg';
};

// 格式化体积（转换为立方米）
const formatVolume = (volume) => {
  if (!volume) return '0 cm³';
  if (volume >= 1000000) {
    return (volume / 1000000).toFixed(2) + ' m³';
  }
  return volume + ' cm³';
};

// 处理操作按钮点击
const handleAction = (item) => {
  console.log('操作任务:', item.id, '当前状态:', tabs[currentPage.value].label);
  
  // 跳转到详情页
  uni.navigateTo({
    url: `/pages/TaskDetail/TaskDetail?taskId=${item.id}&status=${currentPage.value}`
  });
};
</script>

<style lang="scss" scoped>
.container {
  background: linear-gradient(135deg, #e8f5e9 0%, #f1f8e9 100%);
  min-height: 100vh;
  padding: 20rpx;
}

.nav-bar {
  display: flex;
  justify-content: space-around;
  background: linear-gradient(135deg, #4caf50 0%, #66bb6a 100%);
  border-radius: 16rpx;
  padding: 24rpx 0;
  margin-bottom: 30rpx;
  box-shadow: 0 8rpx 24rpx rgba(76, 175, 80, 0.3);
}

.nav-item {
  color: white;
  font-size: 32rpx;
  padding: 16rpx 32rpx;
  border-radius: 12rpx;
  transition: all 0.3s ease;
  font-weight: 500;
}

.nav-item.active {
  background-color: rgba(255, 255, 255, 0.25);
  font-weight: bold;
  transform: scale(1.05);
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.15);
}

.list-container {
  margin-bottom: 120rpx;
}

.task-card {
  background: white;
  border-radius: 20rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border: 2rpx solid rgba(76, 175, 80, 0.1);
}

.task-card:active {
  transform: translateY(-4rpx);
  box-shadow: 0 12rpx 32rpx rgba(0, 0, 0, 0.12);
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24rpx;
  padding-bottom: 20rpx;
  border-bottom: 2rpx solid #e8f5e9;
}

.task-no {
  font-size: 32rpx;
  font-weight: bold;
  color: #2e7d32;
}

.task-status {
  font-size: 26rpx;
  padding: 8rpx 20rpx;
  border-radius: 20rpx;
  font-weight: 500;
}

.status-ready {
  background-color: #fff3e0;
  color: #f57c00;
}

.status-transporting {
  background-color: #e3f2fd;
  color: #1976d2;
}

.status-arrived {
  background-color: #e8f5e9;
  color: #388e3c;
}

.route-info {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24rpx;
  padding: 20rpx;
  background: linear-gradient(135deg, #f1f8e9 0%, #e8f5e9 100%);
  border-radius: 12rpx;
}

.route-point {
  display: flex;
  align-items: center;
  flex: 1;
}

.point-icon {
  width: 60rpx;
  height: 60rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  font-weight: bold;
  color: white;
  margin-right: 16rpx;
  flex-shrink: 0;
}

.point-icon.start {
  background: linear-gradient(135deg, #4caf50 0%, #66bb6a 100%);
}

.point-icon.end {
  background: linear-gradient(135deg, #ff9800 0%, #ffb74d 100%);
}

.point-content {
  flex: 1;
}

.point-name {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 6rpx;
}

.point-type {
  font-size: 24rpx;
  color: #666;
}

.route-line {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 16rpx;
}

.line-icon {
  font-size: 48rpx;
  color: #4caf50;
  font-weight: bold;
}

.task-details {
  margin-bottom: 24rpx;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16rpx;
}

.detail-item {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.detail-label {
  font-size: 24rpx;
  color: #999;
  margin-bottom: 6rpx;
}

.detail-value {
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
}

.action-btn {
  background: linear-gradient(135deg, #4caf50 0%, #66bb6a 100%);
  color: white;
  padding: 24rpx;
  border-radius: 12rpx;
  font-size: 32rpx;
  font-weight: bold;
  text-align: center;
  box-shadow: 0 6rpx 16rpx rgba(76, 175, 80, 0.4);
  transition: all 0.3s ease;
}

.action-btn:active {
  transform: scale(0.98);
  box-shadow: 0 4rpx 12rpx rgba(76, 175, 80, 0.3);
}

.no-data {
  text-align: center;
  padding: 120rpx 40rpx;
  background: white;
  border-radius: 20rpx;
  margin-top: 40rpx;
  box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.08);
}

.no-data-icon {
  font-size: 120rpx;
  margin-bottom: 20rpx;
}

.no-data-text {
  font-size: 32rpx;
  color: #666;
}

.loading-container {
  text-align: center;
  padding: 80rpx 40rpx;
  background: white;
  border-radius: 20rpx;
  margin-top: 40rpx;
  box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.08);
}

.loading-spinner {
  width: 80rpx;
  height: 80rpx;
  border: 6rpx solid #e8f5e9;
  border-top: 6rpx solid #4caf50;
  border-radius: 50%;
  margin: 0 auto 20rpx;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading-text {
  font-size: 32rpx;
  color: #666;
}

.data-count {
  position: fixed;
  right: 40rpx;
  bottom: 140rpx;
  background: linear-gradient(135deg, #4caf50 0%, #66bb6a 100%);
  color: white;
  padding: 20rpx 32rpx;
  border-radius: 40rpx;
  font-size: 28rpx;
  font-weight: 500;
  box-shadow: 0 8rpx 24rpx rgba(76, 175, 80, 0.4);
  z-index: 100;
}
</style>