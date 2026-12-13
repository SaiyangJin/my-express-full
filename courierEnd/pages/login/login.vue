<template>
	
	<view class="login-background">
		<view class="content">
			<view class="header">
				<text >物流快递员端</text>
			</view>
			<view class="form">
				<view>
					<text>账号</text>
					<input type="text" v-model="loginForm.account"  />
				</view>
				<view>
					<text>密码</text>
					<input type="text" v-model="loginForm.password" />
				</view>
				<button type="primary" @Click="onsubmit()" >登录</button>
			</view>
			<view>
				{{loginForm.account}}
				{{loginForm.password}}
			</view>
		</view>
	</view>
</template>

<script setup>
	import request from "../../utils/request";
	import {onMounted, reactive, ref} from "vue";
	import {courierInfoStore} from "../../pinia/courierInfoStore.js";
	const {setInfo,getInfo} = courierInfoStore();
	const BASE_URL="http://localhost:8080";
	
	const loginForm=reactive({
		account:"my_J4T8Ve",
		password:"123456"
	})
	//点击登录电钮
	const onsubmit=async()=>{
			const res=await request.post("/courier/login",loginForm);
			const data=res.data.data;
			/**
			 * data:{
				 'token':1212,
				 'infovo':12211
			 }
			 */
			uni.showToast({
				title:"登录成功",
				icon:"success"
			})
			//跳转
			uni.reLaunch({
				url:"../pickUp/pickUp"
			})
			//存入token
			uni.setStorage({
				key:"token",
				data:data.token
			})

			//存儲到本地，防止重複登錄
			uni.setStorage({
				key:'userInfo',
				data:JSON.stringify(data.infoVO)
			});
			//pinia是從本地獲取的，每次都要获取，但是不能持久化，要么，你就安装pinia持久化插件，要么你就localstorage
			getInfo();

	}
</script>

<style lang="scss" scoped>
	       .content{
			   padding: 0 15rpx;
			   box-sizing: border-box;
		   }
		   .header{
			   display: flex;
			   justify-content: center;
				align-items: center;
				text{
					margin: 60rpx;
					font-size: 50rpx;
				}
		   }
		   .form{
			   margin: 60rpx;
			   text{
				   font-size: 40rpx;
			   }
				input{
					margin: 40rpx 0;
					border: 2px solid black;
					height: 60rpx;
					border-radius: 10rpx;
					padding: 10rpx;
				}
		   }
		   .form > *{
				margin: 15rpx 0;
		   }
		   .login-background {
		     // 方案1: 蓝紫色渐变（对应图片效果）
		     // background: linear-gradient(135deg, #1a2a6c, #2a4d8e, #3a6bc7);
		     
		     // 方案2: 更柔和的蓝灰渐变
		     // background: linear-gradient(135deg, #2c3e50, #4a6491, #6a89c3);
		     
		     // 方案3: 深蓝到青色渐变
		     // background: linear-gradient(135deg, #0f2027, #203a43, #2c5364);
		     
		     // 方案4: 紫色系渐变
		     background: linear-gradient(135deg, #4b6cb7, #182848);
		     
		     min-height: 100vh;
		     width: 100%;
		     background-size: cover;
		     background-position: center;
		     background-repeat: no-repeat;
		   }
		   
		   // 如果需要添加微妙的噪点纹理增强质感
		   .login-background--textured {
		     @extend .login-background;
		     position: relative;
		     
		     &::before {
		       content: '';
		       position: absolute;
		       top: 0;
		       left: 0;
		       right: 0;
		       bottom: 0;
		       background-image: url("data:image/svg+xml,%3Csvg viewBox='0 0 200 200' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='noiseFilter'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='0.65' numOctaves='3' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23noiseFilter)'/%3E%3C/svg%3E");
		       opacity: 0.1;
		       pointer-events: none;
		     }
		   }
		   
</style>
