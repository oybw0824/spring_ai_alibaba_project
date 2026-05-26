<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon agents"><el-icon size="30"><Robot /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.agents }}</div>
            <div class="stat-label">智能体数量</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon skills"><el-icon size="30"><Connection /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.skills }}</div>
            <div class="stat-label">Skill数量</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon calls"><el-icon size="30"><ChatDotRound /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.calls }}</div>
            <div class="stat-label">今日调用次数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon tokens"><el-icon size="30"><Coin /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.tokens }}</div>
            <div class="stat-label">Token消耗</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>调用趋势</span>
          </template>
          <div ref="callChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>智能体分布</span>
          </template>
          <div ref="agentChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>系统资源</span>
          </template>
          <el-descriptions :column="4" border>
            <el-descriptions-item label="CPU使用率">{{ system.cpu }}%</el-descriptions-item>
            <el-descriptions-item label="内存使用率">{{ system.memory }}%</el-descriptions-item>
            <el-descriptions-item label="磁盘使用率">{{ system.disk }}%</el-descriptions-item>
            <el-descriptions-item label="运行时间">{{ system.uptime }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import * as echarts from 'echarts'
import { monitorApi } from '@/api/monitor'

const stats = reactive({
  agents: 0,
  skills: 0,
  calls: 0,
  tokens: 0
})

const system = reactive({
  cpu: 0,
  memory: 0,
  disk: 0,
  uptime: '0小时'
})

const callChartRef = ref(null)
const agentChartRef = ref(null)

onMounted(async () => {
  try {
    const overview = await monitorApi.getOverview()
    Object.assign(stats, overview.stats || {})
    Object.assign(system, overview.system || {})

    if (callChartRef.value) {
      const callChart = echarts.init(callChartRef.value)
      callChart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['调用次数', 'Token消耗'] },
        xAxis: { type: 'category', data: overview.hours || [] },
        yAxis: [
          { type: 'value', name: '调用次数' },
          { type: 'value', name: 'Token' }
        ],
        series: [
          { name: '调用次数', type: 'line', data: overview.callData || [] },
          { name: 'Token消耗', type: 'line', yAxisIndex: 1, data: overview.tokenData || [] }
        ]
      })
    }

    if (agentChartRef.value) {
      const agentChart = echarts.init(agentChartRef.value)
      agentChart.setOption({
        tooltip: { trigger: 'item' },
        legend: { bottom: 0 },
        series: [{
          type: 'pie',
          radius: ['40%', '70%'],
          data: overview.agentDist || []
        }]
      })
    }
  } catch (error) {
    console.error('Failed to load dashboard data', error)
  }
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
}

.stat-icon.agents { background-color: #409eff; color: #fff; }
.stat-icon.skills { background-color: #67c23a; color: #fff; }
.stat-icon.calls { background-color: #e6a23c; color: #fff; }
.stat-icon.tokens { background-color: #f56c6c; color: #fff; }

.stat-value {
  font-size: 28px;
  font-weight: bold;
}

.stat-label {
  color: #909399;
  font-size: 14px;
  margin-top: 5px;
}
</style>
