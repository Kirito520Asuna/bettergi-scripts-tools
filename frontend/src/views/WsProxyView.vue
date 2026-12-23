<template>
  <div class="home">
    <div class="container">
      <h1 class="title">{{ currentRoute.meta.title }}</h1>

      <!-- 搜索栏 -->
      <div class="card search-layout">
        <div class="form-group search-layout">
          <label class="label">UID:</label>
          <input
              v-model="searchUid"
              class="input"
              placeholder="输入 UID 搜索"
              @keyup.enter="handleSearch"
          />
        </div>
        <div class="actions">
          <button @click="handleSearch" class="btn primary">🔍 搜索</button>
          <button @click="resetSearch" class="btn secondary">🔄 重置搜索</button>
          <button @click="fetchData()" class="btn primary" :disabled="loading">🔃 刷新</button>
          <button @click="openAddDialog" class="btn success">➕ 新增</button>
          <button @click="batchDelete" class="btn danger" :disabled="selectedRows.length === 0">
            🗑️ 批量删除
          </button>
        </div>
      </div>

      <!-- 表格展示 -->
      <div class="card">
        <div class="table-container">
          <PageLoading v-if="loading" :loading="loading" text="数据加载中" />
          <el-table
              v-else
              :data="tableData"
              border
              style="width:100%"
              @selection-change="handleSelectionChange"
          >
            <!-- 多选框列 -->
            <el-table-column type="selection" width="55"/>

            <el-table-column prop="uid" label="UID"/>

            <el-table-column label="操作类型">
              <template #default="{ row }">
                {{ actionMap.get(row.action) || '-' }}
              </template>
            </el-table-column>

            <el-table-column prop="ws_url" label="WS 地址">
              <template #default="{ row }">
                {{ row.ws_url || '-' }}
              </template>
            </el-table-column>

            <el-table-column prop="ws_proxy_url" label="代理地址">
              <template #default="{ row }">
                {{ row.ws_proxy_url || '-' }}
              </template>
            </el-table-column>

            <el-table-column label="Token">
              <template #default="{ row }">
      <span class="token-display">
        {{ row.ws_token ? row.ws_token.substring(0, 8) + '***' : '-' }}
      </span>
              </template>
            </el-table-column>

            <el-table-column prop="at_list" label="AT 列表">
              <template #default="{ row }">
                {{ row.at_list || '-' }}
              </template>
            </el-table-column>

            <el-table-column prop="user_id" label="用户 ID">
              <template #default="{ row }">
                {{ row.user_id || '-' }}
              </template>
            </el-table-column>

            <el-table-column prop="group_id" label="群 ID">
              <template #default="{ row }">
                {{ row.group_id || '-' }}
              </template>
            </el-table-column>

            <!-- 操作列固定右侧 -->
            <el-table-column label="操作" fixed="right" width="180">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleEdit(row)">✏️ 编辑</el-button>
                <el-button link type="danger" @click="handleDelete(row.uid)">🗑️ 删除</el-button>
              </template>
            </el-table-column>

            <!-- 空数据插槽，替代外面 empty‑data 容器 -->
            <template #empty>
              <div class="empty-data">暂无数据</div>
            </template>
          </el-table>
        </div>

        <div class="pagination-wrap">
          <!-- 分页 -->
          <el-pagination
              style="margin-top: 15px; justify-content: flex-end;"
              v-model:current-page="tablePage.pageNumber"
              v-model:page-size="tablePage.pageSize"
              :total="tablePage.total"
              :page-sizes="[10, 20, 50, 100]"
              append-size-to="#app"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
          />
        </div>
      </div>

      <!-- 新增/编辑对话框 -->
      <el-dialog
          v-model="showDialog"
          :title="isEditMode ? '编辑授权' : '新增授权'"
          :width="dialogWidth"
          :close-on-click-modal="false"
          append-to-body
      >
        <div class="form-group">
          <label class="label">UID <span class="required">*</span></label>
          <input
              v-model="formData.uid"
              class="input"
              placeholder="请输入 UID"
              :disabled="isEditMode"
          />
        </div>
        <div class="form-group">
          <label class="label">操作类型<span class="required">*</span></label>
          <select v-model="formData.action" class="input">
            <option value="">请选择</option>
            <option value="send_private_msg">私聊</option>
            <option value="send_group_msg">群聊</option>
          </select>
        </div>
        <div class="form-group">
          <label class="label">WS 地址</label>
          <input
              v-model="formData.ws_url"
              class="input"
              placeholder="例如：ws://127.0.0.1:8080/ws"
          />
        </div>
        <div class="form-group">
          <label class="label">WS 代理地址</label>
          <input
              v-model="formData.ws_proxy_url"
              class="input"
              placeholder="可选，代理服务器地址"
          />
        </div>
        <div class="form-group">
          <label class="label">授权 Token</label>
          <input
              v-model="formData.ws_token"
              class="input"
              type="password"
              placeholder="可选，用于身份验证"
          />
        </div>
        <div class="form-group">
          <label class="label">AT 列表</label>
          <input
              v-model="formData.at_list"
              class="input"
              placeholder="可选，AT 相关人员列表"
          />
        </div>
        <div class="form-group">
          <label class="label">用户 ID</label>
          <input
              v-model="formData.user_id"
              class="input"
              placeholder="可选，QQ 用户 ID"
          />
        </div>
        <div class="form-group">
          <label class="label">群 ID</label>
          <input
              v-model="formData.group_id"
              class="input"
              placeholder="可选，QQ 群 ID"
          />
        </div>
        <template #footer>
          <el-button @click="closeDialog">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </template>
      </el-dialog>
    </div>

    <Fixed/>
  </div>
</template>

<script setup>
import {ref, computed, onMounted} from 'vue';
import {ElMessage} from 'element-plus';
import router from '@router/router';
import {
  getAccessPage,
  saveAccess,
  deleteAccess
} from '@api/ws/wsProxy.js';
import {getHostPrefix} from "@utils/ApiRequest.js";
import {ShowConfirm} from "@utils/global.js";
import Fixed from "@component/Fixed.vue";
import PageLoading from "@component/PageLoading.vue";

const actionMap = new Map([
  ['send_private_msg', '私聊'],
  ['send_group_msg', '群聊']
])
const currentRoute = ref(router.currentRoute)
const tableData = ref([]);
const searchUid = ref('');
const selectedRows = ref([]);
const showDialog = ref(false);
const isEditMode = ref(false);
const loading = ref(false);

/** 弹窗宽度：小屏自适应 */
const dialogWidth = computed(() => {
  if (typeof window !== 'undefined') {
    return window.innerWidth <= 768 ? '92%' : '600px'
  }
  return '600px'
})

function getWsProxyHostPrefix() {
  return getHostPrefix();
}

/** 表单默认值 */
const defaultFormData = () => ({
  uid: '',
  action: '',
  ws_url: '',
  ws_proxy_url: getWsProxyHostPrefix() + 'ws-proxy/message/send',
  ws_token: '',
  at_list: '',
  user_id: '',
  group_id: ''
});

const formData = ref(defaultFormData());

const tablePage = ref({
  pageNumber: 1,// 当前页码
  pageSize: 10,// 每页大小
  pages: 1,// 总页数
  total: 0// 总记录数
})

// 表格选中变化回调
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}


onMounted(() => {
  fetchData();
});

const fetchData = async () => {
  loading.value = true;
  try {
    const search = {uid: searchUid.value.trim() || undefined}
    const page = {pageNumber: tablePage.value.pageNumber, pageSize: tablePage.value.pageSize}
    const {list, total, pages} = await getAccessPage(search, page);
    tableData.value = Array.isArray(list) ? list : [];
    tablePage.value.total = total;
    tablePage.value.pages = pages;
  } catch (error) {
    console.error('获取数据失败:', error);
    ElMessage.error('获取数据失败：' + (error.message || '未知错误'));
  } finally {
    loading.value = false;
  }
};

const handleSizeChange = async () => {
  await fetchData()
}
const handleCurrentChange = async () => {
  await fetchData()
}

const handleSearch = async () => {
  tablePage.value.pageNumber = 1;
  await fetchData();
};

const resetSearch = async () => {
  searchUid.value = '';
  tablePage.value.pageNumber = 1;
  await fetchData();
};

const openAddDialog = () => {
  isEditMode.value = false;
  formData.value = defaultFormData();
  showDialog.value = true;
};

const handleEdit = (item) => {
  isEditMode.value = true;
  formData.value = {...item};
  showDialog.value = true;
};

const closeDialog = () => {
  showDialog.value = false;
};

const handleSubmit = async () => {
  if (!formData.value.uid) {
    ElMessage.warning('请输入 UID');
    return;
  } else if (!formData.value.action) {
    ElMessage.warning('请输入操作类型');
    return;
  }

  try {
    await saveAccess(formData.value);
    ElMessage.success(isEditMode.value ? '更新成功' : '添加成功');
    closeDialog();
    await fetchData();
  } catch (error) {
    console.error('保存失败:', error);
    ElMessage.error('保存失败：' + (error.message || '未知错误'));
  }
};

const handleDelete = async (uid) => {
  try {
    await ShowConfirm(`确定要删除 UID "${uid}" 的授权吗？`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    await deleteAccess(uid);
    ElMessage.success('删除成功');
    await fetchData();
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error);
      ElMessage.error('删除失败：' + (error.message || '未知错误'));
    }
  }
};

const batchDelete = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要删除的记录');
    return;
  }

  try {
    await ShowConfirm(`确定要删除选中的 ${selectedRows.value.length} 条记录吗？`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    await deleteAccess(selectedRows.value.map(item => item.uid).join(','));
    ElMessage.success(`成功删除 ${selectedRows.value.length} 条记录`);
    selectedRows.value = [];
    await fetchData();
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error);
      ElMessage.error('批量删除失败：' + (error.message || '未知错误'));
    }
  }
};

</script>

<style scoped lang="scss">
.container {
  width: 80vw;
  height: 100vh;

  margin: 0 auto;
  padding: 20px;
}

.title {
  color: #11d8ea;
  font-size: 3rem;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);

  text-align: center;
  margin-bottom: 10px;
  font-size: 32px;
  -webkit-background-clip: text;
  background-clip: text;
  box-shadow: 0 15px 35px rgba(102, 126, 234, 0.3);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  padding: 40px;
}

.card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.form-group {
  margin-bottom: 15px;
  display: flex;

  &.search-layout {
    display: flex;
    align-items: center;
    gap: 15px;
  }
}

.label {
  width: 120px;
  flex-shrink: 0;
  font-weight: 600;
  color: #333;
}

.form-group.search-layout .label {
  width: auto;
  margin-bottom: 0;
  flex-shrink: 0;
}

.required {
  color: #ff4d4f;
  margin-left: 4px;
}

.input {
  flex: 1;
  padding: 10px;
  border: 2px solid #e0e0e0;
  border-radius: 6px;
  font-size: 14px;
  transition: all 0.3s;
}

.form-group.search-layout .input {
  flex: 1;
  min-width: 0;
}

.input:focus {
  border-color: #667eea;
  outline: none;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 15px;
}

.container {
  .btn {
    padding: 10px 20px;
    border: none;
    border-radius: 6px;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.3s;
    font-weight: 600;

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
    }

    &:disabled {
      opacity: 0.5;
      cursor: not-allowed;
    }

    &.primary:hover {
      background: #10a4d1;
    }

    &.secondary:hover {
      background: #d59013;
    }

    &.success:hover {
      background: #11d815;
    }

    &.danger:hover {
      background: #d50838;
    }
  }
}

.table-container {
  height: 60vh;
  overflow-x: auto;
}

.empty-data {
  text-align: center;
  padding: 40px;
  color: #999;
}

.token-display {
  font-family: monospace;
  color: #666;
  background: #f5f5f5;
  padding: 2px 6px;
  border-radius: 3px;
}


@media (max-width: 768px) {
  .container {
    padding: 15px;
    max-width: 100%;
    width: 100vw;
    height: auto;
    min-height: 100vh;
  }

  .title {
    font-size: 1.8rem;
    margin-bottom: 20px;
    padding: 20px;
    border-radius: 12px;
  }

  .card {
    padding: 15px;
    border-radius: 10px;
    margin-bottom: 15px;
  }

  .form-group {
    flex-direction: column;
    gap: 8px;
    margin-bottom: 12px;
  }

  .form-group.search-layout {
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
  }

  .label {
    width: auto;
    margin-bottom: 5px;
    font-size: 13px;
  }

  .form-group.search-layout .label {
    width: auto;
    margin-bottom: 0;
  }

  .input {
    width: 100%;
    font-size: 13px;
    padding: 9px;
  }

  .actions {
    flex-direction: column;
    gap: 10px;
    margin-top: 12px;
  }

  .container .btn {
    width: 100%;
    padding: 12px 16px;
    font-size: 14px;
  }

  .container .btn:hover {
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
  }

  .table-container {
    height: 50vh;
    overflow-x: auto;
  }

  .empty-data {
    padding: 30px;
    font-size: 14px;
  }

  .token-display {
    font-size: 12px;
    padding: 2px 5px;
  }
}

@media (max-width: 480px) {
  .container {
    padding: 10px;
    width: 100vw;
  }

  .title {
    font-size: 1.4rem;
    margin-bottom: 15px;
    padding: 15px;
    border-radius: 10px;
  }

  .card {
    padding: 12px;
    border-radius: 8px;
    margin-bottom: 12px;
  }

  .form-group.search-layout {
    flex-direction: column;
    align-items: stretch;
    gap: 8px;
  }

  .label {
    font-size: 12px;
    margin-bottom: 4px;
  }

  .input {
    font-size: 12px;
    padding: 8px;
    border-radius: 5px;
  }

  .actions {
    gap: 8px;
    margin-top: 10px;
  }

  .container .btn {
    padding: 10px 14px;
    font-size: 13px;
  }

  .container .btn:hover {
    transform: translateY(-1px);
    box-shadow: 0 3px 10px rgba(102, 126, 234, 0.25);
  }

  .table-container {
    height: 45vh;
  }

  .empty-data {
    padding: 20px;
    font-size: 12px;
  }

  .token-display {
    font-size: 10px;
    padding: 2px 4px;
    border-radius: 2px;
  }
}
</style>
