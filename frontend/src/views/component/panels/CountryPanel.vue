<template>
  <div class="panel-shell">
    <PanelHeader :item="item" :actions="headerActions" />
    <div class="panel-scroll">
      <div class="list country">
        <transition-group name="list">
          <div
            v-for="(country, index) in list"
            :key="index"
            class="card country"
          >
            <div class="card-top">
              <span class="country-name" :class="{ 'is-blank': !country }">
                {{ country || "未命名" }}
              </span>
              <span class="card-index">#{{ index + 1 }}</span>
            </div>

            <div class="card-actions">
              <button class="btn btn-ghost" @click="openEdit(index)">编辑</button>
              <button class="btn btn-danger" @click="removeCountry(index)">删除</button>
            </div>
          </div>
        </transition-group>

        <div v-if="!list.length" class="empty-country">暂无国家配置</div>

        <div class="add-config-placeholder country" @click="openAdd">
          <div class="placeholder-icon">+</div>
          <div class="placeholder-text">添加新国家</div>
          <div class="placeholder-hint">点击创建新的国家</div>
        </div>
      </div>
    </div>

    <!-- 新增/编辑弹窗：接全局暗色玻璃主题 -->
    <el-dialog
        v-model="showDialog"
        :title="dialogMode === 'edit' ? '编辑国家' : '新增国家'"
        width="420px"
        append-to-body
        @close="closeDialog"
    >
      <div class="form-group">
        <label>国家名称</label>
        <input v-model="formName" class="field-input" placeholder="国家名称" @keyup.enter="commitDialog"/>
      </div>

      <template #footer>
        <button v-if="dialogMode === 'edit'" class="btn danger" @click="removeEditing">删除</button>
        <button class="btn secondary" @click="closeDialog">取消</button>
        <button class="btn success" @click="commitDialog">{{ dialogMode === 'edit' ? '保存' : '添加' }}</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from "vue"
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

// 弹窗控制
const showDialog = ref(false)
const dialogMode = ref('add')
const editingIndex = ref(-1)
const formName = ref('')

/** 打开新增弹窗 */
const openAdd = () => {
  dialogMode.value = 'add'
  editingIndex.value = -1
  formName.value = ''
  showDialog.value = true
}

/** 打开编辑弹窗：回填原值 */
const openEdit = (index) => {
  dialogMode.value = 'edit'
  editingIndex.value = index
  formName.value = props.list[index] ?? ''
  showDialog.value = true
}

/** 关闭弹窗并复位状态 */
const closeDialog = () => {
  showDialog.value = false
  editingIndex.value = -1
  formName.value = ''
}

/** 弹窗提交：非空 + 查重后写回父层缓存（提交按钮统一落库） */
const commitDialog = () => {
  const value = formName.value.trim()
  if (!value) {
    ElMessage.warning("国家名不能为空")
    return
  }
  if (props.list.some((c, i) => i !== editingIndex.value && c === value)) {
    ElMessage.warning("该国家已存在")
    return
  }
  if (dialogMode.value === 'edit') {
    props.list[editingIndex.value] = value
  } else {
    props.list.push(value)
  }
  closeDialog()
}

/** 弹窗内删除当前编辑的国家 */
const removeEditing = () => {
  if (editingIndex.value > -1) props.list.splice(editingIndex.value, 1)
  closeDialog()
}

/** 删除指定下标的国家 */
const removeCountry = (index) => {
  props.list.splice(index, 1)
}

/** 标题栏按钮：面板自身的「新增」+ 父层注入的公共按钮 */
const headerActions = computed(() => [
  { key: "add", title: "新增", icon: "+", onClick: openAdd },
  ...props.actions
])
</script>

<style scoped lang="scss">
@import "@scss/panel/panel-shared.scss";

$line: #eef1f5;
$muted: #94a3b8;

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

/* ═══════ 弹窗表单：暗色输入由 global-popup 的 .form-group 规则接管 ═══════ */
.form-group {
  margin-bottom: 16px;

  label {
    display: block;
    margin-bottom: 8px;
    font-weight: 600;
    font-size: 14px;
  }
}

.field-input {
  width: 100%;
  padding: 10px 14px;
  border-radius: 8px;
  font-size: 14px;
  box-sizing: border-box;
}

/* 弹窗 footer 按钮：类型着色玻璃 */
.btn.success,
.btn.secondary,
.btn.danger {
  padding: 9px 18px;
  border-radius: 10px;
  font-size: 14px;
  border: 1px solid transparent;
}

.btn.success {
  background: rgba(103, 194, 58, 0.16);
  border-color: rgba(103, 194, 58, 0.45);
  color: #95d475;

  &:hover {
    background: rgba(103, 194, 58, 0.28);
  }
}

.btn.secondary {
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(255, 255, 255, 0.18);
  color: #d1d5db;

  &:hover {
    background: rgba(255, 255, 255, 0.15);
  }
}

.btn.danger {
  background: rgba(245, 108, 108, 0.14);
  border-color: rgba(245, 108, 108, 0.45);
  color: #f89898;

  &:hover {
    background: rgba(245, 108, 108, 0.26);
  }
}
</style>