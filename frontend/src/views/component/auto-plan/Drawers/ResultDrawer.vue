<template>
  <el-drawer
      v-model="visible"
      direction="rtl"
      :with-header="true"
      :close-on-press-escape="true"
      :modal="true"
      append-to-body
      class="result-drawer auto-plan-drawer"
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

/* 抽屉标题：浅色青绿底上的蓝色标签 */
.drawer-title {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: #1d4ed8;
  font-size: 1rem;
  font-weight: 700;
  letter-spacing: 0.5px;

  svg {
    color: #1d4ed8;
  }

  span {
    color: #1d4ed8;
  }
}

.drawer-content {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding: 6px 20px 20px;
  overflow-y: auto;
}

.result-card {
  flex-shrink: 0;
  overflow: hidden;
  border: 1px solid #cbd5e1;
  border-radius: 10px;
  background: rgba(248, 250, 252, 0.82);
  box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.04), 0 1px 6px rgba(0, 0, 0, 0.06);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border-bottom: 1px solid #cbd5e1;
  background: rgba(255, 255, 255, 0.52);
}

.result-key {
  padding: 2px 10px;
  border: 1px solid #bfdbfe;
  border-radius: 999px;
  background: #eff6ff;
  color: #1d4ed8;
  font-size: 0.78rem;
  font-weight: 700;
  line-height: 1.5;
}

/* 复制按钮：蓝色/青色小按钮，与 ConfigCard 操作按钮同源 */
.card-header .el-button {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  height: auto;
  min-height: 26px;
  margin-left: 0;
  padding: 4px 12px;
  border: none;
  border-radius: 7px;
  font-size: 0.78rem;
  font-weight: 700;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
  transition: all 0.22s ease;

  &:hover {
    transform: translateY(-1px);
  }
}

.card-header .el-button--primary {
  background: #3b82f6;
  color: #ffffff;

  &:hover,
  &:focus {
    background: #2563eb;
    color: #ffffff;
    box-shadow: 0 3px 10px rgba(59, 130, 246, 0.3);
  }
}

.card-header .el-button--success {
  background: #18c3e8;
  color: #000000;

  &:hover,
  &:focus {
    background: #28d0f4;
    color: #000000;
    box-shadow: 0 3px 10px rgba(24, 195, 232, 0.32);
  }
}

.code-block {
  margin: 0;
  padding: 12px 14px;
  max-height: 42vh;
  overflow-y: auto;
  background: #f8fafc;
  color: #1e293b;
  font-family: 'Consolas', 'Courier New', monospace;
  font-size: 0.84rem;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
}

/* 空数据占位 */
.empty-tip {
  display: block;
  padding: 10px 0;
  color: #64748b;
  font-size: 0.82rem;
  font-style: italic;
  letter-spacing: 1px;
  text-align: center;
}

.drawer-footer {
  display: flex;
  justify-content: flex-end;
}

.drawer-close-btn {
  min-width: 96px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .drawer-content {
    padding: 4px 12px 16px;
    gap: 12px;
  }

  .card-header {
    padding: 7px 10px;
  }

  .code-block {
    padding: 10px 12px;
    font-size: 0.8rem;
    max-height: 40vh;
  }
}

@media (max-width: 480px) {
  .drawer-content {
    padding: 4px 10px 12px;
  }

  .code-block {
    padding: 9px 10px;
    font-size: 0.78rem;
    max-height: 35vh;
  }
}
</style>

<style lang="scss">
@use "../../../../assets/style/scss/auto-plan/drawer-theme" as *;

/* 浅色抽屉外壳：全局暗色已按 auto-plan-drawer 标记排除（global-popup） */
.el-drawer.result-drawer.auto-plan-drawer {
  @include auto-plan-drawer-shell;
}
</style>
