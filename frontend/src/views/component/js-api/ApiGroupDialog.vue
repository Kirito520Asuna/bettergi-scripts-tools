<template>
  <el-dialog
      v-model="visible"
      :title="group?.name"
      width="70%"
      append-to-body
      class="js-api-dialog"
  >
    <div v-if="group" class="dialog-content">
      <ApiItemCard v-for="(item, index) in group.list" :key="index" :item="item"/>

      <div v-if="!group.list || group.list.length === 0" class="empty-state">
        <el-empty description="暂无可用 API" :image-size="100"/>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import ApiItemCard from "./ApiItemCard.vue";

defineProps({
  /** 当前查看的 API 分组 */
  group: {type: Object, default: null},
})
const visible = defineModel({type: Boolean, default: false})
</script>

<style scoped lang="scss">
.dialog-content {
  max-height: 60vh;
  overflow-y: auto;
  padding-right: 10px;
  display: grid;
  gap: 16px;

  &::-webkit-scrollbar {
    width: 6px;
  }

  &::-webkit-scrollbar-track {
    background: rgba(255, 255, 255, 0.05);
  }

  &::-webkit-scrollbar-thumb {
    background: rgba(255, 255, 255, 0.2);
    border-radius: 3px;

    &:hover {
      background: rgba(255, 255, 255, 0.35);
    }
  }
}

.empty-state {
  padding: 40px 0;

  :deep(.el-empty__description p) {
    color: #9ca3af;
  }
}
</style>