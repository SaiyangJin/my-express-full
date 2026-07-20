<template>
  <view class="container">
    <!-- 加载中 -->
    <view v-if="loading" class="loading-container">
      <view class="loading-spinner"></view>
      <view class="loading-text">加载任务详情...</view>
    </view>

    <template v-else-if="taskDetail">
      <!-- 顶部状态栏 -->
      <view class="status-bar" :class="getStatusClass(taskStatus)">
        <view class="status-label">{{ statusLabels[taskStatus] }}</view>
        <view class="task-no">任务号: {{ taskDetail.taskNo }}</view>
      </view>

      <!-- 车辆信息卡片 - 车牌号突出 -->
      <view class="card truck-card">
        <view class="card-title">🚛 车辆信息</view>
        <view class="truck-plate">{{ taskDetail.truckSimpleVO?.number || '暂无车牌' }}</view>
        <view class="truck-info-row">
          <view class="truck-info-item">
            <text class="info-label">车辆类型</text>
            <text class="info-value">{{ getTruckType(taskDetail.truckSimpleVO?.type) }}</text>
          </view>
          <view class="truck-info-item">
            <text class="info-label">核定载重</text>
            <text class="info-value">{{ formatWeight(taskDetail.truckSimpleVO?.weight) }}</text>
          </view>
          <view class="truck-info-item">
            <text class="info-label">核定体积</text>
            <text class="info-value">{{ formatVolume(taskDetail.truckSimpleVO?.volume) }}</text>
          </view>
        </view>
      </view>

      <!-- 路线信息卡片 -->
      <view class="card route-card">
        <view class="card-title">📍 运输路线</view>
        <view class="route-info">
          <view class="route-point">
            <view class="point-icon start">起</view>
            <view class="point-content">
              <view class="point-name">{{ taskDetail.startOrganVO?.name }}</view>
              <view class="point-type">{{ getOrganType(taskDetail.startOrganVO?.type) }}</view>
            </view>
          </view>
          <view class="route-line">
            <view class="line-icon">→</view>
          </view>
          <view class="route-point">
            <view class="point-icon end">终</view>
            <view class="point-content">
              <view class="point-name">{{ taskDetail.endOrganVO?.name }}</view>
              <view class="point-type">{{ getOrganType(taskDetail.endOrganVO?.type) }}</view>
            </view>
          </view>
        </view>
        <view class="time-row">
          <view class="time-item">
            <text class="time-label">计划发车</text>
            <text class="time-value">{{ formatTime(taskDetail.planLeavingTime) }}</text>
          </view>
          <view class="time-item">
            <text class="time-label">计划到达</text>
            <text class="time-value">{{ formatTime(taskDetail.planArrivingTime) }}</text>
          </view>
        </view>
      </view>

      <!-- 货物清单卡片 -->
      <view class="card freight-card">
        <view class="card-title">
          📦 货物清单
          <text class="freight-count">{{ checkedCount }}/{{ freightList.length }}</text>
        </view>
        
        <view v-if="freightList.length === 0" class="no-freight">
          暂无货物信息
        </view>

        <view 
          v-for="(item, index) in freightList" 
          :key="item.waybillId" 
          class="freight-item"
          :class="{ checked: item.checked }"
          @click="toggleCheck(index)"
        >
          <view class="check-box" :class="{ active: item.checked }">
            <text v-if="item.checked" class="check-icon">✓</text>
          </view>
          <view class="freight-content">
            <view class="freight-name">{{ item.itemInfo }}</view>
            <view class="freight-detail">
              <text>运单号: {{ item.waybillId }}</text>
            </view>
            <view class="freight-meta">
              <text>重量: {{ formatWeight(item.weight) }}</text>
              <text class="meta-divider">|</text>
              <text>体积: {{ formatVolume(item.volume) }}</text>
            </view>
          </view>
        </view>

        <!-- 进度条 -->
        <view v-if="freightList.length > 0" class="progress-bar">
          <view class="progress-fill" :style="{ width: progressPercent + '%' }"></view>
        </view>
        <view v-if="freightList.length > 0 && !allChecked" class="check-hint">
          ⚠️ 请确认所有货物已装车（点击货物进行勾选）
        </view>
      </view>

      <!-- 拉货凭证上传 -->
      <view v-if="taskStatus === 0" class="card upload-card">
        <view class="card-title">📷 拉货凭证</view>
        <view class="upload-area" @click="chooseImage">
          <template v-if="!proofImage">
            <view class="upload-icon">📸</view>
            <view class="upload-text">点击拍照或选择图片</view>
            <view class="upload-hint">请拍摄装车完成后的现场照片</view>
          </template>
          <template v-else>
            <image class="preview-image" :src="proofImage" mode="aspectFill"></image>
            <view class="remove-btn" @click.stop="removeImage">✕</view>
          </template>
        </view>
        <view v-if="uploading" class="upload-progress">
          <view class="upload-spinner"></view>
          <text>上传中...</text>
        </view>
      </view>

      <!-- 货物汇总 -->
      <view class="card summary-card">
        <view class="card-title">📊 货物汇总</view>
        <view class="summary-row">
          <view class="summary-item">
            <text class="summary-label">总重量</text>
            <text class="summary-value">{{ formatWeight(taskDetail.weight) }}</text>
          </view>
          <view class="summary-item">
            <text class="summary-label">总体积</text>
            <text class="summary-value">{{ formatVolume(taskDetail.volume) }}</text>
          </view>
          <view class="summary-item">
            <text class="summary-label">货物件数</text>
            <text class="summary-value">{{ freightList.length }} 件</text>
          </view>
        </view>
      </view>

      <!-- 底部占位 -->
      <view class="bottom-placeholder"></view>
    </template>

    <!-- 底部操作按钮 -->
    <view class="bottom-bar" v-if="taskDetail">
      <view 
        class="action-btn" 
        :class="{ disabled: !canAction }"
        @click="handleAction"
      >
        {{ buttonText }}
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import request from '../../utils/request.js';

// 页面参数
const taskId = ref('');
const taskStatus = ref(0); // 0:待出发 1:运输中 2:已到站
const loading = ref(true);
const uploading = ref(false);

// 任务详情数据
const taskDetail = ref(null);
const freightList = ref([]);
const proofImage = ref(''); // 凭证图片本地路径
const proofImageUrl = ref(''); // 凭证图片服务器URL

// 状态标签映射
const statusLabels = {
  0: '待出发',
  1: '运输中',
  2: '已到站'
};

// 机构类型映射
const organTypeMap = {
  1: '转运中心',
  2: '分拣中心',
  3: '营业部'
};

// 车辆类型映射
const truckTypeMap = {
  1: '微卡',
  2: '轻卡',
  3: '中卡',
  4: '重卡',
  5: '半挂车'
};

// 计算属性
const checkedCount = computed(() => {
  return freightList.value.filter(item => item.checked).length;
});

const allChecked = computed(() => {
  return freightList.value.length > 0 && checkedCount.value === freightList.value.length;
});

const progressPercent = computed(() => {
  if (freightList.value.length === 0) return 0;
  return (checkedCount.value / freightList.value.length) * 100;
});

// 按钮是否可点击
const canAction = computed(() => {
  if (taskStatus.value === 0) {
    // 待出发：必须全部勾选 + 上传凭证
    return allChecked.value && proofImageUrl.value !== '';
  }
  // 运输中/已到站：直接可点击
  return true;
});

// 按钮文案
const buttonText = computed(() => {
  const texts = {
    0: '开始运输',
    1: '确认到站',
    2: '返回'
  };
  return texts[taskStatus.value] || '操作';
});

onMounted(() => {
  // 获取页面参数
  const pages = getCurrentPages();
  const currentPage = pages[pages.length - 1];
  const options = currentPage.options || currentPage.$page?.options || {};
  
  taskId.value = options.taskId || '';
  taskStatus.value = parseInt(options.status) || 0;
  
  if (taskId.value) {
    fetchTaskDetail();
  } else {
    uni.showToast({ title: '任务ID不存在', icon: 'none' });
    setTimeout(() => uni.navigateBack(), 1500);
  }
});

// 获取任务详情
const fetchTaskDetail = async () => {
  loading.value = true;
  try {
    const res = await request.get(`/driver/task/detail/${taskId.value}`);
    const data = res.data?.data || res.data || {};
    
    taskDetail.value = data;
    
    // 处理货物列表，添加 checked 状态
    freightList.value = (data.freightList || []).map(item => ({
      ...item,
      checked: taskStatus.value !== 0 // 非待出发状态默认已勾选
    }));
    
  } catch (err) {
    console.error('获取任务详情失败:', err);
    uni.showToast({ title: '加载失败', icon: 'none' });
  } finally {
    loading.value = false;
  }
};

// 切换货物勾选状态
const toggleCheck = (index) => {
  // 只有待出发状态才能勾选
  if (taskStatus.value !== 0) return;
  freightList.value[index].checked = !freightList.value[index].checked;
};

// 选择并上传图片
const chooseImage = () => {
  if (uploading.value) return;
  
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['camera', 'album'],
    success: (res) => {
      const tempFilePath = res.tempFilePaths[0];
      proofImage.value = tempFilePath;
      uploadImage(tempFilePath);
    }
  });
};

// 上传图片到服务器
const uploadImage = (filePath) => {
  uploading.value = true;
  
  // TODO: 替换为你的实际上传接口地址
  uni.uploadFile({
    url: 'https://your-api-domain.com/common/upload', // ⚠️ 替换为实际上传接口
    filePath: filePath,
    name: 'file',
    success: (uploadRes) => {
      try {
        const data = JSON.parse(uploadRes.data);
        // TODO: 根据实际返回结构获取图片URL
        proofImageUrl.value = data.data?.url || data.url || filePath;
        uni.showToast({ title: '上传成功', icon: 'success' });
      } catch (e) {
        // 如果解析失败，使用本地路径作为临时URL（开发阶段）
        proofImageUrl.value = filePath;
        console.warn('上传响应解析失败，使用本地路径', e);
      }
    },
    fail: (err) => {
      console.error('上传失败:', err);
      // 开发阶段：上传失败时使用本地路径
      proofImageUrl.value = filePath;
      uni.showToast({ title: '上传失败，已使用本地图片', icon: 'none' });
    },
    complete: () => {
      uploading.value = false;
    }
  });
};

// 移除图片
const removeImage = () => {
  proofImage.value = '';
  proofImageUrl.value = '';
};

// 处理底部按钮点击
const handleAction = () => {
  if (!canAction.value) {
    if (!allChecked.value) {
      uni.showToast({ title: '请先确认所有货物已装车', icon: 'none' });
    } else if (!proofImageUrl.value) {
      uni.showToast({ title: '请先上传拉货凭证', icon: 'none' });
    }
    return;
  }

  if (taskStatus.value === 0) {
    // 开始运输
    startTransport();
  } else if (taskStatus.value === 1) {
    // 确认到站
    confirmArrival();
  } else {
    // 已到站，返回
    uni.navigateBack();
  }
};

// 开始运输
const startTransport = () => {
  uni.showModal({
    title: '确认发车',
    content: `确认从 ${taskDetail.value.startOrganVO?.name} 出发前往 ${taskDetail.value.endOrganVO?.name}？`,
    success: async (res) => {
      if (res.confirm) {
        try {
          uni.showLoading({ title: '正在发车...' });
          
          // TODO: 替换为实际的开始运输接口
          const response = await request.post(`/driver/task/start/${taskId.value}`, {
            proofImage: proofImageUrl.value
          });
          
          uni.hideLoading();
          uni.showToast({ title: '发车成功！', icon: 'success' });
          
          // 更新状态
          taskStatus.value = 1;
          
          // 延迟返回上一页
          setTimeout(() => {
            uni.navigateBack();
          }, 1500);
          
        } catch (err) {
          uni.hideLoading();
          console.error('发车失败:', err);
          uni.showToast({ title: '发车失败，请重试', icon: 'none' });
        }
      }
    }
  });
};

// 确认到站
const confirmArrival = () => {
  uni.showModal({
    title: '确认到站',
    content: `确认已到达 ${taskDetail.value.endOrganVO?.name}？`,
    success: async (res) => {
      if (res.confirm) {
        try {
          uni.showLoading({ title: '确认中...' });
          
          // TODO: 替换为实际的确认到站接口
          const response = await request.post(`/driver/task/arrive/${taskId.value}`);
          
          uni.hideLoading();
          uni.showToast({ title: '到站确认成功！', icon: 'success' });
          
          taskStatus.value = 2;
          
          setTimeout(() => {
            uni.navigateBack();
          }, 1500);
          
        } catch (err) {
          uni.hideLoading();
          console.error('确认到站失败:', err);
          uni.showToast({ title: '操作失败，请重试', icon: 'none' });
        }
      }
    }
  });
};

// ==================== 工具函数 ====================

const getOrganType = (type) => organTypeMap[type] || '未知';
const getTruckType = (type) => truckTypeMap[type] || '货车';

const getStatusClass = (status) => {
  const classes = ['status-ready', 'status-transporting', 'status-arrived'];
  return classes[status] || '';
};

const formatTime = (timeStr) => {
  if (!timeStr) return '-';
  const date = new Date(timeStr);
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  return `${month}-${day} ${hours}:${minutes}`;
};

/**
 * 格式化重量（后端单位：克 g）
 * < 1000g       → 显示 g
 * >= 1000g      → 显示 kg
 * >= 1000000g   → 显示 吨(t)
 */
const formatWeight = (weight) => {
  if (weight == null || weight === '') return '0 g';
  const w = Number(weight);
  if (isNaN(w)) return '0 g';
  
  if (w >= 1000000) {
    return (w / 1000000).toFixed(2) + ' t';
  }
  if (w >= 1000) {
    return (w / 1000).toFixed(2) + ' kg';
  }
  return Math.round(w) + ' g';
};

/**
 * 格式化体积（后端单位：立方厘米 cm³）
 * < 1000 cm³        → 显示 cm³
 * >= 1000 cm³       → 显示 dm³(L)
 * >= 1000000 cm³    → 显示 m³
 */
const formatVolume = (volume) => {
  if (volume == null || volume === '') return '0 cm³';
  const v = Number(volume);
  if (isNaN(v)) return '0 cm³';
  
  if (v >= 1000000) {
    return (v / 1000000).toFixed(2) + ' m³';
  }
  if (v >= 1000) {
    return (v / 1000).toFixed(2) + ' L';
  }
  return Math.round(v) + ' cm³';
};
</script>

<style lang="scss" scoped>
.container {
  background: linear-gradient(180deg, #e8f5e9 0%, #f5f5f5 30%);
  min-height: 100vh;
  padding: 20rpx;
  padding-bottom: 0;
}

// 加载状态
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 200rpx 0;
}

.loading-spinner {
  width: 80rpx;
  height: 80rpx;
  border: 6rpx solid #e8f5e9;
  border-top: 6rpx solid #4caf50;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 20rpx;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading-text {
  font-size: 30rpx;
  color: #666;
}

// 顶部状态栏
.status-bar {
  background: linear-gradient(135deg, #4caf50 0%, #66bb6a 100%);
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 24rpx;
  color: white;
  box-shadow: 0 8rpx 24rpx rgba(76, 175, 80, 0.3);
}

.status-bar.status-ready {
  background: linear-gradient(135deg, #ff9800 0%, #ffb74d 100%);
  box-shadow: 0 8rpx 24rpx rgba(255, 152, 0, 0.3);
}

.status-bar.status-transporting {
  background: linear-gradient(135deg, #2196f3 0%, #64b5f6 100%);
  box-shadow: 0 8rpx 24rpx rgba(33, 150, 243, 0.3);
}

.status-bar.status-arrived {
  background: linear-gradient(135deg, #4caf50 0%, #81c784 100%);
  box-shadow: 0 8rpx 24rpx rgba(76, 175, 80, 0.3);
}

.status-label {
  font-size: 36rpx;
  font-weight: bold;
  margin-bottom: 8rpx;
}

.task-no {
  font-size: 26rpx;
  opacity: 0.9;
}

// 通用卡片
.card {
  background: white;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
}

.card-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 24rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

// 车辆信息卡片
.truck-card {
  text-align: center;
}

.truck-plate {
  font-size: 52rpx;
  font-weight: bold;
  color: #1b5e20;
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  padding: 24rpx;
  border-radius: 16rpx;
  margin-bottom: 24rpx;
  letter-spacing: 8rpx;
  border: 3rpx solid #4caf50;
  text-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.1);
}

.truck-info-row {
  display: flex;
  justify-content: space-around;
}

.truck-info-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.info-label {
  font-size: 24rpx;
  color: #999;
  margin-bottom: 8rpx;
}

.info-value {
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
}

// 路线信息
.route-info {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx;
  background: linear-gradient(135deg, #f1f8e9 0%, #e8f5e9 100%);
  border-radius: 12rpx;
  margin-bottom: 20rpx;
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
  font-size: 28rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 4rpx;
}

.point-type {
  font-size: 22rpx;
  color: #666;
}

.route-line {
  padding: 0 16rpx;
}

.line-icon {
  font-size: 40rpx;
  color: #4caf50;
  font-weight: bold;
}

.time-row {
  display: flex;
  justify-content: space-between;
}

.time-item {
  display: flex;
  flex-direction: column;
}

.time-label {
  font-size: 24rpx;
  color: #999;
  margin-bottom: 6rpx;
}

.time-value {
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
}

// 货物清单
.freight-count {
  font-size: 26rpx;
  color: #4caf50;
  font-weight: normal;
}

.no-freight {
  text-align: center;
  color: #999;
  padding: 40rpx;
  font-size: 28rpx;
}

.freight-item {
  display: flex;
  align-items: flex-start;
  padding: 24rpx;
  border-radius: 12rpx;
  margin-bottom: 16rpx;
  background: #fafafa;
  border: 2rpx solid #eee;
  transition: all 0.3s ease;
}

.freight-item.checked {
  background: #f1f8e9;
  border-color: #c8e6c9;
}

.freight-item:active {
  transform: scale(0.98);
}

.check-box {
  width: 48rpx;
  height: 48rpx;
  border-radius: 8rpx;
  border: 3rpx solid #ccc;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
  flex-shrink: 0;
  margin-top: 4rpx;
  transition: all 0.3s ease;
}

.check-box.active {
  background: #4caf50;
  border-color: #4caf50;
}

.check-icon {
  color: white;
  font-size: 28rpx;
  font-weight: bold;
}

.freight-content {
  flex: 1;
}

.freight-name {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 8rpx;
}

.freight-detail {
  font-size: 24rpx;
  color: #666;
  margin-bottom: 8rpx;
}

.freight-meta {
  font-size: 22rpx;
  color: #999;
}

.meta-divider {
  margin: 0 12rpx;
}

.progress-bar {
  height: 8rpx;
  background: #e8f5e9;
  border-radius: 4rpx;
  overflow: hidden;
  margin-top: 16rpx;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #4caf50 0%, #81c784 100%);
  border-radius: 4rpx;
  transition: width 0.3s ease;
}

.check-hint {
  font-size: 24rpx;
  color: #f57c00;
  margin-top: 16rpx;
  text-align: center;
}

// 上传区域
.upload-area {
  border: 3rpx dashed #c8e6c9;
  border-radius: 16rpx;
  padding: 40rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 300rpx;
  background: #fafff9;
  position: relative;
  transition: all 0.3s ease;
}

.upload-area:active {
  background: #f1f8e9;
  border-color: #4caf50;
}

.upload-icon {
  font-size: 80rpx;
  margin-bottom: 16rpx;
}

.upload-text {
  font-size: 30rpx;
  color: #333;
  font-weight: 500;
  margin-bottom: 8rpx;
}

.upload-hint {
  font-size: 24rpx;
  color: #999;
}

.preview-image {
  width: 100%;
  height: 400rpx;
  border-radius: 12rpx;
}

.remove-btn {
  position: absolute;
  top: 16rpx;
  right: 16rpx;
  width: 48rpx;
  height: 48rpx;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
}

.upload-progress {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 16rpx;
  color: #4caf50;
  font-size: 26rpx;
}

.upload-spinner {
  width: 32rpx;
  height: 32rpx;
  border: 4rpx solid #e8f5e9;
  border-top: 4rpx solid #4caf50;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-right: 12rpx;
}

// 汇总卡片
.summary-row {
  display: flex;
  justify-content: space-around;
}

.summary-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.summary-label {
  font-size: 24rpx;
  color: #999;
  margin-bottom: 8rpx;
}

.summary-value {
  font-size: 30rpx;
  color: #333;
  font-weight: bold;
}

// 底部按钮
.bottom-placeholder {
  height: 160rpx;
}

.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20rpx 30rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  background: white;
  box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.08);
  z-index: 100;
}

.action-btn {
  background: linear-gradient(135deg, #4caf50 0%, #66bb6a 100%);
  color: white;
  padding: 28rpx;
  border-radius: 16rpx;
  font-size: 34rpx;
  font-weight: bold;
  text-align: center;
  box-shadow: 0 8rpx 24rpx rgba(76, 175, 80, 0.4);
  transition: all 0.3s ease;
}

.action-btn:active {
  transform: scale(0.98);
}

.action-btn.disabled {
  background: linear-gradient(135deg, #bdbdbd 0%, #e0e0e0 100%);
  box-shadow: none;
  color: #fff;
}
</style>