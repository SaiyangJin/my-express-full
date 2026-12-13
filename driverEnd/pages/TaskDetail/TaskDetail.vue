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

      <!-- 车辆信息卡片 -->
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

        <view v-if="freightList.length > 0" class="progress-bar">
          <view class="progress-fill" :style="{ width: progressPercent + '%' }"></view>
        </view>
        <view v-if="freightList.length > 0 && !allChecked" class="check-hint">
          ⚠️ 请确认所有货物已装车（点击货物进行勾选）
        </view>
      </view>

      <!-- 🔧 拉货凭证上传 - 改造为多图 + OSS 直传 -->
      <view v-if="taskStatus === 0 || taskStatus===1" class="card upload-card">
        <view class="card-title">
          📷 {{credTitle}}
          <text class="freight-count">{{ proofImages.length }}/3</text>
        </view>

        <!-- 已选图片列表 -->
        <view class="image-grid" v-if="proofImages.length > 0">
          <view 
            v-for="(img, index) in proofImages" 
            :key="img.uid" 
            class="image-item"
          >
            <image class="preview-image" :src="img.localPath" mode="aspectFill"></image>
            <view class="remove-btn" @click="removeImage(index)">✕</view>
            <!-- 🔧 上传状态标识 -->
            <view v-if="img.uploading" class="img-loading">
              <view class="upload-spinner-small"></view>
            </view>
            <view v-if="img.uploaded" class="img-success">✓</view>
          </view>
        </view>

        <!-- 🔧 添加图片按钮（未满3张时显示） -->
        <view 
          v-if="proofImages.length < 3" 
          class="upload-area" 
          @click="chooseImage"
        >
          <view class="upload-icon">📸</view>
          <view class="upload-text">点击拍照或选择图片</view>
          <view class="upload-hint">{{credDesc}}）</view>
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
import { ref, computed } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
import request from '../../utils/request.js';

// 页面参数
const taskId = ref('');
const taskStatus = ref(0);
const loading = ref(true);

// 任务详情数据
const taskDetail = ref(null);
const freightList = ref([]);
const credTitle=computed(()=>{
		
	switch (taskStatus.value){
		case 0:
		return "拉货凭证";
		case 1:
		return "到站凭证";
		default:
		return "未知"
	}
});
const credDesc=computed(()=>{
	switch (taskStatus.value){
		case 0:
		return "请拍摄装车完成后的现场照片（最多3张";
		case 1:
		return "请拍摄到站照片（最多3张";
		default:
		return "未知"
	}
});

// 🔧 ====== 阿里云 OSS 多图上传相关 ======
const proofImages = ref([]); // [{ uid, localPath, ossUrl, uploading, uploaded }]

const ossData = ref({
  host: '',
  OSSAccessKeyId: '',
  policy: '',
  signature: '',
  dir: '',
  key: '',
  expire: 0
});
// 🔧 ====== OSS 相关结束 ======

const statusLabels = { 0: '待出发', 1: '运输中', 2: '已到站' };
const organTypeMap = { 1: '转运中心', 2: '分拣中心', 3: '营业部' };
const truckTypeMap = { 1: '微卡', 2: '轻卡', 3: '中卡', 4: '重卡', 5: '半挂车' };

const checkedCount = computed(() => freightList.value.filter(item => item.checked).length);
const allChecked = computed(() => freightList.value.length > 0 && checkedCount.value === freightList.value.length);
const progressPercent = computed(() => {
  if (freightList.value.length === 0) return 0;
  return (checkedCount.value / freightList.value.length) * 100;
});

// 🔧 按钮是否可点击：必须全部勾选 + 至少上传1张凭证 + 所有图片都上传完成
const canAction = computed(() => {
  if (taskStatus.value === 0) {
    const allUploaded = proofImages.value.length > 0 && proofImages.value.every(img => img.uploaded);
    return allChecked.value && allUploaded;
  }
  return true;
});

const buttonText = computed(() => {
  const texts = { 0: '开始运输', 1: '确认到站', 2: '回车登记' };
  return texts[taskStatus.value] || '操作';
});

onLoad((options) => {
  taskId.value = options.taskId || '';
  taskStatus.value = parseInt(options.status) || 0;
  
  if (taskId.value) {
    fetchTaskDetail();
  } else {
    uni.showToast({ title: '任务ID不存在', icon: 'none' });
    setTimeout(() => uni.navigateBack(), 1500);
  }
});

const fetchTaskDetail = async () => {
  loading.value = true;
  try {
    const res = await request.get(`/driver/task/detail/${taskId.value}`);
    const data = res.data?.data || res.data || {};
    taskDetail.value = data;
    freightList.value = (data.freightList || []).map(item => ({
      ...item,
      checked: taskStatus.value !== 0
    }));
  } catch (err) {
    console.error('获取任务详情失败:', err);
    uni.showToast({ title: '加载失败', icon: 'none' });
  } finally {
    loading.value = false;
  }
};

const toggleCheck = (index) => {
  if (taskStatus.value !== 0) return;
  freightList.value[index].checked = !freightList.value[index].checked;
};

// ========================== 🔧 阿里云 OSS 上传 ==========================

/** 获取 OSS 签名信息 */
const getSign = async () => {
  const raw = await request.get('/user/oss/sign');
  return raw.data.data;
};

/** 选择图片并上传到 OSS */
const chooseImage = () => {
  const remaining = 3 - proofImages.value.length;
  if (remaining <= 0) return;

  uni.chooseImage({
    count: remaining,
    sizeType: ['compressed'],
    sourceType: ['camera', 'album'],
    success: async (res) => {
      for (const tempFilePath of res.tempFilePaths) {
        // 生成唯一标识
        const uid = Date.now() + '_' + Math.random().toString(36).substring(2, 8);
        
        // 先加入列表显示（本地预览）
        const imgItem = {
          uid,
          localPath: tempFilePath,
          ossUrl: '',
          uploading: true,
          uploaded: false
        };
        proofImages.value.push(imgItem);

        // 异步上传到 OSS
        await uploadToOSS(tempFilePath, uid);
      }
    }
  });
};

/** 🔧 上传单个文件到阿里云 OSS */
const uploadToOSS = async (filePath, uid) => {
  try {
    // 1. 检查签名是否过期，过期则重新获取
    if (!ossData.value.expire || ossData.value.expire - 5 <= Date.now() / 1000) {
      ossData.value = await getSign();
    }

    // 2. 组装文件在 OSS 中的 key（目录 + 随机名 + 后缀）
    const suffix = filePath.substring(filePath.lastIndexOf('.'));
    const randomName = Date.now() + '_' + Math.random().toString(32).substring(2, 8);
    const objectKey = ossData.value.dir + randomName + suffix;

    // 3. 最终可访问的 OSS 地址
    const ossUrl = ossData.value.host + '/' + objectKey;

    // 4. 构建上传表单数据
    const formData = {
      key: objectKey,
      policy: ossData.value.policy,
      OSSAccessKeyId: ossData.value.OSSAccessKeyId,
      signature: ossData.value.signature,
      success_action_status: '200' // 让 OSS 返回 200 而不是 204
    };

    // 5. 直传阿里云
    uni.uploadFile({
      url: ossData.value.host,
      filePath: filePath,
      name: 'file',
      formData: formData,
      success: () => {
        // 上传成功，更新对应图片的状态
        const target = proofImages.value.find(img => img.uid === uid);
        if (target) {
          target.ossUrl = ossUrl;
          target.uploading = false;
          target.uploaded = true;
        }
        uni.showToast({ title: '上传成功', icon: 'success' });
      },
      fail: (err) => {
        console.error('OSS上传失败:', err);
        // 上传失败，移除该图片
        const idx = proofImages.value.findIndex(img => img.uid === uid);
        if (idx !== -1) proofImages.value.splice(idx, 1);
        uni.showToast({ title: '上传失败，请重试', icon: 'none' });
      }
    });
  } catch (err) {
    console.error('OSS上传异常:', err);
    const idx = proofImages.value.findIndex(img => img.uid === uid);
    if (idx !== -1) proofImages.value.splice(idx, 1);
    uni.showToast({ title: '上传失败', icon: 'none' });
  }
};

/** 移除图片 */
const removeImage = (index) => {
  proofImages.value.splice(index, 1);
};

/** 🔧 获取所有已上传的 OSS URL 列表（用于提交接口） */
const getOssUrlList = () => {
  return proofImages.value
    .filter(img => img.uploaded && img.ossUrl)
    .map(img => img.ossUrl);
};

// ========================== 操作逻辑 ==========================

const handleAction = () => {
  if (!canAction.value) {
    if (!allChecked.value) {
      uni.showToast({ title: '请先确认所有货物已装车', icon: 'none' });
    } else if (proofImages.value.length === 0) {
      uni.showToast({ title: '请先上传拉货凭证', icon: 'none' });
    } else if (!proofImages.value.every(img => img.uploaded)) {
      uni.showToast({ title: '图片上传中，请稍候', icon: 'none' });
    }
    return;
  }

  if (taskStatus.value === 0) {
    startTransport();
  } else if (taskStatus.value === 1) {
    confirmArrival();
  } else if(taskStatus.value===2){
	backRegistry();
  }else {
    uni.navigateBack();
  }
};

const startTransport = () => {
  uni.showModal({
    title: '确认发车',
    content: `确认从 ${taskDetail.value.startOrganVO?.name} 出发前往 ${taskDetail.value.endOrganVO?.name}？`,
    success: async (res) => {
      if (res.confirm) {
        try {
          uni.showLoading({ title: '正在发车...' });
          
          // 🔧 传 OSS URL 列表
          await request.post(`/driver/task/startTransport`, {
            startCredList: getOssUrlList(),
			taskId:taskId.value,
          });
          
          uni.hideLoading();
          uni.showToast({ title: '发车成功！', icon: 'success' });
          taskStatus.value = 1;
		  uni.reLaunch({
		  	url:`/pages/Success/Success?text=操作成功!&subText=正在运输中......`
		  })
		  
          // setTimeout(() => uni.navigateBack(), 1500);
        } catch (err) {
          uni.hideLoading();
          console.error('发车失败:', err);
          uni.showToast({ title: '发车失败，请重试', icon: 'none' });
        }
      }
    }
  });
};

const confirmArrival = () => {
  uni.showModal({
    title: '确认到站',
    content: `确认已到达 ${taskDetail.value.endOrganVO?.name}？`,
    success: async (res) => {
      if (res.confirm) {
        try {
          uni.showLoading({ title: '确认中...' });
		  console.log("我要发送了！",getOssUrlList(),taskId.value)
          await request.post(`/driver/task/arrive`,{
			  endCredList: getOssUrlList(),
			  taskId:taskId.value,
		  });
          uni.hideLoading();
          uni.showToast({ title: '到站确认成功！', icon: 'success' });
          taskStatus.value = 2;
		  uni.reLaunch({
		  	url:`/pages/Success/Success?text=操作成功!&subText=到站确认成功`
		  })
        } catch (err) {
          uni.hideLoading();
          console.error('确认到站失败:', err);
          uni.showToast({ title: '操作失败，请重试', icon: 'none' });
        }
      }
    }
  });
};
const backRegistry=()=>{
	uni.showModal({
	  title: '确认回车',
	  content: `确认已回到 ${taskDetail.value.startOrganVO?.name}？`,
	  success: async (res) => {
	    if (res.confirm) {
	      try {
	        uni.showLoading({ title: '确认中...' });
	        await request.post(`/driver/task/comeBackRegistry/${taskId.value}`);
	        uni.hideLoading();
	        uni.showToast({ title: '回车登记成功！', icon: 'success' });
	        taskStatus.value = null;
			uni.reLaunch({
				url:`/pages/Success/Success?text=操作成功!&subText=回车登记成功!`
			})
	      } catch (err) {
	        uni.hideLoading();
	        console.error('回车登记失败:', err);
	        uni.showToast({ title: '操作失败，请重试', icon: 'none' });
	      }
	    }
	  }
	});
}

// ==================== 工具函数 ====================
const getOrganType = (type) => organTypeMap[type] || '未知';
const getTruckType = (type) => truckTypeMap[type] || '货车';
const getStatusClass = (status) => ['status-ready', 'status-transporting', 'status-arrived'][status] || '';

const formatTime = (timeStr) => {
  if (!timeStr) return '-';
  const date = new Date(timeStr);
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  return `${month}-${day} ${hours}:${minutes}`;
};

const formatWeight = (weight) => {
  if (weight == null || weight === '') return '0 g';
  const w = Number(weight);
  if (isNaN(w)) return '0 g';
  if (w >= 1000000) return (w / 1000000).toFixed(2) + ' t';
  if (w >= 1000) return (w / 1000).toFixed(2) + ' kg';
  return Math.round(w) + ' g';
};

const formatVolume = (volume) => {
  if (volume == null || volume === '') return '0 cm³';
  const v = Number(volume);
  if (isNaN(v)) return '0 cm³';
  if (v >= 1000000) return (v / 1000000).toFixed(2) + ' m³';
  if (v >= 1000) return (v / 1000).toFixed(2) + ' L';
  return Math.round(v) + ' cm³';
};
</script>

<style lang="scss" scoped>
/* ... 原有样式全部保留，下面是新增的图片网格样式 ... */

.container {
  background: linear-gradient(180deg, #e8f5e9 0%, #f5f5f5 30%);
  min-height: 100vh;
  padding: 20rpx;
  padding-bottom: 0;
}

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

.loading-text { font-size: 30rpx; color: #666; }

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

.status-label { font-size: 36rpx; font-weight: bold; margin-bottom: 8rpx; }
.task-no { font-size: 26rpx; opacity: 0.9; }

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

.truck-card { text-align: center; }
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
}
.truck-info-row { display: flex; justify-content: space-around; }
.truck-info-item { display: flex; flex-direction: column; align-items: center; }
.info-label { font-size: 24rpx; color: #999; margin-bottom: 8rpx; }
.info-value { font-size: 28rpx; color: #333; font-weight: 500; }

.route-info {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx;
  background: linear-gradient(135deg, #f1f8e9 0%, #e8f5e9 100%);
  border-radius: 12rpx;
  margin-bottom: 20rpx;
}
.route-point { display: flex; align-items: center; flex: 1; }
.point-icon {
  width: 60rpx; height: 60rpx; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-size: 28rpx; font-weight: bold; color: white; margin-right: 16rpx; flex-shrink: 0;
}
.point-icon.start { background: linear-gradient(135deg, #4caf50 0%, #66bb6a 100%); }
.point-icon.end { background: linear-gradient(135deg, #ff9800 0%, #ffb74d 100%); }
.point-content { flex: 1; }
.point-name { font-size: 28rpx; font-weight: bold; color: #333; margin-bottom: 4rpx; }
.point-type { font-size: 22rpx; color: #666; }
.route-line { padding: 0 16rpx; }
.line-icon { font-size: 40rpx; color: #4caf50; font-weight: bold; }
.time-row { display: flex; justify-content: space-between; }
.time-item { display: flex; flex-direction: column; }
.time-label { font-size: 24rpx; color: #999; margin-bottom: 6rpx; }
.time-value { font-size: 28rpx; color: #333; font-weight: 500; }

.freight-count { font-size: 26rpx; color: #4caf50; font-weight: normal; }
.no-freight { text-align: center; color: #999; padding: 40rpx; font-size: 28rpx; }
.freight-item {
  display: flex; align-items: flex-start; padding: 24rpx;
  border-radius: 12rpx; margin-bottom: 16rpx; background: #fafafa; border: 2rpx solid #eee;
}
.freight-item.checked { background: #f1f8e9; border-color: #c8e6c9; }
.freight-item:active { transform: scale(0.98); }
.check-box {
  width: 48rpx; height: 48rpx; border-radius: 8rpx; border: 3rpx solid #ccc;
  display: flex; align-items: center; justify-content: center;
  margin-right: 20rpx; flex-shrink: 0; margin-top: 4rpx;
}
.check-box.active { background: #4caf50; border-color: #4caf50; }
.check-icon { color: white; font-size: 28rpx; font-weight: bold; }
.freight-content { flex: 1; }
.freight-name { font-size: 30rpx; font-weight: bold; color: #333; margin-bottom: 8rpx; }
.freight-detail { font-size: 24rpx; color: #666; margin-bottom: 8rpx; }
.freight-meta { font-size: 22rpx; color: #999; }
.meta-divider { margin: 0 12rpx; }
.progress-bar { height: 8rpx; background: #e8f5e9; border-radius: 4rpx; overflow: hidden; margin-top: 16rpx; }
.progress-fill { height: 100%; background: linear-gradient(90deg, #4caf50 0%, #81c784 100%); border-radius: 4rpx; }
.check-hint { font-size: 24rpx; color: #f57c00; margin-top: 16rpx; text-align: center; }

/* 🔧 新增：图片网格样式 */
.image-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
  margin-bottom: 20rpx;
}

.image-item {
  width: 200rpx;
  height: 200rpx;
  border-radius: 12rpx;
  overflow: hidden;
  position: relative;
  border: 2rpx solid #e8f5e9;
}

.image-item .preview-image {
  width: 100%;
  height: 100%;
}

.image-item .remove-btn {
  position: absolute;
  top: 8rpx;
  right: 8rpx;
  width: 40rpx;
  height: 40rpx;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
}

.image-item .img-loading {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
}

.upload-spinner-small {
  width: 48rpx;
  height: 48rpx;
  border: 4rpx solid rgba(255,255,255,0.3);
  border-top: 4rpx solid #fff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

.image-item .img-success {
  position: absolute;
  bottom: 8rpx;
  left: 8rpx;
  width: 36rpx;
  height: 36rpx;
  background: #4caf50;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22rpx;
  font-weight: bold;
}

.upload-area {
  border: 3rpx dashed #c8e6c9;
  border-radius: 16rpx;
  padding: 40rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 200rpx;
  background: #fafff9;
}
.upload-area:active { background: #f1f8e9; border-color: #4caf50; }
.upload-icon { font-size: 80rpx; margin-bottom: 16rpx; }
.upload-text { font-size: 30rpx; color: #333; font-weight: 500; margin-bottom: 8rpx; }
.upload-hint { font-size: 24rpx; color: #999; }

.summary-row { display: flex; justify-content: space-around; }
.summary-item { display: flex; flex-direction: column; align-items: center; }
.summary-label { font-size: 24rpx; color: #999; margin-bottom: 8rpx; }
.summary-value { font-size: 30rpx; color: #333; font-weight: bold; }

.bottom-placeholder { height: 160rpx; }

.bottom-bar {
  position: fixed;
  bottom: 0; left: 0; right: 0;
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
}
.action-btn:active { transform: scale(0.98); }
.action-btn.disabled {
  background: linear-gradient(135deg, #bdbdbd 0%, #e0e0e0 100%);
  box-shadow: none;
}
</style>