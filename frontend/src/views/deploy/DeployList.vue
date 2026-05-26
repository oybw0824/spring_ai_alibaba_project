<template>
  <div class="deploy-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>API部署列表</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            创建API
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="apiName" label="API名称" min-width="150" />
        <el-table-column prop="apiPath" label="路径" min-width="200" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="rateLimit" label="限流" width="80" />
        <el-table-column prop="callCount" label="调用次数" width="100" />
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <el-button link type="success" @click="handlePublish(row)" v-if="row.status === 'DRAFT'">发布</el-button>
            <el-button link type="warning" @click="handleGray(row)" v-if="row.status === 'PUBLISHED'">灰度</el-button>
            <el-button link type="danger" @click="handleOffline(row)" v-if="row.status === 'PUBLISHED' || row.status === 'GRAY'">下线</el-button>
            <el-button link type="info" @click="handleGenerateKey(row)">Key</el-button>
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑API' : '创建API'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="API名称">
          <el-input v-model="form.apiName" placeholder="请输入名称" />
        </el-form-item>
        <el-form-item label="关联智能体">
          <el-select v-model="form.agentId" placeholder="选择智能体">
            <el-option v-for="agent in agents" :key="agent.id" :label="agent.name" :value="agent.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="路径">
          <el-input v-model="form.apiPath" placeholder="/api/agent/xxx" />
        </el-form-item>
        <el-form-item label="限流">
          <el-input-number v-model="form.rateLimit" :min="1" :max="10000" />
        </el-form-item>
        <el-form-item label="白名单">
          <el-input v-model="form.whitelist" type="textarea" :rows="2" placeholder="IP白名单，逗号分隔" />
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
import { deployApi } from '@/api/deploy'
import { agentApi } from '@/api/agent'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const agents = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref(null)

const form = reactive({
  apiName: '',
  agentId: null,
  apiPath: '',
  rateLimit: 100,
  whitelist: ''
})

const getStatusType = (status) => {
  const map = { DRAFT: 'info', PUBLISHED: 'success', GRAY: 'warning', OFFLINE: 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { DRAFT: '草稿', PUBLISHED: '已发布', GRAY: '灰度', OFFLINE: '已下线' }
  return map[status] || status
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await deployApi.list()
    tableData.value = res.data || []
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const loadAgents = async () => {
  try {
    const res = await agentApi.list()
    agents.value = res.data || []
  } catch (error) {
    console.error('Failed to load agents', error)
  }
}

const handleCreate = () => {
  isEdit.value = false
  Object.assign(form, { apiName: '', agentId: null, apiPath: '', rateLimit: 100, whitelist: '' })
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
      await deployApi.update(currentId.value, form)
      ElMessage.success('更新成功')
    } else {
      await deployApi.create(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handlePublish = async (row) => {
  try {
    await deployApi.publish(row.id)
    ElMessage.success('发布成功')
    loadData()
  } catch (error) {
    ElMessage.error('发布失败')
  }
}

const handleGray = async (row) => {
  ElMessage.info('灰度发布功能开发中')
}

const handleOffline = async (row) => {
  try {
    await ElMessageBox.confirm('确认下线?', '下线确认', { type: 'warning' })
    await deployApi.offline(row.id)
    ElMessage.success('下线成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('下线失败')
  }
}

const handleGenerateKey = async (row) => {
  try {
    const key = await deployApi.generateKey(row.id)
    ElMessageBox.alert(`API Key: ${key}`, '生成成功')
  } catch (error) {
    ElMessage.error('生成失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除?', '删除确认', { type: 'warning' })
    await deployApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

onMounted(() => {
  loadData()
  loadAgents()
})
</script>

<style scoped>
.deploy-list {
  padding: 20px;
}
</style>
