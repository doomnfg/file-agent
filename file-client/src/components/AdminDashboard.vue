<template>
  <el-container class="admin-dashboard">
    <el-aside width="200px" class="admin-aside">
      <el-menu :default-active="activeMenu" @select="handleMenuSelect" class="admin-menu">
        <el-menu-item index="space">
          <el-icon><Monitor /></el-icon>
          <span>系統空間總覽</span>
        </el-menu-item>
        <el-menu-item index="uploads">
          <el-icon><Upload /></el-icon>
          <span>上傳紀錄</span>
        </el-menu-item>
        <el-menu-item index="downloads">
          <el-icon><Download /></el-icon>
          <span>下載紀錄</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <el-main class="admin-main">
      <!-- 系統空間總覽 -->
      <div v-if="activeMenu === 'space'" v-loading="loadingSpace">
        <h2>系統空間總覽</h2>
        <el-card>
          <div class="space-chart-container" v-if="spaceInfo">
            <el-progress type="dashboard" :percentage="spaceUsagePercentage" :color="progressColor">
              <template #default="{ percentage }">
                <span class="percentage-value">{{ percentage }}%</span>
                <span class="percentage-label">磁碟使用率</span>
              </template>
            </el-progress>
            <div class="space-details">
              <p>總容量: {{ formatBytes(spaceInfo.totalSpace) }}</p>
              <p>已使用: {{ formatBytes(spaceInfo.totalSpace - spaceInfo.usableSpace) }}</p>
              <p>可用剩餘: {{ formatBytes(spaceInfo.usableSpace) }}</p>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 上傳紀錄 -->
      <div v-if="activeMenu === 'uploads'">
        <h2>上傳紀錄</h2>
        <el-card>
          <el-table :data="uploadRecords" style="width: 100%" v-loading="loadingUploads">
            <el-table-column prop="originalFileName" label="檔案名稱" min-width="200" />
            <el-table-column prop="fileSize" label="檔案大小" width="120" :formatter="formatGridSize" />
            <el-table-column prop="contentType" label="檔案類型" width="180" />
            <el-table-column prop="createdAt" label="上傳時間" width="180" :formatter="formatDate" />
          </el-table>
        </el-card>
      </div>

      <!-- 下載紀錄 -->
      <div v-if="activeMenu === 'downloads'">
        <h2>下載紀錄</h2>
        <el-card>
          <el-table :data="downloadRecords" style="width: 100%" v-loading="loadingDownloads">
            <el-table-column prop="fileName" label="下載檔案名稱" min-width="250" />
            <el-table-column prop="downloadedAt" label="下載時間" width="200" :formatter="formatDate" />
          </el-table>
        </el-card>
      </div>
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Monitor, Upload, Download } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const activeMenu = ref('space')

const spaceInfo = ref(null)
const loadingSpace = ref(false)

const uploadRecords = ref([])
const loadingUploads = ref(false)

const downloadRecords = ref([])
const loadingDownloads = ref(false)

const fetchData = async () => {
  if (activeMenu.value === 'space') {
    loadingSpace.value = true
    try {
      const res = await axios.get('/api/admin/space')
      spaceInfo.value = res.data
    } catch (err) {
      ElMessage.error('取得空間資訊失敗')
    } finally {
      loadingSpace.value = false
    }
  } else if (activeMenu.value === 'uploads') {
    loadingUploads.value = true
    try {
      const res = await axios.get('/api/admin/uploads')
      uploadRecords.value = res.data
    } catch (err) {
      ElMessage.error('取得上傳紀錄失敗')
    } finally {
      loadingUploads.value = false
    }
  } else if (activeMenu.value === 'downloads') {
    loadingDownloads.value = true
    try {
      const res = await axios.get('/api/admin/downloads')
      downloadRecords.value = res.data
    } catch (err) {
      ElMessage.error('取得下載紀錄失敗')
    } finally {
      loadingDownloads.value = false
    }
  }
}

const handleMenuSelect = (index) => {
  activeMenu.value = index
  fetchData()
}

onMounted(() => {
  fetchData()
})

const spaceUsagePercentage = computed(() => {
  if (!spaceInfo.value || !spaceInfo.value.totalSpace) return 0;
  const used = spaceInfo.value.totalSpace - spaceInfo.value.usableSpace;
  return Number(((used / spaceInfo.value.totalSpace) * 100).toFixed(1));
})

const progressColor = [
  { color: '#6f7ad3', percentage: 20 },
  { color: '#1989fa', percentage: 40 },
  { color: '#5cb87a', percentage: 60 },
  { color: '#e6a23c', percentage: 80 },
  { color: '#f56c6c', percentage: 100 },
]

const formatBytes = (bytes) => {
  if (bytes === 0) return '0 B';
  const k = 1024;
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
}

const formatGridSize = (row, column, cellValue) => formatBytes(cellValue || 0);

const formatDate = (row, column, cellValue) => {
  if (!cellValue) return '';
  const date = new Date(cellValue);
  return date.toLocaleString('zh-TW', { hour12: false });
}
</script>

<style scoped>
.admin-dashboard {
  min-height: 600px;
  background-color: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  overflow: hidden;
}
.admin-aside {
  background-color: #f5f7fa;
  border-right: 1px solid #dcdfe6;
}
.admin-menu {
  border-right: none;
  background-color: transparent;
}
.admin-main {
  padding: 20px;
}
.space-chart-container {
  display: flex;
  align-items: center;
  justify-content: space-around;
  padding: 20px 0;
}
.percentage-value {
  display: block;
  font-size: 28px;
  color: #303133;
}
.percentage-label {
  display: block;
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}
.space-details {
  font-size: 16px;
  line-height: 2;
  color: #606266;
}
</style>
