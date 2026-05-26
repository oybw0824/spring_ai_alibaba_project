<template>
  <div class="rag-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>知识库列表</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            创建知识库
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" min-width="150" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="documentCount" label="文档数" width="100" />
        <el-table-column prop="chunkCount" label="切片数" width="100" />
        <el-table-column prop="embeddingModel" label="Embedding模型" width="150" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleUpload(row)">上传</el-button>
            <el-button link type="info" @click="handleProcess(row)">处理</el-button>
            <el-button link type="warning" @click="handleRebuild(row)">重建</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="创建知识库" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="名称">
          <el-input v-model="form.name" placeholder="请输入名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="Embedding模型">
          <el-select v-model="form.embeddingModel" placeholder="选择模型">
            <el-option label="bge-m3" value="bge-m3" />
            <el-option label="text2vec" value="text2vec" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="uploadDialogVisible" title="上传文档" width="400px">
      <el-upload
        ref="uploadRef"
        :auto-upload="false"
        :limit="10"
        accept=".pdf,.doc,.docx,.txt"
        drag
      >
        <el-icon><Upload /></el-icon>
        <span>将文件拖到此处，或<em>点击上传</em></span>
      </el-upload>
      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleFileUpload">上传</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ragApi } from '@/api/rag'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const uploadDialogVisible = ref(false)
const currentRagId = ref(null)
const uploadRef = ref(null)

const form = reactive({
  name: '',
  description: '',
  embeddingModel: 'bge-m3'
})

const getStatusType = (status) => {
  const map = { PENDING: 'info', PROCESSING: 'warning', READY: 'success', ERROR: 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { PENDING: '待处理', PROCESSING: '处理中', READY: '就绪', ERROR: '错误' }
  return map[status] || status
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await ragApi.list()
    tableData.value = res.data || []
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const handleCreate = () => {
  Object.assign(form, { name: '', description: '', embeddingModel: 'bge-m3' })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  try {
    await ragApi.create(form)
    ElMessage.success('创建成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleUpload = (row) => {
  currentRagId.value = row.id
  uploadDialogVisible.value = true
}

const handleFileUpload = async () => {
  ElMessage.info('文件上传功能开发中')
  uploadDialogVisible.value = false
}

const handleProcess = async (row) => {
  try {
    await ragApi.processDocuments(row.id)
    ElMessage.success('处理任务已启动')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleRebuild = async (row) => {
  try {
    await ElMessageBox.confirm('确认重建索引?', '重建确认', { type: 'warning' })
    await ragApi.rebuildIndex(row.id)
    ElMessage.success('重建任务已启动')
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('操作失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除?', '删除确认', { type: 'warning' })
    await ragApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.rag-list {
  padding: 20px;
}
</style>
