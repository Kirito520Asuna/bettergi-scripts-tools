<template>
  <SettingCard class="system-info-card" title="系统信息" icon="💻">
    <template #actions>
      <el-button
          type="success"
          size="small"
          @click="loadSystemInfo"
          :loading="!systemInfo"
          class="refresh-button"
          round
      >
        <span class="button-icon" :class="{ 'rotating': !systemInfo }">↻</span>
        <span class="button-text">刷新</span>
      </el-button>
      <el-switch
          v-model="autoRefresh"
          @change="toggleAutoRefresh"
          active-text="自动刷新"
          style="margin-right: 12px; color: #ca8a04"
      />
    </template>

    <div v-if="systemInfoList.length > 0" class="host-tabs">
      <div
          v-for="(info, index) in systemInfoList"
          :key="index"
          class="host-tab"
          :class="{ 'active': activeHostIndex === index }"
          @click="switchHost(index)"
      >
        <span class="host-tab-icon">🖥️</span>
        <span class="host-tab-name">{{ info.hostName || `主机 ${index + 1}` }}</span>
      </div>
    </div>
    <div v-if="systemInfo" class="system-info-content">
      <div class="info-row">
        <span class="info-label">主机名:</span>
        <span class="info-value">{{ systemInfo.hostName }}</span>
      </div>
      <div class="info-row">
        <span class="info-label">IP 地址:</span>
        <span class="info-value">{{ systemInfo.ipAddress }}</span>
      </div>
      <div class="info-row">
        <span class="info-label">操作系统:</span>
        <span class="info-value">{{ systemInfo.osName }} {{ systemInfo.osVersion }}</span>
      </div>
      <div class="info-row">
        <span class="info-label">系统架构:</span>
        <span class="info-value">{{ systemInfo.osArch }}</span>
      </div>
      <div class="info-row">
        <span class="info-label">JVM:</span>
        <span class="info-value">{{ systemInfo.jvmName }} {{ systemInfo.jvmVersion }}</span>
      </div>
      <div class="info-row">
        <span class="info-label">启动时间:</span>
        <span class="info-value">{{ systemInfo.jvmStartTime }}</span>
      </div>
      <div class="info-row">
        <span class="info-label">运行时长:</span>
        <span class="info-value uptime-value">{{ formatUptime(systemInfo.jvmUptimeSeconds) }}</span>
      </div>
      <div class="info-row">
        <span class="info-label">CPU 核心:</span>
        <span class="info-value">{{ systemInfo.cpuCores }} 核</span>
      </div>
      <div class="info-row">
        <span class="info-label">内存使用:</span>
        <span class="info-value memory-usage">
          {{ systemInfo.heapUsedMB }} MB / {{ systemInfo.heapMaxMB }} MB
        </span>
      </div>
      <el-progress
          :percentage="Math.round((systemInfo.heapUsedMB / systemInfo.heapMaxMB) * 100)"
          :color="getMemoryColor"
          :stroke-width="8"
          :show-text="false"
      />
    </div>
    <div v-else class="loading-system-info">
      <div class="spinner-small"></div>
      <p>加载中...</p>
    </div>
  </SettingCard>
</template>

<script setup>
import {onMounted, onUnmounted, ref} from "vue";
import {ElMessage} from "element-plus";
import {getAllSystemInfo} from "@api/web/web.js";
import SettingCard from "./SettingCard.vue";

let refreshTimer = null
const systemInfo = ref(null)
const autoRefresh = ref(false)
const systemInfoList = ref([])
const activeHostIndex = ref(0)
const loading = ref(false)

const loadSystemInfo = async () => {
  // 防重叠：自动刷新间隔与慢加载并发时会叠加请求循环
  if (loading.value) return
  loading.value = true
  try {
    const response = await getAllSystemInfo()
    systemInfoList.value = response
    systemInfo.value = systemInfoList.value[activeHostIndex.value];
  } catch (error) {
    console.error('获取系统信息失败:', error);
  } finally {
    loading.value = false
  }
}

const switchHost = (index) => {
  activeHostIndex.value = index;
  systemInfo.value = systemInfoList.value[index];
}

const toggleAutoRefresh = () => {
  if (autoRefresh.value) {
    loadSystemInfo()
    refreshTimer = setInterval(() => {
      loadSystemInfo()
    }, 5000)
    ElMessage.success('已开启自动刷新')
  } else {
    if (refreshTimer) {
      clearInterval(refreshTimer)
      refreshTimer = null
    }
    ElMessage.info('已关闭自动刷新')
  }
}

const formatUptime = (seconds) => {
  if (!seconds) return '0 秒'
  const days = Math.floor(seconds / 86400)
  const hours = Math.floor((seconds % 86400) / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  const secs = seconds % 60

  let result = ''
  if (days > 0) result += `${days}天 `
  if (hours > 0) result += `${hours}小时 `
  if (minutes > 0) result += `${minutes}分 `
  result += `${secs}秒`

  return result
}

const getMemoryColor = (value) => {
  if (value < 60) return '#67c23a'
  if (value < 80) return '#e6a23c'
  return '#f56c6c'
}

onMounted(loadSystemInfo)
onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
})
</script>

<style scoped lang="scss">
.system-info-card {
  grid-column: span 2;
  max-width: 100%;
  margin-bottom: 10px;
}

.system-info-content {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
}

.info-row {
  display: flex;
  flex-direction: column;
  padding: 12px;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-radius: 10px;
  border-left: 4px solid #667eea;
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(102, 126, 234, 0.2);
  }
}

.info-label {
  font-size: 13px;
  color: #7f8c8d;
  margin-bottom: 6px;
  font-weight: 500;
}

.info-value {
  font-size: 15px;
  color: #2c3e50;
  font-weight: 600;
}

.uptime-value {
  color: #667eea;
  font-size: 16px;
}

.memory-usage {
  color: #e74c3c;
  font-size: 14px;
}

.loading-system-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: #7f8c8d;
}

.spinner-small {
  width: 30px;
  height: 30px;
  border: 3px solid #f3f3f3;
  border-top: 3px solid #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 15px;
}

.button-icon {
  display: inline-block;
  margin-right: 6px;
  font-size: 16px;
  transition: transform 0.3s ease;

  &.rotating {
    animation: rotate 1s linear infinite;
  }
}

.button-text {
  letter-spacing: 1px;
}

.host-tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 2px solid #e9ecef;
  overflow-x: auto;
}

.host-tab {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
  white-space: nowrap;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(102, 126, 234, 0.2);
    border-color: #667eea;
  }

  &.active {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
    border-color: #667eea;
    box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
  }
}

.host-tab-icon {
  font-size: 18px;
}

.host-tab-name {
  font-size: 14px;
  font-weight: 600;
}

:deep(.el-switch) {
  --el-switch-on-color: rgba(255, 255, 255, 0.5);
  --el-switch-off-color: rgba(255, 255, 255, 0.3);
}

:deep(.el-switch__label) {
  color: white;
  font-size: 13px;
  font-weight: 600;
}

:deep(.el-switch.is-checked .el-switch__label) {
  color: white;
}

:deep(.el-switch__core) {
  border: 2px solid rgba(255, 255, 255, 0.5);
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

@media (max-width: 768px) {
  .system-info-card {
    grid-column: span 1;
    width: 100%;
    margin-bottom: 8px;
  }

  .system-info-content {
    grid-template-columns: 1fr;
    gap: 10px;
  }

  .host-tabs {
    gap: 8px;
    margin-bottom: 15px;
  }

  .host-tab {
    padding: 8px 15px;
    font-size: 13px;
  }

  .info-row {
    padding: 10px;
  }
}

@media (max-width: 480px) {
  .host-tab {
    padding: 8px 12px;
    font-size: 12px;
  }

  .host-tab-icon {
    font-size: 16px;
  }

  .info-label {
    font-size: 12px;
  }

  .info-value {
    font-size: 14px;
  }
}
</style>