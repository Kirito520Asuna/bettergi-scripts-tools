<template>
  <div class="config-header">
    <div class="control-card">
      <el-autocomplete
          v-model="uid"
          :fetch-suggestions="querySearchAsync"
          placeholder="设置UID/点击云端配置"
          :trigger-on-focus="hasCloudUidList"
          :clearable="true"
          :show-loading="cloud.LoadingUidList"
          popper-class="uid-suggestion-popper"
          class="uid-input"
          @select="handleUidSelect"
          @focus="emit('load-uid-list')"
      >
        <template #default="{ item }">
          <div class="uid-item">
            <span class="uid-text">{{ item?.uid ? item.uid : item }}</span>
            <span v-if="item.as" class="uid-as"> : {{ item.as }}</span>
          </div>
        </template>

      </el-autocomplete>
    </div>
    <div class="toolbar-triggers">
      <button class="btn btn-trigger" @click="filterDialogVisible = true">🔍 筛选{{ hasActiveFilter ? ` (${activeFilterCount})` : '' }}</button>
      <button class="btn btn-trigger" @click="cloudDialogVisible = true">☁️ 云端配置</button>
      <button class="btn btn-trigger" @click="emit('show-api')">查看JS及配置API</button>
      <button class="btn btn-trigger" @click="emit('edit-global')">查看全局配置</button>
    </div>
    <!-- 添加配置按钮 -->
    <button @click="emit('add-config')" class="btn btn-add">➕ 添加一条配置</button>
    <button @click="emit('remove-all')" class="btn danger">🗑️清除全部</button>

    <el-dialog
        v-model="cloudDialogVisible"
        title="云端配置"
        width="420px"
        append-to-body
        class="cloud-dialog"
    >
      <div class="cloud-actions">
        <button class="btn btn-submit" @click="handleCloud('sync')">
          ☁️🚀 同步到云端
        </button>
        <button class="btn btn-submit" @click="handleCloud('load')">
          ☁️🔄 加载云端配置
        </button>
        <button class="btn danger" @click="handleCloud('remove')">
          ☁️🗑️ 移除云端配置
        </button>
      </div>
      <p class="cloud-actions__hint">移除云端配置为危险操作,请谨慎执行</p>
    </el-dialog>
    <el-dialog
        v-model="filterDialogVisible"
        title="筛选配置"
        width="420px"
        append-to-body
        class="filter-dialog"
    >
      <div class="filter-bar">
        <div class="filter-field">
          <span class="filter-field__label">执行类型</span>
          <el-select
              v-model="filters.execTypes"
              placeholder="请选择执行类型"
              multiple
              collapse-tags
              collapse-tags-tooltip
              :max-collapse-tags="2"
          >
            <el-option
                v-for="item in runTypes"
                :key="item"
                :label="item"
                :value="item">
            </el-option>
          </el-select>
        </div>

        <div class="filter-field">
          <span class="filter-field__label">执行日</span>
          <el-select
              v-model="filters.execDays"
              multiple
              placeholder="请选择执行日"
              collapse-tags
              collapse-tags-tooltip
              :max-collapse-tags="2"
          >
            <el-option
                v-for="(item,index) in weekDays"
                :key="item"
                :label="item"
                :value="index">
            </el-option>
          </el-select>
        </div>

        <div class="filter-field">
          <span class="filter-field__label">计划启用</span>
          <el-select
              v-model="filters.enablePlan"
              multiple
              placeholder="计划启用"
              collapse-tags
              collapse-tags-tooltip
              :max-collapse-tags="1"
          >
            <el-option
                v-for="item in boolOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value">
            </el-option>
          </el-select>
        </div>

        <div class="filter-field">
          <span class="filter-field__label">记录计划</span>
          <el-select
              v-model="filters.recordPlan"
              multiple
              placeholder="记录计划"
              collapse-tags
              collapse-tags-tooltip
              :max-collapse-tags="1"
          >
            <el-option
                v-for="item in boolOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value">
            </el-option>
          </el-select>
        </div>

        <div class="filter-field">
          <span class="filter-field__label">培养计划</span>
          <el-select
              v-model="filters.cultivatePlan"
              multiple
              placeholder="培养计划"
              collapse-tags
              collapse-tags-tooltip
              :max-collapse-tags="1"
          >
            <el-option
                v-for="item in boolOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value">
            </el-option>
          </el-select>
        </div>
      </div>

      <template #footer>
        <button class="btn" @click="resetFilters" :disabled="!hasActiveFilter">重置</button>
        <button class="btn" @click="filterDialogVisible = false">完成</button>
      </template>
    </el-dialog>

    <div class="sort-group">
      <div class="sort-chip" :class="{ active: orderSort }">
        <span class="sort-label">{{ orderSort ? '降序' : '升序' }}</span>
        <el-tooltip
            :content="orderSort ? '当前为降序 (大→小)|排序:培养->执行顺序' : '当前为升序 (小→大)|排序:日常->执行顺序'"
            placement="top"
        >
          <el-switch
              class="switch-select"
              v-model="orderSort"
              @change="emit('sort')"
          />
        </el-tooltip>
      </div>
      <div class="sort-chip" :class="{ active: multiSelect }" v-if="configsCount > 0">
        <span class="sort-label">{{ multiSelect ? '多选' : '单选' }}</span>
        <el-tooltip
            :content="multiSelect ? '当前为多选' : '当前为单选'"
            placement="top"
        >
          <el-switch
              class="switch-select"
              v-model="multiSelect"
          />
        </el-tooltip>
      </div>
      <div class="sort-chip" :class="{ active: allSelected }" v-if="configsCount > 0&&multiSelect">
        <span class="sort-label">{{ allSelected ? '全选' : '取消' }}</span>
        <el-tooltip
            :content="allSelected ? '全选' : '取消全选'"
            placement="top"
        >
          <el-switch
              class="switch-select"
              v-model="allSelected"
          />
        </el-tooltip>
      </div>
    </div>

    <div class="batch-group" v-if="configsCount > 0&&multiSelect">
      <button class="btn danger" @click="emit('remove-multiple')">🗑️ 批量删除</button>
      <button class="btn btn-submit" @click="emit('batch-copy')">📋 批量复制</button>
      <button class="btn btn-submit" v-if="selectedCount>0" @click="emit('batch-edit')">📝 批量修改</button>
    </div>
  </div>
</template>

<script setup>
import {ref, computed} from 'vue'

const props = defineProps({
  /** 云端 UID 列表状态：{ UidList, LoadingUidList, ... } */
  cloud: {type: Object, required: true},
  /** 筛选条件（reactive 对象，直接修改字段） */
  filters: {type: Object, required: true},
  /** 执行类型列表 */
  runTypes: {type: Array, default: () => []},
  /** 星期名称列表 */
  weekDays: {type: Array, default: () => []},
  /** 配置总数 */
  configsCount: {type: Number, default: 0},
  /** 已选中配置数 */
  selectedCount: {type: Number, default: 0},
})
const emit = defineEmits([
  'uid-select', 'load-uid-list', 'cloud', 'show-api', 'edit-global',
  'add-config', 'remove-all', 'sort', 'remove-multiple', 'batch-copy', 'batch-edit',
])

const uid = defineModel('uid', {type: String, default: ''})
const orderSort = defineModel('orderSort', {type: Boolean, default: true})
const multiSelect = defineModel('multiSelect', {type: Boolean, default: false})
const allSelected = defineModel('allSelected', {type: Boolean, default: false})

const cloudDialogVisible = ref(false)
const filterDialogVisible = ref(false)

const boolOptions = [
  { label: '启用', value: 'true' },
  { label: '禁用', value: 'false' },
]

/** 是否存在生效的筛选条件 */
const hasActiveFilter = computed(() =>
    Object.values(props.filters).some((arr) => arr && arr.length > 0)
)
/** 生效的筛选条件总数 */
const activeFilterCount = computed(() =>
    Object.values(props.filters).reduce((n, arr) => n + (arr ? arr.length : 0), 0)
)
/** 是否有云端 UID 数据 */
const hasCloudUidList = computed(() => {
  return props.cloud.UidList.length > 0
})

/**
 * 重置全部筛选条件
 * @returns {void}
 */
const resetFilters = () => {
  props.filters.execTypes = []
  props.filters.execDays = []
  props.filters.enablePlan = []
  props.filters.recordPlan = []
  props.filters.cultivatePlan = []
}

/**
 * UID 自动补全建议
 * @param {string} queryString 当前输入内容
 * @param {Function} cb 建议回调
 * @returns {void}
 */
const querySearchAsync = (queryString, cb) => {
  if (queryString?.trim() === "" || !queryString) {
    cb(props.cloud.UidList)
  } else {
    cb([])
  }
}

/**
 * 选中云端 UID 建议项
 * @param {Object|string} item 建议项（对象或字符串）
 * @returns {void}
 */
const handleUidSelect = (item) => {
  uid.value = item?.uid ? item.uid : item
  emit('uid-select')
}

/**
 * 关闭云端弹窗并通知父组件执行对应操作
 * @param {string} action 操作类型：sync/load/remove
 * @returns {void}
 */
const handleCloud = (action) => {
  cloudDialogVisible.value = false
  emit('cloud', action)
}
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

/* config-header 深色毛玻璃工具栏 */
.config-header {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  justify-content: flex-start;
  padding: 12px 14px;
  margin-bottom: 12px;
  background: rgba(22, 26, 34, 0.72);
  backdrop-filter: blur(14px) saturate(1.4);
  -webkit-backdrop-filter: blur(14px) saturate(1.4);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 14px;
  box-shadow: 0 8px 28px rgba(0, 0, 0, 0.35);
}

.control-card {
  width: 220px;
  max-height: 50px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 4px 8px;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 10px;
  transition: all 0.3s ease;

  &:hover {
    border-color: rgba(64, 158, 255, 0.4);
    box-shadow: 0 4px 14px rgba(0, 0, 0, 0.3);
  }

  /* UID 输入框暗色化：class 会透传到内层 el-input（不带本组件 scope id），
     故从原生 div .control-card 上 :deep 才能命中 */
  :deep(.el-input__wrapper) {
    background: rgba(255, 255, 255, 0.06);
    box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.15) inset;
    border-radius: 8px;
  }

  :deep(.el-input__wrapper.is-focus) {
    box-shadow: 0 0 0 1px rgba(56, 189, 248, 0.6) inset, 0 0 12px rgba(56, 189, 248, 0.25);
  }

  :deep(.el-input__inner) {
    color: #e5e7eb;

    &::placeholder {
      color: #6b7280;
    }
  }
}

.toolbar-triggers {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

/* 触发按钮：蓝色玻璃 */
.btn-trigger {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-width: 120px;
  padding: 8px 16px;
  font-size: 14px;
  line-height: 1.4;
  font-weight: 500;
  color: #7dd3fc;
  background: rgba(64, 158, 255, 0.08);
  border: 1px solid rgba(64, 158, 255, 0.35);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    background: rgba(64, 158, 255, 0.18);
    border-color: rgba(64, 158, 255, 0.6);
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
  }

  &:active {
    transform: translateY(0);
  }
}

/* 排序/多选/全选：胶囊分段组，与工具栏玻璃语言统一 */
.sort-group {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 999px;
}

.sort-chip {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 5px 12px;
  border: 1px solid transparent;
  border-radius: 999px;
  transition: all 0.25s ease;

  .sort-label {
    font-size: 13px;
    font-weight: 600;
    letter-spacing: 0.5px;
    color: #9ca3af;
    transition: color 0.25s ease;
  }

  &:hover {
    background: rgba(255, 255, 255, 0.08);
  }

  &.active {
    background: rgba(59, 130, 246, 0.16);
    border-color: rgba(59, 130, 246, 0.45);
    box-shadow: 0 2px 10px rgba(59, 130, 246, 0.25);

    .sort-label {
      color: #7dd3fc;
    }
  }
}

.switch-select {
  --el-switch-on-color: #3b82f6;
  --el-switch-off-color: rgba(255, 255, 255, 0.22);

  :deep(.el-switch__core) {
    border-color: transparent;
  }
}

/* 动作按钮统一基座：玻璃底 + 类型着色 */
.btn.btn-add,
.btn.btn-submit,
.btn.danger {
  padding: 8px 18px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 600;
  border: 1px solid transparent;
  cursor: pointer;
  transition: all 0.25s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.25);

  &:hover {
    transform: translateY(-2px);
  }
}

.btn.btn-add {
  background: rgba(103, 194, 58, 0.16);
  border-color: rgba(103, 194, 58, 0.45);
  color: #95d475;

  &:hover {
    background: rgba(103, 194, 58, 0.28);
    box-shadow: 0 6px 16px rgba(103, 194, 58, 0.25);
  }
}

.btn.btn-submit {
  background: rgba(14, 165, 233, 0.16);
  border-color: rgba(14, 165, 233, 0.45);
  color: #7dd3fc;

  &:hover {
    background: rgba(14, 165, 233, 0.28);
    box-shadow: 0 6px 16px rgba(14, 165, 233, 0.25);
  }
}

.btn.danger {
  background: rgba(245, 108, 108, 0.14);
  border-color: rgba(245, 108, 108, 0.45);
  color: #f89898;

  &:hover {
    background: rgba(245, 108, 108, 0.26);
    box-shadow: 0 6px 16px rgba(245, 108, 108, 0.25);
  }
}

/* 批量操作组：与排序分段组同款胶囊轨道容器 */
.batch-group {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 999px;

  .btn {
    padding: 6px 14px;
    border-radius: 999px;
    font-size: 13px;
    box-shadow: none;

    &:hover {
      transform: translateY(-1px);
    }
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .config-header {
    gap: 15px;
    padding: 12px 8px;
    margin-bottom: 15px;
  }

  .control-card {
    max-height: 45px;
    padding: 3px 6px;
    gap: 8px;
  }

  .btn.btn-add,
  .btn.btn-submit,
  .btn.danger {
    padding: 8px 16px;
    font-size: 0.9rem;
    border-radius: 7px;
  }

  .batch-group .btn {
    padding: 6px 12px;
    border-radius: 999px;
  }
}

@media (max-width: 480px) {
  .config-header {
    gap: 12px;
    padding: 10px 6px;
    margin-bottom: 12px;
  }

  .control-card {
    max-height: 40px;
    padding: 2px 5px;
    gap: 6px;
    border-radius: 6px;
  }

  .btn.btn-add,
  .btn.btn-submit,
  .btn.danger {
    padding: 7px 14px;
    font-size: 0.85rem;
    border-radius: 6px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);

    &:hover {
      transform: translateY(-1px);
      box-shadow: 0 3px 8px rgba(0, 0, 0, 0.12);
    }
  }

  .batch-group .btn {
    padding: 5px 10px;
    border-radius: 999px;
  }
}
</style>

<style lang="scss">
/* UID 建议下拉：teleport 到 body，需全局样式 */
.uid-suggestion-popper {
  background: rgba(22, 26, 34, 0.92) !important;
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid rgba(255, 255, 255, 0.12) !important;
  border-radius: 10px !important;
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.45) !important;

  li {
    color: #e5e7eb;

    &:hover,
    &.highlighted {
      background: rgba(64, 158, 255, 0.15) !important;
    }
  }

  .uid-item {
    display: flex;
    align-items: center;
    gap: 6px;
  }

  .uid-text {
    font-family: 'Consolas', 'Monaco', monospace;
    color: #7dd3fc;
  }

  .uid-as {
    color: #9ca3af;
    font-size: 12px;
  }

  .el-popper__arrow::before {
    background: rgba(22, 26, 34, 0.92) !important;
    border-color: rgba(255, 255, 255, 0.12) !important;
  }
}
</style>