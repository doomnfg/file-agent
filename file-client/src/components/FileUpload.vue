<template>
  <div class="upload-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>上傳檔案</span>
        </div>
      </template>
      <el-upload
        class="upload-demo"
        drag
        action="#"
        :http-request="customUpload"
        :show-file-list="false"
        multiple>
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">
          拖曳檔案至此或 <em>點擊上傳</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            支援大檔案上傳，拒絕 .exe, .sh, .bat, .cmd 副檔名
          </div>
        </template>
      </el-upload>
      
      <!-- Progress and Status -->
      <div v-if="uploadStatus.fileName" class="status-container">
        <div>{{ uploadStatus.fileName }}</div>
        <el-progress :percentage="uploadStatus.percentage" :status="uploadStatus.status"></el-progress>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { UploadFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const API_BASE_URL = '/api/files'
const CHUNK_SIZE = 5 * 1024 * 1024; // 5MB

const uploadStatus = ref({
  fileName: '',
  percentage: 0,
  status: '' // 'success', 'warning', 'exception'
})

const emit = defineEmits(['upload-success'])

const customUpload = async (options) => {
  const { file } = options;
  uploadStatus.value = {
    fileName: file.name,
    percentage: 0,
    status: ''
  };

  try {
    // 1. 初始化上傳任務
    const initRes = await axios.post(`${API_BASE_URL}/upload/init`, null, {
      params: {
        filename: file.name,
        contentType: file.type || 'application/octet-stream'
      }
    });
    const uploadId = initRes.data.uploadId;

    // 2. 分塊上傳
    const chunkCount = Math.ceil(file.size / CHUNK_SIZE);
    
    for (let i = 0; i < chunkCount; i++) {
        const start = i * CHUNK_SIZE;
        const end = Math.min(file.size, start + CHUNK_SIZE);
        const chunk = file.slice(start, end);

        const formData = new FormData();
        formData.append('file', chunk);
        formData.append('chunkIndex', i);

        await axios.post(`${API_BASE_URL}/upload/${uploadId}`, formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        });

        uploadStatus.value.percentage = Math.floor(((i + 1) / chunkCount) * 99);
    }

    // 3. 合併分塊
    await axios.post(`${API_BASE_URL}/upload/${uploadId}/merge`, null, {
      params: {
        filename: file.name,
        totalSize: file.size
      }
    });

    uploadStatus.value.percentage = 100;
    uploadStatus.value.status = 'success';
    ElMessage.success('檔案上傳成功');
    emit('upload-success');

  } catch (error) {
    console.error('Upload failed:', error);
    uploadStatus.value.status = 'exception';
    if(error.response && error.response.data) {
        ElMessage.error(`上傳失敗: ${error.response.data}`);
    } else {
        ElMessage.error('檔案上傳失敗');
    }
  }
}
</script>

<style scoped>
.upload-container {
  margin-bottom: 20px;
}
.status-container {
  margin-top: 15px;
}
</style>
