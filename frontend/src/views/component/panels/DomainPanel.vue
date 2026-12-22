<template>
  <div class="panel-shell">
    <PanelHeader :item="item" :actions="headerActions"/>

    <!-- 类型分组筛选条：固定工具栏 -->
    <div class="type-bar">
      <button
          class="type-chip"
          :class="{ active: selectedType === ALL_TYPE }"
          @click="selectedType = ALL_TYPE"
      >
        全部<span class="type-count">{{ list.length }}</span>
      </button>
      <button
          v-for="type in types"
          :key="type"
          class="type-chip"
          :class="{ active: type === selectedType }"
          @click="selectedType = type"
      >
        {{ type }}<span class="type-count">{{ groupedData[type].length }}</span>
      </button>
    </div>

    <div class="panel-scroll">
      <DomainCardList
          :items="selectedTypeItems"
          :selected-type="selectedType === ALL_TYPE ? '' : selectedType"
          @edit="editSingleCard"
          @add="openAddDialog"
      />
    </div>

    <!-- 编辑弹窗 -->
    <DomainFormDialog
        v-if="showEditDialog"
        :item="editingItem"
        title="编辑秘境"
        mode="edit"
        @close="closeEditDialog"
        @save="saveCurrentItem"
        @delete="deleteCurrentItem"
        @type-change="handleEditTypeChange"
    />

    <!-- 新增弹窗 -->
    <DomainFormDialog
        v-if="showAddDialog"
        :item="newItem"
        title="新增秘境"
        mode="add"
        @close="showAddDialog = false"
        @save="confirmAddItem"
        @type-change="handleTypeChange"
    />
  </div>
</template>

<script setup>
import {ref, computed, watch} from "vue"
import {ElMessage} from "element-plus"
import PanelHeader from "./PanelHeader.vue"
import DomainCardList from "@component/auto-plan-domain/DomainCardList.vue"
import DomainFormDialog from "@component/auto-plan-domain/DomainFormDialog.vue"
import {getMaxListLength, createDefaultList} from "@component/auto-plan-domain/helpers.js"

const props = defineProps({
  /** 秘境列表：父层 cache.domain.list，同一数组引用，直接读写 */
  list: {type: Array, default: () => []},
  /** 标题栏公共按钮（重置 / 提交） */
  actions: {type: Array, default: () => []},
  item: {type: Object, default: null},
  active: {type: [String, Number, null], default: null}
})

/** 「全部」哨兵值：展示所有分组 */
const ALL_TYPE = '全部'
const selectedType = ref(ALL_TYPE)

// 弹窗控制
const showEditDialog = ref(false)
const showAddDialog = ref(false)
const editingItem = ref(null)
const editingIndex = ref(-1)

// 新增数据
const newItem = ref({
  name: '',
  type: '',
  hasOrder: true,
  list: []
})

/** 按 type 分组 */
const groupedData = computed(() => {
  const groups = {}
  props.list.forEach(item => {
    if (!groups[item.type]) groups[item.type] = []
    groups[item.type].push(item)
  })
  return groups
})

/** 类型清单（分组键） */
const types = computed(() => Object.keys(groupedData.value))

/** 当前类型下的秘境列表（全部时返回整表） */
const selectedTypeItems = computed(() =>
    selectedType.value === ALL_TYPE ? props.list : (groupedData.value[selectedType.value] || [])
)

// 类型失效（删除/重载）时回落到全部
watch(types, (list) => {
  if (selectedType.value !== ALL_TYPE && !list.includes(selectedType.value)) selectedType.value = ALL_TYPE
}, {immediate: true})

/** 打开新增弹窗：预填当前类型与默认物品槽 */
const openAddDialog = () => {
  const type = selectedType.value === ALL_TYPE ? '天赋' : selectedType.value
  newItem.value = {
    name: '',
    type,
    hasOrder: true,
    list: createDefaultList(type)
  }
  showAddDialog.value = true
}

/** 点击卡片进入编辑：物品槽补齐到该类型最大长度 */
const editSingleCard = (index) => {
  editingIndex.value = index
  const item = selectedTypeItems.value[index]
  const maxLength = getMaxListLength(item.type)
  const newList = Array(maxLength).fill(undefined)
  if (item.list) {
    item.list.forEach((val, idx) => {
      if (idx < maxLength) newList[idx] = val
    })
  }
  editingItem.value = {
    ...item,
    list: newList
  }
  showEditDialog.value = true
}

/** 关闭编辑弹窗 */
const closeEditDialog = () => {
  showEditDialog.value = false
  editingItem.value = null
  editingIndex.value = -1
}

/** 编辑时类型切换：按新类型裁剪/补齐物品槽 */
const handleEditTypeChange = () => {
  const maxLength = getMaxListLength(editingItem.value.type)
  const newList = Array(maxLength).fill(undefined)
  editingItem.value.list.forEach((val, idx) => {
    if (idx < maxLength) newList[idx] = val
  })
  editingItem.value.list = newList
}

/** 新增时类型切换：重建默认物品槽 */
const handleTypeChange = () => {
  newItem.value.list = createDefaultList(newItem.value.type)
}

/** 保存编辑：写回父层缓存（提交按钮统一落库） */
const saveCurrentItem = () => {
  if (!editingItem.value.name.trim()) {
    ElMessage.warning('请填写秘境名称')
    return
  }
  const originalItem = selectedTypeItems.value[editingIndex.value]
  const originalIndex = props.list.indexOf(originalItem)
  if (originalIndex === -1) return

  props.list[originalIndex] = {
    name: editingItem.value.name,
    type: editingItem.value.type,
    hasOrder: editingItem.value.hasOrder,
    list: editingItem.value.list.filter(item => item !== undefined)
  }
  closeEditDialog()
}

/** 删除编辑中的秘境：本地移除，提交按钮统一落库 */
const deleteCurrentItem = () => {
  const originalItem = selectedTypeItems.value[editingIndex.value]
  const originalIndex = props.list.indexOf(originalItem)
  if (originalIndex > -1) {
    props.list.splice(originalIndex, 1)
    closeEditDialog()
  }
}

/** 确认新增：推入父层缓存并切到对应类型 */
const confirmAddItem = () => {
  if (!newItem.value.name.trim()) {
    ElMessage.warning('请填写秘境名称')
    return
  }
  props.list.push({
    name: newItem.value.name,
    type: newItem.value.type,
    hasOrder: newItem.value.hasOrder,
    list: newItem.value.list.filter(item => item !== undefined)
  })
  selectedType.value = newItem.value.type
  showAddDialog.value = false
}

/** 标题栏按钮：面板自身的「新增」+ 父层注入的公共按钮 */
const headerActions = computed(() => [
  {key: 'add', title: '新增', icon: '+', onClick: openAddDialog},
  ...props.actions
])
</script>

<style scoped lang="scss">
@import "@scss/panel/panel-shared.scss";

/* 类型分组筛选条：固定工具栏（软底胶囊轨道） */
.type-bar {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
  margin-top: 4px;
  padding: 5px;
  background: #f1f5f9;
  border: 1px solid #e2e8f0;
  border-radius: 14px;
}

.type-chip {
  display: inline-flex;
  align-items: center;
  padding: 7px 16px;
  border-radius: 999px;
  border: 1px solid transparent;
  background: transparent;
  color: #64748b;
  font-size: 0.85rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    background: #ffffff;
    color: #2563eb;
    box-shadow: 0 2px 6px rgba(15, 23, 42, 0.08);
  }

  &.active {
    background: linear-gradient(135deg, #3b82f6, #2563eb);
    color: #fff;
    box-shadow: 0 4px 12px rgba(37, 99, 235, 0.25);
  }
}

.type-count {
  margin-left: 6px;
  padding: 1px 7px;
  border-radius: 999px;
  background: rgba(100, 116, 139, 0.12);
  font-size: 0.72rem;
  font-variant-numeric: tabular-nums;
  transition: all 0.2s ease;
}

.type-chip.active .type-count {
  background: rgba(255, 255, 255, 0.22);
}
</style>