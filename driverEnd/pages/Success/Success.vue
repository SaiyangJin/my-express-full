<template>
	<view class="main">
		<view class="top">
			<text class="iconfont icon-duigou-green">
			</text>
			<text style="font-size: 90rpx;font-weight: 600;margin-bottom: 40rpx; ">
				{{text}}
			</text>
			<text style="font-size: 45rpx;">
				{{subText}}
			</text>
		</view>
		<view class="bottom">
			<button @click="backToHome">返回首页</button>
		</view>
	</view>
</template>

<script setup>
	import { ref, computed } from 'vue';
	import { onLoad } from '@dcloudio/uni-app';
	const text=ref("");
	const subText=ref("");
	//获取文本
	onLoad((options)=>{
		console.log("options",options);
		text.value=options.text;
		subText.value=options.subText;
	});
	
	const backToHome=()=>{
		uni.reLaunch({
			url:"/pages/transportTask/transportTask"
		})
	};
</script>

<style lang="scss" scoped>
	.top{
		.iconfont{
			font-size: 100rpx;
			margin-bottom:20rpx;
			color: darkgreen;
		}
		text{
			font-size: 70rpx;
		}
		display: flex;
		flex-direction: column;
		justify-content: center;
		align-items: center;
	}
	.bottom{
		button{
			margin:0 auto;
			background-color: lightgreen;
		}
	}
	.main{
		width: 100vw;
		height: 100vh;
		overflow: hidden; 
		display: flex;
		flex-direction: column;
		justify-content: space-around;
		align-items: center;
		background-color: #f0f9f0;
		
	}

</style>
