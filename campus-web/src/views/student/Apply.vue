<template>
  <div class="apply-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>📝 校园实践报名系统</span>
          <div class="header-right">
            <el-tag type="info" size="large" style="margin-right: 10px;">
              当前登录：学生ID 
              <span style="color: #1890ff; cursor: pointer; text-decoration: underline;" @click="viewCreditRecords">
                {{ displayStudentId }}
              </span>
            </el-tag>
            <el-button type="danger" @click="handleLogout">退出登录</el-button>
            <el-button type="primary" @click="openApplyDialog" style="margin-left: 10px;">
              <el-icon style="margin-right: 5px;"><Plus /></el-icon> 新增报名
            </el-button>
          </div>
        </div>
      </template>

      <!-- 报名列表表格 -->
      <el-table 
        :data="applicationList" 
        style="width: 100%" 
        v-loading="loading" 
        border
        stripe
        highlight-current-row
        :header-cell-style="{ backgroundColor: '#f8f9fa', color: '#495057', fontWeight: 'bold' }"
        :cell-style="{ padding: '12px 8px' }"
        class="rounded-lg overflow-hidden"
      >
        <el-table-column prop="enterpriseId" label="企业ID" width="100" align="center">
          <template #default="scope">
            <el-link 
              type="primary" 
              underline
              @click="viewEnterpriseInfo(scope.row.enterpriseId)"
            >
              {{ scope.row.enterpriseId }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="projectName" label="项目名称" width="200">
          <template #default="scope">
            <div class="flex items-center">
              <el-icon class="mr-2 text-blue-500"><Briefcase /></el-icon>
              <span class="font-semibold text-gray-800">
                {{ scope.row.projectName || '未命名项目 (ID:' + scope.row.projectId + ')' }}
              </span>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="项目描述" min-width="220">
          <template #default="scope">
            <span class="text-sm text-gray-600 line-clamp-3">
              {{ scope.row.description || '暂无项目描述' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag 
              :type="getStatusType(scope.row.status)" 
              effect="dark"
              class="rounded-full px-3 py-1 text-sm font-medium"
            >
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="报名时间" width="180" align="center">
          <template #default="scope">
            <div class="text-sm text-gray-500">
              {{ scope.row.applyTime }}
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="330" align="center">
          <template #default="scope">
            <div class="space-y-1">
              <!-- 第一行：取消申请、上传项目、填写进度 -->
              <div class="flex gap-1">
                <!-- 取消按钮：仅在待审核状态下可用 -->
                <el-button
                    type="danger"
                    size="small"
                    @click="handleCancel(scope.row)"
                    :disabled="scope.row.status === 1 || scope.row.status === 2 || scope.row.status === 3 || 
                            scope.row.status === 'APPROVED' || scope.row.status === 'REJECTED' || scope.row.status === 'CANCELLED'"
                    round
                    :icon="Close"
                >
                  取消申请
                </el-button>
                <!-- 上传项目按钮：仅在已通过状态下显示 -->
                <el-button
                    type="success"
                    size="small"
                    @click="openUploadDialog(scope.row)"
                    v-if="scope.row.status === 1 || scope.row.status === 'APPROVED'"
                    round
                    :icon="Upload"
                >
                  上传项目
                </el-button>
                <!-- 填写进度按钮：仅在已通过状态下显示 -->
                <el-button
                    type="primary"
                    size="small"
                    @click="openProgressDialog(scope.row)"
                    v-if="scope.row.status === 1 || scope.row.status === 'APPROVED'"
                    round
                    :icon="EditPen"
                >
                  填写进度
                </el-button>
              </div>
              
              <!-- 第二行：查看进度、项目交流、对企业评价、删除记录 -->
              <div class="flex gap-1">
                <!-- 查看进度按钮：仅在已通过状态下显示 -->
                <el-button
                    type="info"
                    size="small"
                    @click="viewMyProgress(scope.row)"
                    v-if="scope.row.status === 1 || scope.row.status === 'APPROVED'"
                    round
                    :icon="View"
                >
                  查看进度
                </el-button>
                <!-- 项目交流按钮：在待审核和已通过状态下显示 -->
                <el-button
                    type="warning"
                    size="small"
                    @click="openChatDialog(scope.row)"
                    v-if="scope.row.status === 0 || scope.row.status === 1 || scope.row.status === 'PENDING' || scope.row.status === 'APPROVED'"
                    round
                    :icon="ChatLineRound"
                >
                  项目交流
                </el-button>
                <!-- 对企业评价按钮：项目完成或失败时可用 -->
                <el-button
                    type="primary"
                    size="small"
                    @click="openEvaluationDialog(scope.row)"
                    v-if="scope.row.status === 1 || scope.row.status === 2 || scope.row.status === 3 || scope.row.status === 'APPROVED' || scope.row.status === 'REJECTED' || scope.row.status === 'CANCELLED'"
                    round
                    :icon="Star"
                >
                  对企业评价
                </el-button>
                <!-- 删除记录按钮：所有状态都可以删除 -->
                <el-button
                    type="danger"
                    size="small"
                    @click="confirmDelete(scope.row)"
                    round
                    :icon="Delete"
                >
                  删除记录
                </el-button>
              </div>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 报名弹窗 -->
    <el-dialog
        v-model="dialogVisible"
        :title="isEditMode ? '✏️ 修改报名申请' : '📝 提交报名申请'"
        width="500px"
        :close-on-click-modal="false"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" status-icon>
        <el-form-item label="选择项目" prop="projectId">
          <el-button 
            type="primary" 
            @click="openProjectListDialog"
            style="width: 100%"
          >
            {{ selectedProject ? `${selectedProject.id} - ${selectedProject.title}` : '请选择实践项目' }}
          </el-button>
        </el-form-item>

        <el-form-item label="学生ID" prop="studentId">
          <el-input v-model="form.studentId" placeholder="请输入学号 (如: 1001)" />
          <div style="font-size: 12px; color: #999; margin-top: 5px;">
            💡 提示：测试可用 ID 1001, 1012, 1013
          </div>
        </el-form-item>

        <el-form-item label="上传简历" prop="resumeUrl">
          <el-upload
            class="upload-demo"
            drag
            action="/upload"
            :show-file-list="true"
            :on-change="handleResumeChange"
            :before-upload="beforeResumeUpload"
            :auto-upload="false"
            :on-success="handleResumeSuccess"
            :on-error="handleResumeError"
            accept=".pdf,.doc,.docx"
            :limit="1"
          >
            <el-icon class="el-icon--upload"><Upload /></el-icon>
            <div class="el-upload__text">
              拖拽文件到此处或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                请上传PDF、Word格式的简历文件
              </div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item label="自荐信" prop="coverLetter">
          <el-input
              v-model="form.coverLetter"
              type="textarea"
              :rows="4"
              placeholder="请简短介绍你的优势和专业技能..."
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm" :loading="submitting">
            {{ submitting ? '提交中...' : (isEditMode ? '确认修改' : '确认报名') }}
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 上传项目弹窗 -->
    <el-dialog
        v-model="uploadDialogVisible"
        title="📁 上传项目成果"
        width="600px"
        :close-on-click-modal="false"
    >
      <el-form :model="uploadForm" :rules="uploadRules" ref="uploadFormRef" label-width="100px" status-icon>
        <el-form-item label="项目成果" prop="projectFile">
          <el-upload
              class="upload-demo"
              action="#"
              :auto-upload="false"
              :on-change="handleFileChange"
              :file-list="uploadForm.fileList"
              accept=".zip,.rar,.pdf,.doc,.docx,.ppt,.pptx,.jpg,.jpeg,.png"
              :limit="1"
          >
            <template #trigger>
              <el-button type="primary">选择文件</el-button>
            </template>
            <template #tip>
              <div class="el-upload__tip">
                支持上传 .zip, .rar, .pdf, .doc, .docx, .ppt, .pptx, .jpg, .jpeg, .png 格式文件
              </div>
            </template>
          </el-upload>
        </el-form-item>
        
        <el-form-item label="项目描述" prop="description">
          <el-input
              v-model="uploadForm.description"
              type="textarea"
              :rows="4"
              placeholder="请简要描述您完成的项目内容..."
          />
        </el-form-item>
        
        <el-form-item label="项目链接" prop="projectUrl">
          <el-input
              v-model="uploadForm.projectUrl"
              placeholder="http://example.com/project"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="uploadDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitUpload" :loading="uploading">
            {{ uploading ? '上传中...' : '提交上传' }}
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 填写进度弹窗 -->
    <el-dialog
        v-model="progressDialogVisible"
        title="📊 填写项目进度"
        width="600px"
        :close-on-click-modal="false"
    >
      <el-form :model="progressForm" :rules="progressRules" ref="progressFormRef" label-width="100px" status-icon>
        <el-form-item label="进度描述" prop="progress">
          <el-input
              v-model="progressForm.progress"
              type="textarea"
              :rows="6"
              placeholder="请详细描述您的项目完成情况、遇到的问题以及下一步计划..."
          />
        </el-form-item>
        
        <el-form-item label="完成度" prop="progressPercentage">
          <el-slider
              v-model="progressForm.progressPercentage"
              :min="0"
              :max="100"
              :format-tooltip="val => `${val}%`"
              :marks="{ 0: '0%', 25: '25%', 50: '50%', 75: '75%', 100: '100%' }"
          />
          <div style="text-align: center; margin-top: 10px; font-weight: bold;">
            {{ progressForm.progressPercentage }}%
          </div>
        </el-form-item>
        
        <el-form-item label="项目状态" prop="status">
          <el-radio-group v-model="progressForm.status">
            <el-radio :label="0">未开始</el-radio>
            <el-radio :label="1">进行中</el-radio>
            <el-radio :label="2">已完成</el-radio>
            <el-radio :label="3">暂停</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="progressDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitProgress" :loading="submittingProgress">
            {{ submittingProgress ? '提交中...' : '提交进度' }}
          </el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 查看进度弹窗 -->
    <el-dialog
        v-model="viewProgressDialogVisible"
        title="📊 我的项目进度"
        width="900px"
        :close-on-click-modal="false"
    >
      <div v-if="myProgressData">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="项目名称">
            {{ myProgressData.projectName }}
          </el-descriptions-item>
          <el-descriptions-item label="最新进度描述">
            <el-input
              v-model="myProgressData.progress"
              type="textarea"
              :rows="4"
              disabled
            />
          </el-descriptions-item>
          <el-descriptions-item label="最新完成度">
            <el-progress :percentage="myProgressData.progressPercentage" />
          </el-descriptions-item>
          <el-descriptions-item label="最新更新时间">
            {{ myProgressData.lastUpdateTime }}
          </el-descriptions-item>
          <el-descriptions-item label="最新状态">
            <el-tag :type="getProgressStatusType(myProgressData.status)">
              {{ getProgressStatusText(myProgressData.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="项目文件" v-if="myProgressData.submission">
            <div v-if="myProgressData.submission.fileUrls">
              <div v-for="(fileUrl, index) in myProgressData.submission.fileUrls.split(',')" :key="index" class="file-item">
                <el-link :href="'http://localhost:8080' + fileUrl" target="_blank" type="primary">
                  <el-icon><Document /></el-icon> 文件{{ index + 1 }}
                </el-link>
              </div>
            </div>
            <div v-else class="text-gray-400">
              未上传文件
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="项目链接" v-if="myProgressData.submission && myProgressData.submission.projectUrl">
            <el-link :href="myProgressData.submission.projectUrl" target="_blank" type="primary">
              <el-icon><Link /></el-icon> {{ myProgressData.submission.projectUrl }}
            </el-link>
          </el-descriptions-item>
        </el-descriptions>
        
        <!-- 进度历史记录 -->
        <div class="mt-4">
          <h4 class="text-lg font-bold mb-2">📜 进度历史记录</h4>
          <el-table :data="myProgressData.history || []" border stripe style="width: 100%">
            <el-table-column prop="progressPercentage" label="完成度" width="120">
              <template #default="scope">
                <el-progress :percentage="scope.row.progressPercentage" :color="scope.row.progressPercentage >= 100 ? '#67C23A' : '#409EFF'" />
              </template>
            </el-table-column>
            <el-table-column prop="progress" label="进度描述" min-width="200">
              <template #default="scope">
                <span class="text-sm">{{ scope.row.progress }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getProgressStatusType(scope.row.status)">
                  {{ getProgressStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="提交时间" width="180">
              <template #default="scope">
                <span class="text-sm">{{ scope.row.createTime }}</span>
              </template>
            </el-table-column>
          </el-table>
          <div v-if="!myProgressData.history || myProgressData.history.length === 0" class="text-gray-400 text-center py-4">
            暂无历史记录
          </div>
        </div>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="viewProgressDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 删除确认弹窗 -->
    <el-dialog
        v-model="deleteDialogVisible"
        title="⚠️ 删除确认"
        width="400px"
        :close-on-click-modal="false"
    >
      <div class="delete-confirm-content">
        <el-alert
          title="删除操作不可撤销！"
          type="warning"
          :closable="false"
          show-icon
        />
        <div class="mt-4">
          <p>你确定要删除这条报名记录吗？</p>
          <p class="text-red-500">删除后将无法恢复，请谨慎操作！</p>
        </div>
        <div class="mt-2">
          <p><strong>项目名称：</strong>{{ deleteItem?.projectName || '未命名项目' }}</p>
          <p><strong>报名状态：</strong>{{ deleteItem ? getStatusText(deleteItem.status) : '' }}</p>
        </div>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="deleteDialogVisible = false">取消</el-button>
          <el-button type="danger" @click="deleteApplication" :loading="deleting">
            {{ deleting ? '删除中...' : '确认删除' }}
          </el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 项目交流对话框 -->
    <el-dialog
        v-model="chatDialogVisible"
        title="💬 项目交流"
        width="800px"
        :close-on-click-modal="false"
    >
      <div class="chat-container">
        <!-- 聊天消息列表 -->
        <div class="message-list" ref="messageList">
          <div 
            v-for="(message, index) in chatMessages" 
            :key="index"
            :class="['message-item', message.type]"
          >
            <div class="message-header">
              <span class="sender">{{ message.type === 'student' ? '我' : '企业' }}</span>
              <span class="time">{{ message.time }}</span>
            </div>
            <div class="message-content">
              {{ message.content }}
            </div>
          </div>
        </div>
        
        <!-- 消息输入框 -->
        <div class="message-input">
          <el-input
            v-model="newMessage"
            type="textarea"
            :rows="2"
            placeholder="输入消息..."
            @keyup.enter.exact="sendMessage"
          />
          
          <!-- 上传的图片预览 -->
          <div v-if="chatUploadFileList.length > 0" class="upload-preview">
            <div 
              v-for="(file, index) in chatUploadFileList" 
              :key="index" 
              class="preview-item"
            >
              <el-image 
                :src="URL.createObjectURL(file.raw)" 
                fit="cover"
                class="preview-image"
              />
              <el-button 
                type="danger" 
                size="small" 
                circle 
                @click="removeChatFile(index)"
              >
                <el-icon><Close /></el-icon>
              </el-button>
            </div>
          </div>
          
          <div class="input-actions">
            <el-upload
              class="upload-btn"
              action="/upload"
              :auto-upload="false"
              :on-change="handleChatFileChange"
              accept="image/*"
              :limit="5"
              :on-exceed="handleChatExceed"
            >
              <el-button type="primary" :loading="chatUploadLoading">
                <el-icon><Upload /></el-icon>
                上传图片
              </el-button>
            </el-upload>
            <el-button type="primary" @click="sendMessage" :loading="sending">
              发送
            </el-button>
          </div>
        </div>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="chatDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 项目列表对话框 -->
    <el-dialog
        v-model="projectListDialogVisible"
        title="📋 选择实践项目"
        width="900px"
        :close-on-click-modal="false"
    >
      <!-- 搜索筛选 -->
      <div class="mb-4 flex gap-2">
        <el-select v-model="searchType" placeholder="选择搜索字段" style="width: 150px">
          <el-option label="项目名称" value="title" />
          <el-option label="项目描述" value="description" />
          <el-option label="企业名称" value="enterpriseName" />
        </el-select>
        <el-input
          v-model="searchQuery"
          placeholder="请输入搜索关键词..."
          clearable
          prefix-icon="Search"
          @clear="searchResult.value = []"
        />
        <el-button type="primary" @click="searchProjects">搜索</el-button>
      </div>
      
      <el-table 
        :data="searchResult.length > 0 ? searchResult : projectList" 
        style="width: 100%" 
        v-loading="loading" 
        border
        stripe
        highlight-current-row
        @row-click="handleRowClick"
      >
        <el-table-column prop="id" label="项目ID" width="80" align="center">
          <template #default="scope">
            <span class="text-sm text-blue-600 font-semibold">#{{ scope.row.id }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="项目名称" min-width="170">
          <template #default="scope">
            <span class="font-semibold text-gray-800">{{ scope.row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="项目描述" min-width="370">
          <template #default="scope">
            <span class="text-sm text-gray-600 line-clamp-3">
              {{ scope.row.description || '暂无项目描述' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="enterpriseId" label="企业ID" width="100" align="center">
          <template #default="scope">
            <el-link 
              type="primary" 
              underline
              @click="viewEnterpriseInfo(scope.row.enterpriseId)"
            >
              {{ scope.row.enterpriseId }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="enterpriseName" label="企业名称" width="140">
          <template #default="scope">
            <span class="text-sm text-gray-700">{{ scope.row.enterpriseName || '未知企业' }}</span>
          </template>
        </el-table-column>
      </el-table>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="projectListDialogVisible = false">关闭</el-button>
          <el-button type="primary" @click="selectProject(selectedProject)">选择</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 企业信息对话框 -->
    <el-dialog
        v-model="enterpriseInfoDialogVisible"
        title="🏢 企业信息"
        width="800px"
        :close-on-click-modal="false"
    >
      <div v-if="enterpriseInfo" class="enterprise-info-container">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="企业ID" span="2">{{ enterpriseInfo.id }}</el-descriptions-item>
          <el-descriptions-item label="企业名称">{{ enterpriseInfo.name || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="信用分">{{ enterpriseInfo.creditScore || 95 }}</el-descriptions-item>
          <el-descriptions-item label="上班时间">{{ enterpriseInfo.workTime || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="一周工作几天">{{ enterpriseInfo.workDays || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="公司地址">{{ enterpriseInfo.address || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="公司介绍" span="2">
            <span class="text-sm">{{ enterpriseInfo.introduction || '未填写' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="主营业务" span="2">
            <span class="text-sm">{{ enterpriseInfo.businessScope || '未填写' }}</span>
          </el-descriptions-item>
        </el-descriptions>
        
        <div class="mt-4">
          <h4 class="text-lg font-bold mb-2">📋 工商信息</h4>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="公司全称">{{ enterpriseInfo.fullName || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="法定代表人">{{ enterpriseInfo.legalRepresentative || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="注册资本">{{ enterpriseInfo.registeredCapital || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="成立日期">{{ enterpriseInfo.establishmentDate || '未填写' }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
      <div v-else style="text-align: center; color: #999; padding: 20px;">
        加载企业信息中...
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button type="info" @click="openEnterpriseEvaluationHistory">查看历史评价</el-button>
          <el-button type="danger" @click="openReportDialog">举报</el-button>
          <el-button @click="enterpriseInfoDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 举报对话框 -->
    <el-dialog
        v-model="reportDialogVisible"
        title="⚠️ 举报企业"
        width="500px"
        :close-on-click-modal="false"
    >
      <el-form :model="reportForm" label-width="100px">
        <el-form-item label="举报理由" required>
          <el-input
            v-model="reportForm.reportReason"
            type="textarea"
            :rows="4"
            placeholder="请详细描述您的举报情况..."
          />
        </el-form-item>
        
        <el-form-item label="上传图片">
          <el-upload
            class="upload-demo"
            action="/upload"
            :auto-upload="false"
            :on-change="handleReportFileChange"
            :on-remove="handleReportFileRemove"
            :file-list="reportUploadFileList"
            accept="image/*"
            multiple
            :limit="5"
            :on-exceed="handleReportFileExceed"
          >
            <el-button type="primary" :loading="reportUploadLoading">点击上传图片</el-button>
            <template #tip>
              <div class="el-upload__tip">
                最多上传5张图片，支持jpg、png、gif等格式
              </div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="reportDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitReport">提交举报</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 企业历史评价对话框 -->
    <el-dialog
        v-model="enterpriseEvaluationHistoryVisible"
        title="⭐ 企业历史评价"
        width="1000px"
        :close-on-click-modal="false"
    >
      <div v-if="enterpriseEvaluationHistoryRecords.length > 0">
        <el-table :data="enterpriseEvaluationHistoryRecords" border stripe style="width: 100%">
          <el-table-column prop="evaluatorName" label="评价学生" min-width="150" />
          <el-table-column prop="projectName" label="项目名称" min-width="200" />
          <el-table-column prop="score" label="评分" width="100" align="center">
            <template #default="scope">
              <el-rate :model-value="scope.row.score" :max="5" disabled show-score />
            </template>
          </el-table-column>
          <el-table-column prop="content" label="评价内容" min-width="250" show-overflow-tooltip />
          <el-table-column prop="createTime" label="评价时间" width="180">
            <template #default="scope">
              <span>{{ scope.row.createTime ? scope.row.createTime.replace('T', ' ') : '' }}</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div v-else style="text-align: center; color: #999; padding: 40px;">
        暂无历史评价记录
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="enterpriseEvaluationHistoryVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 学生对企业评价对话框 -->
    <el-dialog
        v-model="evaluationDialogVisible"
        title="⭐ 对企业评价"
        width="500px"
        :close-on-click-modal="false"
    >
      <el-form :model="evaluationForm" label-width="100px">
        <el-form-item label="企业ID">
          <el-input v-model="evaluationForm.enterpriseId" disabled />
        </el-form-item>
        <el-form-item label="项目ID">
          <el-input v-model="evaluationForm.projectId" disabled />
        </el-form-item>
        <el-form-item label="评分">
          <el-rate v-model="evaluationForm.score" :max="5" show-score />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input
            v-model="evaluationForm.content"
            type="textarea"
            :rows="4"
            placeholder="请输入对企业的评价..."
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="evaluationDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitEvaluation">提交评价</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue';
import { Plus, Document, Link, Briefcase, EditPen, Close, Upload, View, ChatLineRound, Delete, Star } from '@element-plus/icons-vue'; // 确保安装了图标库，如果没有可移除图标
import { ElMessage, ElMessageBox } from 'element-plus';
// 引入 API 方法
import { applyProject, getMyApplications, cancelApplication, updateApplication, getProjectList, uploadProject } from '@/api/application';
import request from '@/utils/request';

// --- 状态定义 ---
const loading = ref(false);
const submitting = ref(false);
const dialogVisible = ref(false);
const applicationList = ref([]);
const formRef = ref(null);
const isEditMode = ref(false); // 是否为编辑模式
const currentEditId = ref(null); // 当前编辑的申请ID

// 上传项目相关状态
const uploadDialogVisible = ref(false);
const uploading = ref(false);
const uploadFormRef = ref(null);
const currentUploadAppId = ref(null); // 当前上传的申请ID

// 进度填写相关状态
const progressDialogVisible = ref(false);
const submittingProgress = ref(false);
const progressFormRef = ref(null);
const currentProgressProjectId = ref(null); // 当前进度的项目ID

// 查看进度相关状态
const viewProgressDialogVisible = ref(false);
const myProgressData = ref(null);

// 删除相关状态
const deleteDialogVisible = ref(false);
const deleteItem = ref(null);
const deleting = ref(false);

// 聊天相关状态
const chatDialogVisible = ref(false);
const chatMessages = ref([]);
const newMessage = ref('');
const sending = ref(false);
const messageList = ref(null);
const currentChatProject = ref(null);

// 聊天文件上传相关状态
const chatUploadLoading = ref(false);
const chatUploadFileList = ref([]);

// 项目列表数据
const projectList = ref([]);
const projectListDialogVisible = ref(false);
const selectedProject = ref(null);
const searchQuery = ref('');
const searchType = ref('title'); // title: 项目名称, description: 项目描述, enterpriseName: 企业名称
const searchResult = ref([]);

// 企业信息对话框相关状态
const enterpriseInfoDialogVisible = ref(false);
const enterpriseInfo = ref(null);

// 举报对话框相关状态
const reportDialogVisible = ref(false);
const reportForm = reactive({
  reportReason: '',
  images: []
});

// 举报文件上传相关状态
const reportUploadLoading = ref(false);
const reportUploadFileList = ref([]);

// 企业历史评价相关状态
const enterpriseEvaluationHistoryVisible = ref(false);
const enterpriseEvaluationHistoryRecords = ref([]);

// 评价对话框相关状态
const evaluationDialogVisible = ref(false);
const evaluationForm = reactive({
  enterpriseId: null,
  projectId: null,
  score: 5,
  content: ''
});
const currentEvaluationItem = ref(null);

// 默认学生ID（从localStorage读取）
const savedId = localStorage.getItem('studentId');
const currentStudentId = ref(savedId ? parseInt(savedId) : 1001);

// 计算当前登录的学生ID（用于显示）
const displayStudentId = computed(() => {
  return currentStudentId.value || (savedId ? parseInt(savedId) : 1001);
});

// 获取当前用户角色
const userRole = ref(localStorage.getItem('userRole') || 'student');

// 表单数据模型
const form = reactive({
  projectId: null,
  studentId: currentStudentId.value,
  resumeUrl: '',
  coverLetter: ''
});

// 文件上传相关状态
const resumeFile = ref(null);
const resumeFileList = ref([]);

// 表单验证规则
const rules = {
  projectId: [{ required: true, message: '必须选择一个项目', trigger: 'change' }],
  studentId: [
    { required: true, message: '学号不能为空', trigger: 'blur' },
    { pattern: /^\d+$/, message: '学号必须是数字', trigger: 'blur' }
  ],
  resumeUrl: [{ required: true, message: '请上传简历文件', trigger: 'change' }]
};

// 上传项目表单数据模型
const uploadForm = reactive({
  fileList: [],
  description: '',
  projectUrl: ''
});

// 上传项目验证规则
const uploadRules = {
  description: [{ required: true, message: '请输入项目描述', trigger: 'blur' }],
  projectUrl: [
    { required: false },
    { type: 'url', message: '请输入有效的URL地址', trigger: 'blur' }
  ]
};

// 进度表单数据模型
const progressForm = reactive({
  progress: '',
  progressPercentage: 0,
  status: 1 // 默认进行中
});

// 进度表单验证规则
const progressRules = {
  progress: [{ required: true, message: '请输入进度描述', trigger: 'blur' }],
  progressPercentage: [{ required: true, message: '请设置完成度', trigger: 'change' }],
  status: [{ required: true, message: '请选择项目状态', trigger: 'change' }]
};

// --- 方法定义 ---

// 1. 加载项目列表
const loadProjectList = async () => {
  try {
    const res = await getProjectList();
    // 兼容后端返回结构
    projectList.value = res.data || res || [];
  } catch (error) {
    console.error('加载项目列表失败:', error);
    ElMessage.error('加载项目列表失败：' + (error.message || '未知错误'));
    projectList.value = [];
  }
};

// 2. 加载我的申请列表
const loadList = async () => {
  loading.value = true;
  try {
    const res = await getMyApplications(currentStudentId.value);
    // 兼容后端返回结构
    applicationList.value = res.data || res || [];
  } catch (error) {
    console.error('加载列表失败:', error);
    ElMessage.error('加载报名列表失败：' + (error.message || '未知错误'));
    applicationList.value = [];
  } finally {
    loading.value = false;
  }
};

// 2. 打开新增弹窗并重置表单
const openApplyDialog = () => {
  isEditMode.value = false;
  currentEditId.value = null;
  form.projectId = null;
  selectedProject.value = null;
  form.resumeUrl = '';
  form.coverLetter = '';
  form.studentId = currentStudentId.value; // 重置为当前ID

  if (formRef.value) {
    formRef.value.clearValidate();
    formRef.value.resetFields();
  }
  dialogVisible.value = true;
};

// 3. 打开编辑弹窗
const openEditDialog = (row) => {
  isEditMode.value = true;
  currentEditId.value = row.id;
  form.projectId = row.projectId;
  form.studentId = row.studentId;
  form.resumeUrl = row.resumeUrl ? String(row.resumeUrl) : '';
  form.coverLetter = row.coverLetter || '';

  // 设置选中的项目
  const project = projectList.value.find(p => p.id === row.projectId);
  selectedProject.value = project;

  if (formRef.value) {
    formRef.value.clearValidate();
  }
  dialogVisible.value = true;
};

// 3. 提交表单 (核心修复逻辑)
const submitForm = async () => {
  if (!formRef.value) return;

  await formRef.value.validate(async (valid) => {
    if (!valid) return;

    submitting.value = true;
    try {
      // 如果有简历文件需要上传，先上传文件
      if (resumeFile.value) {
        const formData = new FormData();
        formData.append('file', resumeFile.value);
        
        // 上传简历文件
        const uploadResponse = await request.post('/upload', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        });
        
        if (uploadResponse && uploadResponse.code === 200) {
          form.resumeUrl = uploadResponse.data && uploadResponse.data.url ? String(uploadResponse.data.url) : '';
        } else {
          throw new Error('简历上传失败');
        }
      }

      // 构造提交数据，确保类型正确
      const submitData = {
        projectId: Number(form.projectId),       // 强制转 Number
        studentId: Number(form.studentId),       // 强制转 Number
        resumeUrl: form.resumeUrl ? form.resumeUrl.trim() : '',
        coverLetter: form.coverLetter ? form.coverLetter.trim() : ''
      };

      // 根据模式调用不同的 API
      let res;
      if (isEditMode.value) {
        // 编辑模式：更新申请
        res = await updateApplication({
          id: currentEditId.value,
          resumeUrl: submitData.resumeUrl,
          coverLetter: submitData.coverLetter
        });
        console.log('编辑返回结果:', res);
      } else {
        // 新增模式：提交报名
        res = await applyProject(submitData);
        console.log('报名返回结果:', res);
      }

// 🔍 关键：检查后端返回的业务状态码或消息
// 假设后端成功时返回 { code: 200, message: 'success', data: ... }
// 失败时返回 { code: 400, message: '您已报名过该项目...', data: null }

      if (res.code === 200 || res.code === undefined) {
        // ✅ 真正成功
        ElMessage.success(isEditMode.value ? '✅ 修改成功！' : '🎉 报名成功！');
        dialogVisible.value = false;
        loadList();
      } else {
        // ❌ 业务失败（即使 HTTP 是 200）
        ElMessage.error('❌ ' + (res.message || (isEditMode.value ? '修改失败' : '报名失败')));
      }

    } catch (error) {
      // ❌ 失败分支：精准捕获后端错误信息
      console.error(isEditMode.value ? '修改提交异常:' : '报名提交异常:', error);

      let errorMsg = isEditMode.value ? '修改失败，请稍后重试' : '报名失败，请稍后重试';

      // 优先提取后端返回的具体消息 (如 RuntimeException 的消息)
        if (error.response && error.response.data) {
          const data = error.response.data;
          // 兼容多种后端返回格式：{message: '...'}, {msg: '...'}, 或直接是字符串
          if (typeof data === 'string') {
            errorMsg = data;
          } else {
            errorMsg = data.message || data.msg || data.detail || '报名失败，请稍后重试';
          }
        } else if (error.message) {
          // 网络错误或请求拦截器抛出的错误
          errorMsg = error.message;
        }

      // 🔴 显示红色错误提示
      ElMessage.error('❌ ' + errorMsg);
    } finally {
      submitting.value = false;
    }
  });
};

// 4. 取消报名
const handleCancel = (row) => {
  ElMessageBox.confirm(
      `确定要取消对项目【${row.projectName || 'ID:' + row.projectId}】的报名吗？`,
      '⚠️ 警告',
      {
        confirmButtonText: '确定取消',
        cancelButtonText: '我再想想',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }
  ).then(async () => {
    try {
      // 假设 cancelApplication 需要 id 和 studentId
      await cancelApplication(row.id, row.studentId);
      ElMessage.success('已取消报名');
      loadList();
    } catch (error) {
      const msg = error.response?.data?.message || error.message || '取消失败';
      ElMessage.error('❌ ' + msg);
    }
  }).catch(() => {
    // 用户点击取消，不做操作
  });
};

// 5. 打开上传项目对话框
const openUploadDialog = (row) => {
  currentUploadAppId.value = row.id;
  // 重置上传表单
  uploadForm.fileList = [];
  uploadForm.description = '';
  uploadForm.projectUrl = '';
  if (uploadFormRef.value) {
    uploadFormRef.value.clearValidate();
  }
  uploadDialogVisible.value = true;
};

// 6. 打开进度填写对话框
const openProgressDialog = (row) => {
  currentProgressProjectId.value = row.projectId;
  // 重置进度表单
  progressForm.progress = '';
  progressForm.progressPercentage = 0;
  progressForm.status = 1;
  if (progressFormRef.value) {
    progressFormRef.value.clearValidate();
  }
  progressDialogVisible.value = true;
};

// 6. 处理文件选择
const handleFileChange = (file, fileList) => {
  uploadForm.fileList = fileList;
};

// 7. 提交上传
const submitUpload = async () => {
  if (!uploadFormRef.value) return;
  
  await uploadFormRef.value.validate(async (valid) => {
    if (!valid) return;
    
    uploading.value = true;
    try {
      // 创建 FormData 对象
      const formData = new FormData();
      formData.append('applicationId', currentUploadAppId.value);
      formData.append('description', uploadForm.description);
      if (uploadForm.projectUrl) {
        formData.append('projectUrl', uploadForm.projectUrl);
      }
      
      // 添加文件
      if (uploadForm.fileList.length > 0) {
        formData.append('projectFile', uploadForm.fileList[0].raw);
      }
      
      // 调用上传API
      const response = await uploadProject(formData);
      
      if (response && response.code === 200) {
        ElMessage.success('🎉 项目上传成功！');
        uploadDialogVisible.value = false;
        loadList();
      } else {
        throw new Error(response?.message || '上传失败');
      }
    } catch (error) {
      console.error('上传项目失败:', error);
      let errorMsg = '上传失败，请稍后重试';
      if (error.response && error.response.data) {
        const data = error.response.data;
        errorMsg = data.message || data.msg || data.detail || errorMsg;
      } else if (error.message) {
        errorMsg = error.message;
      }
      ElMessage.error('❌ ' + errorMsg);
    } finally {
      uploading.value = false;
    }
  });
};

// 简历上传处理函数
const handleResumeChange = (file, fileList) => {
  resumeFile.value = file.raw;
  resumeFileList.value = fileList;
  // 更新表单的resumeUrl字段，用于验证
  form.resumeUrl = file && file.name ? file.name : '';
};

const beforeResumeUpload = (file) => {
  const isPDF = file.type === 'application/pdf';
  const isWord = file.type === 'application/msword' || file.type === 'application/vnd.openxmlformats-officedocument.wordprocessingml.document';
  const isLt2M = file.size / 1024 / 1024< 2;

  if (!isPDF && !isWord) {
    ElMessage.error('只能上传PDF或Word格式的文件!');
    return false;
  }
  if (!isLt2M) {
    ElMessage.error('文件大小不能超过2MB!');
    return false;
  }
  return true;
};

const handleResumeSuccess = (response) =>{
  if (response && response.code === 200) {
    form.resumeUrl = response.data && response.data.url ? String(response.data.url) : '';
    ElMessage.success('简历上传成功!');
  }
};

const handleResumeError = (error) => {
  console.error('简历上传失败:', error);
  ElMessage.error('简历上传失败，请稍后重试');
};

// 8. 提交进度
const submitProgress = async () => {
  if (!progressFormRef.value) return;
  
  await progressFormRef.value.validate(async (valid) => {
    if (!valid) return;
    
    submittingProgress.value = true;
    try {
      console.log('开始提交进度，projectId:', currentProgressProjectId.value, 'studentId:', currentStudentId.value);
      // 调用进度提交API
      const response = await request.post('/project-progress', {
        projectId: currentProgressProjectId.value,
        studentId: currentStudentId.value,
        progress: progressForm.progress,
        progressPercentage: progressForm.progressPercentage,
        status: progressForm.status
      });
      
      console.log('进度提交响应:', response);
      
      if (response && response.code === 200) {
        ElMessage.success('🎉 进度提交成功！');
        progressDialogVisible.value = false;
      } else {
        throw new Error(response?.message || '提交失败');
      }
    } catch (error) {
      console.error('提交进度失败:', error);
      console.error('错误详情:', error.response?.data || error.message);
      
      let errorMsg = '提交失败，请稍后重试';
      if (error.response && error.response.data) {
        const data = error.response.data;
        errorMsg = data.message || data.msg || data.detail || errorMsg;
        console.log('后端错误信息:', errorMsg);
      } else if (error.message) {
        errorMsg = error.message;
        console.log('前端错误信息:', errorMsg);
      }
      ElMessage.error('❌ ' + errorMsg);
    } finally {
      submittingProgress.value = false;
    }
  });
};

// 9. 查看我的进度
const viewMyProgress = async (row) => {
  try {
    const response = await request.get('/project/student-progress', {
      params: {
        projectId: row.projectId
      }
    });
    
    if (response && response.code === 200) {
      // 找到当前学生的进度数据
      const studentData = response.data.find(item => item.studentId === currentStudentId.value);
      if (studentData) {
        // 添加项目名称
        studentData.projectName = row.projectName || '未命名项目';
        myProgressData.value = studentData;
        viewProgressDialogVisible.value = true;
      } else {
        ElMessage.info('暂无进度记录');
      }
    } else {
      ElMessage.error('获取进度失败');
    }
  } catch (error) {
    console.error('查看进度失败:', error);
    ElMessage.error('查看进度失败，请稍后重试');
  }
};

// 10. 退出登录
const handleLogout = () => {
  localStorage.removeItem('studentId');
  localStorage.removeItem('enterpriseId');
  localStorage.removeItem('adminId');
  localStorage.removeItem('userRole');
  window.location.href = '/login';
};

// 11. 查看学分记录
const viewCreditRecords = () => {
  window.location.href = '/student/credit-records';
};

// 12. 打开项目列表对话框
const openProjectListDialog = async () => {
  projectListDialogVisible.value = true;
  await loadProjectList(); // 每次打开对话框时重新加载项目列表
};

// 12.1 处理表格行点击事件
const handleRowClick = (row) => {
  selectedProject.value = row;
};

// 13. 搜索项目
const searchProjects = () => {
  if (!searchQuery.value.trim()) {
    searchResult.value = [];
    return;
  }
  
  const query = searchQuery.value.toLowerCase();
  searchResult.value = projectList.value.filter(item => {
    if (!item) return false;
    
    if (searchType.value === 'title') {
      return item.title && item.title.toLowerCase().includes(query);
    } else if (searchType.value === 'description') {
      return item.description && item.description.toLowerCase().includes(query);
    } else if (searchType.value === 'enterpriseName') {
      return item.enterpriseName && item.enterpriseName.toLowerCase().includes(query);
    }
    return false;
  });
};

// 13. 选择项目
const selectProject = (project) => {
  selectedProject.value = project;
  form.projectId = project.id;
  projectListDialogVisible.value = false;
};

// 14. 查看企业信息
const viewEnterpriseInfo = async (enterpriseId) => {
  try {
    const response = await request.get(`/api/enterprise/info/${enterpriseId}`);
    if (response && response.code === 200) {
      enterpriseInfo.value = response.data;
      enterpriseInfoDialogVisible.value = true;
    } else {
      ElMessage.error('获取企业信息失败');
    }
  } catch (error) {
    console.error('获取企业信息失败:', error);
    ElMessage.error('获取企业信息失败，请稍后重试');
  }
};

// 加载企业历史评价记录
const loadEnterpriseEvaluationHistory = async (enterpriseId) => {
  try {
    const response = await request.get(`/api/evaluation/enterprise/${enterpriseId}`);
    
    if (response.code === 200) {
      enterpriseEvaluationHistoryRecords.value = response.data || [];
    } else {
      enterpriseEvaluationHistoryRecords.value = [];
      ElMessage.error(response.msg || '加载历史评价记录失败');
    }
  } catch (error) {
    console.error('加载企业历史评价记录失败:', error);
    ElMessage.error('加载历史评价记录失败：' + (error.message || '未知错误'));
    enterpriseEvaluationHistoryRecords.value = [];
  }
};

// 打开企业历史评价窗口
const openEnterpriseEvaluationHistory = async () => {
  if (!enterpriseInfo.value) {
    ElMessage.warning('请先加载企业信息');
    return;
  }
  await loadEnterpriseEvaluationHistory(enterpriseInfo.value.id);
  enterpriseEvaluationHistoryVisible.value = true;
};

// 打开举报对话框
const openReportDialog = () => {
  reportDialogVisible.value = true;
};

// 处理举报文件上传变化
const handleReportFileChange = (file, fileList) => {
  reportUploadFileList.value = fileList;
};

// 处理举报文件移除
const handleReportFileRemove = (file, fileList) => {
  reportUploadFileList.value = fileList;
};

// 处理举报文件超出限制
const handleReportFileExceed = (files, fileList) => {
  ElMessage.warning(`最多只能上传5张图片，当前已上传${fileList.length}张`);
};

// 提交举报
const submitReport = async () => {
  if (!reportForm.reportReason.trim()) {
    ElMessage.warning('请填写举报理由');
    return;
  }

  try {
    // 上传图片
    reportUploadLoading.value = true;
    const imageUrls = [];
    
    if (reportUploadFileList.value.length > 0) {
      for (const file of reportUploadFileList.value) {
        const formData = new FormData();
        formData.append('file', file.raw);
        const response = await request.post('/upload', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        });
        if (response && response.code === 200) {
          imageUrls.push(response.data.url);
        }
      }
    }

    // 提交举报申请
    const reportData = {
      enterpriseId: enterpriseInfo.value.id,
      studentId: currentStudentId.value,
      reportReason: reportForm.reportReason,
      images: imageUrls.join(',')
    };

    const response = await request.post('/api/enterprise/report', reportData);
    if (response && response.code === 200) {
      ElMessage.success('举报提交成功，等待管理员审核');
      reportDialogVisible.value = false;
      // 重置表单
      reportForm.reportReason = '';
      reportForm.images = [];
      reportUploadFileList.value = [];
    } else {
      ElMessage.error(response.msg || '举报提交失败');
    }
  } catch (error) {
    console.error('提交举报失败:', error);
    ElMessage.error('提交举报失败，请稍后重试');
  } finally {
    reportUploadLoading.value = false;
  }
};

// 打开评价对话框
const openEvaluationDialog = (row) => {
  currentEvaluationItem.value = row;
  evaluationForm.enterpriseId = row.enterpriseId;
  evaluationForm.projectId = row.projectId;
  evaluationForm.score = 5;
  evaluationForm.content = '';
  evaluationDialogVisible.value = true;
};

// 提交评价
const submitEvaluation = async () => {
  if (!evaluationForm.content.trim()) {
    ElMessage.warning('请填写评价内容');
    return;
  }

  try {
    const evaluationData = {
      type: 2, // 2-学生评价企业
      score: evaluationForm.score,
      content: evaluationForm.content.trim(),
      evaluatorId: currentStudentId.value,
      evaluatedId: evaluationForm.enterpriseId,
      projectId: evaluationForm.projectId
    };

    const response = await request.post('/api/evaluation/submit', evaluationData);
    if (response && response.code === 200) {
      ElMessage.success('评价提交成功！');
      evaluationDialogVisible.value = false;
      // 重置表单
      evaluationForm.enterpriseId = null;
      evaluationForm.projectId = null;
      evaluationForm.score = 5;
      evaluationForm.content = '';
      currentEvaluationItem.value = null;
    } else {
      ElMessage.error(response.message || '评价提交失败');
    }
  } catch (error) {
    console.error('提交评价失败:', error);
    let errorMsg = '评价提交失败，请稍后重试';
    if (error.response && error.response.data) {
      const data = error.response.data;
      errorMsg = data.message || data.msg || data.detail || errorMsg;
    } else if (error.message) {
      errorMsg = error.message;
    }
    ElMessage.error('❌ ' + errorMsg);
  }
};

// 15. 确认删除记录
const confirmDelete = (row) => {
  deleteItem.value = row;
  deleteDialogVisible.value = true;
};

// 12. 删除报名记录
const deleteApplication = async () => {
  if (!deleteItem.value) return;
  
  deleting.value = true;
  try {
    const response = await request.delete('/student/application/delete', {
      params: {
        appId: deleteItem.value.id,
        studentId: currentStudentId.value
      }
    });
    
    if (response && response.code === 200) {
      ElMessage.success('删除成功！');
      deleteDialogVisible.value = false;
      loadList(); // 重新加载列表
    } else {
      throw new Error(response?.message || '删除失败');
    }
  } catch (error) {
    console.error('删除失败:', error);
    ElMessage.error('删除失败：' + (error.message || '未知错误'));
  } finally {
    deleting.value = false;
  }
};

// 13. 打开聊天对话框
const openChatDialog = async (row) => {
  currentChatProject.value = row;
  chatUploadFileList.value = [];
  chatDialogVisible.value = true;
  await loadChatMessages(row.projectId, currentStudentId.value);
};

// 14. 加载聊天消息
const loadChatMessages = async (projectId, studentId) => {
  try {
    const response = await request.get('/chat/messages', {
      params: {
        projectId: projectId,
        studentId: studentId
      }
    });
    
    if (response && response.code === 200) {
      chatMessages.value = response.data || [];
      setTimeout(() => {
        scrollToBottom();
      }, 100);
    }
  } catch (error) {
    console.error('加载聊天消息失败:', error);
    chatMessages.value = [];
  }
};

// 15. 发送消息
const sendMessage = async () => {
  if ((!newMessage.value.trim() && chatUploadFileList.value.length === 0) || !currentChatProject.value) {
    ElMessage.warning('请输入消息内容或选择图片');
    return;
  }
  
  sending.value = true;
  
  try {
    // 上传所有选择的图片
    const uploadedImages = [];
    
    for (const file of chatUploadFileList.value) {
      const formData = new FormData();
      formData.append('file', file.raw);
      
      const uploadResponse = await request.post('/upload', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      });
      
      if (uploadResponse.code === 200) {
        uploadedImages.push(uploadResponse.data);
      }
    }
    
    // 构建消息内容
    let messageContent = newMessage.value.trim();
    if (uploadedImages.length > 0) {
      messageContent += '\n' + uploadedImages.join('\n');
    }
    
    const response = await request.post('/chat/send', {
      projectId: currentChatProject.value.projectId,
      studentId: currentStudentId.value,
      content: messageContent,
      senderType: 'student'
    });
    
    if (response && response.code === 200) {
      // 添加到消息列表
      const message = {
        type: 'student',
        content: messageContent,
        time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
      };
      chatMessages.value.push(message);
      newMessage.value = '';
      chatUploadFileList.value = [];
      scrollToBottom();
    } else {
      throw new Error(response?.message || '发送失败');
    }
  } catch (error) {
    console.error('发送消息失败:', error);
    ElMessage.error('发送失败：' + (error.message || '未知错误'));
  } finally {
    sending.value = false;
  }
};

// 16. 滚动到底部
const scrollToBottom = () => {
  if (messageList.value) {
    messageList.value.scrollTop = messageList.value.scrollHeight;
  }
};

// 处理聊天文件选择
const handleChatFileChange = (file, fileList) => {
  if (file.status === 'ready') {
    chatUploadFileList.value.push(file);
  }
};

// 处理聊天文件移除
const removeChatFile = (index) => {
  chatUploadFileList.value.splice(index, 1);
};

// 处理聊天文件超出限制
const handleChatExceed = (files, fileList) => {
  ElMessage.warning(`最多只能上传5张图片，当前已选择${chatUploadFileList.value.length}张`);
};

// 辅助函数：状态映射
const getStatusText = (status) => {
  const map = {
    0: '待审核',
    1: '已通过',
    2: '已拒绝',
    3: '已取消',
    'PENDING': '待审核',
    'APPROVED': '已通过',
    'REJECTED': '已拒绝',
    'CANCELLED': '已取消'
  };
  return map[status] || '未知状态';
};

const getStatusType = (status) => {
  const map = {
    0: 'warning',
    1: 'success',
    2: 'danger',
    3: 'info',
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger',
    'CANCELLED': 'info'
  };
  return map[status] || 'info';
};

// 获取进度状态文本
const getProgressStatusText = (status) => {
  const map = {
    0: '未开始',
    1: '进行中',
    2: '已完成',
    3: '暂停'
  };
  return map[status] || '未知状态';
};

// 获取进度状态类型
const getProgressStatusType = (status) => {
  const map = {
    0: 'info',
    1: 'primary',
    2: 'success',
    3: 'warning'
  };
  return map[status] || 'info';
};

// --- 生命周期 ---
onMounted(() => {
  loadProjectList();
  loadList();
});
</script>

<style scoped>
.apply-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.box-card {
  max-width: 1200px;
  margin: 0 auto;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

/* 让表格表头背景色更柔和 */
:deep(.el-table th.el-table__cell) {
  background-color: #f5f7fa !important;
  color: #606266;
  font-weight: 600;
}

/* 聊天对话框样式 */
.chat-container {
  display: flex;
  flex-direction: column;
  height: 400px;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  margin-bottom: 10px;
}

.message-item {
  margin-bottom: 10px;
  max-width: 70%;
}

.message-item.student {
  margin-left: auto;
}

.message-item.enterprise {
  margin-right: auto;
}

.message-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 5px;
  font-size: 0.8rem;
}

.message-item.student .sender {
  color: #409EFF;
}

.message-item.enterprise .sender {
  color: #67C23A;
}

.message-time {
  color: #909399;
}

.message-content {
  padding: 8px 12px;
  border-radius: 8px;
  background-color: #f5f7fa;
  word-break: break-word;
}

.message-item.student .message-content {
  background-color: #e6f7ff;
}

.message-input {
  display: flex;
  gap: 10px;
}

.message-input .el-input {
  flex: 1;
}

.upload-preview {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 10px;
}

.preview-item {
  position: relative;
  width: 80px;
  height: 80px;
}

.preview-image {
  width: 100%;
  height: 100%;
  border-radius: 4px;
}

.preview-item .el-button {
  position: absolute;
  top: -8px;
  right: -8px;
  z-index: 10;
}

.input-actions {
  display: flex;
  gap: 10px;
  margin-top: 10px;
}

.upload-btn {
  margin-right: 10px;
}
</style>