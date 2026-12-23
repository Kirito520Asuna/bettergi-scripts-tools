<template>
  <!-- 队伍信息列表对话框 -->
  <el-dialog
      class="team-info"
      v-model="teamInfo.showDialog.info"
      title="队伍信息"
      width="80%" style="height: 80vh"
      :close-on-click-modal="false"
      @close="closeDialogTeamInfo"
  >
    <div class="team-info-dialog">
      <!-- 搜索区域 -->
      <el-form :inline="true" :model="teamInfo.search" class="team-info-search">
        <el-form-item label="UID">
          <el-input
              v-model="teamInfo.search.uid"
              placeholder="请输入 UID"
              clearable
              style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-input
              v-model="teamInfo.search.type"
              placeholder="请输入类型"
              clearable
              style="width: 180px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="action-button" @click="loadTeamInfoList">搜索</el-button>
          <el-button class="action-button" @click="resetTeamInfoSearch">重置</el-button>
          <el-button class="action-button" @click="openEditTeamInfo(false)">新增</el-button>
          <el-button
              type="danger"
              :disabled="selectedTeamRows.size === 0"
              @click="handleDeleteTeamInfo(true)"
              class="action-button"
          >
            批量删除
          </el-button>
          <el-button type="primary" class="action-button" @click="teamInfo.showDialog.api=true">查看JS及配置API
          </el-button>
        </el-form-item>
      </el-form>
      <!--表格容器 flex:1 吃掉中间全部剩余高度 -->
      <div class="team-info-table-wrap">
        <PageLoading v-if="teamInfoLoading" :loading="teamInfoLoading" text="页面加载中" />
        <!-- 队伍信息表格 -->
        <el-table v-else :data="teamInfo.list" border
                  ref="teamInfoTableRef"
                  @selection-change="handleSelectionChangeTeamInfo"
        >
          <!-- 多选框列 -->
          <el-table-column type="selection" width="55"/>
          <el-table-column prop="id" label="ID" width="80"/>
          <el-table-column prop="uid" label="UID" min-width="120"/>
          <el-table-column prop="type" label="分组类型" min-width="100"/>
          <el-table-column prop="team" label="队伍" min-width="150"/>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="openEditTeamInfo(true, row)">
                编辑
              </el-button>
              <el-button type="danger" size="small" @click="handleDeleteTeamInfo(false,[row.id])">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <!-- 分页：固定在容器底部，不会跟着表格滚动 -->
      <div class="team-info-pagination-wrap">
        <el-pagination
            v-model:current-page="teamInfo.pageNumber"
            v-model:page-size="teamInfo.pageSize"
            :total="teamInfo.total"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleTeamInfoSizeChange"
            @current-change="handleTeamInfoCurrentChange"
        />
      </div>
    </div>

  </el-dialog>
  <!-- JS 及配置 API 弹窗 -->
  <el-dialog
      v-if="teamInfo.showDialog.api"
      v-model="teamInfo.showDialog.api"
      :close-on-click-modal="false"
      append-to-body
      class="api-config-dialog"
  >
    <template #header>
      <div class="dialog-header">
        <el-icon>
          <Connection/>
        </el-icon>
        <span>JS 及配置 API</span>
      </div>
    </template>
    <div class="api-dialog-content">
      <PageLoading v-if="apiLoading" :loading="apiLoading" text="API加载中" />
      <template v-else>
        <div class="api-grid">
        <div class="api-item" v-for="(item,index) in SwitchPartyJsonApiList" :key="index">
          <div class="api-item-header">
            <span class="api-name">{{ item.name }}</span>
            <el-tag size="small" type="info" effect="plain">API {{ index + 1 }}</el-tag>
          </div>
          <div class="api-value-container">
            <code class="api-value">{{ item.value }}</code>
          </div>
          <div class="api-actions" v-if="item.to || item.auth_copy">
            <el-tooltip v-if="item.to" :content="item.to.desc" placement="top">
              <el-button
                  type="primary"
                  size="small"
                  :icon="Link"
                  @click="item.to.click(item.to.value)"
              >
                {{ item.to.text }}
              </el-button>
            </el-tooltip>
            <el-tooltip v-if="item.auth_copy" content="复制到剪贴板" placement="top">
              <el-button
                  type="success"
                  size="small"
                  :icon="DocumentCopy"
                  @click="CopyToClipboard(item.value)"
              >
                复制
              </el-button>
            </el-tooltip>
          </div>
        </div>
      </div>
      <div v-if="!SwitchPartyJsonApiList || SwitchPartyJsonApiList.length === 0" class="empty-state">
        <el-empty description="暂无可用 API" :image-size="80"/>
      </div>
      </template>
    </div>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="teamInfo.showDialog.api = false">关闭</el-button>
      </div>
    </template>
  </el-dialog>
  <!-- 新增/编辑队伍信息对话框 -->
  <el-dialog
      v-model="teamInfoEditVisible"
      :title="teamInfo.showDialog.edit ? '编辑队伍信息' : '新增队伍信息'"
      width="500px"
      :close-on-click-modal="false"
      append-to-body
      @close="closeEditTeamInfo"
  >
    <el-form
        :model="teamInfo.info"
        ref="teamInfoFormRef"
        :rules="teamInfoRules"
        label-width="80px"
    >
      <el-form-item label="ID" v-if="teamInfo.showDialog.edit">
        <el-input v-model="teamInfo.info.id" disabled/>
      </el-form-item>
      <el-form-item label="UID" prop="uid">
        <el-input v-model="teamInfo.info.uid" placeholder="请输入 UID"/>
      </el-form-item>
      <el-form-item label="分组类型" prop="type">
        <el-input v-model="teamInfo.info.type" placeholder="请输入类型"/>
      </el-form-item>
      <el-form-item label="队伍" prop="team">
        <el-input v-model="teamInfo.info.team" placeholder="请输入队伍"/>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="closeEditTeamInfo">取消</el-button>
      <el-button type="primary" @click="handleSubmitTeamInfo">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import {computed, ref} from "vue"
import {ElMessage} from "element-plus"
import {Connection, Link, DocumentCopy} from '@element-plus/icons-vue'
import {getTeamInfoPage, deleteTeamInfoIds, updateTeamInfo, getTeamInfo} from "@api/uid/uid.js"
import router from "@router/router.js"
import {CopyToClipboard} from "@utils/local.js"
import {getHostPrefix} from "@utils/ApiRequest.js"
import {getTokenInfo} from "@api/auth/token.js"
import {ShowConfirm} from "@utils/global.js"
import PageLoading from "@component/PageLoading.vue";

/** 队伍信息默认值（工厂函数，避免浅拷贝共享嵌套对象） */
const teamInfoDefault = () => ({
  search: {
    id: undefined,
    uid: undefined,
    type: undefined,
  },// 搜索条件
  showDialog: {
    info: false,// 队伍信息对话框是否显示
    add: false,// 新增对话框是否显示
    edit: false,// 编辑对话框是否显示
    api: false,// API对话框是否显示
  },
  info: {id: undefined, uid: undefined, type: undefined, team: undefined},// 队伍信息 新增/编辑
  list: [],// 队伍信息列表
  pageNumber: 1,// 当前页码
  pageSize: 10,// 每页大小
  pages: 1,// 总页数
  total: 0// 总记录数
})
const teamInfo = ref(teamInfoDefault())
const teamInfoLoading = ref(false)
const teamInfoFormRef = ref()

// 打开队伍信息弹窗（供父组件调用），uid 可选用于预填搜索条件
const open = async (uid) => {
  teamInfo.value.showDialog.info = true
  // 仅当 uid 是字符串时才赋值，避免事件对象或其他类型误入
  if (typeof uid === 'string' && uid.trim() !== '') {
    teamInfo.value.search.uid = uid
    teamInfo.value.info.uid = uid
  } else {
    teamInfo.value.search.uid = undefined
    teamInfo.value.info.uid = undefined
  }
  await loadTeamInfoList()
  await initSwitchPartyJson()
}
defineExpose({open})

// 打开新增/编辑队伍信息对话框
const openEditTeamInfo = async (edit, info = {id: undefined, uid: undefined, type: undefined, team: undefined}) => {
  teamInfo.value.showDialog.edit = edit
  teamInfo.value.showDialog.add = !edit
  teamInfo.value.info = {...info}
  if (!teamInfo.value.info.uid) {
    teamInfo.value.info.uid = teamInfo.value.search.uid
  }
}

// 关闭新增/编辑队伍信息对话框并刷新列表
const closeEditTeamInfo = async () => {
  teamInfo.value.showDialog.edit = false
  teamInfo.value.showDialog.add = false
  teamInfo.value.info = {...teamInfoDefault().info}
  await loadTeamInfoList()
}

// 关闭队伍信息弹窗并重置状态
const closeDialogTeamInfo = async () => {
  teamInfo.value = teamInfoDefault()
}

// 加载队伍信息列表
const loadTeamInfoList = async () => {
  teamInfoLoading.value = true
  try {
    const search = {...teamInfo.value.search}
    const page = {pageNumber: teamInfo.value.pageNumber, pageSize: teamInfo.value.pageSize}
    const {list, total, pages} = await getTeamInfoPage(search, page)
    teamInfo.value.list = list || []
    teamInfo.value.total = total
    teamInfo.value.pages = pages
  } catch (error) {
    console.error('获取队伍信息失败:', error)
    ElMessage.error('获取队伍信息失败')
  } finally {
    teamInfoLoading.value = false
  }
}
// 控制新增/编辑对话框显示的计算属性
const teamInfoEditVisible = computed({
  get: () => teamInfo.value.showDialog.info && (teamInfo.value.showDialog.add || teamInfo.value.showDialog.edit),
  set: (val) => {
    if (!val) {
      teamInfo.value.showDialog.add = false
      teamInfo.value.showDialog.edit = false
    }
  }
})
// 队伍信息表单验证规则
const teamInfoRules = {
  uid: [{required: true, message: '请输入 UID', trigger: 'blur'}],
  type: [{required: true, message: '请输入类型', trigger: 'blur'}],
  team: [{required: true, message: '请输入队伍', trigger: 'blur'}]
}
// 重置队伍信息搜索条件并重新加载
const resetTeamInfoSearch = () => {
  teamInfo.value.search = {id: undefined, uid: undefined, type: undefined}
  teamInfo.value.pageNumber = 1
  loadTeamInfoList()
}

// 分页事件处理
const handleTeamInfoSizeChange = async () => {
  await loadTeamInfoList()
}
const handleTeamInfoCurrentChange = async () => {
  await loadTeamInfoList()
}

/**
 * 校验 uid + type 组合是否重复
 * 返回 true 代表可继续提交
 */
const checkTeamInfoUnique = async () => {
  const {uid: currentUid, type: currentType, id: currentId} = teamInfo.value.info
  // 缺少 uid 或 type 时无法调用接口，交由表单必填校验处理
  if (!currentUid || !currentType) return true

  try {
    // 调用后端接口查询相同 uid + type 的数据
    const res = await getTeamInfo({uid: currentUid, type: currentType})
    if (!res) return true

    const {id, uid, type} = res
    if (currentId) {
      //编辑场景
      return !(currentId !== id && uid === currentUid && type === currentType)
    } else {
      // 新增场景：已经存在记录说明重复
      return !(uid === currentUid && type === currentType)
    }
  } catch (error) {
    // 查询失败时放行，最终交给后端错误兜底
    console.error('队伍信息唯一性校验失败:', error)
    return true
  }
}

// 提交新增/编辑队伍信息
const handleSubmitTeamInfo = async () => {
  // 先做表单校验
  try {
    await teamInfoFormRef.value.validate()
  } catch {
    return
  }

  // 再走后端唯一性校验
  if (!(await checkTeamInfoUnique())) {
    ElMessage.warning('UID 与类型的组合已存在，请修改后再提交')
    return
  }

  try {
    const isEdit = teamInfo.value.showDialog.edit
    await ShowConfirm(`确定要${isEdit ? '修改' : '新增'}该队伍信息吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    let info = {...teamInfo.value.info}
    info = await updateTeamInfo(info)
    teamInfo.value.info = {...info}
    ElMessage.success(`${isEdit ? '修改' : '新增'}成功`)
    await closeEditTeamInfo()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('操作失败:', error)
      ElMessage.error('操作失败')
    }
  }
}

// 删除队伍信息
const handleDeleteTeamInfo = async (all = false, ids = []) => {
  try {
    await ShowConfirm(`确定要删除${all ? `选中的 ${selectedTeamRows.value.size} 条` : '该'}队伍信息吗？`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    if (all) {
      ids = [...Array.from(selectedTeamRows.value).map(row => row.id)]
    }
    await deleteTeamInfoIds(ids)
    await handleClearSelectionTeamInfo()
    ElMessage.success('删除成功')
    await loadTeamInfoList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}
const selectedTeamRows = ref(new Set());
const teamInfoTableRef = ref()
// 表格选中变化回调
const handleSelectionChangeTeamInfo = (selection) => {
  selectedTeamRows.value = new Set(selection)
}
// 清空表格选中状态
const handleClearSelectionTeamInfo = async () => {
  selectedTeamRows.value.clear()
  // 同步清除表格上的勾选高亮
  teamInfoTableRef.value?.clearSelection()
}

// JS 及配置 API 列表
const SwitchPartyJsonApiList = ref([])
const apiLoading = ref(false)
// 初始化 JS 及配置 API 列表
const initSwitchPartyJson = async () => {
  apiLoading.value = true
  try {
    const hostPrefix = getHostPrefix();
    const SwitchPartyJsUrl = 'https://bgi.sh/?type=js&path=SwitchParty'

    const response = await getTokenInfo()
    let tokenInfo = {
      name: undefined,
      value: undefined,
    }
    if (response.code === 200) {
      tokenInfo.name = response.data.name || '';
      tokenInfo.value = response.data.value || '';
    }
    let token = (tokenInfo?.name && tokenInfo?.value) ? tokenInfo?.name + "=" + tokenInfo?.value : "未设置,如需请前往设置配置";

    const list = [
      {
        name: '切换队伍(BgiTools版)JS',
        auth_copy: false,
        value: SwitchPartyJsUrl,
        to: {
          text: '前往bgi仓库订阅',
          desc: '点击前往bgi仓库订阅切换队伍(BgiTools版)JS',
          value: SwitchPartyJsUrl,
          click: async (value) => {
            await ShowConfirm(
                '确定前往bgi仓库订阅切换队伍(BgiTools版)JS吗？',
                '提示', {
                  confirmButtonText: '确定',
                  cancelButtonText: '取消',
                  type: 'warning',
                }
            )
            window.open(value, '_blank');
          }
        }
      },
      {
        name: '拉取配置API',
        auth_copy: true,
        value: hostPrefix + 'uid/team',
      },
      {
        name: '授权Token',
        auth_copy: true,
        value: token,
        to: {
          text: '前往设置',
          desc: '点击前往设置授权Token',
          value: 'settings',
          click: async (value) => {
            await ShowConfirm(
                '确定前往设置吗？',
                '提示', {
                  confirmButtonText: '确定',
                  cancelButtonText: '取消',
                  type: 'warning',
                }
            )
            await router.push({name: value})
          }
        }
      },
    ]

    SwitchPartyJsonApiList.value = list
  } catch (error) {
    console.error('获取API列表失败:', error)
    ElMessage.error('获取API列表失败')
  } finally {
    apiLoading.value = false
  }
}
</script>

<style scoped lang="scss">
.action-button {
  border-radius: 10px;
  font-weight: 500;
  transition: all 0.3s ease;
  min-width: 120px;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 15px rgba(0, 0, 0, 0.2);
  }
}

/* ==========队伍弹窗布局 start========== */
/* dialog内部body高度控制，不修改el-dialog__body原生display */
:deep(.team-info .el-dialog__body) {
  height: calc(80vh - 110px);
  padding: 20px;
}

.team-info-dialog {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
  gap: 12px;
}

.team-info-search {
  flex-shrink: 0;
}

/* 表格容器：占剩余全部高度，el-table设置height="100%"实现内部滚动 */
.team-info-table-wrap {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

/* 分页容器：flex-shrink:0，固定在底部，不会被压缩 */
.team-info-pagination-wrap {
  flex-shrink: 0;
  display: flex;
  justify-content: flex-end;
  padding-top: 8px;
}

.api-dialog-content {
  padding: 4px 0;
  max-height: calc(90vh - 200px);
  overflow-y: auto;
}

.api-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.api-item {
  background: linear-gradient(135deg, var(--el-fill-color-light) 0%, var(--el-fill-color) 100%);
  border-radius: 8px;
  padding: 12px 12px 12px 16px;
  border: 1px solid var(--el-border-color-light);
  border-left: 3px solid var(--el-color-primary);
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  min-width: 0;
  overflow: hidden;

  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
    border-left-color: var(--el-color-primary-light-3);
  }
}

.api-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.api-name {
  font-size: 13px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.api-value-container {
  background: var(--el-bg-color);
  border-radius: 6px;
  padding: 10px 12px;
  border: 1px solid var(--el-border-color-extra-light);
  flex: 1;
  min-width: 0;
  overflow: hidden;
  margin-bottom: 10px;
}

.api-value {
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 11px;
  color: var(--el-color-primary);
  word-break: break-all;
  line-height: 1.5;
}

.api-actions {
  display: flex;
  gap: 8px;

  .el-button {
    flex: 1;
    min-width: 0;
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.api-dialog-content::-webkit-scrollbar {
  width: 6px;
}

.api-dialog-content::-webkit-scrollbar-track {
  background: var(--el-fill-color-lighter);
  border-radius: 3px;
}

.api-dialog-content::-webkit-scrollbar-thumb {
  background: var(--el-color-info-light-5);
  border-radius: 3px;

  &:hover {
    background: var(--el-color-info);
  }
}
/* ==========队伍弹窗布局 end========== */
</style>