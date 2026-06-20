<template>
	<view class="container">
		<!-- 导航栏 -->
		<view class="nav-bar">
			<view class="nav-item" :class="{active : currentPage==0}" @click="changePage(0)">未取件</view>
			<view class="nav-item" :class="{active : currentPage==1}" @click="changePage(1)">已取件</view>
			<view class="nav-item" :class="{active : currentPage==2}" @click="changePage(2)">全部</view>
			<!-- <uni-nav-bar></uni-nav-bar> -->
<!--    <uni-segmented-control
      :current="currentTab"
      :values="['未取件', '已取件', '全部']"
      @clickItem="switchTab"
      styleType="button"
      activeColor="#4a4a4a"
	  class="uniseg"
    /> -->
		</view>
		
		<!-- 未取件列表 -->
		<view v-if="currentPage==0">
			<view class="list-container">
				<view v-for="(item, index) in pickupList" :key="index" class="list-item">
					<view class="item-content">
						<view class="address">地址：{{ item.address }}</view>
						<view class="item-info">物品：{{ item.itemInfo }}</view>
						<view class="item-id">ID：{{ item.id }}</view>
					</view>
					<view class="pickup-btn">去取件</view>
				</view>
				
				<!-- 无数据提示 -->
				<view v-if="pickupList.length === 0" class="no-data">
					暂无未取件数据
				</view>
			</view>
			
			<!-- 数据统计 -->
			<view class="data-count">
				共有 {{ count }} 条数据
			</view>
		</view>
		
		<view v-if="currentPage==1">
			<view class="list-container">
				<view v-for="(item, index) in pickupList" :key="index" class="list-item">
					<view class="item-content">
						<view class="address">地址121212112：{{ item.address }}</view>
						<view class="item-info">物品：{{ item.itemInfo }}</view>
						<view class="item-id">ID：{{ item.id }}</view>
					</view>
					<view class="pickup-btn">去取件</view>
				</view>
				
				<!-- 无数据提示 -->
				<view v-if="pickupList.length === 0" class="no-data">
					暂无未取件数据
				</view>
			</view>
			
			<!-- 数据统计 -->
			<view class="data-count">
				共有 {{ count }} 条数据
			</view>
		</view>
		
		<view v-if="currentPage==2">
			<view class="list-container">
				<view v-for="(item, index) in pickupList" :key="index" class="list-item">
					<view class="item-content">
						<view class="address">地址333：{{ item.address }}</view>
						<view class="item-info">物品：{{ item.itemInfo }}</view>
						<view class="item-id">ID：{{ item.id }}</view>
					</view>
					<view class="pickup-btn">去取件</view>
				</view>
				
				<!-- 无数据提示 -->
				<view v-if="pickupList.length === 0" class="no-data">
					暂无未取件数据
				</view>
			</view>
			
			<!-- 数据统计 -->
			<view class="data-count">
				共有 {{ count }} 条数据
			</view>
		</view>
	</view>
</template>

<script setup>
import uniSegmentedControl from '../../uni_modules/uni-segmented-control/components/uni-segmented-control/uni-segmented-control.vue';
import { ref, computed, reactive, onBeforeMount, onMounted } from 'vue'
import request from "../../utils/request.js"
import {courierInfoStore} from "../../pinia/courierInfoStore.js" 
const {courierInfo}=courierInfoStore();

// 模拟数据
let pickupList = ref([]);
let count=ref(0);
let currentPage=ref(0);

onMounted(async()=>{
	await changePage(0);
})
const changePage=async(id)=>{
	pickupList.value=[];
	count.value=0;
	currentPage.value=id;
	//发送不同的请求
	const getUnPickedPath=`/courier/task/getUnPicked/${parseInt(courierInfo.id)}/${currentPage.value}`;
	const res=await request.get(getUnPickedPath);
	count.value=res.data.data.count;
	pickupList.value =res.data.data.list;
	uni.setTabBarBadge({
		index:0,
		text:  count.value+''
	})
}


// 计算数据条数
// const count = computed(() => {
// 	return pickupList.length;
// })
</script>
<style lang="scss" scoped>
	.uniseg{
		height:80rpx;
		width: 500rpx;
		color: #919191;
		font-weight: bold;
		border: 4rpx solid black; 
		border-radius: 10rpx;
	}
.container {
	background-color: #f0f9f0;
	min-height: 100vh;
	padding: 20rpx;
}

.nav-bar {
	display: flex;
	justify-content: space-around;
	background-color: #4CAF50;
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
	background-color: #2E7D32;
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
	color: #2E7D32;
	font-weight: bold;
	margin-bottom: 10rpx;
}

.item-info {
	font-size: 28rpx;
	color: #1B5E20;
	margin-bottom: 8rpx;
}

.item-id {
	font-size: 24rpx;
	color: #666;
}

.pickup-btn {
	background-color: #4CAF50;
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
	bottom: 40rpx;
	background-color: rgba(76, 175, 80, 0.9);
	color: white;
	padding: 16rpx 24rpx;
	border-radius: 40rpx;
	font-size: 28rpx;
	box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.2);
	z-index: 100;
}
</style>