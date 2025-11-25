<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="店铺ID" prop="shopId">
        <el-select
          v-model="queryParams.shopId"
          placeholder="请选择店铺ID"
          clearable
          @change="handleQuery"
        >
        <el-option
          v-for="shop in shopOptions"
          :key="shop.value"
          :label="shop.label"
          :value="shop.value"
        />
        </el-select>
      </el-form-item>
      <el-form-item label="客户姓名" prop="clientId">
        <el-select v-model="queryParams.clientId" placeholder="请选择店铺ID" clearable @change="handleQuery">
          <el-option v-for="item in clientPerson" :key="item.value" :label="item.label" :value="item.value">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="当前阶段" prop="nowType">
        <el-select
          v-model="queryParams.nowType"
          placeholder="请选择当前阶段"
          clearable
          required
        >
          <el-option
            v-for="(label, value) in nowTypeMap"
            :key="value"
            :label="label"
            :value="value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport"
                   >导出</el-button>
      </el-col>

      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
        >删除</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="designList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="主键ID" align="center" prop="id" />
      <el-table-column label="店铺名称" align="center" prop="shopName" />
      <el-table-column label="客户名称" align="center" prop="nickName" />
      <el-table-column label="当前阶段" align="center">
        <template slot-scope="scope">
          <!-- 若枚举值不存在，显示“未知阶段” -->
          {{ nowTypeMap[scope.row.nowType] || '未知阶段' }}
        </template>
      </el-table-column>
      <el-table-column label="进行时间" align="center" prop="startTimeToTodayDays" />
      <el-table-column label="当前节点时间" align="center" prop="upTimeToTodayDays" />
      <el-table-column label="开始时间" align="center" prop="startTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.startTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
        <el-table-column label="更新时间" align="center" prop="upTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.upTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
          @click="handleDetail(scope.row)"
          >查看详情</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
          >修改</el-button>
<!--          <el-button-->
<!--            size="mini"-->
<!--            type="text"-->
<!--            icon="el-icon-edit"-->
<!--            @click="handleUpdate(scope.row)"-->
<!--            v-hasPermi="['system:design:edit']"-->
<!--          >查看详情</el-button>-->
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改设计管理对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker clearable
            v-model="form.startTime"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="请选择开始时间">
          </el-date-picker>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 设计详情对话框 -->
    <el-dialog
      :title="detailTitle"
      :visible.sync="detailDialogVisible"
      width="1200px"
      min-width="1000px"
      append-to-body
    >
      <!-- 项目基本信息 -->
      <!-- 项目基本信息（标题+项目名称+关联客户） -->
      <div class="detail-header">
        <el-row :gutter="20" class="header-info">
          <el-col :span="16"> <!-- 项目名称占大部分宽度 -->
            <p>项目名称：{{ projectDetail.shopName || '无' }}</p>
          </el-col>
          <el-col :span="8" class="text-center"> <!-- 关联客户靠右对齐 -->
            <p>关联客户：{{ projectDetail.nickName || '无' }}</p>
          </el-col>
        </el-row>
      </div>

      <!-- 四个信息项区域（带背景容器，标签在上值在下） -->
      <div class="detail-info-container"> <!-- 外层容器：浅色背景+边框 -->
        <el-row :gutter="20">
          <!-- 项目开始时间 -->
          <el-col :span="6" class="info-item">
            <p class="info-label">项目开始时间</p>
            <p class="info-value">{{ parseTime(projectDetail.startTime, '{y}-{m}-{d}') || '无' }}</p>
          </el-col>
          <!-- 项目进行工期 -->
          <el-col :span="6" class="info-item">
            <p class="info-label">项目进行工期</p>
            <p class="info-value">{{ projectDetail.startTimeToTodayDays || '0' }}天</p>
          </el-col>
          <!-- 阶段停留 -->
          <el-col :span="6" class="info-item">
            <p class="info-label">阶段停留</p>
            <p class="info-value">
              {{ getStageStayText(projectDetail) }}
            </p>
          </el-col>
          <!-- 更新时间 -->
          <el-col :span="6" class="info-item">
            <p class="info-label">更新时间</p>
            <p class="info-value">{{ parseTime(projectDetail.upTime, '{y}-{m}-{d}') || '无' }}</p>
          </el-col>
        </el-row>
      </div>

      <!-- 流程详情表格 -->
      <div class="detail-process">
        <h4>流程详情</h4>
        <el-table :data="detailData" border style="width: 100%" :max-height="800">
          <el-table-column label="流程节点" align="center" width="100" >
            <template slot-scope="scope">
              {{ nowTypeMap[Number(scope.row.designType)] || '未知节点' }}
            </template>
          </el-table-column>
          <el-table-column label="当前状态" width="100">
            <template slot-scope="scope">
              <el-tag :type="getStatusType(scope.row)">{{ getStatusText(scope.row) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="开始时间"  width="120">
            <template slot-scope="scope">
              {{ parseTime(scope.row.startTime, '{y}-{m}-{d}') || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="预计完成时间"  width="120">
            <template slot-scope="scope">
              {{ parseTime(scope.row.planTime, '{y}-{m}-{d}') || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="实际完成时间"  width="120">
            <template slot-scope="scope">
              {{ parseTime(scope.row.finishTime, '{y}-{m}-{d}') || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="延期天数" width="100">
            <template slot-scope="scope">
          <span :class="{ 'text-danger': getDelayDays(scope.row) > 0 }">
            {{ getDelayDays(scope.row) || '-' }}
          </span>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="延期备注" />
          <el-table-column prop="updateName" label="最后更新人" width="80" />
          <el-table-column label="操作" align="center" width="80">
            <template slot-scope="scope">
              <el-button
                size="mini"
                type="text"
                icon="el-icon-edit"
                :disabled="!!scope.row.finishTime"
              @click="handleEditDetail(scope.row)"
              >
              编辑
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div slot="footer" class="dialog-footer">
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>

    <!-- 流程节点编辑对话框 -->
    <el-dialog :title="editTitle" :visible.sync="editDialogVisible" width="500px" append-to-body>
      <el-form ref="editForm" :model="editForm" :rules="editRules" label-width="80px">
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            clearable
            v-model="editForm.startTime"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="请选择开始时间"
          />
        </el-form-item>
        <el-form-item label="预计完成时间" prop="planTime">
          <el-date-picker
            clearable
            v-model="editForm.planTime"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="请选择预计完成时间"
          />
        </el-form-item>
        <el-form-item label="实际完成时间" prop="finishTime">
          <el-date-picker
            clearable
            v-model="editForm.finishTime"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="请选择实际完成时间"
            @change="handleFinishTimeChange"
          />
        </el-form-item>
        <el-form-item label="延期备注" prop="remark">
          <el-input
            v-model="editForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入延期备注（可选）"
          />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitEditForm">确 定</el-button>
        <el-button @click="cancelEdit">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listDesign, getDesign, delDesign, addDesign, updateDesign } from "@/api/system/design"
import { listDetail,getDetail,updateDetail,delDetail } from "@/api/system/detail"
import {listShop} from "@/api/system/shop";
import {listClient} from "@/api/system/client";

export default {
  name: "Design",
  data() {
    return {
      editDialogVisible: false, // 编辑弹窗显隐
      editTitle: "编辑流程节点",
      editForm: {}, // 编辑表单数据
// 编辑表单校验规则
      editRules: {
        startTime: [{ required: true, message: "请选择开始时间", trigger: "blur" }],
        planTime: [{ required: true, message: "请选择预计完成时间", trigger: "blur" }],
        remark: [
          {
            validator: function(rule, value, callback) {
              // 获取表单中的实际完成时间和预计完成时间
              const finishTime = this.editForm.finishTime;
              const planTime = this.editForm.planTime;

              // 1. 若实际完成时间和预计完成时间都存在
              if (finishTime && planTime) {
                // 转换为Date对象进行比较（处理"yyyy-MM-dd"格式字符串）
                const finish = new Date(finishTime);
                const plan = new Date(planTime);

                // 2. 若实际完成时间晚于预计完成时间，且remark为空 → 校验失败
                if (finish > plan && !value) {
                  return callback(new Error("实际完成时间晚于预计时间，请填写延期备注"));
                }
              }
              // 其他情况：校验通过
              callback();
            }.bind(this), // 绑定this，确保能访问到editForm
            trigger: ["blur", "change"] // 输入框失焦或表单值变化时触发校验
          }
        ]
      },

      detailDialogVisible: false, // 详情对话框显隐
      detailTitle: "设计详情",
      projectDetail: {}, // 项目基本信息
      detailData: [], // 流程节点列表
      nowTypeMap: {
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
      commonqueryParams: {
        pageNum: 1,
        pageSize: 1000
      },
      shopOptions: [],
      clientPerson:[],
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 设计管理表格数据
      designList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        shopId: null,
        clientId: null,
        upTime: null,
        nowType:null

      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
      }
    }
  },
  created() {
    this.getShopList(); // 先获取店铺列表
    this.getList();

    this.getClientPerson();
  },
  methods: {
    handleFinishTimeChange() {
      this.$refs.editForm.validateField("remark"); // 触发remark字段的校验
    },
    getStageStayText(projectDetail) {
      // 1. 获取当前阶段枚举名称
      const stageName = this.nowTypeMap[projectDetail.nowType] || '未知阶段';
      // 2. 处理停留天数（null/undefined 显示'无'，其他值直接显示，包括0）
      const stayDays = projectDetail.upTimeToTodayDays === null || projectDetail.upTimeToTodayDays === undefined
        ? '无'
        : projectDetail.upTimeToTodayDays;
      // 3. 拼接结果
      return `${stageName}：${stayDays}`;
    },

    /** 编辑流程节点详情 - 打开弹窗并回显数据 */
    handleEditDetail(row) {
      // 深拷贝当前行数据，避免直接修改原数据
      this.editForm = JSON.parse(JSON.stringify(row));
      // 转换日期格式（适配date-picker组件）
      this.editForm.startTime = row.startTime ? row.startTime : "";
      this.editForm.planTime = row.planTime ? row.planTime : "";
      this.editForm.finishTime = row.finishTime ? row.finishTime : "";
      this.editDialogVisible = true;
    },

    /** 取消编辑 */
    cancelEdit() {
      this.editDialogVisible = false;
      this.resetForm("editForm"); // 重置编辑表单
    },

    /** 提交编辑表单 */
    submitEditForm() {
      this.$refs["editForm"].validate((valid) => {
        if (valid) {
          // 调用后端编辑接口提交数据
          updateDetail(this.editForm).then((response) => {
            this.$modal.msgSuccess("编辑成功");
            this.editDialogVisible = false;
            // 刷新流程详情列表，展示最新数据
            this.getDetailList(this.projectDetail.id);
          });
        }
      });
    },

    /** 单独抽取：获取流程节点列表（用于编辑后刷新） */
    getDetailList(designId) {
      listDetail(designId).then((response) => {
        this.detailData = response.data;
      });
    },

    handleDetail(row) {
      const designId = row.id;
      // 1. 获取项目基本信息（需后端接口支持）
      getDesign(designId).then(response => {
        this.projectDetail = response.data;
      });
      // 2. 获取流程节点列表（关联detail表，需后端接口支持）
      listDetail(designId).then(response => {
        this.detailData = response.data;
      });
      this.detailDialogVisible = true;
    },

    /** 判断流程节点状态类型（用于el-tag颜色） */
    /** 判断流程节点状态类型（控制el-tag颜色） */
    getStatusType(row) {
      const planTime = row.planTime ? new Date(row.planTime) : null;
      const finishTime = row.finishTime ? new Date(row.finishTime) : null;
      const startTime = row.startTime ? new Date(row.startTime) : null;

      if (finishTime && planTime) {
        return finishTime > planTime ? "danger" : "success"; // 已延期→红色，已完成→绿色
      }
      return startTime ? "primary" : "info"; // 进行中→蓝色，未开始→浅蓝（后续用CSS改成灰色）
    },

    /** 判断流程节点状态文字 */
    /** 判断流程节点状态文字（适配仅返回年月日的场景） */
    getStatusText(row) {
      // 处理日期（仅年月日字符串），转换为Date对象（容错：空值时为null）
      const planTime = row.planTime ? new Date(row.planTime) : null;
      const finishTime = row.finishTime ? new Date(row.finishTime) : null;
      const startTime = row.startTime ? new Date(row.startTime) : null;

      // 1. 若有实际完成时间（finishTime存在）
      if (finishTime && planTime) {
        // 纯年月日比较：直接用Date对象比较（因时间均为00:00:00，不会受时分秒影响）
        if (finishTime > planTime) {
          return "已延期"; // 实际完成日期晚于计划日期
        } else {
          return "已完成"; // 实际完成日期等于或早于计划日期
        }
      }

      // 2. 若无实际完成时间（未完成）
      if (startTime) {
        return "进行中"; // 有开始日期 → 已启动但未完成
      } else {
        return "未开始"; // 无开始日期 → 未启动
      }
    },

    /** 计算延期天数（工作日，简单排除周末） */
    getDelayDays(row) {
      if (!row.finishTime || !row.planTime) return "-";
      const plan = new Date(row.planTime);
      const finish = new Date(row.finishTime);
      let days = 0;
      let current = new Date(plan);
      while (current < finish) {
        current.setDate(current.getDate() + 1);
        if (current.getDay() !== 0 && current.getDay() !== 6) { // 排除周日（0）和周六（6）
          days++;
        }
      }
      return days > 0 ? days : "-";
    },


    /** 查询设计管理列表 */

    getClientPerson() {
      listClient(this.commonqueryParams).then(response => {
        this.clientPerson = []; // 清空数组
        if (response && response.rows && response.rows.length > 0) {
          response.rows.forEach((item, index) => {
            // 每次循环创建新对象！
            const newOption = {
              value: item.id, // 使用 item 的属性赋值
              label: item.name
            };
            console.log(item.userId, "item.userId");
            this.clientPerson.push(newOption); // 推送新对象
          });
        }
      });
    },



    getShopList() {
      listShop(this.commonqueryParams).then(response => {
        this.shopOptions = []; // 清空数组
        if (response && response.rows && response.rows.length > 0) {
          response.rows.forEach((item, index) => {
            // 每次循环创建新对象！
            const newOption = {
              value: item.id, // 使用 item 的属性赋值
              label: item.name
            };
            this.shopOptions.push(newOption); // 推送新对象
          });
        }
      });
    },


    getList() {
      this.loading = true
      listDesign(this.queryParams).then(response => {
        this.designList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        shopId: null,
        clientId: null,
        upTime: null
      }
      this.resetForm("form")
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm")
      this.handleQuery()
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset()
      this.open = true
      this.title = "添加设计管理"
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      getDesign(id).then(response => {
        this.form = response.data
        this.open = true
        this.title = "修改设计管理"
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateDesign(this.form).then(response => {
              this.$modal.msgSuccess("修改成功")
              this.open = false
              this.getList()
            })
          } else {
            addDesign(this.form).then(response => {
              this.$modal.msgSuccess("新增成功")
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids
      this.$modal.confirm('是否确认删除设计管理编号为"' + ids + '"的数据项？').then(function() {
        return delDesign(ids)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess("删除成功")
      }).catch(() => {})
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('system/design/export', {
        ...this.queryParams
      }, `design_${new Date().getTime()}.xlsx`)
    }
  }
}

</script>
<style scoped>
.text-danger {
  color: red;
}
::v-deep .el-tag.info {
  background-color: #c0c4cc;
  border-color: #c0c4cc;
  color: #fff;
}

/* 设计详情标题样式 */
.detail-header h3 {
  margin: 0 0 16px 0; /* 底部间距 */
  font-size: 18px;
  font-weight: bold;
}

/* 项目名称和关联客户行样式 */
.header-info {
  margin-bottom: 16px; /* 与下方信息容器间距 */
}

/* 关联客户靠右对齐 */
.text-right {
  text-align: right;
}

/* 四个信息项的外层容器（带背景和边框） */
.detail-info-container {
  background: #fff; /* 白色背景 */
  border: 1px solid #e4e7ed; /* 边框 */
  border-radius: 4px; /* 圆角 */
  padding: 16px; /* 内边距 */
}

/* 每个信息项的样式 */
.info-item {
  text-align: center; /* 文本居中（可选，根据需求调整） */
}

/* 信息项标签样式（如“项目开始时间”） */
.info-label {
  color: #606266; /* 灰色标签 */
  margin: 0 0 8px 0; /* 与值的间距 */
  font-size: 14px;
}

/* 信息项值样式（如日期） */
.info-value {
  color: #303133; /* 深色值 */
  margin: 0;
  font-size: 14px;
  font-weight: 500;
}
</style>
