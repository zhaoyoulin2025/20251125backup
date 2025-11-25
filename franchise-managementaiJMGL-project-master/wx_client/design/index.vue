<template>
	<view class="container">
		<!-- 页面标题 -->
		<view class="header">
			<text class="title">设计管理</text>
		</view>


		<!-- 店铺列表 -->
		<view class="store-list">
			<view v-for="(store, index) in storeList" :key="store.designId" class="store-item"
				@click="toggleExpand(store.designId)">
				<!-- 店铺基本信息 -->
				<view class="store-header">
					<view class="store-info">
						<text class="store-name">{{ store.shopName }}</text>
						<text class="customer-name">客户: {{ store.clientName || '暂无' }}</text>
					</view>
				</view>

				<view class="store-details">
					<view class="detail-item">
						<text class="detail-label">联系电话:</text>
						<text class="detail-value">{{ store.phone || '暂无' }}</text>
					</view>
					<view class="detail-item">
						<text class="detail-label">店铺地址:</text>
						<text class="detail-value">{{ store.shopAddress || '暂无' }}</text>
					</view>
				</view>

				<!-- 设计阶段详情 - 展开时显示 -->
				<view v-if="store.expanded" class="design-phases">
					<view class="phases-title">
						<text>设计阶段</text>
					</view>

					<view v-for="(phase, phaseIndex) in store.designPhases" :key="phaseIndex" class="phase-item">
						<view class="phase-header">
							<view class="phase-info">
								<text class="phase-name">{{ getDesignTypeText(phase.designType) }}</text>
								<view class="phase-status" :class="phase.status">
									<text class="status-text">{{ getStatusText(phase.status) }}</text>
								</view>
							</view>
							<button class="modify-btn" :disabled="phase.finishTime !== null"
								@click.stop="modifyPhaseStatus(phase.id, phase.designType, phase.desginId, phase.startTime, phase.planTime, phase.finishTime, phase.remark)">
								修改
							</button>
						</view>

					</view>
				</view>
			</view>
		</view>

		<!-- 空数据提示 -->
		<view v-if="storeList.length === 0 && !loading" class="empty-state">
			<text class="empty-text">暂无店铺数据</text>
		</view>

		<!-- 加载更多 -->
		<view v-if="hasMore && storeList.length > 0" class="load-more" @click="loadMore">
			<text class="load-more-text">{{ loadingMore ? '加载中...' : '加载更多' }}</text>
		</view>

		<!-- 状态修改弹窗 -->
		<view v-if="showStatusModal" class="modal-overlay" @click="closeStatusModal">
			<view class="modal-content" @click.stop>
				<view class="modal-header">
					<text class="modal-title">设置阶段时间</text>
				</view>

				<view class="modal-body">
					<!-- 开始时间（必选） -->
					<view class="form-group">
						<text class="form-label">开始时间（必选）</text>
						<picker mode="date" :value="timeForm.startTime" @change="onPickStartDate">
							<view class="date-input">{{ timeForm.startTime || '请选择开始时间' }}</view>
						</picker>
					</view>

					<!-- 预计完成时间（必选） -->
					<view class="form-group">
						<text class="form-label">预计完成时间（必选）</text>
						<picker mode="date" :value="timeForm.planTime" @change="onPickExpectedDate">
							<view class="date-input">{{ timeForm.planTime || '请选择预计完成时间' }}</view>
						</picker>
					</view>

					<!-- 实际完成时间（可选） -->
					<view class="form-group">
						<text class="form-label">实际完成时间（可选）</text>
						<picker mode="date" :value="timeForm.finishTime" @change="onPickActualDate">
							<view class="date-input">{{ timeForm.finishTime || '请选择实际完成时间' }}</view>
						</picker>
					</view>

					<!-- 延期备注（可选） -->
					<view class="form-group">
						<text class="form-label">延期备注（可选）</text>
						<textarea class="remark-input" v-model="timeForm.remark" placeholder="填写延期原因"></textarea>
					</view>
				</view>

				<view class="modal-footer">
					<button class="modal-btn cancel" @click="closeStatusModal">取消</button>
					<button class="modal-btn confirm" @click="confirmStatusChange">确认</button>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
const util = require("@/utils/util.js")
import { getUserInfo } from '@/utils/auth'

export default {
	data() {
		return {
			storeList: [],
			total: 0,
			loading: false,
			loadingMore: false,
			hasMore: true,
			pageNum: 1,
			pageSize: 10,
			showStatusModal: false,
			currentStoreId: null, // 作为 designId 使用
			currentPhase: {},
			selectedStatus: '',
			statusOptions: [
				{ label: '设计中', value: 'designing' },
				{ label: '已完成', value: 'completed' }
			],
			designNowTypeMap: {
				1: '合同签约',
				2: '店铺测量',
				3: '平面图设计',
				4: '施工图/效果图',
				5: '项目对接会议',
				6: '门店装修',
				7: '财务收款',
				8: '采购物料',
				9: '设备进场',
				10: '营建验收',
				11: '营运验收',
				12: '开业筹备',
				13: '门店试运营'
			},
			timeForm: {
				startTime: '',
				planTime: '',
				finishTime: '',
				remark: '',
				designType: '',
				desginId: null,
				id: null,
			}



		}
	},
	onLoad() {
		console.log('页面加载');
		this.fetchStoreList();
	},
	onReachBottom() {
		// 触底加载更多
		if (this.hasMore && !this.loadingMore) {
			this.loadMore();
		}
	},
	onPullDownRefresh() {
		// 下拉刷新
		this.refreshData();
	},
	methods: {
		// 统一的数据获取方法
		getStoreListData(pageNum, pageSize, isLoadMore = false, isRefresh = false) {
			return new Promise((resolve, reject) => {
				util.request('wx/api/designList', {
					pageNum: pageNum,
					pageSize: pageSize
				}, 'GET', 'application/json', false, true)
					.then(res => {
						if (res.code === 200) {

							resolve({
								list: res.rows,
								total: res.total
							});
						} else {
							reject(new Error(res.msg || '获取数据失败'));
						}
					})
					.catch(err => {
						reject(err);
					});
			});
		},

		// 获取店铺列表
		fetchStoreList(isRefresh = false) {
			if (this.loading) return;

			this.loading = true;

			if (isRefresh) {
				this.pageNum = 1;
				this.storeList = [];
				this.hasMore = true;
			}

			this.getStoreListData(this.pageNum, this.pageSize, false, isRefresh)
				.then(result => {
					this.loading = false;

					if (isRefresh) {
						this.storeList = result.list;
					} else {
						this.storeList = [...this.storeList, ...result.list];
					}

					this.total = result.total;
					this.hasMore = this.storeList.length < result.total;

					console.log('处理后的数据:', this.storeList);

					if (isRefresh) {
						uni.stopPullDownRefresh();
					}
				})
				.catch(err => {
					this.loading = false;
					console.error('获取店铺列表失败:', err);
					uni.showToast({
						title: err.message || '网络请求失败',
						icon: 'none'
					});

					if (isRefresh) {
						uni.stopPullDownRefresh();
					}
				});
		},

		// 加载更多
		loadMore() {
			if (!this.hasMore || this.loadingMore) return;

			this.loadingMore = true;
			this.pageNum++;

			this.getStoreListData(this.pageNum, this.pageSize, true, false)
				.then(result => {
					this.loadingMore = false;

					this.storeList = [...this.storeList, ...result.list];
					this.total = result.total;
					this.hasMore = this.storeList.length < result.total;
				})
				.catch(err => {
					this.loadingMore = false;
					this.pageNum--; // 失败时回退页码
					console.error('加载更多失败:', err);
					uni.showToast({
						title: err.message || '网络请求失败',
						icon: 'none'
					});
				});
		},

		// 刷新数据
		refreshData() {
			this.fetchStoreList(true);
		},

		// 切换店铺展开/收起
		toggleExpand(designId) {
			console.log('点击展开店铺:', designId);
			// 修正：按 designId 查找
			const storeIndex = this.storeList.findIndex(s => s.designId === designId);
			if (storeIndex !== -1) {
				const store = this.storeList[storeIndex];
				store.expanded = !store.expanded;
				this.$set(this.storeList, storeIndex, store);
				// 展开时拉取阶段数据
				if (store.expanded) {
					// 若未加载过或需要刷新时再拉取
					if (!Array.isArray(store.designPhases) || store.designPhases.length === 0) {
						this.fetchDesignPhases(designId, storeIndex);
					}
					// 如需每次展开都刷新，可直接调用：
					// this.fetchDesignPhases(designId, storeIndex);
				}
			} else {
				console.log('未找到店铺');
			}
		},
		// 通过接口拉取设计阶段列表
		fetchDesignPhases(designId, storeIndex) {
			uni.showLoading({ title: '加载阶段...' });
			util.request('wx/api/designPhaseList', { "designId": designId }, 'GET', 'application/json', false, true)
				.then(res => {
					uni.hideLoading();
					// 兼容 res.data 或 res.rows 两种返回
					const phases = Array.isArray(res.data) ? res.data : (res.rows || []);
					this.$set(this.storeList[storeIndex], 'designPhases', phases);
				})
				.catch(err => {
					uni.hideLoading();
					uni.showToast({ title: '阶段加载失败', icon: 'none' });
					this.$set(this.storeList[storeIndex], 'designPhases', []);
				});
		},

		// 获取状态文本
		getStatusText(status) {
			const statusMap = {
				'finish': '已完成',
				'overFinish': '已延期',
				"unStart": "未开始",
				"start": "进行中",
			}
			return statusMap[status];
		},
		// 获取设计类型文本
		getDesignTypeText(designType) {
			return this.designNowTypeMap[designType];
		},

		// 修改阶段状态
		modifyPhaseStatus(storeId, designType, desginId,startTime,planTime,finishTime,remark) {
			this.currentStoreId = storeId; // 作为 designId 传给接口
			// 初始化时间表单
			this.timeForm.designType=designType,
			this.timeForm.desginId=desginId,
			this.timeForm.startTime=startTime,
			this.timeForm.planTime=planTime,
			this.timeForm.finishTime=finishTime,
			this.timeForm.remark=remark,
			this.showStatusModal = true;
		},
		onPickStartDate(e) {
			this.timeForm.startTime = e.detail?.value || '';
		},
		onPickExpectedDate(e) {
			this.timeForm.planTime = e.detail?.value || '';
		},
		onPickActualDate(e) {
			this.timeForm.finishTime = e.detail?.value || '';
		},
		confirmStatusChange() {
			// 校验必填
			if (!this.timeForm.startTime) {
				uni.showToast({ title: '请选择开始时间', icon: 'none' });
				return;
			}
			if (!this.timeForm.planTime) {
				uni.showToast({ title: '请选择预计完成时间', icon: 'none' });
				return;
			}
			const params = {
				id: this.currentStoreId,
				desginId: this.timeForm.desginId,
				startTime: this.timeForm.startTime,
				planTime: this.timeForm.planTime,
				finishTime: this.timeForm.finishTime,
				remark: this.timeForm.remark,
				designType: this.timeForm.designType,
			};
			uni.showLoading({ title: '提交中...' });
			// 提交接口：根据你后端实际路径替换
			util.request('wx/api/updateDesignStatus', params, 'POST', 'application/json', false, true)
				.then(res => {
					uni.hideLoading();
					if (res.code === 200) {
						uni.showToast({ title: '保存成功', icon: 'success' });
						this.closeStatusModal();
						this.refreshData();
					} else {
						uni.showToast({ title: res.msg || '保存失败', icon: 'none' });
					}
				})
				.catch(() => {
					uni.hideLoading();
					uni.showToast({ title: '网络请求失败', icon: 'none' });
				});
		},

		// 选择状态
		selectStatus(status) {
			this.selectedStatus = status;
		},

		// 关闭状态修改弹窗
		closeStatusModal() {
			this.showStatusModal = false;
			this.currentStoreId = null;
			Object.assign(this.timeForm, {
				startTime: '',
				planTime: '',
				finishTime: '',
				remark: '',
				designType: null,
				desginId: null,
				id: null,
			});
		}
	}
}
</script>

<style scoped>
.container {
	padding: 20rpx;
	background-color: #f5f5f5;
	min-height: 100vh;
}

.header {
	background: #fff;
	padding: 30rpx 20rpx;
	margin-bottom: 20rpx;
	border-radius: 10rpx;
}

.title {
	font-size: 36rpx;
	font-weight: bold;
	color: #333;
}

.stats-section {
	background: #fff;
	padding: 20rpx;
	margin-bottom: 20rpx;
	border-radius: 10rpx;
}

.stats-item {
	display: flex;
	align-items: center;
}

.stats-label {
	font-size: 28rpx;
	color: #666;
	margin-right: 10rpx;
}

.stats-value {
	font-size: 32rpx;
	font-weight: bold;
	color: #007aff;
}

.store-list {
	margin-bottom: 20rpx;
}

.store-item {
	background: #fff;
	margin-bottom: 20rpx;
	border-radius: 10rpx;
	padding: 20rpx;
	/* 移除点击样式 */
	-webkit-tap-highlight-color: transparent;
	-webkit-touch-callout: none;
	-webkit-user-select: none;
	-khtml-user-select: none;
	-moz-user-select: none;
	-ms-user-select: none;
	user-select: none;
	outline: none;
}

.store-item:active {
	background: #fff;
	transform: none;
}

.store-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 15rpx;
}

.store-info {
	flex: 1;
}

.store-name {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
	display: block;
	margin-bottom: 8rpx;
}

.customer-name {
	font-size: 26rpx;
	color: #666;
}

.store-details {
	margin-bottom: 20rpx;
}

.detail-item {
	display: flex;
	margin-bottom: 8rpx;
}

.detail-label {
	font-size: 26rpx;
	color: #666;
	width: 120rpx;
}

.detail-value {
	font-size: 26rpx;
	color: #333;
	flex: 1;
}

.design-phases {
	border-top: 1rpx solid #eee;
	padding-top: 20rpx;
}

.phases-title {
	margin-bottom: 15rpx;
}

.phases-title text {
	font-size: 28rpx;
	font-weight: bold;
	color: #333;
}

.phase-item {
	background: #f8f9fa;
	padding: 15rpx;
	margin-bottom: 10rpx;
	border-radius: 8rpx;
}

.phase-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 15rpx;
}

.phase-info {
	flex: 1;
	display: flex;
	align-items: center;
}

.phase-name {
	font-size: 28rpx;
	font-weight: bold;
	color: #333;
	margin-right: 15rpx;
}

.phase-status {
	padding: 4rpx 12rpx;
	border-radius: 12rpx;
	font-size: 22rpx;
}

/* 已完成 → 绿色 */
.phase-status.finish {
	background: #d4edda;
	color: #155724;
}

/* 进行中 → 蓝色 */
.phase-status.start {
	background: #1890ff;
	color: #fff;
}

/* 未开始 → 浅蓝 */
.phase-status.unStart {
	background: #e6f7ff;
	color: #1890ff;
}

/* 已延期 → 红色 */
.phase-status.overFinish {
	background: #fdecea;
	color: #d93025;
}

.modify-btn {
	background: #007aff;
	color: #fff;
	padding: 6rpx 16rpx;
	border-radius: 4rpx;
	font-size: 22rpx;
	border: none;
	min-width: 60rpx;
	text-align: center;
	/* 移除按钮点击样式 */
	-webkit-tap-highlight-color: transparent;
	outline: none;
}

.modify-btn:active {
	background: #0056b3;
}

.empty-state {
	background: #fff;
	padding: 80rpx 20rpx;
	text-align: center;
	border-radius: 10rpx;
}

.empty-text {
	font-size: 28rpx;
	color: #999;
}

.load-more {
	background: #fff;
	padding: 30rpx;
	text-align: center;
	border-radius: 10rpx;
	margin-bottom: 20rpx;
}

.load-more-text {
	font-size: 28rpx;
	color: #666;
}

/* 弹窗样式 */
.modal-overlay {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(0, 0, 0, 0.5);
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 1000;
}

.modal-content {
	background: #fff;
	width: 600rpx;
	border-radius: 12rpx;
	overflow: hidden;
}

.modal-header {
	padding: 30rpx 20rpx 20rpx;
	border-bottom: 1rpx solid #eee;
}

.modal-title {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
	text-align: center;
}

.modal-body {
	padding: 30rpx 20rpx;
}

.current-phase {
	font-size: 28rpx;
	color: #333;
	margin-bottom: 20rpx;
	display: block;
}

.status-options {
	display: flex;
	gap: 20rpx;
}

.status-option {
	flex: 1;
	padding: 20rpx;
	border: 2rpx solid #eee;
	border-radius: 8rpx;
	text-align: center;
	/* 移除点击样式 */
	-webkit-tap-highlight-color: transparent;
	outline: none;
}

.status-option.active {
	border-color: #007aff;
	background: #e6f7ff;
	color: #007aff;
}

.modal-footer {
	display: flex;
	border-top: 1rpx solid #eee;
	padding: 15rpx;
	gap: 15rpx;
	justify-content: center;
}

.modal-btn {
	padding: 12rpx 30rpx;
	border: none;
	font-size: 24rpx;
	border-radius: 4rpx;
	min-width: 100rpx;
	/* 移除按钮点击样式 */
	-webkit-tap-highlight-color: transparent;
	outline: none;
}

.modal-btn.cancel {
	background: #f5f5f5;
	color: #666;
}

.modal-btn.confirm {
	background: #007aff;
	color: #fff;
}

.modal-btn:active {
	opacity: 0.8;
}

.form-group {
	margin-bottom: 20rpx;
}

.form-label {
	display: block;
	font-size: 26rpx;
	color: #666;
	margin-bottom: 8rpx;
}

.date-input {
	height: 72rpx;
	line-height: 72rpx;
	background: #f5f5f5;
	border-radius: 8rpx;
	padding: 0 20rpx;
	font-size: 28rpx;
	color: #333;
}

.remark-input {
	min-height: 120rpx;
	background: #f5f5f5;
	border-radius: 8rpx;
	padding: 12rpx 20rpx;
	font-size: 28rpx;
	color: #333;
}
</style>
