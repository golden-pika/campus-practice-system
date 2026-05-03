<template>
  <div class="login-container">
    <div class="login-form">
      <h1 class="login-title">校园实践报名系统</h1>
      <h3 class="login-subtitle">用户登录</h3>
      
      <el-form 
        :model="loginForm" 
        :rules="loginRules" 
        ref="loginFormRef" 
        label-width="80px"
        status-icon
      >
        <!-- 角色选择 -->
        <el-form-item label="角色" prop="role">
          <el-radio-group v-model="loginForm.role" size="large">
            <el-radio-button label="student">学生端</el-radio-button>
            <el-radio-button label="enterprise">企业端</el-radio-button>
            <el-radio-button label="admin">管理员端</el-radio-button>
          </el-radio-group>
        </el-form-item>
        
        <!-- 账号输入（根据角色动态显示标签） -->
        <el-form-item :label="getAccountLabel" prop="account">
          <el-input 
            v-model="loginForm.account" 
            :placeholder="getAccountPlaceholder"
            prefix-icon="User"
          />
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input 
            v-model="loginForm.password" 
            type="password" 
            placeholder="请输入密码"
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            @click="handleLogin" 
            :loading="loading"
            style="width: 100%"
          >
            {{ loading ? '登录中...' : '登录' }}
          </el-button>
        </el-form-item>
        
        <div class="login-tip">
          <p>提示：初始密码统一为 <strong>123456</strong></p>
          <p v-if="loginForm.role === 'student'">学生账号：1001, 1002</p>
          <p v-else-if="loginForm.role === 'enterprise'">企业账号：101, 102</p>
          <p v-else-if="loginForm.role === 'admin'">管理员账号：root</p>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';

const router = useRouter();
const loginFormRef = ref(null);
const loading = ref(false);

const loginForm = reactive({
  role: 'student',
  account: '',
  password: ''
});

// 根据角色动态显示标签和占位符
const getAccountLabel = computed(() => {
  const labels = {
    student: '学生ID',
    enterprise: '企业ID',
    admin: '管理员账号'
  };
  return labels[loginForm.role] || '账号';
});

const getAccountPlaceholder = computed(() => {
  const placeholders = {
    student: '请输入学生ID',
    enterprise: '请输入企业ID',
    admin: '请输入管理员账号'
  };
  return placeholders[loginForm.role] || '请输入账号';
});

const loginRules = {
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ],
  account: [
    { required: true, message: '请输入账号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
};

const handleLogin = async () => {
  if (!loginFormRef.value) return;
  
  await loginFormRef.value.validate(async (valid) => {
    if (!valid) return;
    
    loading.value = true;
    try {
      // 简单的登录验证：密码为123456
      if (loginForm.password === '123456') {
        // 保存登录信息到localStorage
        localStorage.setItem('userRole', loginForm.role);
        
        // 根据角色保存不同的ID
        if (loginForm.role === 'student') {
          localStorage.setItem('studentId', loginForm.account);
        } else if (loginForm.role === 'enterprise') {
          localStorage.setItem('enterpriseId', loginForm.account);
        } else if (loginForm.role === 'admin') {
          localStorage.setItem('adminId', loginForm.account);
        }
        
        ElMessage.success('登录成功！');
        
        // 根据角色跳转到不同页面
        const routes = {
          student: '/student/apply',
          enterprise: '/enterprise/project',
          admin: '/admin/audit'
        };
        
        router.push(routes[loginForm.role] || '/student/apply');
      } else {
        ElMessage.error('密码错误，请输入正确的密码');
      }
    } catch (error) {
      console.error('登录失败:', error);
      ElMessage.error('登录失败，请稍后重试');
    } finally {
      loading.value = false;
    }
  });
};
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.login-form {
  background: white;
  padding: 40px;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 400px;
}

.login-title {
  text-align: center;
  color: #303133;
  margin-bottom: 10px;
  font-size: 24px;
  font-weight: bold;
}

.login-subtitle {
  text-align: center;
  color: #909399;
  margin-bottom: 30px;
  font-size: 16px;
  font-weight: normal;
}

.login-tip {
  margin-top: 20px;
  text-align: center;
  color: #909399;
  font-size: 14px;
}

.login-tip strong {
  color: #409EFF;
}
</style>