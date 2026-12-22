<template>
  <el-dialog
      v-model="visible"
      title="全局配置"
      width="520px"
      :close-on-click-modal="false"
  >
    <div class="dialog-content" v-if="info">
      <div class="form-group">
        <label>UID:</label>
        <span>{{ info.uid }}</span>
      </div>
      <div class="form-group switch">
        <el-tooltip content="启用培养计划" placement="top">
          <el-switch
              class="switch-common"
              v-model="info.cultivate"
              active-text="启用培养计划"
              inactive-text="关闭培养计划"
              inline-prompt
          />
        </el-tooltip>
      </div>
    </div>
    <template #footer>
    <span class="dialog-footer">
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="emit('confirm')">
        确定
      </el-button>
    </span>
    </template>
  </el-dialog>
</template>

<script setup>
defineProps({
  /** UID 全局信息（reactive 对象，直接修改 cultivate 字段） */
  info: {type: Object, default: null},
})
const emit = defineEmits(['confirm'])
const visible = defineModel({type: Boolean, default: false})
</script>

<style scoped lang="scss">
@use '@scss/auto_plan_config.scss';
</style>