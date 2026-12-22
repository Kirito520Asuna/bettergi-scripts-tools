<template>
  <div class="dialog-overlay" @click.self="emit('close')">
    <div class="dialog-content">
      <div class="dialog-header">
        <h2>{{ title }}</h2>
        <button class="close-btn" @click="emit('close')">×</button>
      </div>
      <div class="dialog-body">
        <div class="form-group">
          <label>秘境名称</label>
          <input v-model="item.name" class="field-input" placeholder="秘境名称"/>
        </div>
        <div class="form-group">
          <label>类型</label>
          <el-select v-model="item.type" class="field-select" @change="emit('type-change')" placeholder="请选择类型">
            <el-option
                v-for="type in typeOptions"
                :key="type"
                :label="type"
                :value="type"
            />
          </el-select>
        </div>
        <div class="form-group">
          <label>刷取物品列表（最多{{ getMaxListLength(item.type) }}个）</label>
          <div class="list-inputs">
            <input
                v-for="(entry, index) in item.list"
                :key="index"
                v-model="item.list[index]"
                class="field-input list-item-input"
                :placeholder="itemPlaceholder(index)"
            />
          </div>
        </div>
      </div>
      <div class="dialog-footer">
        <button v-if="mode === 'edit'" @click="emit('delete')" class="btn danger">删除</button>
        <button @click="emit('close')" class="btn secondary">取消</button>
        <button @click="emit('save')" class="btn success">{{ mode === 'edit' ? '保存' : '添加' }}</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import {getMaxListLength} from "@component/auto-plan-domain/helpers.js";

const props = defineProps({
  /** 表单数据（reactive 对象，直接修改 name/type/list 字段） */
  item: {type: Object, required: true},
  /** 弹窗标题 */
  title: {type: String, default: ''},
  /** 模式：edit 编辑（含删除按钮）/ add 新增 */
  mode: {type: String, default: 'add'},
})
const emit = defineEmits(['close', 'save', 'delete', 'type-change'])

const typeOptions = ['天赋', '武器', '圣遗物']

/**
 * 生成物品输入框占位文本
 * @param {number} index 物品下标
 * @returns {string} 占位文本（新增模式下非圣遗物附带顺序提示）
 */
const itemPlaceholder = (index) => {
  if (props.mode === 'add') {
    return `物品${index + 1} ${props.item.type !== '圣遗物' ? '<请严格按照游戏顺序填写>' : ''}`
  }
  return `物品${index + 1}`
}
</script>

<style scoped lang="scss">
/* 弹窗样式 */
.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.dialog-content {
  background: linear-gradient(135deg, #b6b2b6, #91dcd6);
  border-radius: 12px;
  padding: 24px;
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  display: flex;
  flex-direction: column;
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-shrink: 0;
}

.dialog-header h2 {
  color: #4195ff;
  font-size: 20px;
  margin: 0;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  color: #94a3b8;
  cursor: pointer;
  padding: 0 8px;
}

.close-btn:hover {
  color: #ef4444;
}

.dialog-body {
  flex: 1;
  overflow-y: auto;
  margin-bottom: 20px;
  min-height: 0;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  color: #615959;
  font-weight: 600;
  font-size: 14px;
}

.field-input {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 14px;
  background: rgba(255, 255, 255, 0.9);
  box-sizing: border-box;
}

.field-input:focus {
  outline: none;
  border-color: #00ffff;
  box-shadow: 0 0 0 3px rgba(0, 255, 255, 0.1);
}

/* Select 美化样式 - 圆角 */
.field-select {
  width: 100%;
}

.field-select :deep(.el-input__wrapper) {
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  background: rgba(255, 255, 255, 0.9);
  transition: all 0.3s ease;
  color: black;
}

.field-select :deep(.el-input__wrapper:hover) {
  border-color: #00ffff;
}

.field-select :deep(.el-input__wrapper.is-focus) {
  border-color: #00ffff;
  box-shadow: 0 0 0 3px rgba(0, 255, 255, 0.2);
}

.field-select :deep(.el-select-dropdown) {
  border-radius: 8px;
  overflow: hidden;
}

.field-select :deep(.el-select-dropdown__item) {
  border-radius: 4px;
  margin: 2px 8px;
}

.field-select :deep(.el-select-dropdown__item:hover) {
  background: linear-gradient(135deg, #4195ff, #00ffff);
  color: white;
}

.field-select :deep(.el-select-dropdown__item.is-selected) {
  background: linear-gradient(135deg, #4195ff, #00ffff);
  color: white;
  font-weight: 600;
}

.list-inputs {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.list-item-input {
  width: 100%;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  flex-shrink: 0;
}

.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn.success {
  background: linear-gradient(135deg, #10b981, #059669);
  color: white;
}

.btn.danger {
  background: linear-gradient(135deg, #ef4444, #dc2626);
  color: white;
}

.btn.secondary {
  background: #6b7280;
  color: white;
}

.btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

/* 响应式 */
@media (max-width: 768px) {
  .dialog-content {
    width: 95%;
    max-height: 95vh;
    padding: 16px;
  }
}
</style>