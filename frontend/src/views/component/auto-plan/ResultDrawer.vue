<template>
  <el-drawer
      v-model="visible"
      direction="rtl"
      :with-header="true"
      :close-on-press-escape="true"
      :modal="true"
      append-to-body
      class="result-drawer"
  >
    <template #header>
      <div class="drawer-title">
        <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor"
             stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M8 6l-6 6 6 6"/>
          <path d="M16 6l6 6-6 6"/>
        </svg>
        <span>配置结果预览</span>
      </div>
    </template>

    <div class="drawer-content">
      <!-- Json 配置卡片 -->
      <div class="result-card">
        <div class="card-header">
          <label class="result-key">Json配置</label>
          <el-tooltip content="复制到剪贴板" placement="top">
            <el-button
                type="primary"
                size="small"
                @click="copyToClipboard(getJson())"
            >
              <svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor"
                   stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <rect x="9" y="9" width="12" height="12" rx="2"/>
                <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/>
              </svg>
              复制
            </el-button>
          </el-tooltip>
        </div>
        <pre class="result code-block"><span v-if="!getJson()" class="empty-tip">暂无返回数据</span><template v-else>{{ getJson() }}</template></pre>
      </div>

      <!-- 语法 key 卡片 -->
      <div class="result-card">
        <div class="card-header">
          <label class="result-key">语法key</label>
          <el-tooltip content="复制到剪贴板" placement="top">
            <el-button
                type="success"
                size="small"
                @click="copyToClipboard(getKey())"
            >
              <svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor"
                   stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <rect x="9" y="9" width="12" height="12" rx="2"/>
                <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/>
              </svg>
              复制
            </el-button>
          </el-tooltip>
        </div>
        <pre class="result code-block"><span v-if="!getKey()" class="empty-tip">暂无返回数据</span><template v-else>{{ getKey() }}</template></pre>
      </div>
    </div>

    <!-- 可选：底部操作 -->
    <template #footer>
      <div class="drawer-footer">
        <el-button type="primary" class="drawer-close-btn" @click="visible = false">关闭</el-button>
      </div>
    </template>
  </el-drawer>
</template>

<script setup>
import {CopyToClipboard} from "@utils/local.js";

defineProps({
  /** 获取 Json 配置预览文本的函数 */
  getJson: {type: Function, required: true},
  /** 获取语法 key 文本的函数 */
  getKey: {type: Function, required: true},
})
const visible = defineModel({type: Boolean, default: false})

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

/* 抽屉标题：渐变文字 + 发光代码图标 */
.drawer-title {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 1.05rem;
  font-weight: 700;
  letter-spacing: 0.5px;

  svg {
    color: #22d3ee;
    filter: drop-shadow(0 0 6px rgba(34, 211, 238, 0.6));
  }

  span {
    background: linear-gradient(90deg, #22d3ee, #818cf8 55%, #e879f9);
    -webkit-background-clip: text;
    background-clip: text;
    color: transparent;
  }
}

.drawer-content {
  display: flex;
  flex-direction: column;
  gap: 18px;
  padding: 4px 20px 24px;
  height: 100%;
  overflow-y: auto;
}

.result-card {
  flex-shrink: 0;
  overflow: hidden;
}

/* 卡片头：青→蓝→紫渐变带 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: linear-gradient(120deg, #06b6d4, #3b82f6 52%, #a21caf);
}

/* 复制按钮：渐变胶囊 + 光晕 */
.card-header .el-button {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  border: none;
  border-radius: 999px;
  padding: 8px 16px;
  font-weight: 600;
  letter-spacing: 0.5px;
  transition: all 0.2s ease;

  &:hover {
    transform: translateY(-1px);
  }
}

.card-header .el-button--primary {
  background: linear-gradient(135deg, #38bdf8, #2563eb);
  box-shadow: 0 3px 10px rgba(37, 99, 235, 0.45);

  &:hover {
    background: linear-gradient(135deg, #38bdf8, #2563eb);
    box-shadow: 0 5px 14px rgba(37, 99, 235, 0.6);
  }
}

.card-header .el-button--success {
  background: linear-gradient(135deg, #4ade80, #16a34a);
  box-shadow: 0 3px 10px rgba(22, 163, 74, 0.45);

  &:hover {
    background: linear-gradient(135deg, #4ade80, #16a34a);
    box-shadow: 0 5px 14px rgba(22, 163, 74, 0.6);
  }
}

.code-block {
  margin: 0;
  padding: 16px 18px;
  font-family: 'Consolas', 'Courier New', monospace;
  font-size: 0.94rem;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 45vh;
  overflow-y: auto;
}

/* 空数据占位 */
.empty-tip {
  display: block;
  padding: 10px 0;
  text-align: center;
  color: #6b7280;
  font-style: italic;
  letter-spacing: 1px;
}

/* 底部关闭：蓝渐变胶囊，醒目 */
.drawer-footer {
  display: flex;
  justify-content: flex-end;
  padding: 0 8px 8px;
}

.drawer-close-btn {
  height: auto;
  border: none;
  border-radius: 999px;
  padding: 10px 32px;
  font-size: 0.95rem;
  font-weight: 600;
  letter-spacing: 2px;
  background: linear-gradient(135deg, #3b82f6, #2563eb);
  box-shadow: 0 4px 14px rgba(37, 99, 235, 0.4);
  transition: all 0.2s ease;

  &:hover {
    transform: translateY(-1px);
    background: linear-gradient(135deg, #60a5fa, #3b82f6);
    box-shadow: 0 6px 18px rgba(37, 99, 235, 0.55);
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .drawer-content {
    padding: 4px 12px 16px;
    gap: 14px;
  }

  .card-header {
    padding: 10px 12px;
  }

  .code-block {
    padding: 12px;
    font-size: 0.85rem;
    max-height: 40vh;
  }
}

@media (max-width: 480px) {
  .code-block {
    padding: 10px;
    font-size: 0.8rem;
    max-height: 35vh;
  }

  .drawer-close-btn {
    padding: 9px 24px;
  }
}
</style>