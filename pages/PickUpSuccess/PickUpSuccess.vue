<template>
	<view class="main">
		<view class="top">
			<text class="iconfont icon-duigou-green">
			</text>
			<text >
				取件成功
			</text>
		</view>
		<view class="bottom">
			<button @click="backToHome">返回首页</button>
		</view>
	</view>
</template>

<script setup>
	const backToHome=()=>{
		uni.reLaunch({
			url:"/pages/pickUp/pickUp"
		})
	}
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
