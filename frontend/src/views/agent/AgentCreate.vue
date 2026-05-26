<template>
  <div class="agent-create">
    <el-card>
      <template #header>
        <span>{{ isEdit ? '编辑智能体' : '创建智能体' }}</span>
      </template>

      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入智能体名称" />
        </el-form-item>

        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>

        <el-form-item label="系统提示词" prop="systemPrompt">
          <el-input v-model="form.systemPrompt" type="textarea" :rows="6" placeholder="定义智能体的行为和能力" />
        </el-form-item>

        <el-form-item label="本地模型" prop="localModelId">
          <el-select v-model="form.localModelId" placeholder="请选择模型">
            <el-option v-for="model in models" :key="model.id" :label="model.name" :value="model.id" />
          </el-select>
        </el-form-item>

        <el-form-item label="关联Skill">
          <el-select v-model="form.skillIds" multiple placeholder="请选择Skill" style="width: 100%">
            <el-option v-for="skill in skills" :key="skill.id" :label="skill.name" :value="skill.id" />
          </el-select>
        </el-form-item>

        <el-form-item label="关联Tool">
          <el-select v-model="form.toolIds" multiple placeholder="请选择Tool" style="width: 100%">
            <el-option v-for="tool in tools" :key="tool.id" :label="tool.name" :value="tool.id" />
          </el-select>
        </el-form-item>

        <el-form-item label="关联知识库">
          <el-select v-model="form.ragIds" multiple placeholder="请选择知识库" style="width: 100%">
            <el-option v-for="rag in rags" :key="rag.id" :label="rag.name" :value="rag.id" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="saving">
            {{ isEdit ? '保存' : '创建' }}
          </el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { agentApi } from '@/api/agent'
import { skillApi } from '@/api/skill'
import { toolApi } from '@/api/tool'
import { ragApi } from '@/api/rag'
import { modelApi } from '@/api/model'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const saving = ref(false)
const isEdit = computed(() => !!route.query.id)

const models = ref([])
const skills = ref([])
const tools = ref([])
const rags = ref([])

const form = reactive({
  name: '',
  description: '',
  systemPrompt: '',
  localModelId: null,
  skillIds: [],
  toolIds: [],
  ragIds: []
})

const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  systemPrompt: [{ required: true, message: '请输入系统提示词', trigger: 'blur' }]
}

const loadLookupData = async () => {
  try {
    const [modelRes, skillRes, toolRes, ragRes] = await Promise.all([
      modelApi.list(),
      skillApi.list(),
      toolApi.list(),
      ragApi.list()
    ])
    models.value = modelRes.data || []
    skills.value = skillRes.data || []
    tools.value = toolRes.data || []
    rags.value = ragRes.data || []
  } catch (error) {
    console.error('Failed to load lookup data', error)
  }
}

const loadAgentData = async (id) => {
  try {
    const agent = await agentApi.getById(id)
    Object.assign(form, {
      name: agent.name,
      description: agent.description,
      systemPrompt: agent.systemPrompt,
      localModelId: agent.localModelId,
      skillIds: agent.skillIds ? JSON.parse(agent.skillIds) : [],
      toolIds: agent.toolIds ? JSON.parse(agent.toolIds) : [],
      ragIds: agent.ragIds ? JSON.parse(agent.ragIds) : []
    })
  } catch (error) {
    ElMessage.error('加载智能体信息失败')
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const data = {
      ...form,
      skillIds: JSON.stringify(form.skillIds),
      toolIds: JSON.stringify(form.toolIds),
      ragIds: JSON.stringify(form.ragIds)
    }

    if (isEdit.value) {
      await agentApi.update(route.query.id, data)
      ElMessage.success('保存成功')
    } else {
      await agentApi.create(data)
      ElMessage.success('创建成功')
    }
    router.push('/agents')
  } catch (error) {
    ElMessage.error('操作失败')
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  await loadLookupData()
  if (isEdit.value) {
    await loadAgentData(route.query.id)
  }
})
</script>

<style scoped>
.agent-create {
  padding: 20px;
  max-width: 800px;
}
</style>
