<template>
  <div class="api-item-card">
    <div class="api-item-header">
      <div class="api-info">
        <span class="api-name">{{ item.name }}</span>
        <el-tag size="small" type="primary" effect="plain">API</el-tag>
      </div>
    </div>

    <div class="api-value-box">
      <code class="api-value">{{ item.value }}</code>
    </div>

    <div class="api-actions">
      <el-tooltip v-if="item.to" :content="item.to.desc" placement="top">
        <el-button
            type="success"
            size="small"
            :icon="Position"
            @click="item.to.click(item.to.value)"
            class="action-btn"
        >
          {{ item.to.text }}
        </el-button>
      </el-tooltip>

      <el-tooltip v-if="item.auth_copy" content="复制到剪贴板" placement="top">
        <el-button
            type="primary"
            size="small"
            :icon="DocumentCopy"
            @click="CopyToClipboard(item.value)"
            class="action-btn"
        >
          复制
        </el-button>
      </el-tooltip>
    </div>
  </div>
</template>

<script setup>
import {Position, DocumentCopy} from '@element-plus/icons-vue'
import {CopyToClipboard} from "@utils/local.js";

defineProps({
  /** API 项：{ name, value, auth_copy, to } */
  item: {type: Object, required: true},
})
</script>

<style scoped lang="scss">
.api-item-card {
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-left: 3px solid #409eff;
  border-radius: 12px;
  padding: 20px;
  transition: all 0.3s ease;

  &:hover {
    background: rgba(255, 255, 255, 0.09);
    border-left-color: #7dd3fc;
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.35);
  }
}

.api-item-header {
  margin-bottom: 12px;
}

.api-info {
  display: flex;
  align-items: center;
  gap: 12px;

  :deep(.el-tag) {
    background: rgba(64, 158, 255, 0.15);
    border-color: rgba(64, 158, 255, 0.4);
    color: #7dd3fc;
  }
}

.api-name {
  font-size: 1.1rem;
  font-weight: 600;
  color: #e5e7eb;
}

.api-value-box {
  background: rgba(0, 0, 0, 0.35);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 8px;
  padding: 16px;
  margin: 12px 0;
  overflow-x: auto;
  scrollbar-width: none;
  -ms-overflow-style: none;

  &::-webkit-scrollbar {
    display: none;
  }
}

.api-value {
  color: #7dd3fc;
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 0.95rem;
  line-height: 1.6;
  word-break: break-all;
}

.api-actions {
  display: flex;
  gap: 12px;
  margin-top: 16px;
}

.action-btn {
  flex: 1;
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.35);
  }
}
</style>