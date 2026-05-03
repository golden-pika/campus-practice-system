<template>
  <div class="enterprise-container">
    <div class="header">
      <h2>企业端 - 项目管理</h2>
      <div class="header-right">
        <el-tag type="info" size="large" style="margin-right: 10px; cursor: pointer;" @click="viewEnterpriseInfo">
          当前登录：企业ID <el-link type="primary" underline>{{ currentEnterpriseId }}</el-link>
        </el-tag>
        <el-button type="danger" @click="handleLogout">退出登录</el-button>
        <el-button type="primary" @click="showPublishDialog = true">发布新项目</el-button>
      </div>
    </div>
    
    <!-- 项目列表 -->
    <el-table :data="projectList" style="width: 100%" border>
      <el-table-column prop="id" label="项目ID" width="80" />
      <el-table-column prop="title" label="项目名称" />
      <el-table-column prop="enterpriseName" label="企业名称" width="120" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="250">
        <template #default="scope">
          <el-button size="small" @click="viewProject(scope.row)">查看</el-button>
          <el-button size="small" type="primary" @click="viewApplications(scope.row)">查看报名</el-button>
          <el-button size="small" type="success" @click="openProjectChat(scope.row)">项目交流</el-button>
          <el-button size="small" type="danger" @click="closeProject(scope.row.id)">关闭</el-button>
          <el-button size="small" type="danger" plain @click="deleteProject(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 分页 -->
    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="currentPage"
      :page-sizes="[10, 20, 50]"
      :page-size="pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total">
    </el-pagination>
    
    <!-- 发布项目对话框 -->
    <el-dialog v-model="showPublishDialog" title="发布新项目" width="50%">
      <el-form :model="projectForm" label-width="80px">
        <el-form-item label="项目标题">
          <el-input v-model="projectForm.title" placeholder="请输入项目标题" />
        </el-form-item>
        <el-form-item label="项目描述">
          <el-input
            v-model="projectForm.description"
            type="textarea"
            rows="4"
            placeholder="请输入项目描述"
          />
        </el-form-item>
        <el-form-item label="招募人数">
          <el-input-number v-model="projectForm.maxStudents" :min="1" :max="100" />
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker
            v-model="projectForm.startDate"
            type="date"
            placeholder="选择开始日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker
            v-model="projectForm.endDate"
            type="date"
            placeholder="选择结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="审核设置">
          <el-radio-group v-model="projectForm.needAudit">
            <el-radio :label="1">需要企业审核</el-radio>
            <el-radio :label="0">无需企业审核</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showPublishDialog = false">取消</el-button>
          <el-button type="primary" @click="publishProject">发布</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 项目详情对话框 -->
    <el-dialog v-model="showDetailDialog" title="项目详情" width="90%" height="80vh">
      <div style="height: calc(100% - 60px); overflow: auto;">
        <el-tabs v-model="activeTab">
          <!-- 项目基本信息 -->
          <el-tab-pane label="项目信息" name="project">
            <el-descriptions :column="1" border v-if="selectedProject">
              <el-descriptions-item label="项目标题">{{ selectedProject.title }}</el-descriptions-item>
              <el-descriptions-item label="项目描述">{{ selectedProject.description }}</el-descriptions-item>
              <el-descriptions-item label="招募人数">{{ selectedProject.quota }}</el-descriptions-item>
              <el-descriptions-item label="开始日期">{{ selectedProject.startDate }}</el-descriptions-item>
              <el-descriptions-item label="结束日期">{{ selectedProject.endDate }}</el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="getStatusType(selectedProject.status)">
                  {{ getStatusText(selectedProject.status) }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>
          </el-tab-pane>
          
          <!-- 学生进度信息 -->
          <el-tab-pane label="学生进度" name="progress">
            <div v-if="selectedProject">
              <el-button type="primary" @click="loadStudentProgress(selectedProject.id)" :loading="progressLoading">
                加载学生进度
              </el-button>
              
              <el-table 
                :data="studentProgressList" 
                border 
                style="width: 100%" 
                v-loading="progressLoading"
                stripe
                highlight-current-row
                :header-cell-style="{ backgroundColor: '#f8f9fa', color: '#495057', fontWeight: 'bold' }"
                :cell-style="{ padding: '12px 8px' }"
                class="rounded-lg overflow-hidden"
              >
                <el-table-column prop="studentId" label="学生ID" width="80" align="center">
                  <template #default="scope">
                    <span class="text-sm font-semibold text-blue-600">S{{ scope.row.studentId }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="studentName" label="学生姓名" width="120" align="center">
                  <template #default="scope">
                    <div class="flex items-center justify-center">
                      <el-icon class="mr-2 text-green-500"><User /></el-icon>
                      <span class="font-semibold text-gray-800">
                        {{ scope.row.studentName }}
                      </span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="progress" label="进度描述" min-width="180" show-overflow-tooltip>
                  <template #default="scope">
                    <span class="text-sm text-gray-600 line-clamp-2">
                      {{ scope.row.progress || '暂无进度描述' }}
                    </span>
                  </template>
                </el-table-column>
                <el-table-column prop="progressPercentage" label="完成度" width="120" align="center">
                  <template #default="scope">
                    <div class="w-full">
                      <el-progress 
                        :percentage="scope.row.progressPercentage" 
                        :color="scope.row.progressPercentage >= 100 ? '#67C23A' : '#409EFF'"
                        :stroke-width="10"
                      />
                      <div class="text-xs text-gray-500 mt-1">
                        {{ scope.row.progressPercentage }}%
                      </div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="lastUpdateTime" label="更新时间" width="140" align="center">
                  <template #default="scope">
                    <div class="text-sm text-gray-500">
                      {{ scope.row.lastUpdateTime }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="90" align="center">
                  <template #default="scope">
                    <el-tag 
                      :type="getProgressStatusType(scope.row.status)" 
                      effect="dark"
                      class="rounded-full px-3 py-1 text-sm font-medium"
                    >
                      {{ getProgressStatusText(scope.row.status) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="180" align="center">
                  <template #default="scope">
                    <div class="space-y-1">
                      <div class="flex gap-1">
                        <el-button 
                          type="primary" 
                          size="small" 
                          @click="viewStudentDetail(scope.row)"
                          round
                          :icon="View"
                        >
                          查看详情
                        </el-button>
                        <el-button 
                          type="warning" 
                          size="small" 
                          @click="openChatDialog(scope.row)"
                          round
                          :icon="ChatLineRound"
                        >
                          项目交流
                        </el-button>
                      </div>
                      <div class="flex gap-1">
                        <el-button 
                          type="success" 
                          size="small" 
                          @click="openCreditApplyDialog(scope.row)"
                          round
                          :icon="Coin"
                        >
                          申请学分
                        </el-button>
                        <el-button 
                          type="danger" 
                          size="small" 
                          @click="markProjectFailed(scope.row)"
                          round
                          :icon="Close"
                          :disabled="scope.row.status === 2"
                        >
                          项目失败
                        </el-button>
                      </div>
                      <div class="flex gap-1">
                        <el-button 
                          type="warning" 
                          size="small" 
                          @click="openEvaluationDialog(scope.row)"
                          round
                          :disabled="scope.row.status !== 2"
                        >
                          对学生评价
                        </el-button>
                      </div>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
              
              <div v-if="studentProgressList.length === 0 && !progressLoading" style="text-align: center; color: #999; padding: 20px;">
                暂无学生进度记录
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-dialog>
    
    <!-- 报名列表对话框 -->
    <el-dialog 
      v-model="showApplicationDialog" 
      :title="`${selectedProject?.title || '项目'} - 报名列表`" 
      width="90%" 
      height="80vh"
      close-on-click-modal 
      close-on-press-escape
      class="application-dialog"
    >
      <div style="height: calc(100% - 60px); overflow: auto;">
        <el-table 
          :data="applicationList" 
          border 
          style="width: 100%" 
          v-loading="auditLoading"
          stripe
          highlight-current-row
          :header-cell-style="{ backgroundColor: '#f8f9fa', color: '#495057', fontWeight: 'bold' }"
          :cell-style="{ padding: '12px 8px' }"
          class="rounded-lg overflow-hidden"
        >
          <el-table-column prop="id" label="报名ID" width="60" align="center">
            <template #default="scope">
              <span class="text-sm text-gray-600 font-mono">#{{ scope.row.id }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="studentId" label="学生ID" width="80" align="center">
            <template #default="scope">
              <el-link type="primary" @click="viewStudentInfo(scope.row.studentId)">
                S{{ scope.row.studentId }}
              </el-link>
            </template>
          </el-table-column>
          <el-table-column prop="projectName" label="项目名称" min-width="140">
            <template #default="scope">
              <div class="flex items-center">
                <el-icon class="mr-2 text-blue-500"><Briefcase /></el-icon>
                <span class="font-semibold text-gray-800">
                  {{ scope.row.projectName }}
                </span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="80" align="center">
            <template #default="scope">
              <el-tag 
                :type="getApplicationStatusType(scope.row.status)" 
                effect="dark"
                class="rounded-full px-3 py-1 text-sm font-medium"
              >
                {{ getApplicationStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="简历链接" width="90" align="center">
            <template #default="scope">
              <el-link
                v-if="scope.row.resumeUrl"
                :href="'http://localhost:8080' + scope.row.resumeUrl" 
                target="_blank" 
                type="primary"
                underline
              >
                <el-icon class="mr-1"><Document /></el-icon>
                查看简历
              </el-link>
              <span v-else class="text-gray-400 text-sm">暂无简历</span>
            </template>
          </el-table-column>
          <el-table-column prop="coverLetter" label="自荐信" min-width="110" show-overflow-tooltip>
            <template #default="scope">
              <span class="text-sm text-gray-600 line-clamp-2">
                {{ scope.row.coverLetter || '暂无自荐信' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="applyTime" label="报名时间" width="130" align="center">
            <template #default="scope">
              <div class="text-sm text-gray-500">
                {{ scope.row.applyTime }}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="auditReason" label="审核意见" min-width="110" show-overflow-tooltip>
            <template #default="scope">
              <span class="text-sm text-gray-600 line-clamp-2">
                {{ scope.row.auditReason || '暂无审核意见' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" align="center">
            <template #default="scope">
              <div class="grid grid-cols-4 gap-2">
                <el-button
                  type="success"
                  size="small"
                  @click="passAudit(scope.row)"
                  :disabled="scope.row.status != 0 && scope.row.status !== 'PENDING'"
                  round
                  :icon="Check"
                >
                  通过
                </el-button>
                <el-button
                  type="danger"
                  size="small"
                  @click="rejectAudit(scope.row)"
                  :disabled="scope.row.status != 0 && scope.row.status !== 'PENDING'"
                  round
                  :icon="Close"
                >
                  拒绝
                </el-button>
                <el-button
                  type="warning"
                  size="small"
                  @click="openChatDialog(scope.row)"
                  round
                  :icon="ChatLineRound"
                >
                  项目交流
                </el-button>
                <el-button
                  type="primary"
                  size="small"
                  @click="viewSubmission(scope.row)"
                  :disabled="scope.row.status != 1 && scope.row.status !== 'APPROVED'"
                  round
                  :icon="View"
                >
                  查看上传
                </el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <div v-if="applicationList.length === 0 && !auditLoading" style="text-align: center; color: #999; padding: 20px;">
        暂无报名记录
      </div>
    </el-dialog>

    <!-- 查看上传项目对话框 -->
    <el-dialog
      v-model="submissionDialogVisible"
      title="📁 学生项目上传"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form :model="submissionForm" label-width="100px" status-icon>
        <el-form-item label="学生ID">
          <el-input v-model="submissionForm.studentId" disabled />
        </el-form-item>
        
        <el-form-item label="项目名称">
          <el-input v-model="submissionForm.projectName" disabled />
        </el-form-item>
        
        <el-form-item label="项目描述">
          <el-input
            v-model="submissionForm.description"
            type="textarea"
            :rows="5"
            disabled
          />
        </el-form-item>
        
        <el-form-item label="项目链接">
          <el-link v-if="submissionForm.projectUrl" :href="submissionForm.projectUrl" target="_blank" type="primary">
            {{ submissionForm.projectUrl }}
          </el-link>
          <span v-else style="color: #999;">无</span>
        </el-form-item>
        
        <el-form-item label="上传文件">
          <el-link v-if="submissionForm.fileUrl" :href="submissionForm.fileUrl" target="_blank" type="primary">
            下载文件
          </el-link>
          <span v-else style="color: #999;">无</span>
        </el-form-item>
        
        <el-form-item label="提交时间">
          <el-input v-model="submissionForm.submitTime" disabled />
        </el-form-item>
        
        <el-form-item label="状态">
          <el-tag :type="getSubmissionStatusType(submissionForm.auditStatus)">
            {{ getSubmissionStatusText(submissionForm.auditStatus) }}
          </el-tag>
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="submissionDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 学生详情对话框 -->
    <el-dialog
      v-model="studentDetailDialogVisible"
      title="👤 学生进度详情"
      width="900px"
      :close-on-click-modal="false"
    >
      <div v-if="selectedStudent">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="学生ID">{{ selectedStudent.studentId }}</el-descriptions-item>
          <el-descriptions-item label="学生姓名">{{ selectedStudent.studentName }}</el-descriptions-item>
          <el-descriptions-item label="最新进度描述">
            <el-input
              v-model="selectedStudent.progress"
              type="textarea"
              :rows="4"
              disabled
            />
          </el-descriptions-item>
          <el-descriptions-item label="最新完成度">
            <el-progress :percentage="selectedStudent.progressPercentage" />
          </el-descriptions-item>
          <el-descriptions-item label="最新更新时间">{{ selectedStudent.lastUpdateTime }}</el-descriptions-item>
          <el-descriptions-item label="最新状态">
            <el-tag :type="getProgressStatusType(selectedStudent.status)">
              {{ getProgressStatusText(selectedStudent.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="项目文件" v-if="selectedStudent.submission">
            <div v-if="selectedStudent.submission.fileUrls">
              <div v-for="(fileUrl, index) in selectedStudent.submission.fileUrls.split(',')" :key="index" class="file-item">
                <el-link :href="'http://localhost:8080' + fileUrl" target="_blank" type="primary">
                  <el-icon><Document /></el-icon> 文件{{ index + 1 }}
                </el-link>
              </div>
            </div>
            <div v-else class="text-gray-400">
              未上传文件
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="项目链接" v-if="selectedStudent.submission && selectedStudent.submission.projectUrl">
            <el-link :href="selectedStudent.submission.projectUrl" target="_blank" type="primary">
              <el-icon><Link /></el-icon> {{ selectedStudent.submission.projectUrl }}
            </el-link>
          </el-descriptions-item>
          <el-descriptions-item label="提交时间" v-if="selectedStudent.submission">
            {{ selectedStudent.submission.submitTime }}
          </el-descriptions-item>
        </el-descriptions>
        
        <!-- 进度历史记录 -->
        <div class="mt-4">
          <h4 class="text-lg font-bold mb-2">📜 进度历史记录</h4>
          <el-table :data="selectedStudent.history || []" border stripe style="width: 100%">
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
          <div v-if="!selectedStudent.history || selectedStudent.history.length === 0" class="text-gray-400 text-center py-4">
            暂无历史记录
          </div>
        </div>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="studentDetailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 项目交流对话框 -->
    <el-dialog
        v-model="chatDialogVisible"
        :title="currentChatStudent ? `💬 与学生交流` : `💬 项目交流`"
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
              <span class="sender">{{ message.type === 'enterprise' ? '我' : '学生' }}</span>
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

    <!-- 学分申请对话框 -->
    <el-dialog
        v-model="creditApplyDialogVisible"
        title="💰 学分申请"
        width="500px"
        :close-on-click-modal="false"
    >
      <el-form :model="creditApplyForm" label-width="100px">
        <el-form-item label="学生ID">
          <el-input v-model="creditApplyForm.studentId" disabled />
        </el-form-item>
        <el-form-item label="项目ID">
          <el-input v-model="creditApplyForm.projectId" disabled />
        </el-form-item>
        <el-form-item label="申请学分">
          <el-input-number v-model="creditApplyForm.creditAmount" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="申请理由">
          <el-input
            v-model="creditApplyForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入申请理由"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="creditApplyDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitCreditApply">提交申请</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 学生信息对话框 -->
    <el-dialog
        v-model="studentInfoDialogVisible"
        title="👤 学生个人信息"
        width="800px"
        :close-on-click-modal="false"
    >
      <div v-if="studentInfo" class="student-info-container">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="学生ID" span="2">{{ studentInfo.id }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ studentInfo.name || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="学校">{{ studentInfo.school || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="年龄">{{ studentInfo.age || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="毕业年份">{{ studentInfo.graduationYear || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="信用分">
            <el-tag :type="studentInfo.creditScore >= 95 ? 'success' : (studentInfo.creditScore >= 80 ? 'warning' : 'danger')" effect="dark">
              {{ studentInfo.creditScore || 95 }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="个人优势" span="2">
            <span class="text-sm">{{ studentInfo.personalAdvantages || '未填写' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="求职期望" span="2">
            <span class="text-sm">{{ studentInfo.careerExpectation || '未填写' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="项目经历" span="2">
            <span class="text-sm">{{ studentInfo.projectExperience || '未填写' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="校园经历" span="2">
            <span class="text-sm">{{ studentInfo.campusExperience || '未填写' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="资格证书" span="2">
            <span class="text-sm">{{ studentInfo.certificates || '未填写' }}</span>
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <div v-else style="text-align: center; color: #999; padding: 20px;">
        加载学生信息中...
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button type="info" @click="openStudentEvaluationHistory">查看历史评价</el-button>
          <el-button @click="studentInfoDialogVisible = false">关闭</el-button>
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
        <div v-if="!enterpriseEditMode">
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
        
        <div v-else>
          <el-form :model="enterpriseEditForm" label-width="100px">
            <el-form-item label="企业名称">
              <el-input v-model="enterpriseEditForm.name" placeholder="请输入企业名称" />
            </el-form-item>
            <el-form-item label="上班时间">
              <el-input v-model="enterpriseEditForm.workTime" placeholder="请输入上班时间" />
            </el-form-item>
            <el-form-item label="一周工作几天">
              <el-input v-model="enterpriseEditForm.workDays" placeholder="请输入一周工作几天" />
            </el-form-item>
            <el-form-item label="公司地址">
              <el-input v-model="enterpriseEditForm.address" placeholder="请输入公司地址" />
            </el-form-item>
            <el-form-item label="公司介绍">
              <el-input v-model="enterpriseEditForm.introduction" type="textarea" rows="4" placeholder="请输入公司介绍" />
            </el-form-item>
            <el-form-item label="主营业务">
              <el-input v-model="enterpriseEditForm.businessScope" type="textarea" rows="4" placeholder="请输入主营业务" />
            </el-form-item>
            
            <div class="mt-4">
              <h4 class="text-lg font-bold mb-2">📋 工商信息</h4>
              <el-form-item label="公司全称">
                <el-input v-model="enterpriseEditForm.fullName" placeholder="请输入公司全称" />
              </el-form-item>
              <el-form-item label="法定代表人">
                <el-input v-model="enterpriseEditForm.legalRepresentative" placeholder="请输入法定代表人" />
              </el-form-item>
              <el-form-item label="注册资本">
                <el-input v-model="enterpriseEditForm.registeredCapital" placeholder="请输入注册资本" />
              </el-form-item>
              <el-form-item label="成立日期">
                <el-date-picker
                  v-model="enterpriseEditForm.establishmentDate"
                  type="date"
                  placeholder="选择成立日期"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                  style="width: 100%"
                />
              </el-form-item>
            </div>
          </el-form>
        </div>
      </div>
      <div v-else style="text-align: center; color: #999; padding: 20px;">
        加载企业信息中...
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button type="info" @click="openEnterpriseEvaluationHistory">查看历史评价</el-button>
          <el-button @click="enterpriseInfoDialogVisible = false">关闭</el-button>
          <el-button v-if="!enterpriseEditMode" type="primary" @click="enterEditMode">编辑</el-button>
          <template v-else>
            <el-button @click="cancelEdit">取消</el-button>
            <el-button type="primary" @click="saveEnterpriseInfo">保存</el-button>
          </template>
        </span>
      </template>
    </el-dialog>

    <!-- 企业对学生评价对话框 -->
    <el-dialog
        v-model="evaluationDialogVisible"
        title="⭐ 对学生评价"
        width="500px"
        :close-on-click-modal="false"
    >
      <el-form :model="evaluationForm" label-width="100px">
        <el-form-item label="学生ID">
          <el-input v-model="evaluationForm.studentId" disabled />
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
            placeholder="请输入对学生的评价..."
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

    <!-- 学生历史评价对话框 -->
    <el-dialog
        v-model="studentEvaluationHistoryVisible"
        title="⭐ 学生历史评价"
        width="1000px"
        :close-on-click-modal="false"
    >
      <div v-if="studentEvaluationHistoryRecords.length > 0">
        <el-table :data="studentEvaluationHistoryRecords" border stripe style="width: 100%">
          <el-table-column prop="evaluatorName" label="评价企业" min-width="150" />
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
          <el-button @click="studentEvaluationHistoryVisible = false">关闭</el-button>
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getEnterpriseProjectApplications, auditApplication } from '@/api/application'
import { Document, Link, Briefcase, Check, Close, View, ChatLineRound, User, Coin } from '@element-plus/icons-vue'

// 当前企业ID（从localStorage读取）
const currentEnterpriseId = ref(localStorage.getItem('enterpriseId') || '101');

// 项目列表数据
const projectList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框状态
const showPublishDialog = ref(false)
const auditLoading = ref(false)
const showApplicationDialog = ref(false)
const showDetailDialog = ref(false)
const selectedProject = ref(null)
const applicationList = ref([])
const activeTab = ref('project')

// 查看上传项目相关状态
const submissionDialogVisible = ref(false)
const submissionLoading = ref(false)
const submissionForm = ref({
  studentId: '',
  projectName: '',
  description: '',
  projectUrl: '',
  fileUrl: '',
  submitTime: '',
  auditStatus: 0
})

// 学生进度相关状态
const progressLoading = ref(false)
const studentProgressList = ref([])
const studentDetailDialogVisible = ref(false)
const selectedStudent = ref(null)

// 聊天相关状态
const chatDialogVisible = ref(false)
const chatMessages = ref([])
const newMessage = ref('')
const sending = ref(false)
const messageList = ref(null)
const currentChatStudent = ref(null)
const currentChatProject = ref(null)

// 聊天文件上传相关状态
const chatUploadLoading = ref(false)
const chatUploadFileList = ref([])

// 学分申请相关状态
const creditApplyDialogVisible = ref(false)
const creditApplyForm = ref({
  studentId: '',
  projectId: '',
  creditAmount: 1,
  reason: ''
})

// 学生信息相关状态
const studentInfoDialogVisible = ref(false)
const studentInfo = ref(null)

// 企业信息相关状态
const enterpriseInfoDialogVisible = ref(false)
const enterpriseInfo = ref(null)
const enterpriseEditMode = ref(false)
const enterpriseEditForm = ref({})

// 评价相关状态
const evaluationDialogVisible = ref(false)
const evaluationForm = ref({
  studentId: '',
  projectId: '',
  score: 5,
  content: ''
})

// 历史评价相关状态
const studentEvaluationHistoryVisible = ref(false)
const studentEvaluationHistoryRecords = ref([])

// 企业历史评价相关状态
const enterpriseEvaluationHistoryVisible = ref(false)
const enterpriseEvaluationHistoryRecords = ref([])

const currentProjectId = ref(null)
const auditPassType = ref(1)
const auditReason = ref('')
const currentAuditId = ref(null)

// 项目表单
const projectForm = ref({
  title: '',
  description: '',
  maxStudents: 10,
  startDate: '',
  endDate: '',
  needAudit: 1 // 默认需要企业审核
})

// 获取项目列表
const getProjectList = async () => {
  try {
    const response = await request.get('/project/list', {
      params: {
        enterpriseId: currentEnterpriseId.value,
        current: currentPage.value,
        size: pageSize.value
      }
    })
    if (response.code === 200) {
      projectList.value = response.data
      total.value = response.total
    }
  } catch (error) {
    console.error('获取项目列表失败:', error)
  }
}

// 发布项目
const publishProject = async () => {
  try {
    // 创建项目数据副本
    const projectData = { ...projectForm.value }
    
    // 如果设置为无需企业审核，在描述中添加标记
    if (projectData.needAudit === 0) {
      if (!projectData.description) {
        projectData.description = '[无需审核]'
      } else if (!projectData.description.includes('[无需审核]')) {
        projectData.description += ' [无需审核]'
      }
    }
    
    const response = await request.post('/project/publish', projectData, {
      params: {
        userId: currentEnterpriseId.value // 使用当前登录的企业ID
      }
    })
    if (response.code === 200) {
      ElMessage.success('项目发布成功')
      showPublishDialog.value = false
      // 重置表单
        projectForm.value = {
          title: '',
          description: '',
          maxStudents: 10,
          startDate: '',
          endDate: '',
          needAudit: 1 // 默认需要企业审核
        }
      getProjectList()
    } else {
      ElMessage.error(response.msg || '发布失败')
    }
  } catch (error) {
    console.error('发布项目失败:', error)
    ElMessage.error('发布失败')
  }
}

// 查看项目详情
const viewProject = (project) => {
  selectedProject.value = project
  showDetailDialog.value = true
}

// 查看报名列表
const viewApplications = async (project) => {
  currentProjectId.value = project.id
  selectedProject.value = project
  showApplicationDialog.value = true
  await loadApplications(project.id)
}

// 加载报名列表
const loadApplications = async (projectId) => {
  try {
    const res = await getEnterpriseProjectApplications(projectId)
    if (res && res.code === 200) {
      applicationList.value = Array.isArray(res.data) ? res.data : []
    } else {
      applicationList.value = []
    }
  } catch (error) {
    console.error('加载报名列表失败:', error)
    ElMessage.error('加载报名列表失败')
    applicationList.value = []
  }
}

// 加载学生历史评价记录
const loadStudentEvaluationHistory = async (studentId) => {
  try {
    const response = await request.get(`/api/evaluation/student/${studentId}`)
    
    if (response.code === 200) {
      studentEvaluationHistoryRecords.value = response.data || []
    } else {
      studentEvaluationHistoryRecords.value = []
      ElMessage.error(response.msg || '加载历史评价记录失败')
    }
  } catch (error) {
    console.error('加载学生历史评价记录失败:', error)
    ElMessage.error('加载历史评价记录失败：' + (error.message || '未知错误'))
    studentEvaluationHistoryRecords.value = []
  }
}

// 打开学生历史评价窗口
const openStudentEvaluationHistory = async () => {
  if (!studentInfo.value) {
    ElMessage.warning('请先加载学生信息')
    return
  }
  await loadStudentEvaluationHistory(studentInfo.value.id)
  studentEvaluationHistoryVisible.value = true
}

// 加载企业历史评价记录
const loadEnterpriseEvaluationHistory = async (enterpriseId) => {
  try {
    const response = await request.get(`/api/evaluation/enterprise/${enterpriseId}`)
    
    if (response.code === 200) {
      enterpriseEvaluationHistoryRecords.value = response.data || []
    } else {
      enterpriseEvaluationHistoryRecords.value = []
      ElMessage.error(response.msg || '加载历史评价记录失败')
    }
  } catch (error) {
    console.error('加载企业历史评价记录失败:', error)
    ElMessage.error('加载历史评价记录失败：' + (error.message || '未知错误'))
    enterpriseEvaluationHistoryRecords.value = []
  }
}

// 打开企业历史评价窗口
const openEnterpriseEvaluationHistory = async () => {
  if (!enterpriseInfo.value) {
    ElMessage.warning('请先加载企业信息')
    return
  }
  await loadEnterpriseEvaluationHistory(enterpriseInfo.value.id)
  enterpriseEvaluationHistoryVisible.value = true
}

// 关闭项目
const closeProject = async (projectId) => {
  try {
    const response = await request.put(`/project/${projectId}/close`, null, {
      params: {
        userId: 2 // 企业用户ID
      }
    })
    if (response.code === 200) {
      ElMessage.success('项目已关闭')
      getProjectList()
    } else {
      ElMessage.error(response.msg || '关闭失败')
    }
  } catch (error) {
    console.error('关闭项目失败:', error)
    ElMessage.error('关闭失败')
  }
}

// 删除项目
const deleteProject = async (project) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除项目「${project.title}」吗？此操作不可恢复！`,
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const response = await request.delete(`/project/${project.id}`, {
      params: {
        userId: 2 // 企业用户ID
      }
    })
    if (response.code === 200) {
      ElMessage.success('项目已删除')
      getProjectList()
    } else {
      ElMessage.error(response.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除项目失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 审核通过
const passAudit = async (application) => {
  await submitAudit(application.id, 1)
}

// 审核拒绝
const rejectAudit = (application) => {
  currentAuditId.value = application.id
  auditPassType.value = 0
  auditReason.value = ''
  // 这里可以使用ElMessageBox或者自定义对话框
  ElMessageBox.prompt('请输入拒绝原因', '审核拒绝', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPlaceholder: '请输入拒绝原因',
    inputValidator: (value) => {
      if (!value.trim()) {
        return '拒绝原因不能为空'
      }
    }
  }).then(({ value }) => {
    submitAudit(currentAuditId.value, 0, value)
  })
}

// 提交审核
const submitAudit = async (appId, pass, reason) => {
  auditLoading.value = true
  try {
    const response = await auditApplication({
      appId: appId,
      pass: pass,
      reason: reason
    })
    if (response.code === 200) {
      ElMessage.success(pass === 1 ? '审核通过' : '审核拒绝')
      await loadApplications(currentProjectId.value)
    } else {
      ElMessage.error(response.msg || '审核失败')
    }
  } catch (error) {
    console.error('审核失败:', error)
    ElMessage.error('审核失败')
  } finally {
    auditLoading.value = false
  }
}

// 查看上传项目
const viewSubmission = async (row) => {
  submissionLoading.value = true
  try {
    // 调用API获取上传项目信息
    const response = await request.get('/project/submission', {
      params: {
        projectId: row.projectId,
        studentId: row.studentId
      }
    })
    
    if (response.code === 200 && response.data) {
      const data = response.data
      submissionForm.value = {
        studentId: row.studentId,
        projectName: row.projectName,
        description: data.contentText || '',
        projectUrl: data.projectUrl || '',
        fileUrl: data.fileUrls ? 'http://localhost:8080' + data.fileUrls : '',
        submitTime: data.submitTime ? new Date(data.submitTime).toLocaleString() : '',
        auditStatus: data.auditStatus || 0
      }
      submissionDialogVisible.value = true
    } else {
      ElMessage.warning('该学生尚未上传项目成果')
    }
  } catch (error) {
    console.error('获取上传项目失败:', error)
    ElMessage.error('获取上传项目失败')
  } finally {
    submissionLoading.value = false
  }
}

// 加载学生进度
const loadStudentProgress = async (projectId) => {
  progressLoading.value = true
  try {
    const response = await request.get('/project/student-progress', {
      params: { projectId }
    })
    
    if (response.code === 200 && response.data) {
      studentProgressList.value = response.data
    } else {
      studentProgressList.value = []
    }
  } catch (error) {
    console.error('加载学生进度失败:', error)
    ElMessage.error('加载学生进度失败')
    studentProgressList.value = []
  } finally {
    progressLoading.value = false
  }
}

// 查看学生详情
const viewStudentDetail = (student) => {
  console.log('查看学生详情:', student)
  selectedStudent.value = student
  studentDetailDialogVisible.value = true
}

// 分页事件处理
const handleSizeChange = (val) => {
  pageSize.value = val
  getProjectList()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  getProjectList()
}

// 状态类型
const getStatusType = (status) => {
  const statusMap = {
    '0': 'info', // 草稿
    '1': 'warning', // 待审核
    '2': 'success', // 招募中
    '3': 'danger' // 已关闭
  }
  return statusMap[status] || 'info'
}

// 状态文本
const getStatusText = (status) => {
  const statusMap = {
    '0': '草稿',
    '1': '待审核',
    '2': '招募中',
    '3': '已关闭'
  }
  return statusMap[status] || '未知'
}

// 报名状态类型
const getApplicationStatusType = (status) => {
  const statusMap = {
    '0': 'warning',
    '1': 'success',
    '2': 'danger',
    '3': 'info',
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger',
    'CANCELLED': 'info'
  }
  return statusMap[status] || 'info'
}

// 报名状态文本
const getApplicationStatusText = (status) => {
  const statusMap = {
    '0': '待审核',
    '1': '已通过',
    '2': '已拒绝',
    '3': '已取消',
    'PENDING': '待审核',
    'APPROVED': '已通过',
    'REJECTED': '已拒绝',
    'CANCELLED': '已取消'
  }
  return statusMap[status] || '未知'
}

// 上传项目状态类型
const getSubmissionStatusType = (status) => {
  const statusMap = {
    '0': 'warning', // 待验收
    '1': 'success', // 通过
    '2': 'danger'   // 驳回
  }
  return statusMap[status] || 'info'
}

// 上传项目状态文本
const getSubmissionStatusText = (status) => {
  const statusMap = {
    '0': '待验收',
    '1': '通过',
    '2': '驳回'
  }
  return statusMap[status] || '未知'
}

// 进度状态类型
const getProgressStatusType = (status) => {
  const statusMap = {
    '0': 'info',    // 未开始
    '1': 'warning', // 进行中
    '2': 'success', // 已完成
    '3': 'danger'   // 暂停
  }
  return statusMap[status] || 'info'
}

// 进度状态文本
const getProgressStatusText = (status) => {
  const statusMap = {
    '0': '未开始',
    '1': '进行中',
    '2': '已完成',
    '3': '暂停'
  }
  return statusMap[status] || '未知'
}

// 打开评价对话框
const openEvaluationDialog = (student) => {
  evaluationForm.value = {
    studentId: student.studentId,
    projectId: selectedProject.value.id,
    score: 5,
    content: ''
  }
  evaluationDialogVisible.value = true
}

// 提交评价
const submitEvaluation = async () => {
  if (!evaluationForm.value.content.trim()) {
    ElMessage.error('评价内容不能为空')
    return
  }
  
  try {
    const evaluationData = {
      type: 1, // 1-企业评价学生
      score: evaluationForm.value.score,
      content: evaluationForm.value.content,
      evaluatorId: parseInt(currentEnterpriseId.value),
      evaluatedId: evaluationForm.value.studentId,
      projectId: evaluationForm.value.projectId
    }
    
    const response = await request.post('/api/evaluation/submit', evaluationData)
    
    if (response.code === 200) {
      ElMessage.success('评价提交成功')
      evaluationDialogVisible.value = false
      // 重置表单
      evaluationForm.value = {
        studentId: '',
        projectId: '',
        score: 5,
        content: ''
      }
    } else {
      ElMessage.error(response.msg || '评价提交失败')
    }
  } catch (error) {
    console.error('评价提交失败:', error)
    ElMessage.error('评价提交失败')
  }
}

// 打开聊天对话框（学生详情页使用）
const openChatDialog = async (row) => {
  currentChatStudent.value = row;
  chatUploadFileList.value = [];
  chatDialogVisible.value = true;
  await loadChatMessages(row.projectId, row.studentId);
};

// 打开项目交流对话框（首页操作栏使用）
const openProjectChat = async (project) => {
  currentChatProject.value = project;
  currentChatStudent.value = null;
  chatUploadFileList.value = [];
  chatDialogVisible.value = true;
  await loadChatMessages(project.id, null);
};

// 查看企业信息
const viewEnterpriseInfo = async () => {
  try {
    const response = await request.get(`/api/enterprise/info/${currentEnterpriseId.value}`);
    if (response && response.code === 200) {
      enterpriseInfo.value = response.data;
      enterpriseInfoDialogVisible.value = true;
      enterpriseEditMode.value = false;
    } else {
      ElMessage.error('获取企业信息失败');
    }
  } catch (error) {
    console.error('获取企业信息失败:', error);
    ElMessage.error('获取企业信息失败');
  }
};

// 进入编辑模式
const enterEditMode = () => {
  enterpriseEditForm.value = { ...enterpriseInfo.value };
  enterpriseEditMode.value = true;
};

// 取消编辑
const cancelEdit = () => {
  enterpriseEditMode.value = false;
};

// 保存企业信息
const saveEnterpriseInfo = async () => {
  try {
    const response = await request.put(`/api/enterprise/update/${currentEnterpriseId.value}`, enterpriseEditForm.value);
    if (response && response.code === 200) {
      ElMessage.success('企业信息更新成功');
      enterpriseInfo.value = { ...enterpriseEditForm.value };
      enterpriseEditMode.value = false;
    } else {
      ElMessage.error(response.msg || '更新失败');
    }
  } catch (error) {
    console.error('更新企业信息失败:', error);
    ElMessage.error('更新失败');
  }
};

// 加载聊天消息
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

// 发送消息
const sendMessage = async () => {
  if ((!newMessage.value.trim() && chatUploadFileList.value.length === 0) || (!currentChatStudent.value && !currentChatProject.value)) {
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
      projectId: currentChatStudent.value ? currentChatStudent.value.projectId : currentChatProject.value.id,
      studentId: currentChatStudent.value ? currentChatStudent.value.studentId : null,
      content: messageContent,
      senderType: 'enterprise'
    });
    
    if (response && response.code === 200) {
      // 添加到消息列表
      const message = {
        type: 'enterprise',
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

// 滚动到底部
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

// 打开学分申请对话框
const openCreditApplyDialog = (student) => {
  creditApplyForm.value = {
    studentId: student.studentId,
    projectId: student.projectId,
    creditAmount: 1,
    reason: ''
  }
  creditApplyDialogVisible.value = true
}

// 提交学分申请
const submitCreditApply = async () => {
  if (!creditApplyForm.value.reason.trim()) {
    ElMessage.error('请输入申请理由')
    return
  }
  
  try {
    const response = await request.post('/credit/apply', {
      projectId: creditApplyForm.value.projectId,
      studentId: creditApplyForm.value.studentId,
      enterpriseId: parseInt(currentEnterpriseId.value),
      creditAmount: creditApplyForm.value.creditAmount,
      reason: creditApplyForm.value.reason
    })
    
    if (response.code === 200) {
      ElMessage.success('学分申请提交成功')
      creditApplyDialogVisible.value = false
    } else {
      ElMessage.error(response.msg || '提交失败')
    }
  } catch (error) {
    console.error('提交学分申请失败:', error)
    ElMessage.error('提交失败：' + (error.message || '未知错误'))
  }
}

// 查看学生信息
const viewStudentInfo = async (studentId) => {
  try {
    const response = await request.get(`/student/${studentId}`)
    if (response.code === 200) {
      studentInfo.value = response.data
      studentInfoDialogVisible.value = true
    } else {
      ElMessage.error('获取学生信息失败')
    }
  } catch (error) {
    console.error('获取学生信息失败:', error)
    ElMessage.error('获取学生信息失败')
  }
}

// 标记项目失败，减少信用分
const markProjectFailed = async (student) => {
  try {
    await ElMessageBox.confirm(
      `确定要将学生 ${student.studentName} 的项目标记为失败并扣除1点信用分吗？`,
      '项目失败确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 调用API减少信用分（会自动记录信用分变化）
    const response = await request.put('/student/credit-score', null, {
      params: {
        studentId: student.studentId,
        scoreChange: -1
      }
    })
    
    if (response.code === 200) {
      ElMessage.success(`项目已标记为失败，学生信用分已扣除1分，当前信用分：${response.data}`)
      // 重新加载学生进度
      await loadStudentProgress(selectedProject.value.id)
    } else {
      ElMessage.error(response.msg || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('标记项目失败:', error)
      ElMessage.error('操作失败：' + (error.message || '未知错误'))
    }
  }
}

// 退出登录
const handleLogout = () => {
  localStorage.removeItem('studentId');
  localStorage.removeItem('enterpriseId');
  localStorage.removeItem('adminId');
  localStorage.removeItem('userRole');
  window.location.href = '/login';
};

// 页面加载时获取项目列表
onMounted(() => {
  getProjectList()
})
</script>

<style scoped>
.enterprise-container {
  padding: 20px;
}

h2 {
  margin-bottom: 20px;
  color: #303133;
}

.dialog-footer {
  text-align: right;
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

.message-item.enterprise {
  margin-left: auto;
}

.message-item.student {
  margin-right: auto;
}

.message-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 5px;
  font-size: 0.8rem;
}

.message-item.enterprise .sender {
  color: #409EFF;
}

.message-item.student .sender {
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

.message-item.enterprise .message-content {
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