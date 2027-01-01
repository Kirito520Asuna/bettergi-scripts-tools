<template>
  <el-dialog
      v-model="visible"
      title="全局配置"
      width="520px"
      :close-on-click-modal="false"
      append-to-body
      class="global-info-dialog config-edit-sub-dialog"
  >
    <div class="dialog-content" v-if="info">
      <div class="form-group global-title">
        <label>UID:</label>
        <span class="uid-value">{{ info.uid }}</span>
      </div>
      <div class="form-group global-common">
        <el-tooltip content="培养计划" placement="top">
          <el-switch
              class="switch-common"
              v-model="info.cultivate"
              active-text="启用培养计划"
              inactive-text="关闭培养计划"
              inline-prompt
          />
        </el-tooltip>

        <el-tooltip content="幽境" placement="top">
          <el-switch
              class="switch-common"
              v-model="info.checkStygianOnslaught"
              active-text="启用幽境检查"
              inactive-text="关闭幽境检查"
              inline-prompt
          />
        </el-tooltip>

        <el-tooltip content="运行异常" placement="top">
          <el-switch
              class="switch-common"
              v-model="info.excludeRunException"
              active-text="忽悠运行异常"
              inactive-text="启用运行异常"
              inline-prompt
          />
        </el-tooltip>
      </div>
      <div class="form-group global-common">
        <el-tooltip content="循环体力" placement="top">
          <el-switch
              class="switch-common"
              v-model="info.cyclePlan"
              active-text="启用循环体力"
              inactive-text="关闭循环体力"
              inline-prompt
          />
        </el-tooltip>

        <el-tooltip content="圣遗物" placement="top">
          <el-switch
              class="switch-common"
              v-model="info.checkHolyRelic"
              active-text="启用圣遗物检查"
              inactive-text="关闭圣遗物检查"
              inline-prompt
              @change="onHolyRelicChange"
          />
        </el-tooltip>
      </div>
      <div class="form-group" v-if="info.checkHolyRelic">
        <label>圣遗物空间检查设置剩余阈值:</label>
        <el-input-number v-model="info.holyRelicJson.threshold_count" :min="1" :max="999999999"/>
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
import {watch} from "vue";

const props = defineProps({
  /** UID 全局信息（reactive 对象，直接修改 cultivate 字段） */
  info: {type: Object, default: null},
})
const emit = defineEmits(['confirm'])
const visible = defineModel({type: Boolean, default: false})
const onHolyRelicChange = (enable) => {
  if (!props.info) return
  if (enable && !props.info.holyRelicJson) {
    props.info.holyRelicJson = {
      threshold_count: 20
    }
  }
}

// 监听圣遗物开关变化
watch(
    () => props.info?.checkHolyRelic,
    (val) => {
      if (val) {
        // 开启时，如果 holyRelicJson 不存在，初始化默认结构
        if (!props.info.holyRelicJson) {
          props.info.holyRelicJson = {
            threshold_count: 20 // 你想要的默认阈值
          }
        }
      }
      // 关闭时不删除，保留上次填写的值，交互更友好
    }
)
</script>

<style scoped lang="scss">
@use "@scss/auto-plan/section-theme" as *;
@use '@scss/common/common-theme' as *;

@include common-view-grid;
@include common-view-badges;
@include common-form-group;
@include common-switch;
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

.dialog-content {
  padding: 2px 0;
}


.form-group {
  margin-bottom: 12px;

  &.switch {
    margin-top: 4px;
    margin-bottom: 4px;
  }

  &.global-title {
    display: flex;
    align-items: center;
    gap: 8px;

    label {
      margin-bottom: 0;
      white-space: nowrap;
    }
    .uid-value {
      flex: 1;
    }
  }

  &.global-info {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 6px;
    flex-wrap: wrap;
  }

  &.global-common {
    display: flex;
    align-items: center;
    gap: 8px;
    flex-wrap: wrap;
  }

}

.uid-value {
  @include value-box;
  font-family: 'Consolas', 'Monaco', monospace;
  font-weight: 600;
  cursor: default;

  &:hover {
    border-color: #cbd5e1;
    box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.04);
  }
}

.dialog-footer {
  display: inline-flex;
  gap: 10px;
}

@media (max-width: 768px) {
  .form-group {
    margin-bottom: 8px;

    label {
      font-size: 0.76rem;
    }
  }
}

@media (max-width: 480px) {
  .form-group {
    margin-bottom: 6px;

    label {
      font-size: 0.74rem;
    }
  }
}
</style>

<style lang="scss">
@use "@scss/config-edit-light" as *;

.el-dialog.global-info-dialog {
  @include config-edit-shell;
}

@media (max-width: 768px) {
  .el-dialog.global-info-dialog {
    width: 90% !important;
  }
}

@media (max-width: 480px) {
  .el-dialog.global-info-dialog {
    width: 95% !important;
  }
}
</style>