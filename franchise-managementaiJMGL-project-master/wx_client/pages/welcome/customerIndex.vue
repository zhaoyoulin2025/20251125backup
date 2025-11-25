<template>
	<view class="customer-index-container">
		<!-- 顶部图片区域（线上地址，接口获取后会覆盖） -->
		<view class="header-image-container">
			<image :src="headerImageUrl" mode="widthFix" class="header-image"></image>
			<image :src="headerTitleUrl" class="header-title-overlay" mode="widthFix"></image>
		</view>

		<!-- 导航卡片区域：四个菜单均以图片展示 -->
		<view class="nav-cards-container">
			<!-- 我要加盟 -->
			<!-- 我要加盟：view 改为 button -->
			<button class="nav-card" open-type="getPhoneNumber" @getphonenumber="getPhoneNumber">
				<image class="card-image card-join" :src="menuJoinImg" mode="aspectFit"></image>
			</button>

			<!-- 我的预约 -->
			<view class="nav-card" :class="{ disabled: !canAccessInvite }" @click="goToAppointment">
				<image class="card-image card-appointment" :src="menuAppointmentImg" mode="aspectFit"></image>
			</view>

			<!-- 选址推荐 -->
			<view class="nav-card" :class="{ disabled: !canAccessRecommend }" @click="goToRecommend">
				<image class="card-image card-recommend" :src="menuRecommendImg" mode="aspectFit"></image>
			</view>

			<!-- 我的门店 -->
			<view class="nav-card" :class="{ disabled: !canAccessMySHop }" @click="goToMyShop">
				<image class="card-image card-myshop" :src="menuMyShopImg" mode="aspectFit"></image>
			</view>
		</view>
		<!-- 退出按钮 -->
		<view class="logout-btn" @click="logout">
			←
		</view>
	</view>
</template>

<script>
const util = require("@/utils/util.js")
import {
	getUserInfo,
	removeToken,
	removeUserInfo,
	setToken,
	setUserInfo
} from '@/utils/auth';

export default {
	data() {
		return {
			// 顶部图默认改为线上地址（真实地址请替换；接口 wxGetBanner 会覆盖）
			headerImageUrl: 'https://xmlcgl.qixiaoluo.top/manage/profile/upload/image/top-bg.png',
			headerTitleUrl: 'https://xmlcgl.qixiaoluo.top/manage/profile/upload/image/top-title.png',
			canAccessRecommend: false,
			// 新增：四个菜单图片（在线地址占位，替换为真实 URL）
			menuJoinImg: 'https://xmlcgl.qixiaoluo.top/manage/profile/upload/image/wyjm.png',
			menuAppointmentImg: 'https://xmlcgl.qixiaoluo.top/manage/profile/upload/image/wdyy.png',
			menuRecommendImg: 'https://xmlcgl.qixiaoluo.top/manage/profile/upload/image/xztj.png',
			menuMyShopImg: 'https://xmlcgl.qixiaoluo.top/manage/profile/upload/image/wdmd.png',
		}
	},
	onLoad() {


	},
	computed: {
		canAccessMySHop() {
			const user = getUserInfo();
			return user && user.customerType == 3;
		},
		canAccessInvite() {
			const user = getUserInfo();
			return user && user.inviteFlag == 1;
		},

	},
	methods: {
		queryUserLookBusinessDistrict() {
			const user = getUserInfo();
			util.request('wx/api/queryUserLookBusinessDistrict', { userId: user.userId }, 'GET', 'application/json', false, true)
				.then(res => {
					if (res.data > 0) {
						this.canAccessRecommend = true
					}
				})
		},
		// 跳转到加盟页面
		goToFranchise() {
			let user = getUserInfo()
			if (user) {
				if (user.customerType == 0) {
					uni.navigateTo({
						url: '/pages/question/index'
					})
				} else {
					uni.showToast({ title: "您已提交了问卷", icon: 'none' });
				}
			} else {
				uni.navigateTo({
					url: '/pages/question/index'
				})
			}

		},

		getPhoneNumber(e) {
			console.log("登录")
			let that = this
			if (!e.detail || e.detail.errMsg !== 'getPhoneNumber:ok' || !e.detail.code) {
				uni.showToast({ title: '授权失败，请重试', icon: 'none' })
				return
			}
			uni.showLoading({
				title: '请稍后',
				mask: true
			})
			uni.login({
				provider: 'weixin',
				success: function (loginRes) {
					let form = {};
					form.wxCode = loginRes.code;
					form.wxClient = "0";
					console.log("登录", form)
					let user = getUserInfo()
					if (user) {
						if (user.customerType == 0) {
							uni.navigateTo({
								url: '/pages/question/index'
							})
						} else {
							uni.showToast({ title: "您已提交了问卷", icon: 'none' });
						}
					} else {
						util.request("wxloginByCode", form).then(function (wxloginRes) {
							console.log("wxloginRes", wxloginRes)
							uni.hideLoading();
							if (wxloginRes.code == 200) {
								setToken(wxloginRes.token)
								util.request("wxGetInfo", "", "GET").then(function (wxGetInfoRes) {

									if (wxGetInfoRes.user.customerType == 4) {
										util.toast("请进入员工端登录!")
										removeToken()
										uni.redirectTo({
											url: '/pages/login/serverLogin',
										})

									} else {

										if (!wxGetInfoRes.user.phonenumber) {
											util.request('wxGetPhone', { code: e.detail.code }, 'POST', 'application/json', false, true)
												.then(res => {

													if (res.code === 200) {
														const phone = res.data
														if (phone) {
															let form = {
																userId: wxGetInfoRes.user.userId,
																phonenumber: phone,
															}
															util.request("wxUpdateUserInfo", form, "POST").then(function (res) {
																if (res.code == 200) {
																	wxGetInfoRes.user.phonenumber = phone
																	setUserInfo(wxGetInfoRes.user)
																	// 保存用户类型为普通用户
																	setUserType("0")
																	uni.showToast({ title: '授权成功', icon: 'none' })
																	uni.navigateTo({ url: '/pages/welcome/customerIndex' })
																} else {
																	uni.showToast({ title: res.msg || '授权失败', icon: 'none' })
																}
															})

														} else {
															uni.showToast({ title: '未获取到手机号', icon: 'none' })
														}
													} else {
														uni.showToast({ title: res.msg || '获取手机号失败', icon: 'none' })
													}
												})
												.catch(() => {
													uni.hideLoading()
													uni.showToast({ title: '网络异常，请稍后再试', icon: 'none' })
												})
										} else {
											setUserInfo(wxGetInfoRes.user)
											that.queryUserLookBusinessDistrict()
										}
									}




								})
							} else {
								util.toast("登录失败，请稍后再试~")
							}
						});
					}

				},
				fail(err) {
					uni.hideLoading();
					console.log(err)
				}
			});

		},
		// 跳转到选址推荐页面
		goToRecommend() {
			if (!this.canAccessRecommend) {
				return; // 不可点击时直接返回
			}
			const user = getUserInfo();
			if (!user) {
				uni.showToast({
					title: '请先登录',
					icon: 'none'
				});
				return;
			}

			uni.navigateTo({
				url: '/shops/commonList'
			})

		},

		// 跳转到预约页面
		goToAppointment() {
			if (!this.canAccessInvite) {
				return; // 不可点击时直接返回
			}
			const user = getUserInfo();
			if (!user) {
				uni.showToast({
					title: '请先登录',
					icon: 'none'
				});
				return;
			}
			uni.navigateTo({
				url: '/pages/prebook/index'
			})
		},
		// 跳转到我的门店页面
		goToMyShop() {
			if (!this.canAccessMySHop) {
				return; // 不可点击时直接返回
			}
			const user = getUserInfo();
			if (!user) {
				uni.showToast({
					title: '请先登录',
					icon: 'none'
				});
				return;
			}
			if (user) {
				if (user.customerType == 3) {
					uni.navigateTo({
						url: '/pages/index/index'
					})
				} else {
					uni.showToast({ title: "您暂未签约", icon: 'none' });
				}
			}

		},
		// 退出登录
		logout() {
			uni.showModal({
				title: '提示',
				content: '确定要退出登录吗？',
				success: (res) => {
					if (res.confirm) {
						// 清除缓存
						removeToken();
						removeUserInfo();
						// 清除本地存储
						uni.clearStorageSync();
						// 跳转到欢迎页
						uni.reLaunch({
							url: '/pages/welcome/index'
						});
					}
				}
			});
		},
	}
}
</script>

<style>
.header-image-container {
	position: relative;
	width: 100%;
	margin: 0 auto;

	min-height: 400rpx;
	/* 设置最小高度，防止图片加载时页面跳动 */
	overflow: hidden;
}

.header-image {
	width: 100%;
	display: block;
}

.header-title-overlay {
	position: absolute;
	left: 50%;
	bottom: 24rpx;
	transform: translateX(-50%);
	z-index: 1;
	width: 745rpx;
	max-width: 98%;
	pointer-events: none;
}

/* 按钮区域：小于100%宽度并上浮一点 */
.nav-cards-container {
	width: 92%;
	margin: -44rpx auto 0;
	/* 上浮一点 */
	position: relative;
	z-index: 2;
	/* 置于顶图之上 */
}

.nav-card {
	background-color: #ffffff;
	border-radius: 20rpx;
	padding: 20rpx;
	margin-bottom: 24rpx;
	display: flex;
	justify-content: center;
	align-items: center;
	box-shadow: 0 8rpx 20rpx rgba(0, 0, 0, 0.06);
}

.card-image {
	width: 100%;
	height: 120rpx;
}

.card-join {
	height: 120rpx;
}

.card-appointment {
	height: 120rpx;
}

.card-recommend {
	height: 120rpx;
}

.card-myshop {
	height: 120rpx;
}

.nav-card.disabled {
	background-color: #f5f5f5 !important;
	opacity: 0.6;
	pointer-events: none;
}

.nav-card.disabled .nav-title,
.nav-card.disabled .nav-subtitle {
	color: #999 !important;
}

.nav-card.disabled .nav-arrow {
	color: #ccc !important;
}

/* 退出按钮样式 */
.logout-btn {
	position: fixed;
	bottom: 60rpx;
	right: 60rpx;
	width: 80rpx;
	height: 80rpx;
	background-color: #5dade2;
	border-radius: 50%;
	display: flex;
	justify-content: center;
	align-items: center;
	z-index: 999;
	box-shadow: 0 4rpx 12rpx rgba(93, 173, 226, 0.3);
}

.logout-text {
	color: #ffffff;
	font-size: 24rpx;
	font-weight: 500;
}

/* 覆盖 button 默认样式，使外观保持和原来一致 */
.nav-card-btn {
	background: transparent;
	border: none;
	padding: 0;
	margin: 0;
	line-height: 1;
	display: flex;
	justify-content: center;
	align-items: center;
}
</style>