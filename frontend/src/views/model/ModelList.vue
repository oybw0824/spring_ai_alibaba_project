<template>
  <div class="model-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>本地模型列表</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            添加模型
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" min-width="150" />
        <el-table-column prop="modelType" label="类型" width="120" />
        <el-table-column prop="baseUrl" label="服务地址" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isPrimary" label="主模型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isPrimary ? 'success' : 'info'">
              {{ row.isPrimary ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="callCount" label="调用次数" width="100" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button link type="success" @click="handleStart(row)" v-if="row.status === 'STOPPED'">启动</el-button>
            <el-button link type="danger" @click="handleStop(row)" v-if="row.status === 'RUNNING'">停止</el-button>
            <el-button link type="warning" @click="handleRestart(row)" v-if="row.status === 'RUNNING'">重启</el-button>
            <el-button link type="info" @click="handleSwitchPrimary(row)" v-if="!row.isPrimary">设为主</el-button>
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑模型' : '添加模型'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="名称">
          <el-input v-model="form.name" placeholder="请输入名称" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.modelType" placeholder="选择类型">
            <el-option label="Ollama" value="ollama" />
            <el-option label="vLLM" value="vllm" />
          </el-select>
        </el-form-item>
        <el-form-item label="服务地址">
          <el-input v-model="form.baseUrl" placeholder="http://localhost:11434" />
        </el-form-item>
        <el-form-item label="温度">
          <el-slider v-model="form.temperature" :min="0" :max="2" :step="0.1" show-input />
        </el-form-item>
        <el-form-item label="Top P">
          <el-slider v-model="form.topP" :min="0" :max="1" :step="0.1" show-input />
        </el-form-item>
        <el-form-item label="最大Token">
          <el-input-number v-model="form.maxTokens" :min="100" :max="8192" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { modelApi } from '@/api/model'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref(null)

const form = reactive({
  name: '',
  modelType: 'ollama',
  baseUrl: 'http://localhost:11434',
  temperature: 0.7,
  topP: 0.9,
  maxTokens: 2048
})

const getStatusType = (status) => {
  const map = { STOPPED: 'info', STARTING: 'warning', RUNNING: 'success', ERROR: 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { STOPPED: '已停止', STARTING: '启动中', RUNNING: '运行中', ERROR: '错误' }
  return map[status] || status
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await modelApi.list()
    tableData.value = res.data || []
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const handleCreate = () => {
  isEdit.value = false
  Object.assign(form, { name: '', modelType: 'ollama', baseUrl: 'http://localhost:11434', temperature: 0.7, topP: 0.9, maxTokens: 2048 })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  currentId.value = row.id
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleSubmit = async () => {
  try {
    if (isEdit.value) {
      await modelApi.update(currentId.value, form)
      ElMessage.success('更新成功')
    } else {
      await modelApi.create(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleStart = async (row) => {
  try {
    await modelApi.start(row.id)
    ElMessage.success('启动命令已发送')
    loadData()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleStop = async (row) => {
  try {
    await modelApi.stop(row.id)
    ElMessage.success('停止命令已发送')
    loadData()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleRestart = async (row) => {
  try {
    await modelApi.restart(row.id)
    ElMessage.success('重启命令已发送')
    loadData()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleSwitchPrimary = async (row) => {
  try {
    await modelApi.switchPrimary(row.id)
    ElMessage.success('已设为主模型')
    loadData()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.model-list {
  padding: 20px;
}
</style>
