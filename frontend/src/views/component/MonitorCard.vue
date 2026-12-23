<!-- MonitorCard.vue -->
<template>
  <div class="monitor-card">
    <!-- 头部区域 -->
    <div class="card-header" @click="handleToggle">
      <div class="header-left">
        <span class="icon" v-html="getIcon({icon: icon})" v-if="icon"/>
        <span class="main-title">{{ mainTitle }}</span>
        <span v-if="subTitle" class="sub-title">{{ subTitle }}</span>
      </div>
      <span class="toggle-text">
        {{ expand ? '收起' : '展开' }}
        <span class="arrow" :class="{ 'is-expand': expand }">▾</span>
      </span>
    </div>

    <!-- 折叠内容区 -->
    <transition name="fade">
      <div v-show="expand" class="card-body">
        <div
            class="btn-grid"
            :style="{ gridTemplateColumns: `repeat(${column}, 1fr)` }"
        >
          <div
              v-for="(item, index) in buttonList"
              :key="item.key"
              class="action-btn"
              :class="{ 'is-disabled': item.disabled }"
              @click="!item.disabled && item.click()"
          >
            <span v-if="item.icon" v-html="getIcon(item)" class="icon"/>
            <div class="action-btn-label">{{ item.label }}</div>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import {iconAsMapDefault} from "@utils/defaultdata.js";

const emit = defineEmits(['update:expand'])
const props = defineProps({
  expand: {
    type: Boolean,
    default: true
  },
  icon: {
    type: String,
    default: ''
  },
  mainTitle: {
    type: String,
    default: ''
  },
  subTitle: {
    type: String,
    default: ''
  },
  column: {
    type: Number,
    default: 2
  },
  // 按钮配置数组：{ key, disabled, label, icon, click }
  buttonList: {
    type: Array,
    default: () => []
  }
})

// 切换展开收起
const handleToggle = () => {
  emit('update:expand', !props.expand)
}

const iconAsMap = iconAsMapDefault()
// 获取图标：支持 img/SVG 字符串、图片路径、Base64、别名映射，无图标时按类型兑底 emoji
const getIcon = (item) => {
  const rawIcon = item?.icon
  if (rawIcon) {
    if (typeof rawIcon === 'string') {
      const trimmed = rawIcon.trim()
      // img / SVG 字符串直接返回
      if (trimmed.startsWith('<img') || trimmed.startsWith('<svg')) {
        return trimmed
      }
      // 图片路径或 Base64 数据包装为 img
      if (trimmed.endsWith('.png') || trimmed.endsWith('.jpg') || trimmed.startsWith('data:image/png')) {
        return `<img src="${trimmed}" class="icon-png" />`
      }
      // 别名映射：SVG 或 emoji
      if (iconAsMap.has(trimmed)) {
        const mapped = iconAsMap.get(trimmed)
        return typeof mapped === 'string' ? mapped.trim() : mapped
      }
    }
    return rawIcon
  }
  // 无图标时按类型兑底
  return item?.isLink ? '🔗' : item?.isSwagger ? '📖' : item?.isRote ? '🚀' : ''
}
</script>
<style scoped lang="scss">
.monitor-card {
  background: linear-gradient(160deg, rgba(255, 255, 255, 0.07) 0%, rgba(255, 255, 255, 0.03) 100%);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  padding: 14px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.35);
  box-sizing: border-box;
  transition: border-color 0.3s ease, box-shadow 0.3s ease;

  &:hover {
    border-color: rgba(125, 211, 252, 0.25);
    box-shadow: 0 10px 36px rgba(0, 0, 0, 0.45), 0 0 0 1px rgba(125, 211, 252, 0.08);
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 10px;
  border-radius: 12px;
  cursor: pointer;
  transition: background 0.25s ease;

  &:hover {
    background: rgba(255, 255, 255, 0.04);

    .toggle-text {
      color: #bae6fd;
    }
  }

  .header-left {
    display: flex;
    align-items: center;
    gap: 10px;

    .icon {
      font-size: 22px;
      color: #e5e7eb;
    }
    .main-title {
      font-size: 22px;
      color: #f3f4f6;
      font-weight: bold;
    }
    .sub-title {
      font-size: 16px;
      color: #9ca3af;
    }
  }

  .toggle-text {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    font-size: 14px;
    color: #7dd3fc;
    transition: color 0.25s ease;

    .arrow {
      display: inline-block;
      font-size: 12px;
      transition: transform 0.3s ease;

      &.is-expand {
        transform: rotate(180deg);
      }
    }
  }
}

.card-body {
  margin-top: 14px;
  overflow: hidden;
  max-height: 2000px;
}

.btn-grid {
  display: grid;
  gap: 16px;
}

.action-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.1);
  color: #e5e7eb;
  padding: 14px 0;
  border-radius: 999px;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.22s ease;
  user-select: none;
  .action-btn-label {
    border: none;
    background: transparent;
    color: #7dd3fc;
    cursor: pointer;
    font-weight: 500;
  }
  &:hover {
    background: linear-gradient(135deg, rgba(64, 158, 255, 0.18), rgba(125, 211, 252, 0.1));
    border-color: rgba(64, 158, 255, 0.4);
    transform: translateY(-2px);
    box-shadow: 0 6px 18px rgba(64, 158, 255, 0.18);
  }

  &:active {
    transform: translateY(0) scale(0.98);
  }

  &.is-disabled {
    opacity: 0.55;
    cursor: not-allowed;
    transform: none;
    filter: none;
    box-shadow: none;

    &:hover {
      background: rgba(255, 255, 255, 0.06);
      border-color: rgba(255, 255, 255, 0.1);
    }
  }
  .icon {
    font-size: 18px;
    color: #e5e7eb;

    /* v-html 内容不带 scope id，需 :deep */
    :deep(svg) {
      width: 1em;
      height: 1em;
      fill: currentColor;
    }
  }
  :deep(.icon-png) {
    height: 20px;
    vertical-align: middle;
  }
}

.fade-enter-active,
.fade-leave-active {
  transition: max-height 0.3s ease, opacity 0.3s ease;
  overflow: hidden;
}
.fade-enter-from,
.fade-leave-to {
  max-height: 0;
  opacity: 0;
  margin-top: 0;
}
</style>
