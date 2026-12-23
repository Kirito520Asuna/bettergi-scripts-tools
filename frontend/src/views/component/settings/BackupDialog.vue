<template>
  <el-dialog
      v-model="visible"
      title="数据备份与恢复"
      width="80%"
      :close-on-click-modal="false"
      @opened="onBackupDialogOpen"
  >
    <div class="backup-content">
      <el-alert
          title="提示：备份可下载为 JSON 文件；恢复会覆盖当前数据，请谨慎操作"
          type="warning"
          :closable="false"
          show-icon
          style="margin-bottom: 16px"
      />

      <el-tabs class="backup-list" v-model="dataBackupRecover.backupTab" type="border-card" @tab-click="handleTabClick">
        <!-- 远程备份 -->
        <el-tab-pane label="远程备份" name="remote" class="remote-backup-pane">
          <div style="margin-bottom: 10px; display: flex; justify-content: space-between; align-items: center;">
            <span style="color: #606266;">共 {{ dataBackupRecover.page.total }} 条记录</span>
            <div>
              <el-button size="small" type="danger" @click="handleBatchDelete" :disabled="dataBackupRecover.loadingList.remoteBackups.length === 0">
                批量删除
              </el-button>
              <el-button size="small" @click="loadRemoteBackups" :loading="dataBackupRecover.loadingList.remote">
                刷新列表
              </el-button>
            </div>
          </div>
          <div class="table-wrapper">
            <!-- 加载组件 -->
            <PageLoading v-if="dataBackupRecover.loadingList.remote" :loading="dataBackupRecover.loadingList.remote" text="数据加载中" />
            <el-table
                v-else
                :data="dataBackupRecover.loadingList.remoteBackups"
                stripe border
                @selection-change="handleSelectionChange"
            >
              <el-table-column type="selection" width="55"/>
              <el-table-column prop="id" label="ID" width="180"/>
              <el-table-column prop="backupName" label="备份名称" show-overflow-tooltip/>
              <el-table-column prop="backupSize" label="备份大小(字节)" width="180"/>
              <el-table-column prop="backupTime" label="备份时间" width="180">
                <template #default="{ row }">
                  {{ row.backupTime ? row.backupTime.replace('T', ' ').substring(0, 19) : '-' }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="220" align="center">
                <template #default="{ row }">
                  <el-button link type="primary" @click="handleDownloadBackup(row)" size="small">下载</el-button>
                  <el-button link type="warning" @click="handleRecoveryFromBackup(row, false)" size="small"
                             :loading="dataBackupRecover.isRecovering">恢复
                  </el-button>
                  <el-button link type="danger" @click="handleDeleteBackup(row, false)" size="small">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <div class="backup-page">
            <el-pagination
                v-model:current-page="dataBackupRecover.page.pageNumber"
                v-model:page-size="dataBackupRecover.page.pageSize"
                :total="dataBackupRecover.page.total"
                :page-sizes="[5, 10, 20]"
                layout="total, sizes, prev, pager, next"
                @current-change="loadRemoteBackups"
                @size-change="loadRemoteBackups"
                small
            />
          </div>
        </el-tab-pane>

        <!-- 本地备份 -->
        <el-tab-pane label="本地备份" name="local" class="local-backup-pane">
          <div style="margin-bottom: 10px; display: flex; justify-content: space-between; align-items: center;">
            <span style="color: #606266;">
              本地备份文件
              <span v-if="dataBackupRecover.selectedLocalBackups.length > 0" style="color: #f56c6c; margin-left: 10px;">
                已选中 {{ dataBackupRecover.selectedLocalBackups.length }} 项
              </span>
            </span>
            <div>
              <el-button size="small" type="danger" @click="handleBatchDeleteLocal" :disabled="dataBackupRecover.selectedLocalBackups.length === 0">
                批量删除
              </el-button>
              <el-button size="small" @click="loadLocalBackups" :loading="dataBackupRecover.loadingList.local">
                刷新列表
              </el-button>
            </div>
          </div>
          <div class="table-wrapper">
            <!-- 加载组件 -->
            <PageLoading v-if="dataBackupRecover.loadingList.local" :loading="dataBackupRecover.loadingList.local" text="数据加载中" />
            <el-table
                v-else
                :data="dataBackupRecover.loadingList.localBackups"
                stripe border
                @selection-change="handleLocalSelectionChange"
            >
              <el-table-column type="selection" width="55"/>
              <el-table-column prop="backupName" label="备份名称" show-overflow-tooltip/>
              <el-table-column prop="backupSize" label="备份大小(字节)" width="180"/>
              <el-table-column prop="backupTime" label="备份时间" width="180">
                <template #default="{ row }">
                  {{ row.backupTime ? row.backupTime.replace('T', ' ').substring(0, 19) : '-' }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100" align="center">
                <template #default="{ row }">
                  <el-button link type="warning" @click="handleRecoveryFromBackup(row, true)" size="small"
                             :loading="dataBackupRecover.isRecovering">恢复
                  </el-button>
                  <el-button link type="danger" @click="handleDeleteBackup(row, true)" size="small">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

      </el-tabs>
    </div>

    <!-- 文件上传弹窗 -->
    <el-dialog
        v-model="uploadVisible"
        title="上传备份文件恢复"
        width="500px"
        :close-on-click-modal="false"
    >
      <input
          ref="backupFileInput"
          type="file"
          accept=".json"            style="display: none;"
          @change="handleFileInputChange"
      />

      <div
          class="upload-drop-zone"
          :class="{ 'is-dragging': dataBackupRecover.isDragging }"
          @click="backupFileInput?.click()"
          @dragover.prevent="handleDragOver"
          @dragleave="handleDragLeave"
          @drop.prevent="handleDrop"
      >
        <div class="drop-icon">📂</div>
        <p class="drop-text">点击选择文件或拖拽到此处</p>
        <p class="drop-hint">仅支持 .json 格式的备份文件</p>
      </div>

      <template #footer>
        <el-button @click="uploadVisible = false">取消</el-button>
      </template>
    </el-dialog>

    <!-- 底部手动备份 & 本地上传 -->
    <div class="backup-bottom-actions">
      <el-button type="primary" @click="handleBackup" :loading="dataBackupRecover.isBackingUp" plain>
        {{ dataBackupRecover.isBackingUp ? '备份中...' : '⬇️ 手动备份' }}
      </el-button>

      <el-button type="warning" @click="triggerFileSelect" :loading="dataBackupRecover.isRecovering" plain>
        {{ dataBackupRecover.isRecovering ? '恢复中...' : ' 从本地上传恢复' }}
      </el-button>
    </div>
  </el-dialog>
</template>

<script setup>
import {reactive, ref} from "vue";
import {ElMessage} from "element-plus";
import {
  backup,
  deleteBatchBackup, deleteBatchBackupLocal,
  downloadBackupById,
  getLocalBackupList,
  getRemoteBackupPage,
  recovery
} from "@api/data/BackupRecover.js";
import {ShowConfirm} from "@utils/global.js";
import PageLoading from "@component/PageLoading.vue";

const visible = defineModel({type: Boolean, default: false})
const uploadVisible = ref(false)

// 数据备份与恢复相关
const dataBackupRecover = reactive({
  isBackingUp: false,
  isRecovering: false,
  isDragging: false,
  backupTab: 'local',
  selectedBackups: [],
  selectedLocalBackups: [],
  page: {
    pageNumber: 1,
    pageSize: 10,
    total: 0
  },
  loadingList: {
    remote: false,
    local: false,
    remoteBackups: [],
    localBackups: []
  }
})

// 加载远程备份列表
const loadRemoteBackups = async () => {
  dataBackupRecover.loadingList.remote = true
  try {
    const res = await getRemoteBackupPage(dataBackupRecover.page.pageNumber, dataBackupRecover.page.pageSize)
    if (res) {
      dataBackupRecover.loadingList.remoteBackups = res?.list || []
      dataBackupRecover.page.total = res?.total || 0
    } else {
      ElMessage.error('获取远程备份列表失败')
    }
  } catch (e) {
    ElMessage.error('获取远程备份列表失败')
    console.error(e)
  } finally {
    dataBackupRecover.loadingList.remote = false
  }
}

// 加载本地备份列表
const loadLocalBackups = async () => {
  dataBackupRecover.loadingList.local = true
  try {
    const list = await getLocalBackupList()
    dataBackupRecover.loadingList.localBackups = list || []
  } catch (e) {
    ElMessage.error('获取本地备份列表失败')
    console.error(e)
  } finally {
    dataBackupRecover.loadingList.local = false
  }
}

// 弹窗打开时加载当前标签数据（也可在 @opened 事件中调用）
const onBackupDialogOpen = () => {
  tabClick(dataBackupRecover.backupTab)
}
// 监听标签切换，自动加载对应数据
const handleTabClick = (tab) => {
  tabClick(tab.props.name)
}
const tabClick = (name) => {
  if (name === 'remote') loadRemoteBackups()
  else loadLocalBackups()
}
// 下载指定备份文件
const handleDownloadBackup = async (backup) => {
  try {
    const blob = await downloadBackupById(backup.id)
    if (blob && blob.size > 0) {
      const fileName = backup?.backupName || `backup_${backup.id}.json`
      const link = document.createElement('a')
      link.href = URL.createObjectURL(blob)
      link.download = fileName
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      URL.revokeObjectURL(link.href)
      ElMessage.success('下载成功')
    }
  } catch (e) {
    ElMessage.error('下载失败')
  }
}

// 从远程或本地备份恢复
const handleRecoveryFromBackup = async (backup, isLocal) => {
  try {
    await ShowConfirm(
        `确定要恢复备份 "${backup?.backupName || backup.name}" 吗？当前数据将被覆盖！`,
        '警告'
    );
    dataBackupRecover.isRecovering = true
    await recovery(null, isLocal, backup.name, backup.id)
    ElMessage.success('恢复成功，如涉及配置需重启后生效')
    if (isLocal) await loadLocalBackups()
    else await loadRemoteBackups()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('恢复失败：' + (error.message || '未知错误'))
    }
  } finally {
    dataBackupRecover.isRecovering = false
  }
}

const handleDeleteBackup = async (backup, isLocal) => {

  await ShowConfirm(
      `确定要删除${isLocal?'本地':'远程'}备份 "${backup?.backupName}" 吗？此操作不可恢复！`,
      '警告'
  )

  try {

    if (isLocal) {
      await deleteBatchBackupLocal([backup.backupPath])
      ElMessage.success('删除成功')
      return
    }
    await deleteBatchBackup([backup.id])
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败：' + (error.message || '未知错误'))
    }
  }finally {
   onBackupDialogOpen()
  }
}
const handleSelectionChange = (selection) => {
  dataBackupRecover.selectedBackups = selection
}
const handleBatchDelete = async () => {

  if (dataBackupRecover.selectedBackups.length === 0) {
    ElMessage.warning('请先选择要删除的备份')
    return
  }

  const isLocal = dataBackupRecover.backupTab === 'local'
  const backups = isLocal
      ? dataBackupRecover.loadingList.localBackups
      : dataBackupRecover.loadingList.remoteBackups

  if (backups.length === 0) {
    ElMessage.warning('暂无备份可删除')
    return
  }

  try {
    await ShowConfirm(
        `确定要删除选中的 ${dataBackupRecover.selectedBackups.length} 个${isLocal ? '本地' : '远程'}备份吗？此操作不可恢复！`,
        '警告'
    )
    const ids = dataBackupRecover.selectedBackups.map(b => b.id)
    if (ids.length === 0) {
      ElMessage.warning('没有可删除的远程备份')
      return
    }

    await deleteBatchBackup(ids)
    ElMessage.success(`成功删除 ${ids.length} 个备份`)
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量删除失败：' + (error.message || '未知错误'))
    }
  }finally {
    onBackupDialogOpen()
  }
}

const handleLocalSelectionChange = (selection) => {
  dataBackupRecover.selectedLocalBackups = selection
}

const handleBatchDeleteLocal = async () => {
  if (dataBackupRecover.selectedLocalBackups.length === 0) {
    ElMessage.warning('请先选择要删除的备份')
    return
  }

  try {
    await ShowConfirm(
        `确定要删除选中的 ${dataBackupRecover.selectedLocalBackups.length} 个本地备份吗？此操作不可恢复！`,
        '警告'
    )

    const paths = dataBackupRecover.selectedLocalBackups.map(b => b.backupPath)
    await deleteBatchBackupLocal(paths)
    ElMessage.success(`成功删除 ${paths.length} 个本地备份`)
    await loadLocalBackups()
    dataBackupRecover.selectedLocalBackups = []
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量删除失败：' + (error.message || '未知错误'))
    }
  }
}

const backupFileInput = ref(null)
// 数据备份
const handleBackup = async () => {
  try {
    await ShowConfirm('确定要备份数据吗？系统将生成 JSON 格式备份文件并下载', '提示',{
      type: 'info'
    })
    dataBackupRecover.isBackingUp = true;
    await backup(true)
  } catch (error) {
    if (error !== 'cancel') {
      console.error('数据备份失败:', error);
      ElMessage.error('数据备份失败：' + (error.message || '未知错误'));
    }
  } finally {
    dataBackupRecover.isBackingUp = false;
    onBackupDialogOpen();
  }
}

// 触发文件选择
const triggerFileSelect = () => {
  uploadVisible.value = true
}
// 处理拖拽文件
const handleDrop = (event) => {
  event.preventDefault()

  //提示写这 弹窗提示
  const files = event.dataTransfer.files;
  if (files && files.length > 0) {
    const file = files[0];
    if (file.name.endsWith('.json')) {
      handleFileChange({target: {files: [file]}});
    } else {
      ElMessage.error('请选择 .json 格式的备份文件');
    }
  }
  dataBackupRecover.isDragging = false
  uploadVisible.value = false
}

const handleDragOver = (event) => {
  event.preventDefault()
  dataBackupRecover.isDragging = true
}

const handleDragLeave = () => {
  dataBackupRecover.isDragging = false
}

const handleFileInputChange = (event) => {
  const file = event.target.files[0];
  if (file) {
    handleRecoveryFile(file);
  }
}

const handleRecoveryFile = async (file) => {
  try {
    await ShowConfirm(`确定要从备份文件 "${file.name}" 恢复数据吗？此操作将覆盖当前数据，请谨慎操作！`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });

    uploadVisible.value = false
    dataBackupRecover.isRecovering = true;
    await recovery(file);
    ElMessage.success('数据恢复成功，如存在配置恢复需要重启系统后生效');
    onBackupDialogOpen();
  } catch (error) {
    if (error !== 'cancel') {
      console.error('数据恢复失败:', error);
      ElMessage.error('数据恢复失败：' + (error.message || '未知错误'));
    }
  } finally {
    dataBackupRecover.isRecovering = false;
  }
}

// 处理文件选择和恢复
const handleFileChange = async (event) => {
  const file = event.target.files[0];
  if (!file) {
    return;
  }

  try {
    await ShowConfirm(`确定要从备份文件 "${file.name}" 恢复数据吗？此操作将覆盖当前数据，请谨慎操作！`, '警告');
    dataBackupRecover.isRecovering = true;
    await recovery(file);
    ElMessage.success('数据恢复成功,如存在配置恢复需要重启系统后生效');
  } catch (error) {
    if (error !== 'cancel') {
      console.error('数据恢复失败:', error);
      ElMessage.error('数据恢复失败：' + (error.message || '未知错误'));
    }
  } finally {
    dataBackupRecover.isRecovering = false;
    event.target.value = '';
  }
}
</script>

<style scoped lang="scss">
.backup-bottom-actions {
  margin-top: auto;
  display: flex;
  justify-content: center;
  gap: 16px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
  flex-shrink: 0;
}

.backup-content {
  height: 60vh;
  display: flex;
  flex-direction: column;
}

.backup-list {
  flex: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.backup-list :deep(.el-tab-pane) {
  flex: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.remote-backup-pane,
.local-backup-pane {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.table-wrapper {
  flex: 1;
  overflow: auto;
  margin-bottom: 10px;
}

.backup-page {
  flex-shrink: 0;
  display: flex;
  justify-content: flex-end;
  padding-top: 10px;
  padding-bottom: 50px;
  border-top: 1px solid #ebeef5;
}

.upload-drop-zone {
  border: 2px dashed #409eff;
  border-radius: 12px;
  padding: 50px 30px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  background: #f5f7fa;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.upload-drop-zone:hover {
  border-color: #66b1ff;
  background: #ecf5ff;
}

.upload-drop-zone.is-dragging {
  border-color: #409eff;
  background: #e6f7ff;
  transform: scale(1.02);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
}

.drop-icon {
  font-size: 56px;
  margin-bottom: 20px;
  color: #e6a23c;
  opacity: 0.7;
}

.drop-text {
  font-size: 18px;
  color: #303133;
  font-weight: 600;
  margin: 0 0 10px 0;
}

.drop-hint {
  font-size: 14px;
  color: #909399;
  margin: 0;
}
</style>