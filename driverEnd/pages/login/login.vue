<template>
	<view class="login-background">
		<!-- 顶部品牌区 -->
		<view class="header-area">
			<view class="logo-icon">🚚</view>
			<text class="title">物流司机端</text>
			<text class="subtitle">安全 · 高效 · 便捷</text>
		</view>

		<!-- 表单卡片区 -->
		<view class="form-card">
			<!-- 账号 -->
			<view class="input-group">
				<view class="input-icon">👤</view>
				<input 
					class="custom-input" 
					type="text" 
					v-model="loginForm.account" 
					placeholder="请输入账号" 
					placeholder-class="placeholder-text" 
				/>
			</view>

			<!-- 密码 -->
			<view class="input-group">
				<view class="input-icon">🔒</view>
				<input 
					class="custom-input" 
					type="password" 
					v-model="loginForm.password" 
					placeholder="请输入密码" 
					placeholder-class="placeholder-text" 
				/>
			</view>

			<!-- 验证码 -->
			<view class="input-group captcha-group">
				<view class="input-icon">🛡️</view>
				<input 
					class="custom-input captcha-input" 
					type="text" 
					v-model="loginForm.code" 
					placeholder="请输入验证码" 
					placeholder-class="placeholder-text" 
				/>
				<image 
					:src="urlBase64" 
					class="captcha-img" 
					mode="aspectFill"
					@click="getCaptcha"
				></image>
			</view>

			<!-- 登录按钮 -->
			<button class="login-btn" @click="onsubmit()">登 录</button>
			
			<!-- 辅助链接 -->
			<view class="footer-links">
				<text>忘记密码？</text>
				<text>联系客服</text>
			</view>
		</view>

		<!-- 调试区 (建议上线前删除) -->
		<view class="debug-box" v-if="false">
			<text>账号: {{loginForm.account}}</text>
			<text>密码: {{loginForm.password}}</text>
			<text>Base64前缀: {{urlBase64 ? urlBase64.substring(0, 30) : '无'}}</text>
		</view>
	</view>
</template>

<script setup>
	import request from "../../utils/request";
	import { onMounted, reactive, ref } from "vue";
	import { driverInfoStore } from "../../pinia/driverInfoStore";
	
	const { setInfo, getInfo } = driverInfoStore();
	const BASE_URL = "http://localhost:8080";
	const sign = ref("");
	
	const loginForm = reactive({
		account: "",
		password: "",
		code: "" // 新增：验证码字段
	})

	// 点击登录按钮
	const onsubmit = async () => {
		if (!loginForm.account || !loginForm.password || !loginForm.code) {
			return uni.showToast({ title: "请填写完整信息", icon: "none" })
		}
		
		try {
			// 提交时带上 sign 和 code
			const res = await request.post("/driver/login", {
				...loginForm,
				sign: sign.value
			});
			const data = res.data.data;
			
			uni.showToast({ title: "登录成功", icon: "success" })
			
			// 存入token
			uni.setStorage({ key: "token", data: data.token })
			// 存储到本地
			uni.setStorage({ key: 'userInfo', data: JSON.stringify(data.infoVO) });
			
			getInfo();
			
			// 跳转 (延迟一点让 toast 显示)
			setTimeout(() => {
				uni.reLaunch({ url: "/pages/driverInfo/driverInfo" })
			}, 500)
		} catch (e) {
			uni.showToast({ title: "登录失败", icon: "none" })
		}
	}

	const urlBase64 = ref("");
	
	onMounted(() => {
		getCaptcha();
	})

	// =======================获取验证码函数====================
	const getCaptcha = async () => {
		sign.value = crypto.randomUUID();
		const captchaValue = await request.post(`/driver/captcha?sign=${sign.value}`);
		let base64Str = captchaValue.data.data;
		
		// 清洗数据
		base64Str = base64Str.replace(/[\r\n]/g, '').replace(/\s/g, '');
		if (!base64Str.startsWith('data:image')) {
			base64Str = 'data:image/png;base64,' + base64Str;
		}
		urlBase64.value = base64Str;
	}
</script>

<style lang="scss" scoped>
	/* ================= 背景层 ================= */
	.login-background {
		min-height: 100vh;
		width: 100%;
		// 物流科技风：深蓝到青绿的渐变，比纯绿更高级、更稳重
		background: linear-gradient(145deg, #0f2027 0%, #203a43 40%, #2c5364 100%);
		display: flex;
		flex-direction: column;
		align-items: center;
		padding: 0 40rpx;
		box-sizing: border-box;
		position: relative;
		overflow: hidden;
		
		// 顶部装饰光晕
		&::before {
			content: '';
			position: absolute;
			top: -200rpx;
			right: -200rpx;
			width: 600rpx;
			height: 600rpx;
			background: radial-gradient(circle, rgba(0, 210, 255, 0.15) 0%, transparent 70%);
			border-radius: 50%;
		}
	}

	/* ================= 顶部品牌区 ================= */
	.header-area {
		margin-top: 160rpx;
		margin-bottom: 80rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		z-index: 1;
		
		.logo-icon {
			font-size: 100rpx;
			margin-bottom: 20rpx;
			// 给 emoji 加个阴影发光效果
			filter: drop-shadow(0 0 20rpx rgba(0, 210, 255, 0.5));
		}
		
		.title {
			font-size: 64rpx;
			font-weight: 800;
			color: #ffffff;
			letter-spacing: 4rpx;
			text-shadow: 0 4rpx 10rpx rgba(0, 0, 0, 0.3);
		}
		
		.subtitle {
			font-size: 26rpx;
			color: rgba(255, 255, 255, 0.6);
			margin-top: 16rpx;
			letter-spacing: 8rpx;
		}
	}

	/* ================= 表单卡片 ================= */
	.form-card {
		width: 100%;
		background: rgba(255, 255, 255, 0.08);
		backdrop-filter: blur(20px); // 毛玻璃效果
		-webkit-backdrop-filter: blur(20px);
		border-radius: 32rpx;
		padding: 60rpx 40rpx;
		box-sizing: border-box;
		border: 1rpx solid rgba(255, 255, 255, 0.15);
		box-shadow: 0 16rpx 40rpx rgba(0, 0, 0, 0.2);
		z-index: 1;
	}

	/* ================= 输入框组 ================= */
	.input-group {
		display: flex;
		align-items: center;
		background: rgba(255, 255, 255, 0.05);
		border: 1rpx solid rgba(255, 255, 255, 0.1);
		border-radius: 16rpx;
		padding: 0 24rpx;
		height: 100rpx;
		margin-bottom: 36rpx;
		transition: all 0.3s;
		
		&:focus-within {
			border-color: #00d2ff;
			background: rgba(255, 255, 255, 0.1);
			box-shadow: 0 0 20rpx rgba(0, 210, 255, 0.2);
		}
		
		.input-icon {
			
			font-size: 40rpx;
			margin-right: 20rpx;
			opacity: 0.8;
		}
		
		.custom-input {
			flex: 1;
			height: 100rpx;
			font-size: 30rpx;
			color: #ffffff;
			letter-spacing: 2rpx;
		}
	}

	// placeholder 颜色
	:deep(.placeholder-text) {
		color: rgba(255, 255, 255, 0.35);
		font-size: 28rpx;
	}

	/* ================= 验证码特殊样式 ================= */
	.captcha-group {
		.captcha-input {
			flex: 1;
		}
		
		.captcha-img {
			width: 200rpx;
			height: 76rpx;
			border-radius: 12rpx;
			background: rgba(255, 255, 255, 0.2);
			margin-left: 20rpx;
			// 点击反馈
			&:active {
				opacity: 0.7;
				transform: scale(0.95);
			}
		}
	}

	/* ================= 登录按钮 ================= */
	.login-btn {
		width: 100%;
		height: 100rpx;
		line-height: 100rpx;
		margin-top: 20rpx;
		background: linear-gradient(135deg, #00d2ff 0%, #3a7bd5 100%);
		color: #ffffff;
		font-size: 34rpx;
		font-weight: 700;
		letter-spacing: 10rpx;
		border-radius: 50rpx;
		border: none;
		box-shadow: 0 12rpx 30rpx rgba(0, 210, 255, 0.35);
		
		&:active {
			transform: scale(0.96);
			box-shadow: 0 6rpx 15rpx rgba(0, 210, 255, 0.2);
		}
		
		// 去掉 button 默认的 after 伪元素边框
		&::after {
			border: none;
		}
	}

	/* ================= 底部链接 ================= */
	.footer-links {
		display: flex;
		justify-content: space-between;
		margin-top: 40rpx;
		
		text {
			font-size: 26rpx;
			color: rgba(255, 255, 255, 0.5);
			
			&:active {
				color: #00d2ff;
			}
		}
	}

	/* ================= 调试区 ================= */
	.debug-box {
		position: fixed;
		bottom: 40rpx;
		left: 40rpx;
		right: 40rpx;
		background: rgba(0, 0, 0, 0.6);
		padding: 20rpx;
		border-radius: 16rpx;
		font-size: 22rpx;
		color: #0f0;
		word-break: break-all;
		
		text {
			display: block;
			margin-bottom: 8rpx;
		}
	}
</style>