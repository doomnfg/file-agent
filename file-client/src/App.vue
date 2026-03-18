<template>
  <div class="app-container">
    <el-container>
      <el-header height="60px" class="header">
        <h1>檔案系統 (File System)</h1>
        <div class="header-actions">
          <el-button v-if="currentView === 'home'" type="primary" plain @click="goToLogin">管理後台</el-button>
          <el-button v-if="currentView === 'admin'" type="danger" plain @click="logout">登出</el-button>
          <el-button v-if="currentView === 'admin'" type="info" plain @click="currentView = 'home'">回首頁</el-button>
        </div>
      </el-header>
      <el-main>
        <!-- 首頁視圖 -->
        <div v-if="currentView === 'home'">
          <FileUpload @upload-success="handleUploadSuccess" />
          <FileList ref="fileListRef" />
        </div>
        
        <!-- 登入視圖 -->
        <AdminLogin 
          v-else-if="currentView === 'login'" 
          @login-success="handleLoginSuccess"
          @back-to-home="currentView = 'home'"
        />

        <!-- 管理後台視圖 -->
        <AdminDashboard v-else-if="currentView === 'admin'" />
      </el-main>
      <el-footer class="footer">
        &copy; 2024 File Management System
      </el-footer>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import FileUpload from './components/FileUpload.vue'
import FileList from './components/FileList.vue'
import AdminLogin from './components/AdminLogin.vue'
import AdminDashboard from './components/AdminDashboard.vue'

const fileListRef = ref(null)

// 簡易路由狀態: 'home', 'login', 'admin'
const currentView = ref('home')

const handleUploadSuccess = () => {
  if (fileListRef.value) {
    fileListRef.value.fetchFiles()
  }
}

const goToLogin = () => {
  if (localStorage.getItem('admin_logged_in') === 'true') {
    currentView.value = 'admin'
  } else {
    currentView.value = 'login'
  }
}

const handleLoginSuccess = () => {
  localStorage.setItem('admin_logged_in', 'true')
  currentView.value = 'admin'
}

const logout = () => {
  localStorage.removeItem('admin_logged_in')
  currentView.value = 'home'
}

onMounted(() => {
  // 可以選擇是否記住登入狀態並直接導向 admin，這裡預設回首頁
})
</script>

<style>
body {
  margin: 0;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
  background-color: #f5f7fa;
}

.app-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: #ffffff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
  border-radius: 4px;
}

.header h1 {
  margin: 0 20px;
  font-size: 24px;
  color: #303133;
}

.header-actions {
  margin-right: 20px;
}

.footer {
  text-align: center;
  color: #909399;
  margin-top: 40px;
  padding: 20px 0;
}
</style>
