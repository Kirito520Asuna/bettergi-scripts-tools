<template>
  <div class="panel-shell">
    <PanelHeader :item="item" :actions="headerActions" />

    <div class="panel-scroll">
      <div class="add-country-bar">
        <input
          v-model="keyword"
          class="country-input"
          placeholder="输入国家名，回车添加；留空则创建空白卡片"
          @keyup.enter="addByName"
        />
        <button class="btn btn-add" @click="addByName">+ 添加国家</button>
      </div>

      <div class="list country">
        <transition-group name="list">
          <div
            v-for="(country, index) in list"
            :key="index"
            class="card country"
            :class="editingIndex === index ? 'is-edit' : 'is-view'"
          >
            <!-- 编辑态 -->
            <template v-if="editingIndex === index">
              <div class="card-top">
                <span class="card-title">编辑国家</span>
                <span class="card-index">#{{ index + 1 }}</span>
              </div>

              <input
                :ref="(el) => setInputRef(el, index)"
                v-model="editingValue"
                class="edit-input"
                placeholder="国家名"
                @keyup.enter="commitEdit(index)"
                @keyup.esc="cancelEdit"
              />

              <div class="card-actions">
                <button class="btn btn-primary" @click="commitEdit(index)">保存</button>
                <button class="btn btn-ghost" @click="cancelEdit">取消</button>
              </div>
            </template>

            <!-- 展示态 -->
            <template v-else>
              <div class="card-top">
                <span class="country-name" :class="{ 'is-blank': !country }">
                  {{ country || "未命名" }}
                </span>
                <span class="card-index">#{{ index + 1 }}</span>
              </div>

              <div class="card-actions">
                <button class="btn btn-ghost" @click="startEdit(index)">编辑</button>
                <button class="btn btn-danger" @click="removeCountry(index)">删除</button>
              </div>
            </template>
          </div>
        </transition-group>

        <div v-if="!list.length" class="empty-country">暂无国家配置</div>

        <div class="add-config-placeholder country" @click="addBlank">
          <div class="placeholder-icon">+</div>
          <div class="placeholder-text">添加新国家</div>
          <div class="placeholder-hint">点击创建新的国家</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, nextTick } from "vue"
import { ElMessage } from "element-plus"
import PanelHeader from "./PanelHeader.vue"

const props = defineProps({
  /** 国家列表：父层 cache.country.list，同一数组引用，直接读写 */
  list: { type: Array, default: () => [] },
  /** 标题栏公共按钮（重置 / 提交） */
  actions: { type: Array, default: () => [] },
  item: { type: Object, default: null },
  active: { type: [String, Number, null], default: null }
})

const keyword = ref("")
const editingIndex = ref(-1)
const editingValue = ref("")
const inputRefs = ref([])

/** 收集行内编辑输入框实例 */
const setInputRef = (el, index) => {
  if (el) inputRefs.value[index] = el
}

/** 创建空白卡片并直接进入编辑态 */
const addBlank = async () => {
  props.list.push("")
  await startEdit(props.list.length - 1)
}

/** 按输入值添加：空值退化为空白卡片，重复则拦截 */
const addByName = async () => {
  const value = keyword.value.trim()
  if (!value) {
    await addBlank()
    return
  }
  if (props.list.includes(value)) {
    ElMessage.warning("该国家已存在")
    return
  }
  props.list.push(value)
  keyword.value = ""
}

/** 进入编辑态：回填原值并聚焦 */
const startEdit = async (index) => {
  editingIndex.value = index
  editingValue.value = props.list[index] ?? ""
  await nextTick()
  inputRefs.value[index]?.focus()
  inputRefs.value[index]?.select()
}

/** 提交编辑：非空 + 查重后写回 */
const commitEdit = (index) => {
  const value = editingValue.value.trim()
  if (!value) {
    ElMessage.warning("国家名不能为空")
    return
  }
  if (props.list.some((c, i) => i !== index && c === value)) {
    ElMessage.warning("该国家已存在")
    return
  }
  props.list[index] = value
  cancelEdit()
}

/** 退出编辑态 */
const cancelEdit = () => {
  editingIndex.value = -1
  editingValue.value = ""
}

/** 删除指定下标的国家，并校正编辑态 */
const removeCountry = (index) => {
  props.list.splice(index, 1)
  if (editingIndex.value === index) {
    cancelEdit()
  } else if (editingIndex.value > index) {
    editingIndex.value -= 1
  }
}

/** 标题栏按钮：面板自身的「新增」+ 父层注入的公共按钮 */
const headerActions = computed(() => [
  { key: "add", title: "新增", icon: "+", onClick: addBlank },
  ...props.actions
])
</script>

<style scoped lang="scss">
@import "@scss/panel/panel-shared.scss";

$brand: #3b82f6;
$line: #eef1f5;
$muted: #94a3b8;

.panel-shell {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  padding: 20px 24px 0;
  box-sizing: border-box;
  overflow: hidden;
}

.panel-scroll {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 16px 0 24px;
  scrollbar-width: thin;
  scrollbar-color: #cbd5e1 transparent;

  &::-webkit-scrollbar {
    width: 5px;
  }
  &::-webkit-scrollbar-thumb {
    background: #cbd5e1;
    border-radius: 4px;
  }
}

.add-country-bar {
  position: sticky;
  top: 0;
  z-index: 6;
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  padding: 10px 12px;
  background: #f8fafc;
  border: 1px solid $line;
  border-radius: 12px;
}

.country-input {
  flex: 1;
  min-width: 0;
}

.list.country {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(210px, 1fr));
  gap: 14px;
  align-items: stretch;
  margin-top: 0;

  .card {
    height: auto;
    min-height: 116px;
    display: flex;
    flex-direction: column;
    gap: 0;
    padding: 14px 16px 12px;
    background: linear-gradient(180deg, #ffffff, #fcfdff);

    .card-top {
      flex: none;
      display: flex;
      align-items: flex-start;
      justify-content: space-between;
      gap: 8px;
      padding-bottom: 10px;
      border-bottom: 1px solid $line;
    }

    .card-title {
      font-size: 0.88rem;
      font-weight: 600;
      color: $brand;
    }

    .card-index {
      flex: none;
      font-size: 0.72rem;
      font-weight: 600;
      color: $muted;
      font-variant-numeric: tabular-nums;
    }

    .country-name {
      font-size: 0.98rem;
      font-weight: 600;
      color: #0f172a;
      line-height: 1.4;
      overflow-wrap: anywhere;

      &.is-blank {
        color: #cbd5e1;
        font-weight: 500;
      }
    }

    .edit-input {
      margin-top: 12px;
    }

    .card-actions {
      flex: none;
      width: 100%;
      margin-top: auto;
      padding-top: 10px;
      border-top: 1px solid $line;
      display: flex;
      gap: 8px;

      .btn {
        flex: 1;
        justify-content: center;
        padding: 6px 0;
        font-size: 0.8rem;
        border-radius: 8px;
      }
    }
  }

  .add-config-placeholder {
    width: auto;
    height: auto;
    min-height: 116px;
  }
}

.btn-ghost {
  background: #f8fafc;
  color: #475569;
  border: 1px solid $line;
}

.btn-danger {
  background: #fff5f5;
  color: #dc2626;
  border: 1px solid #fee2e2;

  &:hover {
    background: #fee2e2;
    filter: none;
  }
}
</style>