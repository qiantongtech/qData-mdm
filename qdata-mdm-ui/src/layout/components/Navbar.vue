<!--
  This file is part of qData-mdm.

  Copyright (c) 2026-present Jiangsu Qiantong Technology Co., Ltd.

  Use, reproduction, modification, and distribution of this file are
  subject to the terms of the LICENSE file in the project root directory.

  For both commercial and non-commercial use, you must comply with the
  requirements in LICENSE to retain the qData-mdm logo, copyright notices,
  license notices, and attribution information. Any removal, concealment,
  obscuring, replacement, or modification of such marks or notices requires
  a separate commercial license obtained in advance from
  Jiangsu Qiantong Technology Co., Ltd.

  When reproducing, modifying, or distributing this file or derivative
  source code, you must retain this file header notice in its entirety.

  This notice is a summary of the license terms. The LICENSE file governs
  the specific rights and obligations.

  Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
-->

<template>
  <div class="navbar" ref="navbar">
    <logo
      v-if="appStore.sidebar.hide && isOnlyLogoRoute"
      :collapse="false"
      class="navbar-logo"
      :current-route="route.path"
    />
    <hamburger
      id="hamburger-container"
      :is-active="appStore.sidebar.opened"
      class="hamburger-container"
      @toggleClick="toggleSideBar"
    />
    <breadcrumb
      id="breadcrumb-container"
      class="breadcrumb-container"
      v-if="!settingsStore.topNav"
    />
    <top-nav
      ref="topNavRef"
      id="topmenu-container"
      class="topmenu-container"
      v-if="settingsStore.topNav"
      :class="{ 'has-navbar-logo': appStore.sidebar.hide && isOnlyLogoRoute }"
    />
    <div class="right-menu">
      <template v-if="appStore.device !== 'mobile'">
        <el-dropdown
          id="language-select"
          class="right-menu-item hover-effect"
          @command="handleLanguageChange"
        >
          <div
            class="language-select-wrapper"
            style="height: 100%; display: flex; align-items: center; justify-content: center"
          >
            <svg-icon iconClass="i18n" style="font-size: 22px" />
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="zh-CN" :disabled="locale === 'zh-CN'">
                简体中文
              </el-dropdown-item>
              <el-dropdown-item command="en-US" :disabled="locale === 'en-US'">
                English
              </el-dropdown-item>
              <el-dropdown-item command="ja-JP" :disabled="locale === 'ja-JP'">
                日本語
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <div class="right-menu-item hover-effect" @click="openDocumentation">
          <svg-icon iconClass="bzzx" style="font-size: 18px" />
        </div>
        <!-- ------------------------------- Reporting for work ---------------------------------- -->
        <el-popover
          trigger="hover"
          @show="refreshBell"
          popper-style="
                        width: 336px;
                        height: 360px;
                        background: #FFFFFF;
                        box-shadow: 0px 2px 8px 0px rgba(0,0,0,0.15);
                        padding:0;
                    "
        >
          <template #reference>
            <el-badge
              :value="bellCount"
              :max="99"
              class="badge"
              :class="bellCount > 0 ? 'flash' : ''"
              :offset="[0, 0]"
              :hidden="bellCount == 0"
            >
              <!-- <i class="iconfont right-menu-item hover-effect" style="font-size: 22px">&#xebe7;</i> -->
              <i
                class="iconfont icon-a-dingbulingdangxianxing right-menu-item hover-effect"
                style="font-size: 20px"
              ></i>
            </el-badge>
          </template>
          <template #default>
            <el-tabs v-model="activeMsg" stretch class="mag-tabs" @tab-click="handleClick">
              <el-tab-pane v-if="hasTaskPage" name="flow">
                <template #label>
                  流程
                  <span v-if="flowTotal > 0" class="tab-count">{{ countText(flowTotal) }}</span>
                </template>
                <div class="message-list">
                  <div
                    class="msg-item"
                    v-for="item in flowItems"
                    :key="item.key"
                    @click="openFlowItem(item)"
                  >
                    <img
                      class="icon"
                      src="@/assets/common/images/layout/msg/toolbar-icon1.png"
                      alt=""
                    />
                    <div class="content">
                      <div class="title">{{ item.title }}</div>
                      <div class="time">{{ item.time }}</div>
                    </div>
                  </div>
                  <el-empty
                    v-if="flowItems.length === 0"
                    :image-size="100"
                    description="暂无流程消息"
                    class="empty-block"
                  />
                </div>
              </el-tab-pane>
              <el-tab-pane name="message">
                <template #label>
                  消息
                  <span v-if="messages.length > 0" class="tab-count">{{ countText(messages.length) }}</span>
                </template>
                <div class="message-list">
                  <div
                    class="msg-item"
                    v-for="msg in messages"
                    :key="msg.id"
                    @click="openMessageItem(msg)"
                  >
                    <img
                      class="icon"
                      src="@/assets/common/images/layout/msg/toolbar-icon1.png"
                      alt=""
                    />
                    <div class="content">
                      <div class="title">{{ msg.title }}</div>
                      <div class="time">{{ msg.time }}</div>
                    </div>
                  </div>
                  <el-empty
                    v-if="messages.length === 0"
                    :image-size="100"
                    description="暂无未读消息"
                    class="empty-block"
                  />
                </div>
              </el-tab-pane>
              <el-tab-pane name="notice">
                <template #label>
                  通知公告
                  <span v-if="noticeItems.length > 0" class="tab-count">{{ countText(noticeItems.length) }}</span>
                </template>
                <div class="message-list">
                  <div
                    class="msg-item"
                    v-for="item in noticeItems"
                    :key="item.key"
                    @click="handleMessage(item)"
                  >
                    <img
                      class="icon"
                      src="@/assets/common/images/layout/msg/toolbar-icon1.png"
                      alt=""
                    />
                    <div class="content">
                      <div class="title">{{ item.title }}</div>
                      <div class="time">{{ item.time }}</div>
                    </div>
                  </div>
                  <el-empty
                    v-if="noticeItems.length === 0"
                    :image-size="100"
                    description="暂无未读通知公告"
                    class="empty-block"
                  />
                </div>
              </el-tab-pane>
            </el-tabs>
            <div class="msg-btns">
              <div class="btn-item" @click="messageDetail">{{ t('sys.dashboard.viewMore') }}</div>
            </div>
          </template>
        </el-popover>
        <div class="right-menu-item hover-effect" @click="handleRefreshClick">
          <!-- <el-icon size="22">
                        <Refresh />
                    </el-icon> -->
          <i class="iconfont icon-a-shuaxinxianxing" style="font-size: 20px"></i>
        </div>

        <header-search id="header-search" class="right-menu-item" />

        <screenfull id="screenfull" class="right-menu-item hover-effect" />

        <!-- <el-tooltip content="Layout size" effect="dark" placement="bottom">
                  <size-select id="size-select" class="right-menu-item hover-effect" />
                </el-tooltip> -->
      </template>
      <div class="avatar-container">
        <el-dropdown @command="handleCommand" class="right-menu-item hover-effect" trigger="click">
          <div class="avatar-wrapper">
            <img :src="userStore.avatar" class="user-avatar" />
            <span class="nickName">{{ nickName }}</span>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <router-link to="/user/profile">
                <el-dropdown-item>{{ t('sys.dashboard.personalCenter') }}</el-dropdown-item>
              </router-link>
              <el-dropdown-item command="setLayout" v-if="settingsStore.showSettings">
                <span>{{ t('sys.dashboard.layoutSettings') }}</span>
              </el-dropdown-item>
              <!--               <el-dropdown-item command="about">-->
              <!--                                <span>{{ t('sys.dashboard.aboutUs') }}</span>-->
              <!--                            </el-dropdown-item>-->
              <el-dropdown-item divided command="logout">
                <span>{{ t('sys.dashboard.logout') }}</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <el-dialog
      :title="t('sys.dashboard.aboutUs')"
      class="about-dialog"
      v-model="activeOpen"
      append-to-body
      align-center
    >
      <div class="about-content-wrapper">
        <img
          src="@/assets/modules/sys/images/login/logo-qdata-mdm.png"
          alt="qData 主数据平台 Logo"
          class="logo"
        />
        <div class="about-title">
          {{ t('sys.dashboard.version') }}:v{{ version }}
          <!-- <span class="version-badge"></span> -->
        </div>
        <div class="copyright">
          ©{{ year }}{{ td('login.info.companyName') }}{{ td('login.info.copyrightOwner') }}
        </div>
      </div>

      <template #footer>
        <div class="about-footer">
          <div v-if="!needUpdate" class="status-text">
            {{ t('sys.dashboard.version') }}{{ version }}{{ t('sys.dashboard.isLatestVersion') }}
          </div>
          <div v-else class="status-text">
            {{ t('sys.dashboard.latestVersion') }}:
            <a
              href="javascript:void(0)"
              @click.prevent="openUpdateLog"
              rel="noopener noreferrer"
              class="update-link"
            >
              v{{ latestVersion }}
            </a>
          </div>
          <div class="head-btns">
            <el-button type="primary" @click="openUpdateLog">
              {{ t('sys.dashboard.updateLog') }}</el-button
            >
          </div>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Navbar">
import { useI18n } from 'vue-i18n';
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus';
import Breadcrumb from '@/components/Breadcrumb';
import TopNav from '@/components/TopNav';
import Hamburger from '@/components/Hamburger';
import Logo from './Sidebar/Logo';
import Screenfull from '@/components/Screenfull';
import SizeSelect from '@/components/SizeSelect';
import HeaderSearch from '@/components/HeaderSearch';
import useAppStore from '@/store/system/app';
import useDefaultLang from '@/composables/useDefaultLang';
const { td } = useDefaultLang();
import useUserStore from '@/store/system/user';
import useSettingsStore from '@/store/system/settings';
import useTagsViewStore from '@/store/system/tagsView';
import defaultSettings from '@/settings';
import { getNum, listMessage, read, readAll } from '@/api/system/system/message/message';
import { loginOut } from '@/api/system/sso-auth.js';
import { getActiveMenuPath } from '@/utils/menuContext';
import { flowCounts, loadFlowCounts, syncAfterTaskChanged } from '@/views/flyflow/utils/flowNotify';
import { queryMineTask } from '@/views/flyflow/api/task';
import { FLOW_TASK_CHANGED_EVENT } from '@/views/flyflow/utils/taskEvent';
import messageIcon from '@/assets/common/images/layout/msg/toolbar-icon1.png';
// import MessageList from "@/views/sys/system/message/components/messageList.vue";
import { h, onBeforeUnmount, onMounted, ref, watch } from 'vue';
import moment from 'moment';
import { sortListNotice, listReadNoticeIds } from '@/api/system/system/notice';
import { da, id } from 'element-plus/es/locale/index.mjs';
import usePermissionStore from '@/store/system/permission';
import { useLocale } from '@/composables/useLocale';
import useLocaleStore from '@/store/system/locale.js';
import packageInfo from '../../../package.json';

const { t, locale } = useI18n();
const { changeLocale } = useLocale();
const localeStore = useLocaleStore();
import { getCurrentAppVersion, addVersionTrack } from '@/api/system/update/update.js';
// Authentication mode
const authType = import.meta.env.VITE_APP_AUTH_TYPE;

const route = useRoute();
const router = useRouter();
const appStore = useAppStore();
const userStore = useUserStore();
const settingsStore = useSettingsStore();
const { proxy } = getCurrentInstance();
const visitedViews = computed(() => useTagsViewStore().visitedViews);
const isOnlyLogoRoute = computed(() => {
  const navbarLogoRoutes = defaultSettings.navbarLogoRoutes || [];
  return navbarLogoRoutes.some((logoPath) => route.path.startsWith(logoPath));
});

const nickName = computed(() => {
  const name = userStore.nickName;
  const userId = userStore.id;
  if (userId === 1) {
    return td('common.texts.superAdmin');
  }
  return name;
});
// Message type selected by default
const activeMsg = ref('notice');
const permissionStore = usePermissionStore();

const needUpdate = ref(false);
const currentVersion = ref('');
const latestVersion = ref('');
const { name, version, description, author } = packageInfo;
// All routing information
const routers = computed(() => permissionStore.topbarRouters);
//-----------------------The following job application contents-------------------------
const handleMessage = (msg) => {
  pushKeepingMenu('/sys/system/notice/detail', { id: msg.noticeId });
};
// Number of message notifications
const msgCount = ref(0);
const messages = ref([]);
const noticeList = ref([]);
const readNoticeIds = ref(new Set());
const isNoticeUnread = (item) => !readNoticeIds.value.has(Number(item.noticeId));
const noticeTime = (item) => toTime(item.updateTime || item.createTime);
const unreadNotices = computed(() =>
  noticeList.value
    .filter(isNoticeUnread)
    .sort((a, b) => noticeTime(b) - noticeTime(a) || Number(b.noticeId) - Number(a.noticeId))
);
const noticeItems = computed(() =>
  unreadNotices.value.map((item) => ({
    ...item,
    key: item.noticeId
  }))
);
const sessionValue = ref(null);

// 流程任务入口：进入“我的任务”页（待办任务、我的发起、抄送给我、我的已办四个页签）
const TASK_PAGE_PATH = '/flowTask';
const MESSAGE_PAGE_PATH = '/sys/system/bases/message';
const FLOW_MESSAGE_TYPES = { 202: '抄送', 203: '审批结果', 204: '撤销' };
const FLOW_TODO_TYPE = 201;
const hasTaskPage = ref(false);
const todoTasks = ref([]);
const flowMessages = ref([]);

function pushKeepingMenu(path, query = {}) {
  router.push({ path, query: { ...query, menuPath: getActiveMenuPath(route) } });
}

function toTime(value) {
  if (!value) return 0;
  if (typeof value === 'string') {
    const m = /^(\d{4})-(\d{1,2})-(\d{1,2})(?:[T ](\d{1,2}):(\d{1,2})(?::(\d{1,2}))?)?/.exec(value.trim());
    if (m && !/[zZ]|[+-]\d{2}:?\d{2}$/.test(value)) {
      return new Date(+m[1], m[2] - 1, +m[3], +(m[4] || 0), +(m[5] || 0), +(m[6] || 0)).getTime();
    }
  }
  return new Date(value).getTime() || 0;
}

function timeText(value) {
  const time = toTime(value);
  if (!time) return '';
  const text = formatTimestamp(time);
  return typeof value === 'string' && /^\d{4}-\d{1,2}-\d{1,2}$/.test(value.trim()) ? text.slice(0, 10) : text;
}

const flowItems = computed(() =>
  [
    ...todoTasks.value.map((task) => ({
      key: `task:${task.taskId}`,
      title: `[${task.rootUserName || '-'}]提交的“${task.processName || task.name || ''}”待您处理`,
      timeValue: toTime(task.taskCreateTime),
      time: timeText(task.taskCreateTime),
      url: { tab: 'pending', taskId: task.taskId, flowId: task.flowId, processInstanceId: task.processInstanceId }
    })),
    ...flowMessages.value.map((message) => ({
      key: `message:${message.id}`,
      title: message.title,
      timeValue: toTime(message.createTime),
      time: timeText(message.createTime),
      messageId: message.id,
      entityUrl: message.entityUrl
    }))
  ].sort((a, b) => b.timeValue - a.timeValue)
);

const flowTotal = computed(() => flowCounts.todo + flowMessages.value.length);
const bellCount = computed(
  () => (hasTaskPage.value ? flowTotal.value : 0) + messages.value.length + noticeItems.value.length
);

function countText(count) {
  return count > 99 ? '99+' : count;
}

function openTaskPage(tab) {
  pushKeepingMenu(TASK_PAGE_PATH, { tab });
}

function openMessageUrl(url) {
  if (!url) return;
  const target = router.resolve(url);
  pushKeepingMenu(target.path, { ...target.query, _t: Date.now() });
}

function loadFlowItems() {
  queryMineTask({ pageNum: 1, pageSize: 20, includeFormSummary: false })
    .then(({ data }) => {
      todoTasks.value = data?.records || [];
    })
    .catch(() => {});
}

function loadMessages() {
  const uid = userStore.id || userStore.userId;
  if (!uid) return;
  listMessage({
    receiverId: uid,
    hasRead: 0,
    pageNum: 1,
    pageSize: 100
  })
    .then((response) => {
      const rows = (response.data?.rows || []).sort((a, b) => toTime(b.createTime) - toTime(a.createTime));
      flowMessages.value = rows.filter((item) => FLOW_MESSAGE_TYPES[item.entityType]);
      const others = rows
        .filter((item) => !FLOW_MESSAGE_TYPES[item.entityType] && item.entityType != FLOW_TODO_TYPE)
        .map((item) => ({
          ...item,
          time: timeText(item.updateTime || item.createTime),
          entityType: item.entityType ?? item.category
        }));
      messages.value = others;
      msgCount.value = others.length;
    })
    .catch(() => {});
}

function openMessageItem(item) {
  if (item.id) {
    messages.value = messages.value.filter((message) => message.id !== item.id);
    msgCount.value = messages.value.length;
    read(item.id).catch(() => {});
  }
  if (item.entityUrl) openMessageUrl(item.entityUrl);
  else pushKeepingMenu(MESSAGE_PAGE_PATH);
}

function openFlowItem(item) {
  if (!item.messageId) {
    pushKeepingMenu(TASK_PAGE_PATH, { ...item.url, _t: Date.now() });
    return;
  }
  flowMessages.value = flowMessages.value.filter((message) => message.id !== item.messageId);
  read(item.messageId).catch(() => {}).finally(loadFlowCounts);
  openMessageUrl(item.entityUrl);
}

function loadFlowEntry() {
  const available = router.getRoutes().some((item) => item.path === TASK_PAGE_PATH);
  if (available !== hasTaskPage.value) activeMsg.value = available ? 'flow' : 'notice';
  hasTaskPage.value = available;
  refreshFlow();
}

function refreshFlow() {
  loadMessages();
  if (!hasTaskPage.value) return;
  loadFlowCounts();
  loadFlowItems();
}

function refreshBell() {
  loadFlowEntry();
  loadReadNoticeIds();
}

function onFlowTaskChanged() {
  if (!hasTaskPage.value) return;
  syncAfterTaskChanged();
  loadFlowItems();
}

const pendingToasts = [];
let toastTimer = null;

function queueToast(toast) {
  pendingToasts.push(toast);
  if (toastTimer) return;
  toastTimer = setTimeout(() => {
    toastTimer = null;
    const toasts = pendingToasts.splice(0);
    const flowToasts = toasts.filter((item) => item.kind === 'flow');
    const others = toasts.filter((item) => item.kind !== 'flow');
    if (flowToasts.length > 1) {
      showToast({
        title: `您有 ${flowToasts.length} 条新的流程消息`,
        message: flowToasts[flowToasts.length - 1].title,
        onClick: () => openTaskPage('pending')
      });
    } else {
      flowToasts.forEach(showToast);
    }
    others.forEach(showToast);
  }, 800);
}

function showToast({ title, message, onClick }) {
  const handle = ElNotification({
    message: h('div', { class: 'site-notify' }, [
      h('img', { class: 'site-notify__icon', src: messageIcon, alt: '' }),
      h('div', { class: 'site-notify__body' }, [
        h('div', { class: 'site-notify__title', title }, title),
        message ? h('div', { class: 'site-notify__desc' }, message) : null
      ])
    ]),
    duration: 6000,
    offset: 60,
    customClass: 'site-notify-toast',
    onClick: () => {
      handle.close();
      onClick?.();
    }
  });
}

getMessageNum(); // Mainly get news for the first time

let ws = null;

function loadNotices() {
  sortListNotice({ pageNum: 1, pageSize: 100 }).then((response) => {
    const rows = response.rows || [];
    rows.forEach((item) => {
      item.title = item.noticeTitle;
      item.entityType = item.noticeType;
      item.time = timeText(item.updateTime || item.createTime);
    });
    noticeList.value = rows;
  });
}

function loadReadNoticeIds() {
  listReadNoticeIds()
    .then((response) => {
      readNoticeIds.value = new Set((response.data || []).map(Number));
    })
    .catch(() => {});
}

function openNewNotice(data) {
  const noticeId =
    data.noticeId ??
    noticeList.value.find((item) => item.noticeType == data.noticeType && item.noticeTitle === data.title)?.noticeId;
  if (noticeId != null) handleMessage({ noticeId });
  else pushKeepingMenu('/sys/notice');
}

const initWebSocket = () => {
  loadNotices();
  loadReadNoticeIds();

  const uid = userStore.id || userStore.userId;
  if (!uid) return;
  const base =
    import.meta.env.VITE_APP_WEBSOCKET_API ||
    `${window.location.protocol === 'https:' ? 'wss:' : 'ws:'}//${window.location.host}`;
  const wsUri = base.replace(/\/$/, '') + '/websocket/message/' + uid;
  ws = new WebSocket(wsUri);
  ws.onmessage = (event) => {
    let data;
    try {
      data = JSON.parse(event.data);
    } catch {
      return;
    }
    if (!data || typeof data !== 'object') return;
    if (data.event === 'message') {
      refreshFlow();
      const isFlow = data.entityType == FLOW_TODO_TYPE || !!FLOW_MESSAGE_TYPES[data.entityType];
      queueToast({
        kind: isFlow ? 'flow' : 'message',
        title: data.title || '您有一条新消息',
        message: data.content || '',
        onClick: () =>
          isFlow
            ? openMessageUrl(data.entityUrl)
            : openMessageItem({ id: data.id, entityUrl: data.entityUrl })
      });
    } else if (data.event === 'messageRead') {
      refreshFlow();
    } else if (data.event === 'notice') {
      loadNotices();
      if (data.created) {
        queueToast({
          kind: 'notice',
          title: data.noticeType == 2 ? '新公告' : '新通知',
          message: data.title || '',
          onClick: () => openNewNotice(data)
        });
      }
    } else {
      loadNotices();
    }
  };
};
onMounted(() => {
  window.addEventListener(FLOW_TASK_CHANGED_EVENT, onFlowTaskChanged);
  window.addEventListener('qdata-notice-read', loadReadNoticeIds);
  window.addEventListener('qdata-message-changed', refreshFlow);
  loadFlowEntry();
  initWebSocket();
});
// Page logout
onBeforeUnmount(() => {
  window.removeEventListener(FLOW_TASK_CHANGED_EVENT, onFlowTaskChanged);
  window.removeEventListener('qdata-notice-read', loadReadNoticeIds);
  window.removeEventListener('qdata-message-changed', refreshFlow);
  clearTimeout(toastTimer);
  if (ws) ws.close(); // close socket
});

// Format the timestamp in YYYY-MM-DD HH:mm:ss format
function formatTimestamp(timestamp) {
  const date = new Date(timestamp);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0'); // Month starts from 0
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  const seconds = String(date.getSeconds()).padStart(2, '0');

  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
}

// Message query
function getMessageNum() {
  getNum();
}

// tab-click event handler
const handleClick = (tab) => {
  console.log('Currently selected tab:', tab.props); // tab is an object containing information about the currently clicked tab
  const label = tab.props.label;
  activeMsg.value = tab.props.name;
};
// Help documentation
function openDocumentation() {
  const lang = localeStore.getCurrentLocale.lang || locale.value;
  const localePathMap = {
    'en-US': '/en',
    'ja-JP': '/ja'
  };
  const localePath = localePathMap[lang] || '';
  window.open(
    `https://qdata.qiantong.tech${localePath}/docs/overview/introduction.html`,
    '_blank'
  );
}
function toggleSideBar() {
  appStore.toggleSideBar();
}

async function handleLanguageChange(lang) {
  if (lang === localeStore.getCurrentLocale.lang) return;
  localeStore.setCurrentLocale({ lang });
  await changeLocale(lang);
  window.location.reload();
}

const activeOpen = ref(false);

function handleAboutUs() {
  activeOpen.value = true;
}

function openUpdateLog() {
  addVersionTrack({
    name,
    currVersion: version,
    description,
    author
  }).catch((error) => {
    console.error('Add version track failed:', error);
  });
  window.open('https://gitee.com/qiantongtech/qData/releases', '_blank');
}

function handleCommand(command) {
  switch (command) {
    case 'setLayout':
      setLayout();
      break;
    case 'logout':
      logout();
      break;
    case 'about':
      // Jump to about us page
      // window.open('https://qiantong.tech/', '_blank');
      handleAboutUs();
      break;
    default:
      break;
  }
}

function logout() {
  ElMessageBox.confirm(t('sys.dashboard.confirmLogout'), t('common.message.prompt'), {
    confirmButtonText: t('common.button.confirm'),
    cancelButtonText: t('common.button.cancel'),
    type: 'warning'
  })
    .then(() => {
      userStore.logOut().then(() => {
        if (authType === 'sso') {
          // Exit the login status of the Unified Certification Center
          loginOut(userStore.userId).then(() => {
            location.href = '/index';
          });
        } else {
          location.href = '/index';
        }
      });
    })
    .catch(() => {});
}

const emits = defineEmits(['setLayout']);

function setLayout() {
  emits('setLayout');
}

function handleRefreshClick() {
  const activeView = visitedViews.value.find((view) => view.path === route.path);
  proxy.$tab.refreshPage(activeView);
  if (route.meta.link) {
    useTagsViewStore().delIframeView(route);
  }
}

function messageDetail() {
  if (activeMsg.value == 'flow') {
    openTaskPage('pending');
  } else if (activeMsg.value == 'message') {
    pushKeepingMenu(MESSAGE_PAGE_PATH);
  } else {
    pushKeepingMenu('/sys/notice');
  }
}

function clearNotification() {
  readAll().then(() => {
    messages.value = [];
    msgCount.value = 0;
    ElMessage.success(t('sys.report.markAllReadDone'));
  });
}
</script>

<style lang="scss" scoped>
.ellipsis-option {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  width: 100%;
}

.custom-option-style .el-select-dropdown__item {
  display: flex;
  align-items: center;
}

::v-deep {
  .el-select__wrapper {
    box-shadow: 0 0 0 1px var(--qt-border-color) inset;
    border-radius: var(--qt-radius-small) !important;
  }
}

.tab-count {
  display: inline-block;
  min-width: 16px;
  height: 16px;
  margin-left: 4px;
  padding: 0 4px;
  font-size: 12px;
  line-height: 16px;
  color: #fff;
  text-align: center;
  background: var(--el-color-danger);
  border-radius: 8px;
}

.message-list {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
  height: 100%;
  box-sizing: border-box;
  overflow-y: auto;
  overflow-x: hidden;
}

.msg-item {
  cursor: pointer;
  display: flex;
  align-items: center;
  width: 100%;
  padding: 10px 16px;
  margin-bottom: 10px;
  background: #f9f9f9;
  border-radius: var(--qt-radius-medium);
}

.icon {
  width: 34px;
  height: 34px;
  margin-right: 12px;
}

.content {
  .title {
    font-size: var(--qt-font-size-base);
    font-weight: var(--qt-font-weight-medium);
    color: rgba(0, 0, 0, 0.85);
    margin-bottom: 6px;
  }

  .time {
    font-size: 12px;
    color: rgba(0, 0, 0, 0.45);
  }
}

.navbar {
  height: 60px;
  overflow: hidden;
  position: relative;
  background: var(--qt-surface-background);
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  text-align: center;
  line-height: 60px;

  .navbar-logo {
    float: left;
    width: 200px !important;
    height: 100% !important;
    background-color: transparent !important;

    ::v-deep.sidebar-logo-link {
      background-color: transparent !important;
    }

    ::v-deep.sidebar-logo {
      height: 48px !important;
      margin-top: 6px !important;
      transform: none !important;
    }
  }

  ::v-deep .size-icon--style {
    line-height: 60px;
  }

  .hamburger-container {
    line-height: 60px;
    height: 100%;
    float: left;
    cursor: pointer;
    transition: background 0.3s;
    -webkit-tap-highlight-color: transparent;

    &:hover {
      background: rgba(0, 0, 0, 0.025);
    }
  }

  .breadcrumb-container {
    float: left;
  }

  .topmenu-container {
    position: absolute;
    left: 50px;

    &.has-navbar-logo {
      left: 200px;
    }
  }

  .errLog-container {
    display: inline-block;
    vertical-align: top;
  }

  .right-menu {
    float: right;
    height: 100%;
    line-height: 60px;
    display: flex;

    ::v-deep .el-form-item__label {
      color: var(--el-text-color-regular) !important;
    }

    ::v-deep .el-form-item__label:before {
      content: '*';
      color: red !important;
      margin-top: 3px !important;
    }

    &:focus {
      outline: none;
    }

    .right-menu-item {
      display: inline-block;
      padding: 0 8px;
      height: 100%;
      font-size: 18px;
      color: #5a5e66;
      vertical-align: text-bottom;

      &.hover-effect {
        cursor: pointer;
        transition: background 0.3s;

        &:hover {
          background: rgba(0, 0, 0, 0.025);
        }
      }
    }

    .rwgl-item {
      display: flex !important;
      align-items: center;

      img {
        height: 18px;
        display: block;
      }
    }

    .avatar-container {
      margin: 0 15px 0 0;

      .avatar-wrapper {
        display: flex;
        align-items: center;
        margin-top: 10px;
        position: relative;

        .user-avatar {
          cursor: pointer;
          width: 40px;
          height: 40px;
          border-radius: 20px;
        }

        .nickName {
          font-size: 15px;
          /*font-weight: bold;*/
          // color: rgba(0, 0, 0, 0.65);
          color: var(--themeColor);
          display: inline-block;
          margin-left: 10px;
        }

        i {
          cursor: pointer;
          position: absolute;
          right: -20px;
          top: 25px;
          font-size: 12px;
        }
      }
    }
  }

  .flash ::v-deep .el-badge__content.is-fixed {
    animation: twinkle 1s infinite;
    /*margin-top: 16px;*/
    margin-right: 6px;
  }

  /* Define blinking animation */
  @keyframes twinkle {
    0% {
      opacity: 1;
      /* fully visible */
    }

    50% {
      opacity: 0.3;
      /* translucent */
    }

    100% {
      opacity: 1;
      /* fully visible */
    }
  }

  .item {
    height: 60px;
    line-height: 60px;
    display: inline-block;
    cursor: pointer;
  }

  .badge :deep(.el-badge__content.is-fixed) {
    top: 20px;
    transform: translateY(-50%) translateX(64%);
  }
}

.mag-tabs {
  height: calc(100% - 50px);

  ::v-deep .el-tabs__item {
    height: 50px;
    line-height: 50px;
  }

  ::v-deep .el-tabs__header {
    margin-bottom: 6px;
  }

  ::v-deep .el-tabs__content {
    height: calc(100% - 56px);

    .el-tab-pane {
      height: 100%;
    }
  }
}

.msg-btns {
  display: flex;
  height: 50px;
  line-height: 50px;
  border-top: 1px solid #e6e6e6;

  .btn-item {
    width: 50%;
    text-align: center;
    cursor: pointer;
    color: rgba(0, 0, 0, 0.85);

    &:last-child {
      border-left: 1px solid #e6e6e6;
    }
  }
}

#custom-header {
  background-color: rgb(248, 248, 248);
}

.el-dialog__header.show-close {
  text-align: left !important;
  padding: 9px 620px 9px 20px !important;
  background: rgb(248, 248, 248) !important;
}

.el-dialog__body {
  height: 500px;
}

/* Make sure the style is effective and increase the priority of the selector */
.rounded-button,
.rounded-button .el-button {
  border-radius: var(--qt-radius-small) !important;
}

.about-content-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  //padding: 27px 0;
  //gap: 16px;

  .logo {
    height: 34px;
    width: 146px;
    margin-top: 27px;
  }

  .about-title {
    margin-top: 20px;
    font-family: PingFang SC;
    font-weight: 600;
    font-size: 22px;
    color: var(--qt-text-primary);

    .version-badge {
      background-color: #409eff;
      color: white;
      padding: 2px 8px;
      border-radius: var(--qt-radius-medium);
      margin-left: 6px;
    }
  }

  .copyright {
    margin-top: 27px;
    font-family: PingFang SC;
    font-weight: var(--qt-font-weight-medium);
    font-size: 16px;
    color: #6e7a97;
  }
}

.about-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 35px;
  border-top: 1px solid var(--el-border-color-light); // Using Element Plus theme variables

  .status-text {
    font-family: PingFang SC;
    font-weight: 600;
    font-size: 18px;
    color: var(--qt-text-primary);
  }
  .update-link {
    color: #126bed; // Element Plus primary color, you can also use var(--el-color-primary)
    text-decoration: underline;
    cursor: pointer;
    font-size: 18px;
    transition: color 0.2s;

    &:hover {
      color: #66b1ff; // Color brightens on mouseover
    }

    &:active {
      color: #3a8ee6; // The color becomes darker when clicked
    }
  }
  .head-btns {
    img {
      margin-right: 6px;
    }
    .currImg {
      display: inline-block;
    }

    .act {
      display: none;
    }

    .el-button {
      height: 34px;
      width: 114px;
      border-radius: var(--qt-radius-medium) !important;
      font-size: 18px;
      font-family: PingFang SC;
      font-weight: 600;
      color: var(--qt-text-inverse);

      &:hover {
        .act {
          display: inline-block;
        }

        .currImg {
          display: none;
        }
      }
    }
  }
}
.markdown-content {
  padding: 0 15px 15px 15px;
}
</style>

<style lang="scss">
.about-dialog:not(.is-fullscreen) {
  margin: auto !important;
  width: 600px;
  height: 300px;
  padding: 0;
  .el-dialog__header {
    height: 47px !important;
    background: #f8f8f8 !important;
    line-height: 47px;
    padding-left: 27px;
    color: var(--qt-text-primary);
    padding-bottom: 0px;
    font-family: PingFang SC;
    .el-dialog__close {
      font-size: 18px;
      color: #6a6a6a;
      font-weight: bold;
    }

    .el-dialog__title {
      font-size: 18px;
      font-weight: 600;
      color: var(--qt-text-primary);
    }
  }
  .el-dialog__footer {
    padding-top: 0px;
  }
  .about-footer {
    padding: 11px 32px;
  }
}
</style>

<style lang="scss">
/* 站内提醒（流程、消息的实时弹出）：与顶部消息入口的列表条目保持一致 */
.el-notification.site-notify-toast {
  width: 336px;
  padding: 12px 36px 12px 16px;
  cursor: pointer;
  background: #ffffff;
  border: none;
  border-radius: 4px;
  box-shadow: 0px 2px 8px 0px rgba(0, 0, 0, 0.15);

  .el-notification__group {
    flex: 1;
    min-width: 0;
    margin: 0;
  }

  .el-notification__content {
    margin: 0;
  }

  .el-notification__closeBtn {
    top: 12px;
    right: 12px;
    font-size: 14px;
  }

  .site-notify {
    display: flex;
    align-items: center;
  }

  .site-notify__icon {
    flex-shrink: 0;
    width: 34px;
    height: 34px;
    margin-right: 12px;
  }

  .site-notify__body {
    flex: 1;
    min-width: 0;
    text-align: left;
  }

  .site-notify__title {
    overflow: hidden;
    font-size: 14px;
    font-weight: 500;
    line-height: 20px;
    color: #333333;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .site-notify__desc {
    display: -webkit-box;
    margin-top: 4px;
    overflow: hidden;
    font-size: 12px;
    line-height: 18px;
    color: rgba(0, 0, 0, 0.45);
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
  }

  &:hover .site-notify__title {
    color: var(--qt-primary);
  }
}
</style>
