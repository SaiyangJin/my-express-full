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

    <!-- 统一列表渲染 -->
    <view class="list-container">
      <view v-for="item in pickupList" :key="item.orderId" class="list-item">
        <view class="item-content">
          <view class="address">地址：{{ item.address }}</view>
          <view class="item-info">物品：{{ item.itemInfo }}</view>
          <view class="item-info">取件人：{{ item.name }} {{ item.phone }}</view>
          <!-- <view class="item-id">订单号：{{ item.orderId }}</view> -->
        </view>
        <view class="pickup-btn" @click="pickUp(item.id)">
			{{currentStatus.buttonText}}
		</view>
      </view>

      <!-- 无数据提示 -->
      <view v-if="!loading && pickupList.length === 0" class="no-data">
        暂无{{ tabs[currentPage].label }}数据
      </view>

      <!-- 加载中提示 -->
      <view v-if="loading" class="no-data">加载中...</view>
    </view>

    <!-- 数据统计 -->
    <view class="data-count">共有 {{ count }} 条数据</view>
  </view>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import request from '../../utils/request.js';
import { courierInfoStore } from '../../pinia/courierInfoStore.js';

const { courierInfo } = courierInfoStore();

// Tab 配置：label 用于显示，type 对应后端 CourierTaskQueryTypeEnum 的 code
const tabs = [
  { label: '未派件', type: 0 },
  { label: '已派件', type: 1 },
  { label: '全部', type: 2 },
];
const pickupList = ref([]);
const count = ref(0);
const currentPage = ref(0);
const loading = ref(false);
const statusMap={
	0:{buttonText:"去派件"},
	1:{buttonText:"查看详情"},
	2:{buttonText:"查看详情"}
}
const currentStatus=computed(()=>{
	return statusMap[currentPage.value];
})

onMounted(() => {
  changePage(0);
});
//点击未取件已取件的事件，切换页面
const changePage = async (index) => {
  currentPage.value = index;
  pickupList.value = [];
  count.value = 0;
  loading.value = true;

  try {
    // ✅ 拼接正确的路径：/courier/task/getUnPicked/{快递员ID}/{查询类型code}
    const path = `/courier/task/getUnPicked/${tabs[index].type}/2`;
    const res = await request.get(path);

    // ✅ 适配后端返回的数据结构
    const data = res.data?.data || res.data || {};
    count.value = data.count ?? 0;
    pickupList.value = data.list ?? [];

    // 更新 TabBar 角标（仅未取件页更新）
    if (index === 0) {
      uni.setTabBarBadge({ index: 0, text: String(count.value) });
    }
  } catch (err) {
    console.error('获取任务列表失败:', err);
    uni.showToast({ title: '加载失败', icon: 'none' });
  } finally {
    loading.value = false;
  }
};

//点击取件按钮执行的函数
const pickUp=(id)=>{
	console.log("点击了去取件",id);
	//跳转（不销毁当前页面）
	uni.navigateTo({
		url:`/pages/dispatchDetail/dispatchDetail?taskId=${id}`,
	})
}

</script>

<style lang="scss" scoped>
.container {
  background-color: #f0f9f0;
  min-height: 100vh;
  padding: 20rpx;
}

.nav-bar {
  display: flex;
  justify-content: space-around;
  background-color: #4caf50;
  border-radius: 10rpx;
  padding: 20rpx 0;
  margin-bottom: 30rpx;
  box-shadow: 0 4rpx 8rpx rgba(0, 0, 0, 0.1);
}

.nav-item {
  color: white;
  font-size: 32rpx;
  padding: 10rpx 20rpx;
  border-radius: 8rpx;
}

.nav-item.active {
  background-color: #2e7d32;
  font-weight: bold;
}

.list-container {
  margin-bottom: 100rpx;
}

.list-item {
  background-color: white;
  border-radius: 16rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.08);
  display: flex;
  justify-content: space-between;
  align-items: center;
  transition: transform 0.3s ease;
}

.list-item:active {
  transform: scale(0.98);
}

.item-content {
  flex: 1;
}

.address {
  font-size: 30rpx;
  color: #2e7d32;
  font-weight: bold;
  margin-bottom: 10rpx;
}

// .item-info {
//   font-size: 28rpx;
//   color: #1b5e20;
//   margin-bottom: 8rpx;
// }
.item-info {
  font-size: 30rpx;
  color: #666;
}

// .item-id {
//   font-size: 24rpx;
//   color: #666;
// }

.pickup-btn {
  background-color: #4caf50;
  color: white;
  padding: 16rpx 24rpx;
  border-radius: 8rpx;
  font-size: 28rpx;
  white-space: nowrap;
  box-shadow: 0 2rpx 6rpx rgba(76, 175, 80, 0.3);
}

.no-data {
  text-align: center;
  color: #666;
  font-size: 32rpx;
  padding: 60rpx 0;
  background-color: white;
  border-radius: 16rpx;
  margin-top: 20rpx;
}

.data-count {
  position: fixed;
  right: 40rpx;
  bottom: 140rpx;
  background-color: rgba(76, 175, 80, 0.9);
  color: white;
  padding: 16rpx 24rpx;
  border-radius: 40rpx;
  font-size: 28rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.2);
  z-index: 100;
}
</style>