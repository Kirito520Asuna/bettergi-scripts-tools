<template>
  <div class="home">
    <div class="syntax-key-container">
      <ConfigLayout
        v-model:active-key="active"
        title-main="语法配置中心"
        desc="可视化管理和配置各类脚本语法"
        sidebar-title="语法分类"
        empty-title="请选择一个语法分类"
        empty-sub="从左侧列表选择一个语法类型进行配置"
        :category-list="categories"
      />
    </div>

    <!-- 底部导航 -->
    <Fixed />
  </div>
</template>

<script setup>
import { ref, markRaw, onMounted } from "vue"
import Fixed from "@component/Fixed.vue"
import ConfigLayout from "@component/ConfigLayout.vue"
import RelicPanel from "@component/panels/RelicPanel.vue"

/** 语法分类：key 与内容组件直接绑定，无需在模板里写 v-if 链 */
const categories = [
  {
    id: "holy_relics_up",
    name: "圣遗物强化语法",
    description: "圣遗物筛选与强化配置",
    icon: "✨",
    component: markRaw(RelicPanel)
  }
]

const active = ref(null)

/* 默认选中第一个分类 */
onMounted(() => {
  if (categories.length) active.value = categories[0].id
})
</script>

<style scoped lang="scss">
.syntax-key-container {
  width: 100%;
  max-width: 1400px;
  margin: 0 auto;
  padding: 30px 40px 0;
  height: calc(100vh - 60px); /* 60px 是 footer 预留高度 */
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .syntax-key-container {
    padding: 20px 16px 90px;
  }
}
</style>
