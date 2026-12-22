<template>
  <div class="home">
    <div class="header-fixed">
      <h1>秘境</h1>
      <h2>{{ selectedType || '请选择一个类型' }}</h2>
      <div class="toolbar">
        <button @click="openAddDialog" class="btn primary">新增</button>
      </div>
    </div>

    <div class="layout">
      <!-- 左侧固定区域：仅展示 type -->
      <DomainSidebar :grouped-data="groupedData" @select="selectType"/>

      <!-- 右侧主内容区域 -->
      <DomainCardList
          :items="selectedTypeItems"
          :selected-type="selectedType"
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
        @type-change="handleTypeChange"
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
    <Fixed/>
  </div>
</template>

<script setup>
import {ref, computed, onMounted} from 'vue';
import {domainsDefault} from "@utils/defaultdata.js";
import {getBaseJsonAll, saveBaseJsonAll} from "@api/auto_plan/autoPlan.js";
import {ElMessage} from "element-plus";
import Fixed from "@component/Fixed.vue";
import DomainSidebar from "@component/auto-plan-domain/DomainSidebar.vue";
import DomainCardList from "@component/auto-plan-domain/DomainCardList.vue";
import DomainFormDialog from "@component/auto-plan-domain/DomainFormDialog.vue";
import {getMaxListLength, createDefaultList} from "@component/auto-plan-domain/helpers.js";

const domainData = ref([]);
const selectedTypeItems = ref([]);
const selectedType = ref('');

// 弹窗控制
const showEditDialog = ref(false);
const showAddDialog = ref(false);
const editingItem = ref(null);
const editingIndex = ref(-1);

// 新增数据
const newItem = ref({
  name: '',
  type: '',
  hasOrder: true,
  list: []
});

// 按 type 分组
const groupedData = computed(() => {
  const groups = {};
  domainData.value.forEach(item => {
    if (!groups[item.type]) groups[item.type] = [];
    groups[item.type].push(item);
  });
  return groups;
});

// 选择类型
const selectType = (type) => {
  selectedType.value = type;
  selectedTypeItems.value = groupedData.value[type] || [];
};

// 打开新增弹窗
const openAddDialog = () => {
  newItem.value = {
    name: '',
    type: selectedType.value || '天赋',
    hasOrder: true,
    list: createDefaultList(selectedType.value || '天赋')
  };
  showAddDialog.value = true;
};

// 点击卡片进入编辑
const editSingleCard = (index) => {
  editingIndex.value = index;
  const item = selectedTypeItems.value[index];
  const maxLength = getMaxListLength(item.type);
  const newList = Array(maxLength).fill(undefined);
  if (item.list) {
    item.list.forEach((val, idx) => {
      if (idx < maxLength) newList[idx] = val;
    });
  }
  editingItem.value = {
    ...item,
    list: newList
  };
  showEditDialog.value = true;
};

// 关闭编辑弹窗
const closeEditDialog = () => {
  showEditDialog.value = false;
  editingItem.value = null;
  editingIndex.value = -1;
};

// 处理编辑时类型切换
const handleEditTypeChange = () => {
  const maxLength = getMaxListLength(editingItem.value.type);
  const newList = Array(maxLength).fill(undefined);
  editingItem.value.list.forEach((val, idx) => {
    if (idx < maxLength) newList[idx] = val;
  });
  editingItem.value.list = newList;
};

// 保存当前编辑的卡片
const saveCurrentItem = async () => {
  if (!editingItem.value.name.trim()) {
    ElMessage.warning('请填写秘境名称');
    return;
  }

  const originalItem = selectedTypeItems.value[editingIndex.value];
  const originalIndex = domainData.value.indexOf(originalItem);

  domainData.value[originalIndex] = {
    name: editingItem.value.name,
    type: editingItem.value.type,
    hasOrder: editingItem.value.hasOrder,
    list: editingItem.value.list.filter(item => item !== undefined)
  };

  selectType(selectedType.value);

  await saveAll()

  closeEditDialog();
  ElMessage.success('保存成功');
};
const saveAll = async () => {
  for (let val of domainData.value) {

    if (!val.name.trim()) {
      ElMessage.warning('请填写秘境名称');
      return;
    }
    if (val?.type?.trim() === '圣遗物') {
      val.hasOrder = false
    }
    val.list = val.list.filter(item => item !== undefined && item.trim() !== "");

    if (val?.list?.length <= 0) {
      ElMessage.warning('请填写物品列表');
      return;
    }

    if (val?.list?.length !== 2 && val?.type === '圣遗物') {
      ElMessage.warning(val?.type + '物品填写不全');
      return;
    } else if (val?.list?.length !== 3 && val?.type !== '圣遗物') {
      ElMessage.warning(val?.type + '物品填写不全');
      return;
    } else if (val?.list?.length > 2 && val?.type === '圣遗物') {
      ElMessage.warning('非法数据！');
      return;
    } else if (val?.list?.length > 3 && val?.type !== '圣遗物') {
      ElMessage.warning('非法数据！');
      return;
    }
  }
  await saveBaseJsonAll(domainData.value);
  ElMessage.success('保存成功');
};
// 删除当前编辑的卡片
const deleteCurrentItem = async () => {
  const originalItem = selectedTypeItems.value[editingIndex.value];
  const originalIndex = domainData.value.indexOf(originalItem);

  if (originalIndex > -1) {
    domainData.value.splice(originalIndex, 1);
    selectType(selectedType.value);
    await saveAll()
    closeEditDialog();
    ElMessage.success('已删除');
  }
};

// 处理新增时类型切换
const handleTypeChange = () => {
  newItem.value.list = createDefaultList(newItem.value.type);
};

// 确认新增
const confirmAddItem = async () => {
  if (!newItem.value.name.trim()) {
    ElMessage.warning('请填写秘境名称');
    return;
  }

  const itemToAdd = {
    name: newItem.value.name,
    type: newItem.value.type,
    hasOrder: newItem.value.hasOrder,
    list: newItem.value.list.filter(item => item !== undefined)
  };

  domainData.value.push(itemToAdd);
  selectType(selectedType.value);
  await saveAll()
  showAddDialog.value = false;
  ElMessage.success('添加成功');
};

// 获取数据
const fetchDomains = async () => {
  try {
    const response = await getBaseJsonAll();
    if (response && response.length > 0) {
      domainData.value = response;
    } else {
      ElMessage.warning('无数据存储，使用默认秘境数据。');
      domainData.value = JSON.parse(JSON.stringify(domainsDefault));
    }
  } catch (error) {
    console.error('请求失败:', error);
    ElMessage.warning('使用默认秘境数据。');
    domainData.value = JSON.parse(JSON.stringify(domainsDefault));
  }
};

onMounted(() => {
  fetchDomains();
});
</script>

<style scoped lang="scss">
.home {
  width: 100vw;
  height: 100vh !important;
}

.layout {
  display: flex;
  width: 100vw;
  height: 100vh;
}

.header-fixed {
  width: 20%;
  position: fixed;
  top: 10px;
  left: 300px; /* 与左侧 sidebar 宽度对齐 */
  right: 300px;
  padding: 16px 40px;
  border-radius: 12px;
  z-index: 10;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px); /* 毛玻璃效果 */
  gap: 20px;

  h1 {
    font-size: 26px;
    font-weight: 700;
    color: #4195ff;
    margin-bottom: 4px;
  }

  h2 {
    font-size: 16px;
    color: #e6a327;
    font-weight: 500;
    margin-bottom: 20px;
    margin-top: 0;
  }
}

/* 头部工具栏按钮 */
.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn.primary {
  background: linear-gradient(135deg, #4195ff, #00ffff);
  color: white;
}

.btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}
</style>
