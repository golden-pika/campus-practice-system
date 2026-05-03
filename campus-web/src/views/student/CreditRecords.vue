<template>
  <div class="credit-container">
    <div class="header">
      <h2>📚 我的学分记录</h2>
      <div class="header-right">
        <el-tag type="success" size="large">
          当前学生ID：{{ currentStudentId }}
        </el-tag>
        <el-button type="primary" @click="goBack">返回主页面</el-button>
        <el-button type="warning" @click="toggleEditMode">{{ editMode ? '取消编辑' : '编辑信息' }}</el-button>
      </div>
    </div>

    <div class="student-info">
      <el-card class="info-card">
        <template #header>
          <div class="card-header">
            <span>👤 个人信息</span>
          </div>
        </template>
        
        <div class="info-grid">
          <div class="info-item">
            <span class="label">姓名：</span>
            <el-input v-if="editMode" v-model="studentInfo.name" placeholder="请输入姓名" />
            <span v-else>{{ studentInfo.name || '未填写' }}</span>
          </div>
          
          <div class="info-item">
            <span class="label">学校：</span>
            <el-input v-if="editMode" v-model="studentInfo.school" placeholder="请输入学校" />
            <span v-else>{{ studentInfo.school || '未填写' }}</span>
          </div>
          
          <div class="info-item">
            <span class="label">年龄：</span>
            <el-input-number v-if="editMode" v-model="studentInfo.age" :min="1" :max="100" />
            <span v-else>{{ studentInfo.age || '未填写' }}</span>
          </div>
          
          <div class="info-item">
            <span class="label">毕业年份：</span>
            <el-input-number v-if="editMode" v-model="studentInfo.graduationYear" :min="2000" :max="2100" />
            <span v-else>{{ studentInfo.graduationYear || '未填写' }}</span>
          </div>
          
          <div class="info-item">
            <span class="label">信用分：</span>
            <div class="credit-score">
              <el-progress 
                :percentage="studentInfo.creditScore || 95" 
                :color="getCreditScoreColor(studentInfo.creditScore || 95)"
                :stroke-width="15"
                :format="formatCreditScore"
              />
              <span class="credit-value">{{ studentInfo.creditScore || 95 }}/100</span>
            </div>
          </div>
          
          <div class="info-item full-width">
            <span class="label">个人优势：</span>
            <el-input v-if="editMode" v-model="studentInfo.personalAdvantages" type="textarea" rows="3" placeholder="请输入个人优势" />
            <span v-else class="text-content">{{ studentInfo.personalAdvantages || '未填写' }}</span>
          </div>
          
          <div class="info-item full-width">
            <span class="label">求职期望：</span>
            <el-input v-if="editMode" v-model="studentInfo.careerExpectation" type="textarea" rows="3" placeholder="请输入求职期望" />
            <span v-else class="text-content">{{ studentInfo.careerExpectation || '未填写' }}</span>
          </div>
          
          <div class="info-item full-width">
            <span class="label">项目经历：</span>
            <el-input v-if="editMode" v-model="studentInfo.projectExperience" type="textarea" rows="4" placeholder="请输入项目经历" />
            <span v-else class="text-content">{{ studentInfo.projectExperience || '未填写' }}</span>
          </div>
          
          <div class="info-item full-width">
            <span class="label">校园经历：</span>
            <el-input v-if="editMode" v-model="studentInfo.campusExperience" type="textarea" rows="4" placeholder="请输入校园经历" />
            <span v-else class="text-content">{{ studentInfo.campusExperience || '未填写' }}</span>
          </div>
          
          <div class="info-item full-width">
            <span class="label">资格证书：</span>
            <el-input v-if="editMode" v-model="studentInfo.certificates" type="textarea" rows="4" placeholder="请输入资格证书" />
            <span v-else class="text-content">{{ studentInfo.certificates || '未填写' }}</span>
          </div>
        </div>
        
        <div v-if="editMode" class="edit-actions">
          <el-button type="primary" @click="saveStudentInfo">保存信息</el-button>
          <el-button @click="toggleEditMode">取消</el-button>
        </div>
      </el-card>
    </div>

    <div class="credit-summary">
      <el-card class="summary-card">
        <div class="summary-content">
          <div class="total-credit">
            <span class="label">总学分：</span>
            <span class="value">{{ totalCredit }}</span>
          </div>
          <div class="record-count">
            <span class="label">记录数：</span>
            <span class="value">{{ creditRecords.length }}</span>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 学分记录 -->
    <div class="credit-list">
      <el-card class="record-card">
        <template #header>
          <div class="card-header">
            <span>📚 学分记录</span>
          </div>
        </template>
        <el-table :data="creditRecords" border style="width: 100%">
          <el-table-column prop="projectId" label="项目ID" width="120" />
          <el-table-column prop="creditAmount" label="学分数量" width="100" />
          <el-table-column prop="source" label="学分来源" />
          <el-table-column prop="auditTime" label="获得时间" width="180">
            <template #default="scope">
              <span>{{ scope.row.auditTime ? scope.row.auditTime.replace('T', ' ') : '' }}</span>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <!-- 信用分记录 -->
    <div class="credit-score-list">
      <el-card class="record-card">
        <template #header>
          <div class="card-header">
            <span>📊 信用分记录</span>
            <div class="header-actions">
              <el-button type="primary" size="small" @click="openCreditScoreApplyDialog">申请恢复信用分</el-button>
              <el-button type="info" size="small" @click="openEvaluationHistory">历史评价</el-button>
            </div>
          </div>
        </template>
        <el-table :data="creditScoreRecords" border style="width: 100%">
          <el-table-column prop="scoreChange" label="分数变化" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.scoreChange > 0 ? 'success' : 'danger'">
                {{ scope.row.scoreChange > 0 ? '+' : '' }}{{ scope.row.scoreChange }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="reason" label="变化原因" show-overflow-tooltip />
          <el-table-column prop="source" label="来源" width="120" />
          <el-table-column prop="createTime" label="发生时间" width="180">
            <template #default="scope">
              <span>{{ scope.row.createTime ? scope.row.createTime.replace('T', ' ') : '' }}</span>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <!-- 信用分恢复申请对话框 -->
    <el-dialog
        v-model="creditScoreApplyDialogVisible"
        title="📊 信用分恢复申请"
        width="500px"
        :close-on-click-modal="false"
    >
      <el-form :model="creditScoreApplyForm" label-width="100px">
        <el-form-item label="申请理由" required>
          <el-input
            v-model="creditScoreApplyForm.applyReason"
            type="textarea"
            :rows="4"
            placeholder="请详细描述您的情况，说明为什么应该恢复您的信用分..."
          />
        </el-form-item>
        
        <el-form-item label="上传图片">
          <el-upload
            class="upload-demo"
            action="/upload"
            :auto-upload="false"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
            :file-list="uploadFileList"
            accept="image/*"
            multiple
            :limit="5"
            :on-exceed="handleExceed"
          >
            <el-button type="primary" :loading="uploadLoading">点击上传图片</el-button>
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
          <el-button @click="creditScoreApplyDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitCreditScoreApply">提交申请</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 历史评价窗口 -->
    <el-dialog
        v-model="evaluationHistoryVisible"
        title="⭐ 历史评价"
        width="1000px"
        :close-on-click-modal="false"
    >
      <div v-if="evaluationHistoryRecords.length > 0">
        <el-table :data="evaluationHistoryRecords" border stripe style="width: 100%">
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
          <el-button @click="evaluationHistoryVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

// 当前学生ID（从localStorage读取，默认1001）
const savedId = localStorage.getItem('studentId');
const currentStudentId = ref(savedId ? parseInt(savedId) : 1001);

// 学分记录数据
const creditRecords = ref([])
const totalCredit = ref(0)

// 信用分记录数据
const creditScoreRecords = ref([])

// 历史评价相关状态
const evaluationHistoryRecords = ref([])
const evaluationHistoryVisible = ref(false)

// 信用分恢复申请相关状态
const creditScoreApplyDialogVisible = ref(false)
const creditScoreApplyForm = reactive({
  applyReason: '',
  images: []
})

// 文件上传相关状态
const uploadLoading = ref(false)
const uploadFileList = ref([])

// 学生信息
const studentInfo = reactive({
  id: '',
  name: '',
  school: '',
  age: null,
  graduationYear: null,
  personalAdvantages: '',
  careerExpectation: '',
  projectExperience: '',
  campusExperience: '',
  certificates: '',
  creditScore: null
})

// 编辑模式
const editMode = ref(false)

// 返回主页面
const goBack = () => {
  window.history.back()
}

// 切换编辑模式
const toggleEditMode = () => {
  if (editMode.value) {
    // 取消编辑，重新加载数据
    loadStudentInfo()
  }
  editMode.value = !editMode.value
}

// 根据信用分获取颜色
const getCreditScoreColor = (score) => {
  if (score >= 90) return '#67C23A' // 绿色
  if (score >= 80) return '#E6A23C' // 黄色
  if (score >= 70) return '#F56C6C' // 橙色
  return '#909399' // 灰色
}

// 格式化信用分显示
const formatCreditScore = (percentage) => {
  return ''
}

// 加载学生信息
const loadStudentInfo = async () => {
  if (!currentStudentId.value) {
    ElMessage.error('学生信息未找到')
    return
  }
  
  try {
    const response = await request.get(`/student/${currentStudentId.value}`)
    
    if (response.code === 200) {
      Object.assign(studentInfo, response.data)
    } else {
      ElMessage.error(response.msg || '加载学生信息失败')
    }
  } catch (error) {
    console.error('加载学生信息失败:', error)
    ElMessage.error('加载学生信息失败：' + (error.message || '未知错误'))
  }
}

// 保存学生信息
const saveStudentInfo = async () => {
  if (!currentStudentId.value) {
    ElMessage.error('学生信息未找到')
    return
  }
  
  try {
    const response = await request.put('/student/update', {
      id: currentStudentId.value,
      ...studentInfo
    })
    
    if (response.code === 200) {
      ElMessage.success('学生信息更新成功')
      editMode.value = false
    } else {
      ElMessage.error(response.msg || '学生信息更新失败')
    }
  } catch (error) {
    console.error('保存学生信息失败:', error)
    ElMessage.error('保存学生信息失败：' + (error.message || '未知错误'))
  }
}

// 加载学分记录
const loadCreditRecords = async () => {
  if (!currentStudentId.value) {
    ElMessage.error('学生信息未找到')
    return
  }
  
  try {
    const response = await request.get(`/credit/student/${currentStudentId.value}`)
    
    if (response.code === 200) {
      creditRecords.value = response.data || []
      totalCredit.value = response.totalCredit || 0
    } else {
      creditRecords.value = []
      totalCredit.value = 0
      ElMessage.error(response.msg || '加载学分记录失败')
    }
  } catch (error) {
    console.error('加载学分记录失败:', error)
    ElMessage.error('加载学分记录失败：' + (error.message || '未知错误'))
    creditRecords.value = []
    totalCredit.value = 0
  }
}

// 加载信用分记录
const loadCreditScoreRecords = async () => {
  if (!currentStudentId.value) {
    ElMessage.error('学生信息未找到')
    return
  }
  
  try {
    const response = await request.get(`/student/${currentStudentId.value}/credit-score-records`)
    
    if (response.code === 200) {
      creditScoreRecords.value = response.data || []
    } else {
      creditScoreRecords.value = []
      ElMessage.error(response.msg || '加载信用分记录失败')
    }
  } catch (error) {
    console.error('加载信用分记录失败:', error)
    ElMessage.error('加载信用分记录失败：' + (error.message || '未知错误'))
    creditScoreRecords.value = []
  }
}

// 加载历史评价记录
const loadEvaluationHistory = async () => {
  if (!currentStudentId.value) {
    ElMessage.error('学生信息未找到')
    return
  }
  
  try {
    const response = await request.get(`/api/evaluation/student/${currentStudentId.value}`)
    
    if (response.code === 200) {
      evaluationHistoryRecords.value = response.data || []
    } else {
      evaluationHistoryRecords.value = []
      ElMessage.error(response.msg || '加载历史评价记录失败')
    }
  } catch (error) {
    console.error('加载历史评价记录失败:', error)
    ElMessage.error('加载历史评价记录失败：' + (error.message || '未知错误'))
    evaluationHistoryRecords.value = []
  }
}

// 打开历史评价窗口
const openEvaluationHistory = async () => {
  await loadEvaluationHistory()
  evaluationHistoryVisible.value = true
}

// 打开信用分恢复申请对话框
const openCreditScoreApplyDialog = () => {
  creditScoreApplyForm.applyReason = ''
  creditScoreApplyForm.images = []
  uploadFileList.value = []
  creditScoreApplyDialogVisible.value = true
}

// 处理文件选择
const handleFileChange = (file, fileList) => {
  uploadFileList.value = fileList
}

// 处理文件移除
const handleFileRemove = (file, fileList) => {
  uploadFileList.value = fileList
}

// 处理超出限制
const handleExceed = (files, fileList) => {
  ElMessage.warning(`最多只能上传5张图片，当前已选择${fileList.length}张`)
}

// 提交信用分恢复申请
const submitCreditScoreApply = async () => {
  if (!creditScoreApplyForm.applyReason.trim()) {
    ElMessage.error('请输入申请理由')
    return
  }
  
  uploadLoading.value = true
  
  try {
    // 上传所有选择的文件
    const uploadedImages = []
    
    for (const file of uploadFileList.value) {
      const formData = new FormData()
      formData.append('file', file.raw)
      
      const uploadResponse = await request.post('/upload', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      })
      
      if (uploadResponse.code === 200) {
        uploadedImages.push(uploadResponse.data)
      }
    }
    
    // 提交信用分恢复申请
    const response = await request.post('/credit-score/apply', {
      studentId: parseInt(currentStudentId.value),
      applyReason: creditScoreApplyForm.applyReason,
      images: uploadedImages
    })
    
    if (response.code === 200) {
      ElMessage.success('信用分恢复申请提交成功，等待管理员审核')
      creditScoreApplyDialogVisible.value = false
    } else {
      ElMessage.error(response.msg || '提交失败')
    }
  } catch (error) {
    console.error('提交信用分恢复申请失败:', error)
    ElMessage.error('提交失败：' + (error.message || '未知错误'))
  } finally {
    uploadLoading.value = false
  }
}

// 页面加载时获取数据
onMounted(() => {
  loadStudentInfo()
  loadCreditRecords()
  loadCreditScoreRecords()
})
</script>

<style scoped>
.credit-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header h2 {
  margin: 0;
  color: #333;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.student-info {
  margin-bottom: 20px;
}

.info-card {
  margin-bottom: 20px;
}

.card-header {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.info-item.full-width {
  grid-column: span 2;
}

.label {
  font-size: 14px;
  font-weight: bold;
  color: #666;
}

.text-content {
  font-size: 14px;
  color: #333;
  line-height: 1.5;
  word-break: break-word;
}

.credit-score {
  flex: 1;
}

.credit-value {
  display: block;
  text-align: center;
  margin-top: 5px;
  font-weight: bold;
  color: #409EFF;
}

.edit-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  justify-content: flex-end;
}

.credit-summary {
  margin-bottom: 20px;
}

.summary-card {
  background: #f0f9ff;
}

.summary-content {
  display: flex;
  gap: 40px;
  align-items: center;
}

.total-credit,
.record-count {
  display: flex;
  align-items: center;
  gap: 8px;
}

.value {
  font-size: 24px;
  font-weight: bold;
  color: #1890ff;
}

.credit-list {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
</style>
