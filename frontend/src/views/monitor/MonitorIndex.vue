<template>
  <div class="monitor-index">
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card>
          <template #header>
            <span>调用统计</span>
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              style="float: right"
              @change="loadCallStats"
            />
          </template>
          <div ref="callChartRef" style="height: 300px"></div>
        </el-card>

        <el-card style="margin-top: 20px">
          <template #header>
            <span>响应时间监控</span>
          </template>
          <div ref="responseChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card>
          <template #header>
            <span>系统资源</span>
          </template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="CPU">
              <el-progress :percentage="system.cpu" :color="getResourceColor(system.cpu)" />
            </el-descriptions-item>
            <el-descriptions-item label="内存">
              <el-progress :percentage="system.memory" :color="getResourceColor(system.memory)" />
            </el-descriptions-item>
            <el-descriptions-item label="磁盘">
              <el-progress :percentage="system.disk" :color="getResourceColor(system.disk)" />
            </el-descriptions-item>
            <el-descriptions-item label="GPU">
              <el-progress :percentage="system.gpu || 0" :color="getResourceColor(system.gpu || 0)" />
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-card style="margin-top: 20px">
          <template #header>
            <span>Token消耗</span>
          </template>
          <div ref="tokenChartRef" style="height: 200px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px">
      <template #header>
        <span>日志查询</span>
      </template>
      <el-form inline>
        <el-form-item label="关键词">
          <el-input v-model="logQuery.keyword" placeholder="搜索关键词" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchLogs">查询</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="logs" stripe>
        <el-table-column prop="timestamp" label="时间" width="180" />
        <el-table-column prop="level" label="级别" width="80">
          <template #default="{ row }">
            <el-tag :type="getLevelType(row.level)">{{ row.level }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="message" label="消息" min-width="400" show-overflow-tooltip />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import * as echarts from 'echarts'
import { monitorApi } from '@/api/monitor'

const dateRange = ref([])
const system = reactive({ cpu: 0, memory: 0, disk: 0, gpu: 0 })
const logs = ref([])
const logQuery = reactive({ keyword: '' })

const callChartRef = ref(null)
const responseChartRef = ref(null)
const tokenChartRef = ref(null)

const getResourceColor = (value) => {
  if (value < 60) return '#67c23a'
  if (value < 80) return '#e6a23c'
  return '#f56c6c'
}

const getLevelType = (level) => {
  const map = { INFO: 'success', WARN: 'warning', ERROR: 'danger', DEBUG: 'info' }
  return map[level] || 'info'
}

const loadCallStats = async () => {
  try {
    const params = {}
    if (dateRange.value && dateRange.value.length === 2) {
      params.startTime = dateRange.value[0].toISOString()
      params.endTime = dateRange.value[1].toISOString()
    }
    const res = await monitorApi.getCallStats(params)

    if (callChartRef.value) {
      const chart = echarts.init(callChartRef.value)
      chart.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: res.hours || [] },
        yAxis: { type: 'value' },
        series: [{ data: res.data || [], type: 'bar', areaStyle: {} }]
      })
    }
  } catch (error) {
    console.error('Failed to load call stats', error)
  }
}

const loadResponseTime = async () => {
  try {
    const res = await monitorApi.getResponseTime({})

    if (responseChartRef.value) {
      const chart = echarts.init(responseChartRef.value)
      chart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['P50', 'P95', 'P99'] },
        xAxis: { type: 'category', data: res.hours || [] },
        yAxis: { type: 'value', name: 'ms' },
        series: [
          { name: 'P50', type: 'line', data: res.p50 || [] },
          { name: 'P95', type: 'line', data: res.p95 || [] },
          { name: 'P99', type: 'line', data: res.p99 || [] }
        ]
      })
    }
  } catch (error) {
    console.error('Failed to load response time', error)
  }
}

const loadTokenUsage = async () => {
  try {
    const res = await monitorApi.getTokenUsage({})

    if (tokenChartRef.value) {
      const chart = echarts.init(tokenChartRef.value)
      chart.setOption({
        tooltip: { trigger: 'item' },
        series: [{ type: 'pie', radius: '70%', data: res.data || [] }]
      })
    }
  } catch (error) {
    console.error('Failed to load token usage', error)
  }
}

const loadSystemResource = async () => {
  try {
    const res = await monitorApi.getSystemResource()
    Object.assign(system, res)
  } catch (error) {
    console.error('Failed to load system resource', error)
  }
}

const searchLogs = async () => {
  try {
    const res = await monitorApi.searchLogs({ keyword: logQuery.keyword, page: 1, size: 20 })
    logs.value = res.data || []
  } catch (error) {
    console.error('Failed to search logs', error)
  }
}

onMounted(() => {
  loadCallStats()
  loadResponseTime()
  loadTokenUsage()
  loadSystemResource()
  searchLogs()
})
</script>

<style scoped>
.monitor-index {
  padding: 20px;
}
</style>
