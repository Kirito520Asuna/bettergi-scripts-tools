<template>
  <div :class="['feature-item', itemClass]" @click="emit('activate', item)">
    <span v-html="iconHtml" class="icon"></span>
    <button class="name">{{ item.name }}</button>
  </div>
</template>

<script setup>
import {computed} from "vue";
import {iconAsMapDefault} from "@utils/defaultdata.js";

const props = defineProps({
  /** 功能项：{ name, icon, isUi, isRote, isLink, isSwagger } */
  item: {type: Object, required: true},
})
const emit = defineEmits(['activate'])

let iconAsMap = iconAsMapDefault()

// 类型区分（决定玻璃底色与文字色）
const itemClass = computed(() => ({
  "link-item": props.item.isLink,
  "swagger-item": props.item.isSwagger,
  "routes-item": props.item.isRote,
}))

// 获取图标：img/svg 字符串直出，png 路径包 img，别名查 iconMap，兜底 emoji
const iconHtml = computed(() => {
  const item = props.item
  let rawIcon = item?.icon;
  if (rawIcon) {
    if (typeof rawIcon === "string") {
      const trimmed = rawIcon.trim();
      if (trimmed.startsWith('<img')) {
        return trimmed
      }
      if (trimmed.endsWith('.png') || trimmed.endsWith('.jpg') || trimmed.startsWith('data:image/png')) {
        return `<img src="${trimmed}" class="icon-png" />`;
      }
      if (trimmed.startsWith('<svg')) {
        return trimmed
      }
      if (iconAsMap.has(trimmed)) {
        const svgOrEmoji = iconAsMap.get(trimmed);
        if (typeof svgOrEmoji === "string" && svgOrEmoji.trim().startsWith("<svg")) {
          return svgOrEmoji.trim()
        }
        return svgOrEmoji;
      }
    }
    return rawIcon;
  }
  return item.isLink ? "🔗" : item.isSwagger ? "📖" : item.isRote ? "🚀" : "";
})
</script>

<style scoped lang="scss">
.feature-item {
  display: flex;
  align-items: center;
  gap: 10px;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  padding: 15px 20px;
  cursor: pointer;
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 8px 20px rgba(0, 0, 0, 0.35);
    filter: brightness(1.15);
  }
}

/* 类型玻璃底色 */
.link-item {
  background: rgba(52, 211, 153, 0.12);
  border-color: rgba(52, 211, 153, 0.3);
  color: #34d399;
}

.swagger-item {
  background: rgba(251, 191, 36, 0.12);
  border-color: rgba(251, 191, 36, 0.3);
  color: #fbbf24;
}

.routes-item {
  background: rgba(64, 158, 255, 0.12);
  border-color: rgba(64, 158, 255, 0.3);
  color: #7dd3fc;
}

.icon {
  display: inline-block;
  width: 1.2em;
  height: 1.2em;
  line-height: 1;
  font-size: 18px;

  /* v-html 内容不带 scope id，需 :deep */
  :deep(svg) {
    width: 100%;
    height: 100%;
    fill: currentColor;
  }

  :deep(.icon-png) {
    height: 1.2em;
    vertical-align: middle;
  }
}

.name {
  border: none;
  background: transparent;
  font-size: 16px;
  color: inherit;
  cursor: pointer;
  font-weight: 500;
  text-align: left;
}

@media (max-width: 768px) {
  .feature-item {
    padding: 14px 18px;
    border-radius: 10px;
  }

  .icon {
    width: 1.1em;
    height: 1.1em;
  }

  .name {
    font-size: 15px;
  }
}

@media (max-width: 480px) {
  .feature-item {
    padding: 12px 16px;
    border-radius: 8px;
  }

  .icon {
    width: 1em;
    height: 1em;
  }

  .name {
    font-size: 14px;
  }
}
</style>