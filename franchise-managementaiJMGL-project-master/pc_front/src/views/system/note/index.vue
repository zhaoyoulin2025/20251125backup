<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="商圈" prop="businessDistrictId">
        <el-select v-model="queryParams.businessDistrictId" clearable placeholder="请选择商圈">
          <el-option v-for="item in businesSq" :key="item.value" :label="item.label" :value="item.value">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="跟进人员" prop="followerId">
        <el-select v-model="queryParams.followerId" clearable placeholder="请选择跟进人员">
          <el-option v-for="item in followUpPerson" :key="item.value" :label="item.label" :value="item.value">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['system:note:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['system:note:edit']"
        >修改</el-button>
      </el-col>
      <!-- 新增：批量审核按钮 -->
      <el-col :span="1.5">
        <el-button
          type="info"
          plain
          icon="el-icon-check-circle"
          size="mini"
          :disabled="multiple"
          @click="handleBatchAudit"
          v-hasPermi="['system:note:batchAudit']"
        >批量审核</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['system:note:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['system:note:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="noteList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="笔记ID" align="center" prop="id" />
      <el-table-column label="商圈" align="center" prop="businessName" />
      <el-table-column label="跟进人员" align="center" prop="followerName" />
      <el-table-column label="状态" align="center" prop="statusss" :formatter="formatstatuess"  />
      <el-table-column label="文字描述" align="center" prop="description" />
      <el-table-column label="图片URL集合" align="center" prop="imageUrl">
        <template slot-scope="scope">
          <a href="javascript:void(0);" @click.stop="handleLinkClick(scope.row.imageUrl)">点击查看笔记照片</a>
        </template>
      </el-table-column>
      <el-table-column label="视频URL" align="center" prop="videoUrl" >
        <template slot-scope="scope">
          <a href="javascript:void(0);" @click.stop="handleVideoView(scope.row.videoUrl)" v-if="scope.row.videoUrl">
            点击查看视频
          </a>
          <span v-else>无视频</span>
        </template>
      </el-table-column>
      <el-table-column label="更新时间" align="center" prop="updatedAt" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.updatedAt, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:note:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:note:remove']"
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

    <!-- 新增：批量审核弹窗 -->
    <el-dialog :title="auditTitle" :visible.sync="auditFlag" width="500px" append-to-body>
      <el-form ref="auditForm" :model="auditForm" :rules="auditRules" label-width="80px">
        <el-form-item label="审核结果" prop="auditResult" required>
          <el-radio-group v-model="auditForm.auditResult">
            <el-radio label="1">审核通过</el-radio>
            <el-radio label="2">审核驳回</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitBatchAudit">确 定</el-button>
        <el-button @click="cancelBatchAudit">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 添加或修改商圈跟进笔记（含打卡）对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="商圈" prop="businessDistrictId">
          <el-select v-model="form.businessDistrictId" clearable placeholder="请选择">
            <el-option v-for="item in businesSq" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="跟进人员" prop="followerId">
          <el-select v-model="form.followerId" clearable placeholder="请选择">
            <el-option v-for="item in followUpPerson" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="文字描述" prop="description">
          <el-input v-model="form.description" type="textarea" placeholder="请输入内容" />
        </el-form-item>

        <el-form-item label="照片地址" prop="imageUrls">
          <el-upload class="upload-demo" action="/manage/common/upload" :on-success="handleImgUploadSuccess"
                     :show-file-list="false" list-type="picture">
            <el-button size="small" type="primary">点击上传</el-button>
            <div slot="tip" class="el-upload__tip">只能上传jpg/png文件，且不超过500kb</div>
          </el-upload>
          <div v-if="form.imageUrls && form.imageUrls.length" style="margin-top: 10px;">
            <div v-for="(url, index) in form.imageUrls" :key="index"
                 style="display: inline-block; margin-right: 10px; position: relative;">
              <img :src="url" alt="图片预览" style="max-width: 200px; max-height: 200px; display: block;">
              <el-button size="mini" icon="el-icon-delete" circle style="position: absolute; top: -10px; right: -10px;"
                         @click.stop="removeImage(index)"></el-button>
            </div>
          </div>
        </el-form-item>

        <!-- 改造：多视频上传 -->
        <el-form-item label="视频地址" prop="videoUrls">
          <el-upload class="avatar-uploader" action="/manage/common/upload"
                     :on-progress="uploadVideoProcess"
                     :on-success="handleVideoSuccess"
                     :before-upload="beforeUploadVideo"
                     :show-file-list="false">
            <el-button size="small" type="primary">点击上传视频</el-button>
            <div slot="tip" class="el-upload__tip">支持mp4/ogg/flv/avi等格式，单视频不超过50MB</div>
          </el-upload>

          <!-- 已上传视频预览与删除 -->
          <div v-if="form.videoUrls && form.videoUrls.length" style="margin-top: 10px;">
            <div v-for="(url, index) in form.videoUrls" :key="index"
                 style="display: inline-block; margin-right: 10px; position: relative; width: 200px;">
              <video :src="url" class="video-thumbnail" controls="controls" style="width: 100%; border-radius: 4px;">
                您的浏览器不支持视频播放
              </video>
              <el-button size="mini" icon="el-icon-delete" circle
                         style="position: absolute; top: -10px; right: -10px; background: #f56c6c; color: white;"
                         @click.stop="removeVideo(index)"></el-button>
            </div>
          </div>

          <!-- 上传进度条 -->
          <el-progress v-if="videoFlag == true" type="circle" :percentage="videoUploadPercent"
                       style="margin-top: 15px; display: inline-block;"></el-progress>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 改造：多视频预览弹窗 -->
    <el-dialog
      :visible.sync="dialogVisible"
      :title="imgAndVideoTitle"
      :close-on-click-modal="false"
      width="800px"
    :before-close="handleClose"
    >
    <div class="preview-wrapper">

      <div class="image-preview" v-if="imgFlag">
        <el-carousel :interval="3000" height="100%" indicator-position="outside" arrow="always">
          <el-carousel-item v-for="(url, index) in currentImageUrl" :key="index">
            <img
              :src="url"
              alt="图片预览"
              class="preview-img"
            >
          </el-carousel-item>
        </el-carousel>
      </div>

      <!-- 视频预览区域（与图片预览互斥） -->
      <div class="video-preview" v-else-if="currentVideoUrls && currentVideoUrls.length">
        <el-carousel :interval="0" height="100%" indicator-position="outside" arrow="always">
          <el-carousel-item v-for="(url, index) in currentVideoUrls" :key="index">
            <!-- 视频容器：强制居中，限制最大范围 -->
            <div class="video-container">
              <video
                :src="url"
                controls
                class="video-player"
              >
                您的浏览器不支持HTML5视频播放。
              </video>
            </div>
            <div class="video-index">视频 {{index+1}} / {{currentVideoUrls.length}}</div>
          </el-carousel-item>
        </el-carousel>
      </div>

      <!-- 无内容时显示 -->
      <div class="no-content" v-else>
        暂无预览内容
      </div>
    </div>
    </el-dialog>
<!--    <el-dialog :visible.sync="dialogVisible" :title="imgAndVideoTitle" :close-on-click-modal="false" width="800px">-->
<!--      <div class="demo-image__lazy" v-if="imgFlag">-->
<!--        <div v-if="currentImageUrl && currentImageUrl.length" style="margin-top: 20px;">-->
<!--          <el-carousel :interval="3000" height="300px" indicator-position="outside" arrow="always">-->
<!--            <el-carousel-item v-for="(url, index) in currentImageUrl" :key="index">-->
<!--              <div style="position: relative; height: 100%;">-->
<!--                <img :src="url" alt="图片预览" style="max-height: 100%; max-width: 100%; display: block; margin: 0 auto;">-->
<!--              </div>-->
<!--            </el-carousel-item>-->
<!--          </el-carousel>-->
<!--        </div>-->
<!--      </div>-->
<!--      <div v-else-if="currentVideoUrls && currentVideoUrls.length">-->
<!--        <el-carousel :interval="0" height="500px" indicator-position="outside" arrow="always">-->
<!--          <el-carousel-item v-for="(url, index) in currentVideoUrls" :key="index">-->
<!--            <div style="height: 100%; display: flex; align-items: center; justify-content: center;">-->
<!--              <video :src="url" controls class="w-full h-full max-h-[450px] object-contain">-->
<!--                您的浏览器不支持HTML5视频播放。-->
<!--              </video>-->
<!--              <div style="text-align: center; margin-top: 10px; font-size: 14px;">-->
<!--                视频 {{index+1}} / {{currentVideoUrls.length}}-->
<!--              </div>-->
<!--            </div>-->
<!--          </el-carousel-item>-->
<!--        </el-carousel>-->
<!--      </div>-->
<!--    </el-dialog>-->
  </div>
</template>

<script>
import { listNote, getNote, delNote, addNote, updateNote,batchAuditNote } from "@/api/system/note"
import { listDistrict } from '@/api/system/district'
import { listUser } from '@/api/system/client'

export default {
  name: "Note",
  data() {
    return {
      auditFlag: false,
      auditTitle: "批量审核商圈跟进笔记",
      auditForm: {
        auditResult: "",
        auditRemark: ""
      },
      auditRules: {
        auditResult: [
          { required: true, message: "请选择审核结果", trigger: "change" }
        ]
      },

      videoFlag: false,
      videoUploadPercent: "",
      dialogVisible: false,
      imgAndVideoTitle: "",
      currentImageUrl: "",
      currentVideoUrls: [], // 新增：存储多个预览视频URL
      imgFlag: false,

      followUpPerson: [],
      businesSq: [],
      loading: true,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      noteList: [],
      title: "",
      open: false,
      commonqueryParams: {
        pageNum: 1,
        pageSize: 1000
      },

      queryParams: {
        pageNum: 1,
        pageSize: 10,
        businessDistrictId: null,
        followerId: null,
        description: null,
        imageUrls: null,
        videoUrl: null,
        checkinLocation: null,
        updatedAt: null
      },
      // 改造：videoUrl 改为 videoUrls 数组
      form: {
        imageUrls: [],
        videoUrls: [] // 多视频存储数组
      },
      rules: {
        businessDistrictId: [
          { required: true, message: "关联商圈ID不能为空", trigger: "blur" }
        ],
        followerId: [
          { required: true, message: "跟进人员ID不能为空", trigger: "blur" }
        ],
        description: [
          { required: true, message: "文字描述不能为空", trigger: "blur" }
        ],
        checkinLocation: [
          { required: true, message: "打卡位置不能为空", trigger: "blur" }
        ],
        updatedAt: [
          { required: true, message: "更新时间不能为空", trigger: "blur" }
        ]
      }
    }
  },
  created() {
    this.getList();
    this.getBusinessSq();
    this.getFollwPerson();
  },
  methods: {
    handleClose() {
      this.dialogVisible = false;
      // 停止所有视频播放
      const videos = document.querySelectorAll('.video-player');
      videos.forEach(video => video.pause());
    },
    resizeVideo(event, index) {
      const video = event.target;
      const container = video.parentElement; // 视频容器

      // 1. 获取容器的最大可用尺寸（减去边距）
      const maxWidth = container.clientWidth - 40; // 容器宽度-边距
      const maxHeight = window.innerHeight * 0.6; // 最大高度为屏幕的60%（避免超出可视区）

      // 2. 获取视频原始宽高
      const videoWidth = video.videoWidth;
      const videoHeight = video.videoHeight;

      // 3. 计算缩放比例（确保视频不超过容器，且保持原始比例）
      const scaleX = maxWidth / videoWidth; // 宽度方向的缩放比例
      const scaleY = maxHeight / videoHeight; // 高度方向的缩放比例
      const scale = Math.min(scaleX, scaleY, 1); // 取最小比例（不放大视频，只缩小）

      // 4. 应用计算后的尺寸
      video.style.width = `${videoWidth * scale}px`;
      video.style.height = `${videoHeight * scale}px`;
    },
    // 新增：提交批量审核
    submitBatchAudit() {
      this.$refs.auditForm.validate((valid) => {
        if (!valid) return;
        if (this.ids.length === 0) {
          this.$modal.msgWarning("请先在表格中选择需要审核的笔记");
          return;
        }
        const batchAuditParams = {
          noteIds: this.ids,
          statusss: this.auditForm.auditResult
        };
        batchAuditNote(batchAuditParams)
          .then((response) => {
            this.$modal.msgSuccess("批量审核成功");
            this.auditFlag = false;
            this.getList();
            this.auditForm = {
              auditResult: "",
            };
          })
          .catch((error) => {
            this.$modal.msgError("批量审核失败：" + (error.msg || "网络异常，请重试"));
          });
      });
    },

    handleBatchAudit() {
      this.auditForm = {
        auditResult: "",
        auditRemark: ""
      };
      this.$refs.auditForm && this.$refs.auditForm.resetFields();
      this.auditFlag = true;
    },

    cancelBatchAudit() {
      this.auditFlag = false;
      this.auditForm = {
        auditResult: "",
        auditRemark: ""
      };
    },

    formatstatuess(row, column) {
      const statusMap = {
        "0": "审核中",
        "2": "审核驳回",
        '1': '审核通过'
      };
      return statusMap[row.statusss] || row.statusss;
    },

    // 改造：多视频预览
    handleVideoView(videoUrl) {
      this.imgFlag = false;
      this.imgAndVideoTitle = "查看视频";
      this.dialogVisible = true;
      // 将逗号分隔的字符串转为数组
      this.currentVideoUrls = videoUrl ? videoUrl.split(',') : [];
    },

    handleLinkClick(url) {
      this.dialogVisible = true;
      this.imgFlag = true;
      this.imgAndVideoTitle = "查看图片";
      this.currentImageUrl = url.split(',');
    },

    // 上传前回调
    beforeUploadVideo(file) {
      const fileSize = file.size / 1024 / 1024 < 50;
      const videoTypes = [
        "video/mp4",
        "video/ogg",
        "video/flv",
        "video/avi",
        "video/wmv",
        "video/rmvb",
        "video/mov"
      ];
      if (!videoTypes.includes(file.type)) {
        this.$message.error("请上传正确的视频格式");
        return false;
      }
      if (!fileSize) {
        this.$message.error("视频大小不能超过50MB");
        return false;
      }
      return true;
    },

    // 进度条
    uploadVideoProcess(event, file) {
      this.videoFlag = true;
      this.videoUploadPercent = file.percentage.toFixed(0) * 1;
    },

    // 改造：多视频上传成功处理
    handleVideoSuccess(res, file) {
      this.videoFlag = false;
      this.videoUploadPercent = 0;
      if (res.code == 200) {
        this.$message.success("视频上传成功！");
        this.form.videoUrls.push(res.url); // 添加到视频数组
      } else {
        this.$message.error("视频上传失败！");
      }
    },

    // 新增：删除单个视频
    removeVideo(index) {
      this.form.videoUrls.splice(index, 1);
      this.$message.success("视频已删除");
    },

    handleImgUploadSuccess(response) {
      if (response.code !== 200) {
        this.$message.error('照片上传失败');
        return;
      }
      this.form.imageUrls.push(response.url);
      this.$message.success('照片上传成功');
    },

    removeImage(index) {
      this.form.imageUrls.splice(index, 1);
    },

    getBusinessSq() {
      listDistrict(this.commonqueryParams).then(response => {
        this.businesSq = [];
        if (response && response.rows && response.rows.length > 0) {
          response.rows.forEach((item) => {
            this.businesSq.push({
              value: item.id,
              label: item.name
            });
          });
        }
      });
    },

    getFollwPerson() {
      listUser(this.queryParams).then(response => {
        this.followUpPerson = [];
        if (response && response.rows && response.rows.length > 0) {
          response.rows.forEach((item) => {
            this.followUpPerson.push({
              value: item.userId,
              label: item.nickName
            });
          });
        }
      });
    },

    /** 查询商圈跟进笔记（含打卡）列表 */
    getList() {
      this.loading = true
      listNote(this.queryParams).then(response => {
        this.noteList = response.rows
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
        businessDistrictId: null,
        followerId: null,
        description: null,
        imageUrl: null,
        videoUrl: null,
        checkinLocation: null,
        updatedAt: null,
        imageUrls: [],
        videoUrls: [] // 重置视频数组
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
      this.title = "添加商圈跟进笔记"
    },

    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      getNote(id).then(response => {
        this.form = response.data
        // 图片回显：字符串转数组
        this.form.imageUrls = response.data.imageUrl ? response.data.imageUrl.split(",") : [];
        // 改造：视频回显：字符串转数组
        this.form.videoUrls = response.data.videoUrl ? response.data.videoUrl.split(",") : [];
        this.open = true
        this.title = "修改商圈跟进笔记"
      })
    },

    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          // 改造：将视频数组转为逗号分隔的字符串（适配后端接口）
          const submitForm = {
            ...this.form,
            imageUrl: this.form.imageUrls.join(','), // 图片URL拼接
            videoUrl: this.form.videoUrls.join(',')  // 视频URL拼接
          };
          if (this.form.id != null) {
            updateNote(submitForm).then(response => {
              this.$modal.msgSuccess("修改成功")
              this.open = false
              this.getList()
            })
          } else {
            addNote(submitForm).then(response => {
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
      this.$modal.confirm('是否确认删除商圈跟进笔记（含打卡）编号为"' + ids + '"的数据项？').then(function() {
        return delNote(ids)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess("删除成功")
      }).catch(() => {})
    },

    /** 导出按钮操作 */
    handleExport() {
      this.download('system/note/export', {
        ...this.queryParams
      }, `note_${new Date().getTime()}.xlsx`)
    }
  }
}
</script>

<style scoped>
/* 表格中链接样式 */
.el-table--enable-row-transition .el-table__body td.el-table__cell a {
  color: rgb(70, 70, 243);
  text-decoration: underline;
}

/* 上传区域样式 */
/* 图片上传预览 */
.upload-demo + div {
  margin-top: 10px;
}
/* 视频缩略图（上传后预览） */
.video-thumbnail {
  border: 1px solid #e6e6e6;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
  width: 100%;
  height: auto;
  max-width: 200px;
}
.video-thumbnail:hover {
  border-color: #409eff;
  box-shadow: 0 0 8px rgba(64, 158, 255, 0.4);
}

/* 视频上传进度条 */
.el-progress--circle {
  margin-top: 15px;
}

/* 预览弹窗核心样式 */
/* 弹窗整体 */
::v-deep .el-dialog {
  width: 800px !important; /* 固定弹窗宽度 */
}
/* 弹窗内容区（去除默认内边距，避免挤压） */
::v-deep .el-dialog__body {
  padding: 10px !important;
  margin: 0;
  height: 550px; /* 固定内容区总高度 */
  overflow: hidden; /* 禁止内容区滚动 */
}

/* 预览容器（包含图片/视频预览） */
.preview-wrapper {
  width: 100%;
  height: 100%; /* 占满弹窗内容区高度 */
  display: flex;
  flex-direction: column;
}

/* 图片预览区域 */
.image-preview {
  width: 100%;
  height: 100%;
}
/* 图片轮播组件（强制高度） */
.image-preview ::v-deep .el-carousel {
  height: 100% !important;
}
/* 图片轮播项 */
.image-preview ::v-deep .el-carousel__item {
  height: 100% !important;
  display: flex;
  justify-content: center;
  align-items: center;
}
/* 预览图片样式 */
.preview-img {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}

/* 视频预览区域 */
.video-preview {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
}
/* 视频轮播组件（强制高度，关键！解决29px问题） */
.video-preview ::v-deep .el-carousel {
  height: 500px !important; /* 轮播高度=弹窗内容区高度-索引文字高度 */
}
/* 视频轮播项（占满轮播高度） */
.video-preview ::v-deep .el-carousel__item {
  height: 100% !important;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}
/* 视频容器（黑色背景，居中显示） */
.video-container {
  width: 100%;
  height: 450px; /* 视频播放区高度 */
  display: flex;
  justify-content: center;
  align-items: center;
  background: #000;
  border-radius: 4px;
  overflow: hidden;
}
/* 视频播放器（等比例缩放） */
.video-player {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain; /* 完整显示，不拉伸/裁切 */
}
/* 视频索引文字 */
.video-index {
  text-align: center;
  margin-top: 10px;
  color: #666;
  font-size: 14px;
}

/* 无内容提示 */
.no-content {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  color: #999;
  font-size: 16px;
}

/* 修复轮播指示器和箭头位置 */
::v-deep .el-carousel__indicators {
  bottom: 10px;
}
::v-deep .el-carousel__arrow {
  top: 50%;
  transform: translateY(-50%);
}
</style>
