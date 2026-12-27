<template>
  <el-dialog
      v-if="visible"
      v-model="visible"
      :width="dialogWidth"
      :close-on-click-modal="false"
      append-to-body
      class="api-config-dialog config-edit-sub-dialog"
  >
    <template #header>
      <div class="dialog-header">
        <el-icon>
          <Connection/>
        </el-icon>
        <span>JS 及配置 API</span>
      </div>
    </template>
    <div class="api-dialog-content">
      <div class="api-grid">
        <div class="api-item" v-for="(item,index) in apiList" :key="index">
          <div class="api-item-header">
            <span class="api-name">{{ item.name }}</span>
            <el-tag size="small" type="info" effect="plain">API {{ index + 1 }}</el-tag>
          </div>
          <div class="api-value-container">
            <code class="api-value">{{ item.value }}</code>
          </div>
          <div class="api-actions" v-if="item.to || item.auth_copy">
            <el-tooltip v-if="item.to" :content="item.to.desc" placement="top">
              <el-button
                  type="primary"
                  size="small"
                  icon="Link"
                  @click="item.to.click(item.to.value)"
              >
                {{ item.to.text }}
              </el-button>
            </el-tooltip>
            <el-tooltip v-if="item.auth_copy" content="复制到剪贴板" placement="top">
              <el-button
                  type="success"
                  size="small"
                  icon="DocumentCopy"
                  @click="copyToClipboard(item.value)"
              >
                复制
              </el-button>
            </el-tooltip>
          </div>
        </div>
      </div>
      <div v-if="!apiList || apiList.length === 0" class="empty-state">
        <el-empty description="暂无可用 API" :image-size="80"/>
      </div>
    </div>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="visible = false">关闭</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import {computed} from 'vue'
import {CopyToClipboard} from "@utils/local.js";

defineProps({
  /** API 列表：[{ name, value, auth_copy, to }] */
  apiList: {type: Array, default: () => []},
})
const visible = defineModel({type: Boolean, default: false})

/** 弹窗宽度：小屏自适应 */
const dialogWidth = computed(() => {
  if (typeof window !== 'undefined') {
    return window.innerWidth <= 768 ? '90%' : '680px'
  }
  return '680px'
})

/**
 * 复制文本到剪贴板
 * @param {string} text 待复制文本
 * @returns {void}
 */
const copyToClipboard = (text) => {
  CopyToClipboard(text)
};
</script>

<style scoped lang="scss">
/* 隐藏所有滚动条，但保持可滚动功能 */
* {
  -ms-overflow-style: none !important;
  scrollbar-width: none !important;
}

*::-webkit-scrollbar {
  display: none !important;
  width: 0 !important;
  height: 0 !important;
}

.dialog-header {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #1d4ed8;
  font-size: 1rem;
  font-weight: 700;

  .el-icon {
    color: #18c3e8;
    font-size: 1.2rem;
  }
}

.api-dialog-content {
  max-height: calc(90vh - 220px);
  padding: 2px 0;
  overflow-y: auto;
}

.api-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

/* API 卡片：ConfigCard 同源的浅灰底 + 青蓝描边 */
.api-item {
  display: flex;
  flex-direction: column;
  min-width: 0;
  overflow: hidden;
  padding: 10px 12px 10px 14px;
  border: 1px solid #cbd5e1;
  border-left: 3px solid #3b82f6;
  border-radius: 10px;
  background: linear-gradient(135deg, rgba(248, 250, 252, 0.95), rgba(238, 246, 250, 0.95));
  box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.04), 0 1px 6px rgba(0, 0, 0, 0.05);
  transition: all 0.24s ease;

  &:hover {
    border-color: #93c5fd;
    border-left-color: #18c3e8;
    background: #ffffff;
    box-shadow: 0 4px 14px rgba(24, 195, 232, 0.16);
    transform: translateY(-1px);
  }
}

.api-item-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 8px;

  :deep(.el-tag) {
    --el-tag-bg-color: #eff6ff;
    --el-tag-border-color: #93c5fd;
    --el-tag-text-color: #1d4ed8;
    border-radius: 999px;
    font-weight: 600;
  }
}

.api-name {
  color: #1d4ed8;
  font-size: 0.82rem;
  font-weight: 700;
  line-height: 1.4;
}

.api-value-container {
  flex: 1;
  min-width: 0;
  margin-bottom: 8px;
  padding: 8px 10px;
  overflow: hidden;
  border: 1px solid #cbd5e1;
  border-radius: 5px;
  background: #f8fafc;
  box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.04);
}

.api-value {
  display: block;
  color: #1e293b;
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 11px;
  line-height: 1.55;
  white-space: pre-wrap;
  word-break: break-all;
}

.api-actions {
  display: flex;
  gap: 8px;

  :deep(.el-button) {
    flex: 1;
    min-width: 0;
    height: auto;
    min-height: 28px;
    margin-left: 0;
    padding: 5px 12px;
    border-color: transparent;
    border-radius: 7px;
    font-size: 0.78rem;
    font-weight: 700;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
    transition: all 0.22s ease;

    &:hover {
      transform: translateY(-1px);
    }
  }

  :deep(.el-button--primary) {
    background: #3b82f6;
    color: #ffffff;

    &:hover,
    &:focus {
      background: #2563eb;
      color: #ffffff;
      box-shadow: 0 3px 10px rgba(59, 130, 246, 0.32);
    }
  }

  :deep(.el-button--success) {
    background: #18c3e8;
    color: #000000;

    &:hover,
    &:focus {
      background: #28d0f4;
      color: #000000;
      box-shadow: 0 3px 10px rgba(24, 195, 232, 0.32);
    }
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px 0;

  :deep(.el-empty__description p) {
    color: #64748b;
    font-size: 0.82rem;
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

@media (max-width: 768px) {
  .dialog-header {
    font-size: 0.95rem;
  }

  .dialog-header .el-icon {
    font-size: 1.1rem;
  }

  .api-grid {
    grid-template-columns: 1fr;
  }

  .api-dialog-content {
    max-height: calc(95vh - 190px);
  }
}

@media (max-width: 480px) {
  .api-item {
    padding: 9px 10px 9px 12px;
  }

  .api-name {
    font-size: 0.8rem;
  }

  .api-value {
    font-size: 11px;
  }

  .api-actions :deep(.el-button) {
    padding: 5px 10px;
    font-size: 0.74rem;
  }

  .api-dialog-content {
    max-height: calc(95vh - 170px);
  }
}
</style>

<style lang="scss">
@use "@scss/config-edit-light" as *;

/* API 弹窗浅色外壳：沿用配置编辑链路的青绿渐变 */
.el-dialog.api-config-dialog {
  @include config-edit-shell;
}
</style>
