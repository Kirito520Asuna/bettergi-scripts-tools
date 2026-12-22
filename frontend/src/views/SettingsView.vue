<script setup>
import {onMounted, reactive, ref} from "vue";
import {getLocalVersion, removeLocalToken, toHomePage} from "@api/web/web.js";
import Fixed from "@component/Fixed.vue";
import RestartOverlay from "@component/RestartOverlay.vue";
import SettingCard from "@component/settings/SettingCard.vue";
import SystemInfoCard from "@component/settings/SystemInfoCard.vue";
import UserDialog from "@component/settings/UserDialog.vue";
import TokenDialog from "@component/settings/TokenDialog.vue";
import VersionDialog from "@component/settings/VersionDialog.vue";
import BackupDialog from "@component/settings/BackupDialog.vue";

const dialogVisible = reactive({
  user: false,
  token: false,
  backup: false,
  tag: false,
})
const restartOverlayRef = ref()
// 摘要卡片展示数据（用户名/令牌名由弹窗组件双向同步）
const userName = ref('')
const tokenName = ref('')
const currentTag = ref('unknown')
// 是否修改过用户信息（重启时需清除本地凭证）
const userUpdated = ref(false)

// 重启系统
const handleRestart = async () => {
  await restartOverlayRef.value?.start()
  if (userUpdated.value) {
    await removeLocalToken()
    await toHomePage(false)
  }
};

onMounted(async () => {
  currentTag.value = 'v' + await getLocalVersion()
})
</script>

<template>
  <div class="home">
    <RestartOverlay ref="restartOverlayRef" />

    <div class="settings">
      <div class="settings-container">
        <h2 class="title">系统设置</h2>
        <div class="settings-grid">

          <!-- 系统信息卡片 -->
          <SystemInfoCard/>

          <!-- 用户账号设置（摘要卡片，点击弹窗） -->
          <SettingCard
              title="用户账号设置"
              icon="👤"
              :summary="`当前用户：${userName || '未设置'}`"
              @click="dialogVisible.user = true"
          />

          <!-- Token设置（摘要卡片，点击弹窗） -->
          <SettingCard
              title="授权Token设置"
              icon="🔑"
              :summary="`令牌名称：${tokenName || '未设置'}`"
              @click="dialogVisible.token = true"
          />

          <!-- 数据备份与恢复（摘要卡片，点击弹窗） -->
          <SettingCard
              title="数据备份与恢复"
              icon="💾"
              summary="管理数据备份与恢复"
              hint="点击操作"
              @click="dialogVisible.backup = true"
          />

          <!-- 系统版本（摘要卡片，点击弹窗） -->
          <SettingCard
              title="系统版本"
              icon="🔄"
              :summary="`当前版本：${currentTag || 'unknown'}`"
              hint="检查更新"
              @click="dialogVisible.tag = true"
          />

        </div>
      </div>
    </div>

    <!-- ==================== 弹窗区 ==================== -->
    <UserDialog v-model="dialogVisible.user" v-model:username="userName" @updated="userUpdated = true"/>
    <TokenDialog v-model="dialogVisible.token" v-model:token-name="tokenName"/>
    <VersionDialog v-model="dialogVisible.tag" :current-tag="currentTag"/>
    <BackupDialog v-model="dialogVisible.backup"/>

    <!-- 底部重启栏 -->
    <div class="fixed-bottom-bar">
      <el-button
          type="danger"
          size="large"
          class="restart-button"
          @click="handleRestart"
      >
        重启系统
      </el-button>
    </div>
    <Fixed/>
  </div>
</template>

<style scoped lang="scss">
@use "@scss/settings.scss";
</style>