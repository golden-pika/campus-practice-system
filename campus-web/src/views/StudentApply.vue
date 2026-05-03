<template>
  <div class="student-container">
    <h2>🎓 学生报名中心</h2>

    <!-- 报名表单 -->
    <div class="card">
      <h3>立即报名</h3>
      <el-form :model="form" label-width="100px" ref="formRef">
        <el-form-item label="项目ID">
          <el-input
              v-model="form.projectId"
              placeholder="输入项目ID (如: 1)"
              :disabled="loading"
          />
        </el-form-item>
        <el-form-item label="学生ID">
          <el-input
              v-model="form.studentId"
              placeholder="输入你的学号"
              :disabled="loading"
          />
        </el-form-item>
        <el-form-item label="简历链接">
          <el-input
              v-model="form.resumeUrl"
              placeholder="http://..."
              :disabled="loading"
          />
        </el-form-item>
        <el-form-item label="自荐信">
          <el-input
              v-model="form.coverLetter"
              type="textarea"
              :rows="3"
              :disabled="loading"
              placeholder="请简要介绍你的优势..."
          />
        </el-form-item>

        <!-- ✅ 核心修改：绑定 loading 和 disabled，动态显示文字 -->
        <el-form-item>
          <el-button
              type="primary"
              @click="handleApply"
              :loading="loading"
              :disabled="loading"
              style="width: 120px;"
          >
            {{ loading ? '提交中...' : '提交报名' }}
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 我的申请列表 -->
    <div class="card" style="margin-top: 20px;">
      <div class="header-row">
        <h3>我的申请记录</h3>
        <el-button @click="loadMyApps" size="small" :loading="listLoading">刷新列表</el-button>
      </div>

      <el-table :data="myApps" border style="margin-top: 10px;" v-loading="listLoading">
        <el-table-column prop="projectName" label="项目名称" min-width="150" />
        <el-table-column prop="statusDesc" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ scope.row.statusDesc }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditReason" label="审核意见" show-overflow-tooltip min-width="200" />
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button
                v-if="scope.row.status === 0"
                type="danger"
                size="small"
                @click="handleCancel(scope.row.id)"
                :disabled="loading"
            >
              取消申请
            </el-button>
            <span v-else-if="scope.row.status === 1" style="color: green; font-weight: bold;">✅ 已通过</span>
            <span v-else-if="scope.row.status === 2" style="color: red; font-weight: bold;">❌ 已拒绝</span>
            <span v-else style="color: #999;">--</span>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="myApps.length === 0 && !listLoading" style="text-align: center; color: #999; padding: 20px;">
        暂无申请记录
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
// 确保你的 api 路径正确，如果报错请检查 '@/api/application' 是否存在
import { applyProject, getMyApplications, cancelApplication } from '@/api/application';
import { ElMessage, ElMessageBox } from 'element-plus';

// --- 状态管理 ---
const loading = ref(false);       // 控制提交按钮
const listLoading = ref(false);   // 控制列表加载动画
const formRef = ref(null);        // 表单引用（用于未来扩展校验）

const form = reactive({
  projectId: '',      // 默认留空，让用户填写，或者填默认值
  studentId: '',      // 建议留空，实际项目中通常从登录态获取
  resumeUrl: '',
  coverLetter: ''
});

const myApps = ref([]);

// --- 方法定义 ---

// 1. 报名提交
const handleApply = async () => {
  // 简单校验
  if (!form.projectId || !form.studentId) {
    ElMessage.warning('请填写完整的项目ID和学生ID');
    return;
  }

  loading.value = true; // ✅ 开启加载状态

  try {
    await applyProject(form);
    ElMessage.success('报名成功！');

    // 成功后重置表单
    form.projectId = '';
    form.resumeUrl = '';
    form.coverLetter = '';
    // studentId 通常保留，看需求是否清空

    // 刷新列表
    loadMyApps();
  } catch (error) {
    console.error(error);
    // 如果 axios 拦截器没处理错误，这里提示一下
    ElMessage.error(error.message || '提交失败，请稍后重试');
  } finally {
    loading.value = false; // ✅ 无论成功失败，关闭加载状态
  }
};

// 2. 加载列表
const loadMyApps = async () => {
  if (!form.studentId) {
    // 如果没有学生ID，暂时不请求，或者给个提示
    // 实际项目中学生ID应该来自 Vuex/Pinia 或 localStorage
    return;
  }

  listLoading.value = true;
  try {
    const res = await getMyApplications(form.studentId);
    // 根据后端返回结构调整，假设 res.data 是数组，或者 res 本身就是数组
    myApps.value = Array.isArray(res) ? res : (res.data || []);
  } catch (error) {
    console.error('加载列表失败:', error);
    ElMessage.error('获取申请记录失败');
    myApps.value = [];
  } finally {
    listLoading.value = false;
  }
};

// 3. 取消申请
const handleCancel = async (appId) => {
  try {
    await ElMessageBox.confirm('确定要取消该项目的报名吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    });
  } catch {
    return; // 用户点击取消
  }

  loading.value = true; // 也可以单独用一个取消中的状态，这里复用全局 loading 简化
  try {
    await cancelApplication(appId, form.studentId);
    ElMessage.success('已取消申请');
    loadMyApps();
  } catch (error) {
    ElMessage.error(error.message || '取消失败');
  } finally {
    loading.value = false;
  }
};

// 4. 状态标签颜色映射
const getStatusType = (status) => {
  const map = {
    0: 'warning',   // 待审核
    1: 'success',   // 通过
    2: 'danger',    // 拒绝
    3: 'info'       // 其他
  };
  return map[status] ?? 'info';
};

// --- 生命周期 ---
onMounted(() => {
  // 初始化时可以填入测试数据，方便调试（生产环境请注释掉）
  // form.studentId = '1001';
  // form.projectId = '1';

  if(form.studentId) {
    loadMyApps();
  }
});
</script>

<style scoped>
.student-container {
  max-width: 900px;
  margin: 20px auto;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
}

h2 {
  text-align: center;
  color: #333;
  margin-bottom: 30px;
}

h3 {
  margin-top: 0;
  color: #409EFF;
  border-left: 4px solid #409EFF;
  padding-left: 10px;
}

.card {
  background: #fff;
  padding: 25px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

/* 移动端适配小优化 */
@media (max-width: 600px) {
  .student-container {
    margin: 10px;
  }
  .card {
    padding: 15px;
  }
}
</style>