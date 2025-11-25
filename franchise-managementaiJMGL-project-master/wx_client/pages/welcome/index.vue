<template>
	<view class="welcome-container">
		<!-- 背景整图 -->
		<image class="bg-image" :src="bgImg" mode="aspectFill"></image>

		<!-- 切换按钮（使用icon，跳转员工端登录） -->
		<view class="switch-btn" @click="goToStaffLogin">
			<text class="switch-icon">⇄</text>
		</view>

		<!-- 顶部 Logo（容器控制尺寸，图按比例适配） -->
		<view class="logo-box">
			<image class="logo-fit" :src="logoImg" mode="aspectFit"></image>
		</view>

		<!-- 文字描述（容器控制尺寸，图按比例适配） -->
		<view class="title-box">
			<image class="title-fit" :src="titleImg" mode="aspectFit"></image>
		</view>

		<!-- 加盟按钮（容器为 button，图按比例适配） -->
		<button class="join-box" @click="goToCustomerLogin">
			<image class="join-fit" :src="joinImg" mode="aspectFit"></image>
		</button>
	</view>
</template>

<script>
import {
	getUserInfo,
	setToken,
	removeToken,
	setUserInfo,
	setUserType,
} from '@/utils/auth'
const util = require("@/utils/util.js")
export default {
	data() {
		return {
			bgImg: 'https://xmlcgl.qixiaoluo.top/manage/profile/upload/image/bg.png',
			logoImg: 'https://xmlcgl.qixiaoluo.top/manage/profile/upload/image/index-logo.png',
			titleImg: 'https://xmlcgl.qixiaoluo.top/manage/profile/upload/image/index-title.png',
			joinImg: 'https://xmlcgl.qixiaoluo.top/manage/profile/upload/image/jm.png',
		}
	},
	onLoad() {
		// 检查用户登录状态
		const user = getUserInfo()
		if (user) {
			if (user.customerType == 4) {
				uni.navigateTo({
					url: '/pages/index/serverIndex',
				})
			} else {
				//customerType  没有提交问卷=0;  提交问卷没有预约=1;  预约了=2;  签约了的=3 不是客户 = 4
				uni.navigateTo({
					url: '/pages/welcome/customerIndex',
				})

			}
		}

	},
	methods: {
		// 跳转到问卷调查页面
		goToAppointment() {
			let that = this

		},
		goToCustomerLogin(){
			
			uni.navigateTo({
				url: '/pages/welcome/customerIndex'
			});
		},
		// 跳转到员工登录页面
		goToStaffLogin() {
			uni.navigateTo({
				url: '/pages/login/serverLogin'
			});
		},


		closePhoneAuth() {
			this.showPhoneAuth = false
		}
	}
}
</script>



<style>
.welcome-container {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: flex-end;
	height: 100vh;
	padding: 0 40rpx;
	padding-bottom: 20px;
	position: relative;
	overflow: hidden;
}

.background-wrapper {
	position: absolute;
	top: 45%;
	left: 50%;
	transform: translate(-50%, -50%);
	width: 80%;
	height: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 20rpx;
	/* 添加圆角让视觉效果更好 */
}

.background-image {
	width: 40%;
	/* 缩小到80%，可根据需要调整 */
	height: 40%;
	object-fit: contain;
	z-index: -1;
	object-fit: cover;
}


.button-section {
	width: 100%;
	max-width: 450rpx;
	padding: 0 100rpx;
	margin-bottom: 150rpx;
	z-index: 1;
	position: relative;
}

.join-btn {
	width: 100%;
	height: 70rpx;
	background: rgba(255, 255, 255, 0.9);
	color: #FF6B35;
	font-size: 28rpx;
	font-weight: bold;
	border-radius: 35rpx;
	border: none;
	box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
	backdrop-filter: blur(10rpx);
}

.join-btn:active {
	background: rgba(255, 255, 255, 0.8);
	transform: translateY(2rpx);
}

/* 适配不同屏幕尺寸 */
@media screen and (max-width: 750rpx) {
	.button-section {
		padding: 0 80rpx;
		max-width: 350rpx;
	}
}

@media screen and (min-width: 1200rpx) {
	.button-section {
		max-width: 500rpx;
	}
}

.refresh-btn {
	position: fixed;
	top: 200rpx;
	right: 40rpx;
	width: 80rpx;
	height: 80rpx;
	background: rgba(255, 255, 255, 0.8);
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 2;
	box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
	backdrop-filter: blur(10rpx);
}

.refresh-btn:active {
	background: rgba(255, 255, 255, 0.6);
	transform: scale(0.95);
}

.refresh-icon {
	font-size: 30px;
	font-weight: bold;
	color: #666;
}

.iconfont {
	font-size: 45rpx;
	font-weight: bold;
	color: #000000;
}

.phone-auth-mask {
	position: fixed;
	inset: 0;
	background: rgba(0, 0, 0, 0.45);
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 2000;
}

.phone-auth-dialog {
	width: 640rpx;
	background: #fff;
	border-radius: 16rpx;
	padding: 40rpx;
	box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.12);
}

.phone-auth-title {
	font-size: 32rpx;
	font-weight: 600;
	color: #333;
	margin-bottom: 12rpx;
}

.phone-auth-desc {
	font-size: 26rpx;
	color: #666;
	margin-bottom: 24rpx;
}

.phone-auth-btn {
	width: 100%;
	height: 80rpx;
	border-radius: 12rpx;
	background: #2979ff;
	color: #fff;
	font-size: 28rpx;
}

.cancel-btn {
	margin-top: 16rpx;
	width: 100%;
	height: 80rpx;
	border-radius: 12rpx;
	background: #f5f5f5;
	color: #333;
	font-size: 28rpx;
}

/* 切换按钮：右上角悬浮 */
.switch-btn {
	position: fixed;
	top: 200rpx;
	right: 40rpx;
	width: 80rpx;
	height: 80rpx;
	border-radius: 50%;
	background: rgba(255, 255, 255, 0.8);
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 3;
	box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
	backdrop-filter: blur(10rpx);
}
.switch-btn:active {
	background: rgba(255, 255, 255, 0.6);
	transform: scale(0.95);
}
.switch-icon {
	font-size: 36rpx;
	color: #333;
}

/* 顶部 Logo 容器与图片 */
.logo-box {
	position: absolute;
	top: 268rpx;
	left: 50%;
	transform: translateX(-50%);
	width: 300rpx;
	/* 自行微调 */
	height: 300rpx;
	/* 自行微调 */
	z-index: 1;
}

.logo-fit {
	width: 100%;
	height: 100%;
}

/* 文字描述容器与图片 */
.title-box {
	position: absolute;
	top: 624rpx;
	left: 50%;
	-webkit-transform: translateX(-50%);
	transform: translateX(-50%);
	width: 724rpx;
	height: 519rpx;
	z-index: 1;
}

.title-fit {
	width: 100%;
	height: 100%;
}

/* 加盟按钮容器与图片（保留获取手机号能力） */
.join-box {
	position: absolute;
	bottom: 146rpx;
	left: 50%;
	transform: translateX(-50%);
	width: 480rpx;
	/* 自行微调 */
	height: 125rpx;
	/* 自行微调 */
	background: transparent;
	border: none;
	padding: 0;
	z-index: 2;
}

.join-fit {
	width: 100%;
	height: 100%;
}

/* 背景图保持全屏铺满、不变形 */
.bg-image {
	position: absolute;
	top: 0;
	left: 0;
	width: 100%;
	height: 100%;
	z-index: 0;
}
</style>