<template>
  <div class="config-layout">
    <header class="config-layout__header">
      <h1 class="header-title">
        <span class="title-main">{{ titleMain }}</span>
        <span v-if="titleExtra" class="title-extra">{{ titleExtra }}</span>
      </h1>
      <p v-if="desc" class="header-desc">{{ desc }}</p>
    </header>

    <div class="config-layout__body">
      <aside class="config-layout__sidebar">
        <div class="sidebar-title">{{ sidebarTitle }}</div>
        <div class="sidebar-list" role="tablist" aria-orientation="vertical">
          <div
            v-for="item in categoryList"
            :key="item.id ?? item.value"
            class="sidebar-item"
            :class="{ active: isActive(item) }"
            role="tab"
            tabindex="0"
            :aria-selected="isActive(item)"
            @click="handleSelect(item)"
            @keydown.enter.prevent="handleSelect(item)"
            @keydown.space.prevent="handleSelect(item)"
          >
            <span v-if="item.icon" class="item-icon">{{ item.icon }}</span>
            <div class="item-info">
              <div class="item-name">{{ item.name ?? item.label }}</div>
              <div v-if="item.description ?? item.desc" class="item-desc">
                {{ item.description ?? item.desc }}
              </div>
            </div>
          </div>
          <div v-if="!categoryList.length" class="sidebar-empty">暂无分类</div>
        </div>
      </aside>

      <!-- 右侧容器：不滚动，滚动交给 Panel 内部 -->
      <main class="config-layout__content">
        <slot v-if="loading" name="loading" />

        <component
          v-else-if="hasActive && panel.type === 'component'"
          :is="panel.component"
          :key="innerKey"
          :item="activeItem"
          :active="innerKey"
          v-bind="panelProps"
        />

        <slot
          v-else-if="hasActive && panel.type === 'slot'"
          :name="panel.name"
          :item="activeItem"
          :active="innerKey"
        />

        <slot v-else-if="hasActive" :item="activeItem" :active="innerKey" />

        <div v-else class="empty-tip">
          <div class="tip-icon">👈</div>
          <h2 class="tip-title">{{ emptyTitle }}</h2>
          <p class="tip-sub">{{ emptySub }}</p>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from "vue"

const props = defineProps({
  titleMain: { type: String, default: "常量配置中心" },
  titleExtra: { type: String, default: "" },
  desc: { type: String, default: "可视化管理和配置常量" },
  sidebarTitle: { type: String, default: "分类" },
  emptyTitle: { type: String, default: "请选择一个分类" },
  emptySub: { type: String, default: "从左侧列表选择一个类型进行配置" },
  categoryList: { type: Array, default: () => [] },
  activeKey: { type: [String, Number, null], default: null },
  panelProps: { type: Object, default: () => ({}) },
  panels: { type: Object, default: () => ({}) },
  panelField: { type: String, default: "component" },
  slotField: { type: String, default: "slot" },
  loading: { type: Boolean, default: false }
})

const emit = defineEmits(["change", "update:activeKey"])

const innerKey = ref(props.activeKey)

watch(
  () => props.activeKey,
  (val) => {
    if (val !== innerKey.value) innerKey.value = val
  }
)

const isFilled = (v) => v !== null && v !== undefined && v !== ""

const keyOf = (item) => item?.id ?? item?.value

const activeItem = computed(
  () => props.categoryList.find((i) => keyOf(i) === innerKey.value) ?? null
)

const hasActive = computed(() => isFilled(innerKey.value))

/**
 * 解析当前分类绑定的内容
 * 优先级：item[panelField] > item[slotField] > panels[key] > 默认插槽
 */
const panel = computed(() => {
  const item = activeItem.value

  if (item) {
    if (item[props.panelField]) return { type: "component", component: item[props.panelField] }
    if (item[props.slotField]) return { type: "slot", name: String(item[props.slotField]) }
  }

  const bound = props.panels?.[innerKey.value]
  if (bound) {
    return typeof bound === "string"
      ? { type: "slot", name: bound }
      : { type: "component", component: bound }
  }

  return { type: "default" }
})

const isActive = (item) => keyOf(item) === innerKey.value

const handleSelect = (item) => {
  if (isActive(item)) return
  innerKey.value = keyOf(item)
  emit("update:activeKey", innerKey.value)
  emit("change", item)
}

defineExpose({ innerKey, activeItem })
</script>

<style lang="scss" scoped>
$radius: 12px;
$line: #e2e8f0;

.config-layout {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
  overflow: hidden;

  &__header {
    flex: none;
    margin-bottom: 1rem;
    padding: 10px;
    text-align: center;
    border-radius: 20px;
    background: linear-gradient(90deg, #00ffff, #55e0ff);
    -webkit-background-clip: text;
    background-clip: text;
    color: transparent;
    box-shadow: 0 15px 35px rgba(255, 0, 166, 0.3);
    backdrop-filter: blur(20px);

    .header-title {
      font-size: 2.5rem;
      font-weight: 700;
      margin: 0 0 0.5rem;
      .title-extra {
        color: #ff3b30;
      }
    }
    .header-desc {
      font-size: 1.1rem;
      opacity: 0.9;
      color: #fff;
      margin: 0;
    }
  }

  &__body {
    flex: 1;
    min-height: 0;
    display: flex;
    gap: 28px;
    overflow: hidden;
  }

  &__sidebar {
    width: 280px;
    flex-shrink: 0;
    background: #ffffff;
    border-radius: 16px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
    display: flex;
    flex-direction: column;
    overflow: hidden;

    .sidebar-title {
      flex: none;
      padding: 20px 22px;
      background: #f8fafc;
      border-bottom: 1px solid $line;
      font-size: 1.2rem;
      font-weight: 600;
      color: #334155;
    }
    .sidebar-list {
      flex: 1;
      min-height: 0;
      overflow-y: auto;
      padding: 10px 12px;
      scrollbar-width: thin;
      scrollbar-color: #cbd5e1 transparent;

      &::-webkit-scrollbar {
        width: 4px;
      }
      &::-webkit-scrollbar-thumb {
        background: #cbd5e1;
        border-radius: 4px;
      }
    }
    .sidebar-empty {
      padding: 16px 10px;
      font-size: 13px;
      color: #94a3b8;
      text-align: center;
    }
    .sidebar-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 14px 16px;
      border-radius: $radius;
      cursor: pointer;
      margin-bottom: 4px;
      background: #f8fafc;
      transition: all 0.2s ease;
      outline: none;

      &:last-child {
        margin-bottom: 0;
      }
      &:hover {
        background: linear-gradient(135deg, #3b82f6, #2563eb);
        transform: translateX(2px);
      }
      &.active {
        background: linear-gradient(135deg, #3b82f6, #2563eb);
        box-shadow: 0 6px 16px rgba(37, 99, 235, 0.25);

        .item-name,
        .item-desc {
          color: #fff;
        }
      }
      &:focus-visible {
        box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.5);
      }
      .item-icon {
        font-size: 1.3rem;
        flex-shrink: 0;
      }
      .item-info {
        display: flex;
        flex-direction: column;
        gap: 2px;
        overflow: hidden;
      }
      .item-name {
        font-weight: 600;
        font-size: 0.95rem;
        color: #1e293b;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
      .item-desc {
        font-size: 0.8rem;
        color: #94a3b8;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
    }
  }

  &__content {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    background: #ffffff;
    border-radius: 16px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
    overflow: hidden;
  }

  .empty-tip {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    text-align: center;
    padding: 60px 20px;

    .tip-icon {
      font-size: 4rem;
      margin-bottom: 16px;
      opacity: 0.7;
    }
    .tip-title {
      font-size: 1.3rem;
      color: #334155;
      margin: 0 0 8px;
    }
    .tip-sub {
      color: #94a3b8;
      font-size: 0.95rem;
    }
  }
}
</style>