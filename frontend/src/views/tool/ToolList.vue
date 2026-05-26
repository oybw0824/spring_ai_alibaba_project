<template>
  <div class="tool-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>Tool列表</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            注册Tool
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" min-width="150" />
        <el-table-column prop="toolType" label="类型" width="120">
          <template #default="{ row }">
            <el-tag>{{ row.toolType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="className" label="类名" min-width="200" show-overflow-tooltip />
        <el-table-column prop="isBuiltin" label="内置" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isBuiltin ? 'success' : 'info'">
              {{ row.isBuiltin ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isEnabled" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isEnabled ? 'success' : 'danger'">
              {{ row.isEnabled ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleTest(row)">测试</el-button>
            <el-button link type="warning" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑Tool' : '注册Tool'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="名称">
          <el-input v-model="form.name" placeholder="请输入名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.toolType" placeholder="请选择类型">
            <el-option label="计算器" value="CALCULATOR" />
            <el-option label="日期时间" value="DATE_TIME" />
            <el-option label="字符串" value="STRING" />
            <el-option label="JSON" value="JSON" />
            <el-option label="文件" value="FILE" />
            <el-option label="数据库" value="DATABASE" />
            <el-option label="HTTP" value="HTTP" />
            <el-option label="文档" value="DOCUMENT" />
            <el-option label="自定义" value="CUSTOM" />
          </el-select>
        </el-form-item>
        <el-form-item label="类名">
          <el-input v-model="form.className" placeholder="完整类名" />
        </el-form-item>
        <el-form-item label="方法名">
          <el-input v-model="form.methodName" placeholder="方法名" />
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
import { toolApi } from '@/api/tool'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref(null)

const form = reactive({
  name: '',
  description: '',
  toolType: '',
  className: '',
  methodName: ''
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await toolApi.list()
    tableData.value = res.data || []
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const handleCreate = () => {
  isEdit.value = false
  Object.assign(form, { name: '', description: '', toolType: '', className: '', methodName: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  currentId.value = row.id
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleTest = async (row) => {
  ElMessage.info('Tool测试功能开发中')
}

const handleSubmit = async () => {
  try {
    if (isEdit.value) {
      await toolApi.update(currentId.value, form)
      ElMessage.success('更新成功')
    } else {
      await toolApi.create(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除?', '删除确认', { type: 'warning' })
    await toolApi.delete(row.id)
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
.tool-list {
  padding: 20px;
}
</style>
