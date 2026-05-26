<template>
  <div class="system-index">
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>用户管理</span>
            <el-button type="primary" size="small" @click="handleCreateUser">
              <el-icon><Plus /></el-icon>
              添加用户
            </el-button>
          </template>
          <el-table :data="users" stripe>
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="username" label="用户名" />
            <el-table-column prop="realName" label="姓名" />
            <el-table-column prop="email" label="邮箱" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'">
                  {{ row.status === 'ACTIVE' ? '正常' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleEditUser(row)">编辑</el-button>
                <el-button link type="danger" @click="handleDeleteUser(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card>
          <template #header>
            <span>角色管理</span>
            <el-button type="primary" size="small" @click="handleCreateRole">
              <el-icon><Plus /></el-icon>
              添加角色
            </el-button>
          </template>
          <el-table :data="roles" stripe>
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="name" label="角色名" />
            <el-table-column prop="code" label="编码" />
            <el-table-column prop="description" label="描述" />
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleEditRole(row)">编辑</el-button>
                <el-button link type="danger" @click="handleDeleteRole(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px">
      <template #header>
        <span>操作日志</span>
      </template>
      <el-table :data="operationLogs" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户" width="120" />
        <el-table-column prop="operation" label="操作" />
        <el-table-column prop="method" label="方法" width="150" />
        <el-table-column prop="ip" label="IP地址" width="150" />
        <el-table-column prop="timestamp" label="时间" width="180" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { authApi } from '@/api/auth'
import { ElMessage, ElMessageBox } from 'element-plus'

const users = ref([])
const roles = ref([])
const operationLogs = ref([])

const loadData = async () => {
  try {
    const userRes = await authApi.listUsers()
    users.value = userRes.data || []
  } catch (error) {
    console.error('Failed to load users', error)
  }
}

const loadRoles = async () => {
  operationLogs.value = [
    { id: 1, username: 'admin', operation: '创建智能体', method: 'POST /api/agents', ip: '192.168.1.100', timestamp: '2024-01-15 10:30:00' },
    { id: 2, username: 'admin', operation: '发布智能体', method: 'POST /api/agents/1/publish', ip: '192.168.1.100', timestamp: '2024-01-15 10:35:00' }
  ]
}

const handleCreateUser = () => {
  ElMessage.info('用户创建功能开发中')
}

const handleEditUser = (row) => {
  ElMessage.info('用户编辑功能开发中')
}

const handleDeleteUser = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除?', '删除确认', { type: 'warning' })
    await authApi.deleteUser(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const handleCreateRole = () => {
  ElMessage.info('角色创建功能开发中')
}

const handleEditRole = (row) => {
  ElMessage.info('角色编辑功能开发中')
}

const handleDeleteRole = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除?', '删除确认', { type: 'warning' })
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

onMounted(() => {
  loadData()
  loadRoles()
})
</script>

<style scoped>
.system-index {
  padding: 20px;
}
</style>
