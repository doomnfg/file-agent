<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="card-header">
          <h2>管理後台登入</h2>
        </div>
      </template>
      <el-form :model="loginForm" @submit.prevent="handleLogin" label-width="80px">
        <el-form-item label="帳號">
          <el-input v-model="loginForm.username" placeholder="請輸入管理員帳號" autofocus />
        </el-form-item>
        <el-form-item label="密碼">
          <el-input v-model="loginForm.password" type="password" placeholder="請輸入密碼" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" native-type="submit" :loading="loading" style="width: 100%">
            登入
          </el-button>
        </el-form-item>
      </el-form>
      <div style="text-align: center; margin-top: 15px;">
        <el-button link @click="$emit('back-to-home')">返回首頁檔案系統</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const emit = defineEmits(['login-success', 'back-to-home'])

const loginForm = reactive({
  username: '',
  password: ''
})

const loading = ref(false)

const handleLogin = async () => {
  if (!loginForm.username || !loginForm.password) {
    ElMessage.warning('請輸入帳號與密碼');
    return;
  }

  loading.value = true;
  try {
    const res = await axios.post('/api/admin/login', loginForm);
    if (res.data && res.data.success) {
      ElMessage.success('登入成功');
      emit('login-success');
    }
  } catch (error) {
    console.error('Login error:', error);
    ElMessage.error(error.response?.data?.message || '登入失敗，帳號或密碼錯誤');
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 60vh;
}
.login-card {
  width: 400px;
}
.card-header h2 {
  margin: 0;
  text-align: center;
  color: #303133;
}
</style>
