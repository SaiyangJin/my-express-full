<template>
  <view class="pickup-detail-container">
    
    <!-- 1. 加载状态：数据还没回来时显示 -->
    <view v-if="loading" class="loading-box">
      <text class="loading-text">正在加载订单详情...</text>
    </view>
    <!-- 2. 主要内容区域：数据加载成功后显示 -->
    <view v-else-if="taskDetail" class="main-content">
      <!-- 【顶部状态卡片】 -->
      <view class="status-card" :class="'status-bg-' + taskDetail.status">
        <view class="status-info">
			
          <!-- 根据状态显示不同的图标和文字 -->
          <text class="status-icon">{{ statusMap[taskDetail.status].icon }}</text>
          <text class="status-text">{{ statusMap[taskDetail.status].text }}</text>
        </view>
        <view class="order-id-box">
          <text class="label">订单号：</text>
          <text class="value">{{ taskDetail.orderId }}</text>
        </view>
      </view>
      <!-- 【订单详细信息卡片】 -->
      <view class="info-card">
        <view class="card-title">取件信息</view>
        
        <view class="info-item">
          <text class="info-label">物品信息</text>
          <text class="info-value">{{ taskDetail.itemInfo }}</text>
        </view>
        
        <view class="info-item">
          <text class="info-label">联系人</text>
          <text class="info-value">{{ taskDetail.name }}</text>
        </view>
        
        <view class="info-item">
          <text class="info-label">联系电话</text>
          <view class="phone-box">
            <text class="info-value phone-text">{{ taskDetail.phone }}</text>
            <!-- 点击拨打电话 -->
            <view class="call-btn" @click="makePhoneCall">
              <text class="iconfont">📞</text>
              <text>拨打</text>
            </view>
          </view>
        </view>
        <view class="info-item no-border">
          <text class="info-label">取件地址</text>
          <text class="info-value address-text">{{ taskDetail.address }}</text>
		</view>
        <view class="info-item no-border" >
          <text class="info-label">预估重量</text>
          <text class="info-value address-text">{{ taskDetail.estimateWeight }}</text>
		  <text class="info-label">g</text>
        </view>
		<view class="info-item no-border">
		  <text class="info-label">预估体积</text>
		  <text class="info-value address-text">{{ taskDetail.estimateVolume }}</text>
		  <text class="info-label">cm^3</text>
		</view>
      </view>
      <!-- 【上传取件图片组件 - 占位区域】 -->
      <view class="upload-card" v-if="taskDetail.status==1"> 
        <view class="card-title">取件凭证</view>
		    <!-- <view class="upload-placeholder"> -->
			<uni-file-picker 
				ref="filePickerRef"
				v-model="fileList"
				file-mediatype="image"
				mode="grid"
				:limit="3"
				:upload="uploadConfig"
				@select="onFileSelect"
				@delete="onFileDelete"
				@success="onFileSuccess"
			/>
			<!-- </view> -->
      </view>
	  <view class="upload-card" v-if="taskDetail.status==1">
		  <view class="card-title">物品重量</view>
			<view style="display: flex; justify-content: space-between;align-items: center;padding:0 10px;">
				<view >
					<input type="text" v-model="weight"/>
				</view>
				<view >g</view>
			</view>
	  </view>
	  <view class="upload-card" v-if="taskDetail.status==1">
	  		  <view class="card-title">物品体积</view>
	  			<view style="display: flex; justify-content: space-between;align-items: center;padding:0 10px;">
	  				<view>
	  					<input type="text" v-model="volume"/>
	  				</view>
	  				<view >cm^3</view>
	  			</view>
	  </view>

      <!-- 底部留白，防止固定按钮遮挡内容 -->
      <view class="bottom-safe-space"></view>
    </view>
    <!-- 3. 底部操作大按钮 -->
    <!-- 只有当数据加载完成，且任务状态不是“已完成(2)”时才显示可点击按钮 -->
    <view v-if="taskDetail" class="bottom-action-bar">
      <button 
        class="action-btn" 
        :class="{ 'btn-disabled': taskDetail.status === 2 }"
        :disabled="taskDetail.status === 2 || submitting"
        @click="onPickedUp"
      >
	  完成取件
      </button>
    </view>

  </view>
</template>

<script setup>
import { ref, computed, toRaw } from 'vue';
// 引入 uni-app 的页面生命周期钩子
import { onLoad } from '@dcloudio/uni-app'; 
// 引入你的请求工具（请根据你项目的实际路径修改）
import  request  from '../../utils/request.js'; 

// ================= 1. 定义响应式数据 =================
const finalUrls=ref({});
//图片路径
const imageUrl = ref('')
//最终URl
const finalUrl = ref('')
//允许的文件列表
const allowedFile = ['image'];
const fileList = ref([]);        // 存储已选择的文件列表
const filePickerRef = ref(null); // 组件实例引用
//上传v-model
const imageValue=ref([]);
// 页面加载状态
const loading = ref(true);
// 按钮提交中状态（防止连续点击）
const submitting = ref(false);
// 存储后端返回的订单详情数据
const taskDetail = ref(null);
// 存储从上一个页面传过来的 taskId
const taskId = ref('');
//存储总量体积
const weight = ref();
const volume = ref();
//上传文件数据
const ossData = ref({
    host: '', //上传地址9
    OSSAccessKeyId: '', //9
    policy: '', //上传策略9
    signature: '', //后端生成的签名9
    dir: '', //允许上传的目录9
    key: '', //文件在oss里的路径
    expire: 0 //9
})
//ref是模版的响应式，你想在scirpt中也有这样的响应式效果，那就是compued

// ================= 2. 定义字典/映射表 =================

// 状态映射表：方便在模板中直接使用
const statusMap = {
  0: { text: '待取件', icon: '📦', color: '#ff9800' },
  1: { text: '取件中', icon: '🚚', color: '#2196f3' },
  2: { text: '已完成', icon: '✅', color: '#4caf50' }
};

// ================= 3. 计算属性 =================

// 根据当前状态，动态计算底部按钮的文字
const buttonText = computed(() => {
  if (!taskDetail.value) return '加载中...';
  const status = taskDetail.value.status;
  if (status === 0) return '开始取件';
  if (status === 1) return '确认完成取件';
  return '取件已完成';
});

// ================= 4. 核心方法 =================
const onFileSelect =async (e) => {
  console.log('选择了文件:', e.tempFiles);
  const rawFile=e.tempFiles[0];
  
	  if (!allowedFile.includes(rawFile.fileType)) {
          ElMessage.error('图片类型不对!')
          return false
      } else if (rawFile.size / 1024 / 1024 > 10) {
          ElMessage.error('图片不得大于10MB!')
          return false
      }
      //2,获取ossDate数据，expire是秒级时间戳
      if (
          ossData.value.expire == null ||
          ossData.value.expire - 5 <= Date.now() / 1000
      ) {
          //过期了，重新获取
		ossData.value=await getSign();
		console.log("osssdate",ossData.value);
      }
      //3,组装key,目录+随机名+后缀。
      const suffix = rawFile.name.substring(rawFile.name.lastIndexOf('.'))
	  
      const randomName =
          new Date().getTime() + '_' + Math.random().toString(32).substring(2, 8) //截取六位字符串做随机
      ossData.value.key = ossData.value.dir + randomName + suffix
      //自己组装地址,host+key
      finalUrl.value = ossData.value.host + '/' + ossData.value.key
      console.log('finalUrl', finalUrl.value)
	  
	  //上传了
	  uni.uploadFile({
		  url: ossData.value.host,
		  filePath:rawFile.path,
		  formData:ossData.value,
		  name:"file",
		  success: (res) => {
		  	console.log("res",res);
			finalUrls.value[rawFile.uuid]=finalUrl.value;
			console.log("原先",finalUrls.value,"取值：",Object.values(finalUrls.value))
			console.log("object.value",	Object.values(toRaw(finalUrls.value)))
		  },
		  fail: (e) => {
		  	uni.showToast({
		  		title:e.toString()
		  	})
		  }
	  },
	  )
	  
	  
      return true
};

/**
 * 3. 删除文件的回调
 */
const onFileDelete = (e) => {
  console.log('删除了文件:', e);
  ossData.value={
      host: '', //上传地址9
      OSSAccessKeyId: '', //9
      policy: '', //上传策略9
      signature: '', //后端生成的签名9
      dir: '', //允许上传的目录9
      key: '', //文件在oss里的路径
      expire: 0 //9
  };
  const rawFile=e.tempFile;
  delete finalUrls.value[rawFile.uuid];
  
};
const uploadConfig=computed(()=>{
	return {
	url:ossData.value.host,
	formData:ossData.value,
	name: 'file',      
}
})
const onFileSuccess=(e)=>{
	console.log("成功上传",e);
	// request.post({
	// 	url:ossData.value.host,
	// 	data:ossData.value
	// })
}
/**
 * 点击确认取件按钮
 */
// const requestParams=computed(()=>{
// 	return 
// })
const onPickedUp = async () => {
	await request.post(
		"/courier/task/pickUp",
		{
			"taskId": taskId.value,
			"credList": Object.values(finalUrls.value),
			"weight": weight.value,
			"volume": volume.value
		}
	)
	//下一步,跳转到下一界面
	uni.reLaunch({
		url:"/pages/PickUpSuccess/PickUpSuccess"
	})
}
/**
 * 获取任务详情接口
 */
const fetchTaskDetail = async () => {
  if (!taskId.value) {
    uni.showToast({ title: '缺少任务ID', icon: 'none' });
    loading.value = false;
    return;
  }

  try {
    loading.value = true;
    // 拼接接口路径
    const path = `/courier/task/getTaskDetail/${taskId.value}`;
    // 发起 GET 请求
    const raw = await request.get(path);
	const res=raw.data;
    // 判断业务状态码（假设你的 request 拦截器没有直接抛出错误，而是返回了 res 对象）
    if (res.code === 200 && res.data) {
      taskDetail.value = res.data;
    } else {
      uni.showToast({ title: res.msg || '获取详情失败', icon: 'none' });
    }
  } catch (error) {
    console.error('获取任务详情异常:', error);
    uni.showToast({ title: '网络异常，请重试', icon: 'none' });
  } finally {
    // 无论成功失败，都要关闭 loading
    loading.value = false;
  }
};
const getSign=async()=>{
	const path = `/oss/sign`;
	// 发起 GET 请求
	const raw = await request.get(path);
	const res=raw.data.data;
	return res;
}
/**
 * 拨打联系人电话
 */
const makePhoneCall = () => {
  if (!taskDetail.value?.phone) return;
  uni.makePhoneCall({
    phoneNumber: taskDetail.value.phone,
    fail: (err) => {
      // 用户点击取消时不报错
      if (err.errMsg !== 'makePhoneCall:fail cancel') {
        console.error('拨打失败', err);
      }
    }
  });
};

/**
 * 处理底部大按钮的点击事件
 */
// const handleActionClick = async () => {
//   const currentStatus = taskDetail.value.status;
  
//   // 状态 0：新建 -> 进行中 (开始取件)
//   if (currentStatus === 0) {
//     uni.showModal({
//       title: '提示',
//       content: '确认开始该取件任务吗？',
//       success: async (res) => {
//         if (res.confirm) {
//           await updateTaskStatus(1); // 调用更新状态接口
//         }
//       }
//     });
//   } 
//   // 状态 1：进行中 -> 已完成 (确认完成)
//   else if (currentStatus === 1) {
//     // 这里你可以加一个校验：比如判断用户有没有上传取件图片
//     // if (!hasUploadImage) return uni.showToast({ title: '请先上传取件凭证', icon: 'none' });

//     uni.showModal({
//       title: '提示',
//       content: '确认已完成取件吗？',
//       success: async (res) => {
//         if (res.confirm) {
//           await updateTaskStatus(2); // 调用更新状态接口
//         }
//       }
//     });
//   }
// };

/**
 * 模拟调用后端更新状态的接口 (你需要替换为真实的接口路径)
 * @param {number} newStatus 目标状态 (1:进行中, 2:已完成)
 */
const updateTaskStatus = async (newStatus) => {
  try {
    submitting.value = true;
    // TODO: 这里替换为你真实的更新接口，例如：
    // const path = `/courier/task/updateStatus`;
    // const res = await request.post(path, { taskId: taskId.value, status: newStatus });
    
    // 模拟网络请求延迟
    await new Promise(resolve => setTimeout(resolve, 800)); 
    
    uni.showToast({ title: '操作成功', icon: 'success' });
    
    // 操作成功后，重新拉取详情刷新页面数据
    await fetchTaskDetail(); 
    
  } catch (error) {
    uni.showToast({ title: '操作失败', icon: 'none' });
  } finally {
    submitting.value = false;
  }
};
			
// ================= 5. 生命周期 =================

/**
 * 页面加载时触发，接收 navigateTo 传递的参数
 */
onLoad((options) => {
	console.log("options",options);
  // 获取路由传参中的 taskId
  if (options.taskId) {
    taskId.value = options.taskId;
    // 触发数据请求
    fetchTaskDetail();
  } else {
    uni.showToast({ title: '参数错误：缺少taskId', icon: 'none' });
    setTimeout(() => uni.navigateBack(), 1500);
  }
});


</script>

<style lang="scss" scoped>
input{
	margin: 40rpx 0;
	border: 2px solid #d1d1d1;
	height: 60rpx;
	border-radius: 10rpx;
	padding: 10rpx;
}
// 页面全局背景
.pickup-detail-container {
  min-height: 100vh;
  background-color: #f5f7fa;
  padding-bottom: env(safe-area-inset-bottom); // 适配 iPhone 底部安全区
}

// --- 加载状态 ---
.loading-box {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  .loading-text { font-size: 28rpx; color: #999; }
}

// --- 顶部状态卡片 ---
.status-card {
  padding: 40rpx 30rpx;
  color: #fff;
  // 根据状态动态改变背景渐变色
  &.status-bg-0 { background: linear-gradient(135deg, #ff9800, #f57c00); } // 新建-橙色
  &.status-bg-1 { background: linear-gradient(135deg, #2196f3, #1976d2); } // 进行中-蓝色
  &.status-bg-2 { background: linear-gradient(135deg, #4caf50, #388e3c); } // 已完成-绿色

  .status-info {
    display: flex;
    align-items: center;
    margin-bottom: 20rpx;
    .status-icon { font-size: 48rpx; margin-right: 16rpx; }
    .status-text { font-size: 36rpx; font-weight: bold; }
  }
  .order-id-box {
    font-size: 26rpx;
    opacity: 0.9;
    .label { opacity: 0.8; }
  }
}

// --- 通用卡片样式 ---
.info-card, .upload-card {
  background: #fff;
  margin: 24rpx;
  border-radius: 16rpx;
  padding: 30rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.03);
  
  .card-title {
    font-size: 30rpx;
    font-weight: bold;
    color: #333;
    margin-bottom: 24rpx;
    padding-bottom: 20rpx;
    border-bottom: 1px solid #f0f0f0;
  }
}

// --- 订单信息列表 ---
.info-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 20rpx 0;
  border-bottom: 1px solid #f8f8f8;
  
  &.no-border { border-bottom: none; }
  
  .info-label {
    font-size: 28rpx;
    color: #888;
    flex-shrink: 0; // 防止被挤压
  }
  
  .info-value {
    font-size: 28rpx;
    color: #333;
    text-align: right;
    flex: 1;
    
    &.phone-text { color: #2196f3; }
    &.address-text { 
		line-height: 1.5; 
		margin-right:60rpx
		 ;}
  }
  
  .phone-box {
    display: flex;
    align-items: center;
    gap: 20rpx;
    
    .call-btn {
      display: flex;
      align-items: center;
      gap: 6rpx;
      padding: 8rpx 20rpx;
      background: #e3f2fd;
      border-radius: 30rpx;
      font-size: 24rpx;
      color: #1976d2;
    }
  }
}

// --- 上传占位区域 ---
.upload-placeholder {
  height: 300rpx;
  border: 4rpx dashed #dcdfe6;
  border-radius: 12rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #fafafa;
  
  .placeholder-icon { font-size: 60rpx; margin-bottom: 16rpx; }
  .placeholder-text { font-size: 26rpx; color: #999; }
}

// --- 底部安全留白 ---
.bottom-safe-space {
  height: 160rpx; 
}

// --- 底部操作大按钮 ---
.bottom-action-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20rpx 30rpx;
  background: #fff;
  box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.05);
  // 适配底部安全区（如 iPhone X 以上的黑线区域）
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom)); 

  .action-btn {
    width: 100%;
    height: 96rpx;
    background: linear-gradient(135deg, #2196f3, #1976d2);
    color: #fff;
    border: none;
    border-radius: 48rpx;
    font-size: 32rpx;
    font-weight: bold;
    display: flex;
    align-items: center;
    justify-content: center;
    
    // 按钮禁用样式
    &.btn-disabled {
      background: #e0e0e0;
      color: #9e9e9e;
    }
    
    // 点击态
    &:active {
      opacity: 0.85;
      transform: scale(0.98);
    }
  }
}
</style>