<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <div class="breadcrumb-container">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>
              <a @click="navigateTo('')">根目錄 (Root)</a>
            </el-breadcrumb-item>
            <el-breadcrumb-item v-for="(folder, index) in pathHistory" :key="index">
              <a @click="navigateToHistory(index)">{{ folder }}</a>
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div>
          <el-button v-if="currentPath" size="small" @click="navigateUp" style="margin-right: 10px;">
            回上一層
          </el-button>
          <el-button type="primary" size="small" @click="fetchFiles" :icon="Refresh">重新整理</el-button>
        </div>
      </div>
    </template>
    <el-table :data="files" style="width: 100%" v-loading="loading" @row-click="handleRowClick">
      <el-table-column prop="name" label="名稱" min-width="250">
        <template #default="scope">
          <div style="display: flex; align-items: center; cursor: pointer;">
            <el-icon v-if="scope.row.directory" :size="20" color="#E6A23C" style="margin-right: 8px;"><Folder /></el-icon>
            <el-icon v-else :size="20" color="#909399" style="margin-right: 8px;"><Document /></el-icon>
            <span :class="{'folder-name': scope.row.directory}">{{ scope.row.name }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="size" label="大小" width="120" :formatter="formatSize" />
      <el-table-column prop="lastModified" label="最後修改時間" width="180" :formatter="formatDate" />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="scope">
          <el-button v-if="!scope.row.directory" size="small" type="primary" :icon="Download" @click.stop="downloadFile(scope.row)">
            下載
          </el-button>
          <el-button v-else size="small" @click.stop="enterFolder(scope.row)">
            開啟
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Refresh, Download, Folder, Document } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const API_BASE_URL = '/api/files'
const files = ref([])
const loading = ref(false)

const currentPath = ref('')

// Compute path segments for breadcrumbs
const pathHistory = computed(() => {
  if (!currentPath.value) return [];
  return currentPath.value.split('/').filter(p => p);
})

const fetchFiles = async () => {
  loading.value = true;
  try {
    const res = await axios.get(`${API_BASE_URL}/explore`, {
      params: { path: currentPath.value }
    });
    files.value = res.data;
  } catch (error) {
    console.error('Failed to fetch files:', error);
    ElMessage.error('取得目錄內容失敗');
  } finally {
    loading.value = false;
  }
}

const navigateTo = (path) => {
  currentPath.value = path;
  fetchFiles();
}

const navigateToHistory = (index) => {
  const parts = pathHistory.value.slice(0, index + 1);
  currentPath.value = parts.join('/');
  fetchFiles();
}

const navigateUp = () => {
  if (!currentPath.value) return;
  const parts = pathHistory.value;
  parts.pop();
  currentPath.value = parts.join('/');
  fetchFiles();
}

const enterFolder = (row) => {
  if (row.directory) {
    navigateTo(row.path);
  }
}

const handleRowClick = (row) => {
  if (row.directory) {
    enterFolder(row);
  }
}

const downloadFile = (file) => {
  const url = `${API_BASE_URL}/download/path?path=${encodeURIComponent(file.path)}`;
  window.open(url, '_blank');
}

const formatSize = (row, column, cellValue) => {
  if (cellValue === null || cellValue === undefined) return '';
  if (cellValue === 0) return '0 B';
  const k = 1024;
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB'];
  const i = Math.floor(Math.log(cellValue) / Math.log(k));
  return parseFloat((cellValue / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
}

const formatDate = (row, column, cellValue) => {
  if (!cellValue) return '';
  const date = new Date(cellValue);
  return date.toLocaleString('zh-TW', { hour12: false });
}

onMounted(() => {
  fetchFiles();
})

defineExpose({
  fetchFiles
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.breadcrumb-container {
  flex: 1;
}
.folder-name {
  color: #409EFF;
  font-weight: bold;
}
.folder-name:hover {
  text-decoration: underline;
}
.el-breadcrumb__item a {
  cursor: pointer;
  color: #606266;
}
.el-breadcrumb__item a:hover {
  color: #409EFF;
}
</style>
