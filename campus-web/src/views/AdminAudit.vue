<template>
  <div class="admin-container">
    <div class="header">
      <h2>👨‍🏫 管理员审核台</h2>
      <div class="header-right">
        <el-tag type="info" size="large" style="margin-right: 10px;">
          当前登录：管理员 {{ currentAdminId }}
        </el-tag>
        <el-button type="danger" @click="handleLogout">退出登录</el-button>
      </div>
    </div>

    <!-- 标签页切换 -->
    <el-tabs v-model="activeTab">
      <el-tab-pane label="项目审核" name="project">
        <div style="margin-bottom: 15px;">
          <el-input v-model="projectId" placeholder="输入项目ID" style="width: 200px; margin-right: 10px;" />
          <el-button type="primary" @click="loadApps">查询申请列表</el-button>
        </div>

        <el-table :data="appList" border>
          <el-table-column prop="studentName" label="学生姓名" />
          <el-table-column prop="resumeUrl" label="简历链接">
            <template #default="scope">
              <a :href="scope.row.resumeUrl" target="_blank">查看简历</a>
            </template>
          </el-table-column>
          <el-table-column prop="coverLetter" label="自荐信" show-overflow-tooltip />
          <el-table-column prop="statusDesc" label="当前状态" />

          <el-table-column label="审核操作" width="250">
            <template #default="scope">
              <div v-if="scope.row.status === 0">
                <el-button type="success" size="small" @click="openAudit(scope.row, 1)">通过</el-button>
                <el-button type="danger" size="small" @click="openAudit(scope.row, 0)">拒绝</el-button>
              </div>
              <el-tag v-else :type="scope.row.status === 1 ? 'success' : 'danger'">
                {{ scope.row.statusDesc }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      
      <el-tab-pane label="学分审核" name="credit">
        <div style="margin-bottom: 15px;">
          <el-button type="primary" @click="loadCreditApplications">查询学分申请</el-button>
        </div>

        <el-table :data="creditApplications" border>
          <el-table-column prop="studentId" label="学生ID" width="100" />
          <el-table-column prop="projectId" label="项目ID" width="100" />
          <el-table-column prop="enterpriseId" label="企业ID" width="100" />
          <el-table-column prop="creditAmount" label="申请学分" width="100" />
          <el-table-column prop="reason" label="申请理由" show-overflow-tooltip />
          <el-table-column prop="createTime" label="申请时间" width="180" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.status === 0 ? 'warning' : (scope.row.status === 1 ? 'success' : 'danger')">
                {{ scope.row.status === 0 ? '待审核' : (scope.row.status === 1 ? '已通过' : '已拒绝') }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="审核操作" width="200">
            <template #default="scope">
              <div v-if="scope.row.status === 0">
                <el-button type="success" size="small" @click="openCreditAudit(scope.row, 1)">通过</el-button>
                <el-button type="danger" size="small" @click="openCreditAudit(scope.row, 0)">拒绝</el-button>
              </div>
              <span v-else class="text-gray-400">已审核</span>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="信用分审核" name="credit-score">
        <div style="margin-bottom: 15px;">
          <el-button type="primary" @click="loadCreditScoreApplications">查询信用分申请</el-button>
        </div>

        <el-table :data="creditScoreApplications" border>
          <el-table-column prop="studentId" label="学生ID" width="100" />
          <el-table-column prop="projectId" label="项目ID" width="100" />
          <el-table-column prop="applyReason" label="申请理由" show-overflow-tooltip />
          <el-table-column label="上传图片" width="180">
            <template #default="scope">
              <div v-if="scope.row.images" class="image-preview">
                <el-image 
                  v-for="(img, index) in JSON.parse(scope.row.images)" 
                  :key="index"
                  :src="'http://localhost:8080' + img" 
                  fit="cover"
                  class="preview-img"
                  :preview-src-list="JSON.parse(scope.row.images).map(img => 'http://localhost:8080' + img)"
                />
              </div>
              <span v-else class="text-gray-400">无图片</span>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="申请时间" width="180" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.status === 0 ? 'warning' : (scope.row.status === 1 ? 'success' : 'danger')">
                {{ scope.row.status === 0 ? '待审核' : (scope.row.status === 1 ? '已通过' : '已拒绝') }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="审核操作" width="200">
            <template #default="scope">
              <div v-if="scope.row.status === 0">
                <el-button type="success" size="small" @click="openCreditScoreAudit(scope.row, 1)">通过</el-button>
                <el-button type="danger" size="small" @click="openCreditScoreAudit(scope.row, 0)">拒绝</el-button>
              </div>
              <span v-else class="text-gray-400">已审核</span>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="企业举报审核" name="enterprise-report">
        <div style="margin-bottom: 15px;">
          <el-button type="primary" @click="loadEnterpriseReports">查询举报列表</el-button>
        </div>

        <el-table :data="enterpriseReports" border>
          <el-table-column prop="studentId" label="学生ID" width="100" />
          <el-table-column prop="enterpriseId" label="企业ID" width="100" />
          <el-table-column prop="reportReason" label="举报理由" show-overflow-tooltip />
          <el-table-column label="上传图片" width="180">
            <template #default="scope">
              <div v-if="scope.row.images" class="image-preview">
                <el-image 
                  v-for="(img, index) in scope.row.images.split(',')" 
                  :key="index"
                  :src="'http://localhost:8080' + img" 
                  fit="cover"
                  class="preview-img"
                  :preview-src-list="scope.row.images.split(',').map(img => 'http://localhost:8080' + img)"
                />
              </div>
              <span v-else class="text-gray-400">无图片</span>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="举报时间" width="180" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.status === 0 ? 'warning' : (scope.row.status === 1 ? 'success' : 'danger')">
                {{ scope.row.status === 0 ? '待审核' : (scope.row.status === 1 ? '已通过' : '已拒绝') }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="审核操作" width="200">
            <template #default="scope">
              <div v-if="scope.row.status === 0">
                <el-button type="success" size="small" @click="openEnterpriseReportAudit(scope.row, 1)">通过</el-button>
                <el-button type="danger" size="small" @click="openEnterpriseReportAudit(scope.row, 0)">拒绝</el-button>
              </div>
              <span v-else class="text-gray-400">已审核</span>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <!-- 项目审核对话框 -->
    <el-dialog v-model="dialogVisible" :title="auditPassType === 1 ? '通过审核' : '拒绝审核'">
      <el-input v-model="auditReason" type="textarea" :placeholder="auditPassType === 1 ? '请输入通过理由' : '请输入拒绝原因（必填）'" rows="4" />
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAudit">确认提交</el-button>
      </template>
    </el-dialog>

    <!-- 学分审核对话框 -->
    <el-dialog v-model="creditDialogVisible" :title="creditAuditPassType === 1 ? '通过学分申请' : '拒绝学分申请'">
      <el-input v-model="creditAuditReason" type="textarea" :placeholder="creditAuditPassType === 1 ? '请输入通过理由' : '请输入拒绝原因（必填）'" rows="4" />
      <template #footer>
        <el-button @click="creditDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreditAudit">确认提交</el-button>
      </template>
    </el-dialog>

    <!-- 信用分审核对话框 -->
    <el-dialog v-model="creditScoreDialogVisible" :title="creditScoreAuditPassType === 1 ? '通过信用分申请' : '拒绝信用分申请'">
      <el-input v-model="creditScoreAuditReason" type="textarea" :placeholder="creditScoreAuditPassType === 1 ? '请输入通过理由' : '请输入拒绝原因（必填）'" rows="4" />
      <el-input-number v-model="creditScoreRecoverAmount" :min="1" :max="10" :disabled="creditScoreAuditPassType === 0" style="margin-top: 15px;" />
      <template #footer>
        <el-button @click="creditScoreDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreditScoreAudit">确认提交</el-button>
      </template>
    </el-dialog>

    <!-- 企业举报审核对话框 -->
    <el-dialog v-model="enterpriseReportDialogVisible" :title="enterpriseReportAuditPassType === 1 ? '通过举报' : '拒绝举报'">
      <el-input v-model="enterpriseReportAuditReason" type="textarea" :placeholder="enterpriseReportAuditPassType === 1 ? '请输入通过理由' : '请输入拒绝原因（必填）'" rows="4" />
      <el-input-number v-model="enterpriseReportDeductScore" :min="1" :max="10" :disabled="enterpriseReportAuditPassType === 0" style="margin-top: 15px;" />
      <template #footer>
        <el-button @click="enterpriseReportDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEnterpriseReportAudit">确认提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue';
import { getProjectApplications, auditApplication } from '@/api/application';
import request from '@/utils/request';
import { ElMessage } from 'element-plus';

// 当前管理员ID（从localStorage读取）
const currentAdminId = ref(localStorage.getItem('adminId') || 'root');

// 标签页状态
const activeTab = ref('project');

// 项目审核相关状态
const projectId = ref(1);
const appList = ref([]);
const dialogVisible = ref(false);
const currentApp = ref(null);
const auditPassType = ref(1); // 1=通过，0=拒绝
const auditReason = ref('');

// 学分审核相关状态
const creditApplications = ref([]);
const creditDialogVisible = ref(false);
const currentCreditApp = ref(null);
const creditAuditPassType = ref(1); // 1=通过，0=拒绝
const creditAuditReason = ref('');

// 信用分审核相关状态
const creditScoreApplications = ref([]);
const creditScoreDialogVisible = ref(false);
const currentCreditScoreApp = ref(null);
const creditScoreAuditPassType = ref(1); // 1=通过，0=拒绝
const creditScoreAuditReason = ref('');
const creditScoreRecoverAmount = ref(1); // 恢复信用分数量

// 企业举报审核相关状态
const enterpriseReports = ref([]);
const enterpriseReportDialogVisible = ref(false);
const currentEnterpriseReport = ref(null);
const enterpriseReportAuditPassType = ref(1); // 1=通过，0=拒绝
const enterpriseReportAuditReason = ref('');
const enterpriseReportDeductScore = ref(1); // 扣减信用分数量

// 加载项目申请列表
const loadApps = async () => {
  const res = await getProjectApplications(projectId.value);
  // 只显示待审核(PENDING)的申请
  appList.value = (res.data || []).filter(item => item.status === 0 || item.status === 'PENDING');
};

// 加载学分申请列表
const loadCreditApplications = async () => {
  try {
    const response = await request.get('/credit/applications');
    if (response.code === 200) {
      creditApplications.value = response.data;
    } else {
      creditApplications.value = [];
    }
  } catch (error) {
    console.error('加载学分申请失败:', error);
    ElMessage.error('加载学分申请失败');
    creditApplications.value = [];
  }
};

// 加载信用分申请列表
const loadCreditScoreApplications = async () => {
  try {
    const response = await request.get('/credit-score/applications');
    if (response.code === 200) {
      creditScoreApplications.value = response.data;
    } else {
      creditScoreApplications.value = [];
    }
  } catch (error) {
    console.error('加载信用分申请失败:', error);
    ElMessage.error('加载信用分申请失败');
    creditScoreApplications.value = [];
  }
};

// 加载企业举报列表
const loadEnterpriseReports = async () => {
  try {
    const response = await request.get('/api/enterprise/reports/pending');
    if (response.code === 200) {
      enterpriseReports.value = response.data;
    } else {
      enterpriseReports.value = [];
    }
  } catch (error) {
    console.error('加载企业举报失败:', error);
    ElMessage.error('加载企业举报失败');
    enterpriseReports.value = [];
  }
};

// 项目审核
const openAudit = (row, type) => {
  currentApp.value = row;
  auditPassType.value = type;
  auditReason.value = type === 1 ? '审核通过，欢迎加入！' : '';
  dialogVisible.value = true;
};

const submitAudit = async () => {
  // 拒绝时必须输入拒绝理由
  if (auditPassType.value === 0 && !auditReason.value.trim()) {
    ElMessage.error('请输入拒绝原因');
    return;
  }
  
  try {
    await auditApplication({
      appId: currentApp.value.id,
      pass: auditPassType.value,
      reason: auditReason.value
    });
    ElMessage.success('审核完成');
    dialogVisible.value = false;
    loadApps();
  } catch (e) {
    ElMessage.error('审核失败：' + (e.message || '未知错误'));
  }
};

// 学分审核
const openCreditAudit = (row, type) => {
  currentCreditApp.value = row;
  creditAuditPassType.value = type;
  creditAuditReason.value = type === 1 ? '学分申请已通过' : '';
  creditDialogVisible.value = true;
};

const submitCreditAudit = async () => {
  // 拒绝时必须输入拒绝理由
  if (creditAuditPassType.value === 0 && !creditAuditReason.value.trim()) {
    ElMessage.error('请输入拒绝原因');
    return;
  }
  
  try {
    // 将前端的状态值转换为后端的状态值：0(拒绝) -> 2(已拒绝)，1(通过) -> 1(已通过)
    const status = creditAuditPassType.value === 0 ? 2 : 1;
    const response = await request.put(`/credit/audit?id=${currentCreditApp.value.id}&status=${status}&auditReason=${encodeURIComponent(creditAuditReason.value)}`);
    
    if (response.code === 200) {
      ElMessage.success('学分审核完成');
      creditDialogVisible.value = false;
      loadCreditApplications();
    } else {
      ElMessage.error(response.msg || '审核失败');
    }
  } catch (e) {
    ElMessage.error('审核失败：' + (e.message || '未知错误'));
  }
};

// 信用分审核
const openCreditScoreAudit = (row, type) => {
  currentCreditScoreApp.value = row;
  creditScoreAuditPassType.value = type;
  creditScoreAuditReason.value = type === 1 ? '信用分恢复申请已通过' : '';
  creditScoreDialogVisible.value = true;
};

const submitCreditScoreAudit = async () => {
  // 拒绝时必须输入拒绝理由
  if (creditScoreAuditPassType.value === 0 && !creditScoreAuditReason.value.trim()) {
    ElMessage.error('请输入拒绝原因');
    return;
  }
  
  try {
    // 将前端的状态值转换为后端的状态值：0(拒绝) -> 2(已拒绝)，1(通过) -> 1(已通过)
    const status = creditScoreAuditPassType.value === 0 ? 2 : 1;
    const response = await request.put(`/credit-score/audit?id=${currentCreditScoreApp.value.id}&status=${status}&auditReason=${encodeURIComponent(creditScoreAuditReason.value)}&recoverAmount=${creditScoreRecoverAmount.value}`);
    
    if (response.code === 200) {
      ElMessage.success('信用分审核完成');
      creditScoreDialogVisible.value = false;
      loadCreditScoreApplications();
    } else {
      ElMessage.error(response.msg || '审核失败');
    }
  } catch (e) {
    ElMessage.error('审核失败：' + (e.message || '未知错误'));
  }
};

// 企业举报审核
const openEnterpriseReportAudit = (row, type) => {
  currentEnterpriseReport.value = row;
  enterpriseReportAuditPassType.value = type;
  enterpriseReportAuditReason.value = type === 1 ? '举报已通过' : '';
  enterpriseReportDialogVisible.value = true;
};

const submitEnterpriseReportAudit = async () => {
  // 拒绝时必须输入拒绝理由
  if (enterpriseReportAuditPassType.value === 0 && !enterpriseReportAuditReason.value.trim()) {
    ElMessage.error('请输入拒绝原因');
    return;
  }
  
  try {
    // 将前端的状态值转换为后端的状态值：0(拒绝) -> 2(已拒绝)，1(通过) -> 1(已通过)
    const status = enterpriseReportAuditPassType.value === 0 ? 2 : 1;
    const response = await request.post(`/api/enterprise/report/audit?id=${currentEnterpriseReport.value.id}&status=${status}&auditRemark=${encodeURIComponent(enterpriseReportAuditReason.value)}&deductScore=${enterpriseReportDeductScore.value}&adminId=${currentAdminId.value}`);
    
    if (response.code === 200) {
      ElMessage.success('企业举报审核完成');
      enterpriseReportDialogVisible.value = false;
      loadEnterpriseReports();
    } else {
      ElMessage.error(response.msg || '审核失败');
    }
  } catch (e) {
    ElMessage.error('审核失败：' + (e.message || '未知错误'));
  }
};

// 退出登录
const handleLogout = () => {
  localStorage.removeItem('studentId');
  localStorage.removeItem('enterpriseId');
  localStorage.removeItem('adminId');
  localStorage.removeItem('userRole');
  window.location.href = '/login';
};

// 初始化加载
loadApps();
</script>

<style scoped>
.image-preview {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.preview-img {
  width: 40px;
  height: 40px;
  border-radius: 4px;
  cursor: pointer;
}
</style>