<template>
  <view class="container">
    <!-- 渐变背景 -->
<!--    <view class="background">
      <view class="gradient-overlay"></view>
      <view class="particles">
        <view class="particle" v-for="(item, index) in 15" :key="index"></view>
      </view>
    </view> -->

    <!-- 个人资料卡片 -->
    <view class="profile-card">
      <!-- 头像区域 -->
      <view class="avatar-container" @click="showImage">
        <image 
          src="https://ts1.tc.mm.bing.net/th/id/OIP-C.ifuiaMiacsw2nyep3FEIegAAAA?w=123&h=128&c=8&rs=1&qlt=90&o=6&dpr=1.4&pid=ImgAns&rm=2" 
          class="avatar" 
          mode="aspectFill"
          :class="{ 'pulse': isOnline }"
        ></image>
        <view class="online-status" :class="{ 'online': isOnline }"></view>
        <!-- <view class="avatar-border"></view> -->
      </view>

      <!-- 用户信息 -->
      <view class="user-info">
        <view class="user-name">{{ driverInfo.userName }}</view>
        <view class="user-account">@{{ driverInfo.account }}</view>
        <view class="user-phone">
          <text class="phone-icon">📱</text>
          {{ formatPhone(driverInfo.phoneNumber) }}
        </view>
      </view>

      <!-- 用户ID卡片 -->
      <view class="user-id-card">
        <text class="id-label">用户ID</text>
        <text class="id-value">{{ driverInfo.id }}</text>
      </view>

      <!-- 操作按钮区域 -->
      <view class="action-buttons">
        <view class="action-btn" @click="handleEdit">
          <text class="btn-icon">✏️</text>
          <text class="btn-text">编辑资料</text>
        </view>
        <view class="action-btn" @click="handleLogout">
          <text class="btn-icon">🚪</text>
          <text class="btn-text">退出登录</text>
        </view>
      </view>

      <!-- 装饰性元素 -->
      <view class="decorative-circles">
        <view class="circle circle-1"></view>
        <view class="circle circle-2"></view>
        <view class="circle circle-3"></view>
      </view>
    </view>

    <!-- 底部装饰 -->
    <view class="footer-decor">
      <view class="wave"></view>
      <view class="wave wave2"></view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted, onBeforeMount } from 'vue';
import { driverInfoStore } from "../../pinia/driverInfoStore";
	
const {driverInfo, setInfo, getInfo,loginOut } = driverInfoStore();
// 模拟用户数据
const isOnline = ref(true);


// 格式化手机号
const formatPhone = (phone) => {
  if (!phone) return '';
  return `${phone.substring(0, 3)}****${phone.substring(7)}`;
};

// 处理编辑资料
const handleEdit = () => {
  uni.showToast({
    title: '编辑资料功能',
    icon: 'none',
    duration: 1500
  });
};

// 处理退出登录
const handleLogout = () => {
  uni.showModal({
    title: '确认退出',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
		loginOut();		
		uni.showToast({
		  title: '已退出登录',
		  icon: 'fail'
		});
      }
    }
  });
};

// 查看大图
const showImage = () => {
  uni.previewImage({
    urls: ["https://ts1.tc.mm.bing.net/th/id/OIP-C.ifuiaMiacsw2nyep3FEIegAAAA?w=123&h=128&c=8&rs=1&qlt=90&o=6&dpr=1.4&pid=ImgAns&rm=2"]
  });
};

// 模拟在线状态
onMounted(() => {
  const randomStatus = Math.random() > 0.3;
  isOnline.value = randomStatus;
  
  // 模拟数据加载
  setTimeout(() => {
    uni.hideLoading();
  }, 500);
});
</script>

<style lang="scss" scoped>
.container {
  position: relative;
  background: #f0f9f0;
  padding: 20rpx;
  overflow: hidden;
}

// .background {
//   position: absolute;
//   top: 0;
//   left: 0;
//   right: 0;
//   height: 320rpx; /* 减小背景高度 */
//   z-index: 1;
// }

.gradient-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 100%;
  background: linear-gradient(135deg, #6a11cb 0%, #2575fc 100%);
  opacity: 0.85;
  border-bottom-left-radius: 50% 30%;
  border-bottom-right-radius: 50% 30%;
  box-shadow: 0 20rpx 50rpx rgba(0, 0, 0, 0.3);
}

.particles {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 100%;
  display: flex;
  justify-content: space-around;
  align-items: center;
  z-index: 2;
}

.particle {
  width: 12rpx;
  height: 12rpx;
  background: rgba(255, 255, 255, 0.7);
  border-radius: 50%;
  box-shadow: 0 0 10rpx rgba(255, 255, 255, 0.8);
  animation: float 3s infinite ease-in-out;
}

@keyframes float {
  0%, 100% { transform: translateY(0) scale(1); }
  50% { transform: translateY(-20rpx) scale(1.2); opacity: 0.6; }
}

.profile-card {
  position: relative;
  z-index: 10;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 40rpx;
  margin-top: 140rpx; /* 减小顶部间距 */
  padding: 30rpx 25rpx; /* 减小内边距 */
  box-shadow: 0 30rpx 60rpx rgba(0, 0, 0, 0.25);
  transform: translateY(-80rpx); /* 减小上移距离 */
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  height:1200rpx;
  
  &:hover {
    transform: translateY(-90rpx);
    box-shadow: 0 40rpx 80rpx rgba(0, 0, 0, 0.3);
  }
}

.avatar-container {
  position: relative;
  display: flex;
  justify-content: center;
  margin-bottom: 30rpx; /* 减小底部间距 */
  transform: translateY(-70rpx); /* 调整头像位置 */
}

.avatar {
  width: 160rpx; /* 稍微减小头像尺寸 */
  height: 160rpx;
  border-radius: 50%;
  border: 6rpx solid white;
  box-shadow: 0 10rpx 30rpx rgba(0, 0, 0, 0.2);
  object-fit: cover;
  transition: all 0.3s ease;
}

// .avatar-border {
//   position: absolute;
//   top: -10rpx;
//   left: -10rpx;
//   right: -10rpx;
//   bottom: -10rpx;
//   border-radius: 50%;
//   background: linear-gradient(45deg, #ff9a9e, #fad0c4, #fad0c4, #a1c4fd);
//   z-index: -1;
//   /* 移除了旋转动画 */
// }

.online-status {
  position: absolute;
  bottom: 10rpx;
  right: 35rpx; /* 调整位置 */
  width: 30rpx; /* 稍微减小尺寸 */
  height: 30rpx;
  border-radius: 50%;
  border: 4rpx solid white;
  background: #ff4757;
  box-shadow: 0 0 15rpx #ff4757;
  transition: all 0.3s ease;
}

.online {
  background: #2ed573;
  box-shadow: 0 0 15rpx #2ed573;
}

.pulse {
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% { box-shadow: 0 0 0 0 rgba(46, 213, 115, 0.7); }
  70% { box-shadow: 0 0 0 15rpx rgba(46, 213, 115, 0); }
  100% { box-shadow: 0 0 0 0 rgba(46, 213, 115, 0); }
}

.user-info {
  text-align: center;
  margin-bottom: 25rpx; /* 减小底部间距 */
}

.user-name {
  font-size: 40rpx; /* 稍微减小字体大小 */
  font-weight: 700;
  color: #2d3436;
  margin-bottom: 8rpx;
  background: linear-gradient(45deg, #ff6b6b, #4ecdc4);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  text-shadow: 0 2rpx 4rpx rgba(0,0,0,0.1);
}

.user-account {
  font-size: 26rpx; /* 稍微减小字体大小 */
  color: #636e72;
  margin-bottom: 12rpx;
}

.user-phone {
  font-size: 24rpx; /* 稍微减小字体大小 */
  color: #2d3436;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8rpx;
}

.phone-icon {
  font-size: 22rpx;
}

.user-id-card {
  background: linear-gradient(45deg, #f8f9fa, #e9ecef);
  border-radius: 30rpx;
  padding: 20rpx; /* 减小内边距 */
  margin: 25rpx 0; /* 减小外边距 */
  text-align: center;
  border: 1rpx solid #e0e0e0;
  box-shadow: 0 5rpx 15rpx rgba(0,0,0,0.05);
}

.id-label {
  display: block;
  font-size: 22rpx; /* 稍微减小字体大小 */
  color: #747d8c;
  margin-bottom: 6rpx;
}

.id-value {
  font-size: 30rpx; /* 稍微减小字体大小 */
  font-weight: 600;
  color: #2d3436;
  letter-spacing: 2rpx;
}

.action-buttons {
position: absolute;
bottom: 70rpx;
left: 190rpx;
  display: flex;
  justify-content: center;
  gap: 50rpx; /* 减小间距 */

}

.action-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 18rpx 25rpx; /* 减小内边距 */
  background: linear-gradient(45deg, #3498db, #2c3e50);
  border-radius: 30rpx;
  color: white;
  transition: all 0.3s ease;
  box-shadow: 0 8rpx 20rpx rgba(52, 152, 219, 0.3);
}

.action-btn:active {
  transform: scale(0.95);
  box-shadow: 0 4rpx 10rpx rgba(52, 152, 219, 0.4);
}

.btn-icon {
  font-size: 32rpx; /* 稍微减小图标大小 */
  margin-bottom: 8rpx;
}

.btn-text {
  font-size: 24rpx; /* 稍微减小字体大小 */
  font-weight: 500;
}

.decorative-circles {
  position: absolute;
  bottom: -40rpx; /* 调整位置 */
  left: 0;
  right: 0;
  display: flex;
  justify-content: center;
  gap: 15rpx; /* 减小间距 */
  z-index: 0;
}

.circle {
  width: 70rpx; /* 减小尺寸 */
  height: 70rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  border: 2rpx solid rgba(255, 255, 255, 0.3);
}

.circle-1 {
  background: rgba(255, 107, 107, 0.15);
  animation: float 4s infinite ease-in-out;
}

.circle-2 {
  background: rgba(78, 205, 196, 0.15);
  animation: float 5s infinite ease-in-out;
  animation-delay: -2s;
}

.circle-3 {
  background: rgba(108, 92, 231, 0.15);
  animation: float 6s infinite ease-in-out;
  animation-delay: -4s;
}

.footer-decor {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 100rpx; /* 减小高度 */
  z-index: 5;
}

.wave {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 200%;
  height: 100rpx; /* 减小高度 */
  background: linear-gradient(45deg, rgba(255, 255, 255, 0.2), rgba(255, 255, 255, 0.1));
  border-radius: 50% 50% 0 0;
  transform: translateX(-25%);
  animation: wave 10s linear infinite;
}

.wave2 {
  animation-direction: reverse;
  opacity: 0.6;
  animation-duration: 15s;
}

@keyframes wave {
  0% { transform: translateX(-25%); }
  100% { transform: translateX(-125%); }
}

/* 为不同屏幕尺寸优化 */
@media (max-width: 375px) {
  .user-name {
    font-size: 36rpx;
  }
  
  .avatar {
    width: 140rpx;
    height: 140rpx;
  }
  
  .action-btn {
    padding: 15rpx 20rpx;
  }
  
  .btn-text {
    font-size: 22rpx;
  }
  
  .profile-card {
    margin-top: 200rpx;
    transform: translateY(-70rpx);
  }
  
  .background {
    height: 300rpx;
  }
}
</style>