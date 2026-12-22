<template>
  <el-dialog
      v-model="visible"
      title="主题设置"
      width="420px"
      append-to-body
      class="home-theme-dialog"
  >
    <div class="theme-rows">
      <div class="theme-row">
        <div class="row-text">
          <span class="row-label">切换展示样式</span>
          <span class="row-desc">{{ config.switch ? '当前：卡片样式' : '当前：表格样式' }}</span>
        </div>
        <el-switch v-model="config.switch" @change="emit('change')"/>
      </div>

      <div v-if="!config.switch" class="theme-row">
        <div class="row-text">
          <span class="row-label">菜单默认{{ config.meanExpand ? '展开' : '收起' }}</span>
          <span class="row-desc">控制表格样式下分组默认状态</span>
        </div>
        <el-switch v-model="config.meanExpand" @change="emit('expand-change')"/>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
const visible = defineModel({type: Boolean, default: false})
/** 主题配置对象（与父级共享引用，直接修改嵌套字段） */
const config = defineModel('config', {type: Object, required: true})
const emit = defineEmits(['change', 'expand-change'])
</script>

<style scoped lang="scss">
.theme-rows {
  display: grid;
  gap: 14px;
}

.theme-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 14px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
}

.row-text {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.row-label {
  font-size: 14px;
  font-weight: 600;
  color: #e5e7eb;
}

.row-desc {
  font-size: 12px;
  color: #9ca3af;
}
</style>