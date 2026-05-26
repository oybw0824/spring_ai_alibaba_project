<template>
  <div class="agent-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>智能体列表</span>
          <el-button type="primary" @click="$router.push('/agents/create')">
            <el-icon><Plus /></el-icon>
            创建智能体
          </el-button>
        </div>
      </template>

      <el-form inline @submit.prevent="loadData">
        <el-form-item label="名称">
          <el-input v-model="query.name" placeholder="智能体名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable>
            <el-option label="草稿" value="DRAFT" />
            <el-option label="测试" value="TESTING" />
            <el-option label="已发布" value="PUBLISHED" />
            <el-option label="已下线" value="OFFLINE" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" min-width="150" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="versionCount" label="版本" width="80" />
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="success" @click="handlePublish(row)" v-if="row.status !== 'PUBLISHED'">发布</el-button>
            <el-button link type="warning" @click="handleOffline(row)" v-if="row.status === 'PUBLISHED'">下线</el-button>
            <el-button link type="info" @click="handleClone(row)">克隆</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadData"
        @current-change="loadData"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { agentApi } from '@/api/agent'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const query = reactive({ name: '', status: '' })
const pagination = reactive({ page: 1, size: 10, total: 0 })

const loadData = async () => {
  loading.value = true
  try {
    const res = await agentApi.list(query)
    tableData.value = res.data || []
    pagination.total = res.total || 0
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  query.name = ''
  query.status = ''
  loadData()
}

const getStatusType = (status) => {
  const map = { DRAFT: 'info', TESTING: 'warning', PUBLISHED: 'success', OFFLINE: 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { DRAFT: '草稿', TESTING: '测试', PUBLISHED: '已发布', OFFLINE: '已下线' }
  return map[status] || status
}

const handleEdit = (row) => {
  router.push(`/agents/create?id=${row.id}`)
}

const handlePublish = async (row) => {
  try {
    await ElMessageBox.confirm('确认发布该智能体?', '发布确认')
    await agentApi.publish(row.id)
    ElMessage.success('发布成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('发布失败')
  }
}

const handleOffline = async (row) => {
  try {
    await ElMessageBox.confirm('确认下线该智能体?', '下线确认')
    await agentApi.offline(row.id)
    ElMessage.success('下线成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('下线失败')
  }
}

const handleClone = async (row) => {
  try {
    await ElMessageBox.prompt('请输入新名称', '克隆智能体', { confirmButtonText: '确定', cancelButtonText: '取消' })
      .then(async ({ value }) => {
        await agentApi.clone(row.id, value)
        ElMessage.success('克隆成功')
        loadData()
      })
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('克隆失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该智能体?', '删除确认', { type: 'warning' })
    await agentApi.delete(row.id)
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
.agent-list {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
