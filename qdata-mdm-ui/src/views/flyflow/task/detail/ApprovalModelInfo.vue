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

<script setup>
import {computed, ref, watch} from 'vue';
import {useWindowSize} from '@vueuse/core';
import {useDictWithLoading} from '@/utils/dict';
import {MODEL_STATUS, MODEL_STATUS_OPTIONS} from '@/utils/model/modelStatus';
import {getBase} from '@/api/model/base/base';
import {getDaDatasource} from '@/api/ingest/datasource/dataSource';
import {checkPermi} from '@/utils/permission';
import {useUserDirectory} from '@/store/system/userDirectory';
import {getDatasourceIcon} from '@/utils/datasource';
import {getModelIcon, getProjectIcon} from '@/utils/imageUrl';
import {parseTime} from '@/utils/anivia';
import {defaultProjectIcon as defaultDatasourceIcon} from '@/utils/imageUrl';

const props = defineProps({snapshot: {type: Object, required: true}});
const {dicts: {model_type, model_status}, loading: dictLoading} = useDictWithLoading('model_type', 'model_status');
const directory = checkPermi(['system:user:list']) ? useUserDirectory() : null;
const model = ref({});
const modelLoading = ref(false);
const datasourceType = ref('');
const datasourceLoading = ref(false);
const initialized = computed(() => !modelLoading.value && !datasourceLoading.value && !dictLoading.value && !directory?.loading.value);
defineExpose({initialized, model});

const {width} = useWindowSize();
const columns = computed(() => width.value < 800 ? 1 : width.value < 1200 ? 2 : 3);
// 名称和编码优先取送审时的快照，老申请缺少的字段才从当前模型补齐。
const modelTitle = computed(() => {
  const name = props.snapshot.modelName?.trim() || model.value.name?.trim();
  const code = props.snapshot.modelCode?.trim() || model.value.code?.trim();
  return name && code ? `${name}(${code})` : name || code || '—';
});
const modelType = computed(() => model.value.type || props.snapshot.modelType);
const typeOption = computed(() => model_type.value.find(item => item.value === modelType.value));
const icon = computed(() => getModelIcon({
  type: modelType.value,
  icon: model.value.icon || props.snapshot.modelIcon,
  parentId: model.value.parentId ?? props.snapshot.parentId,
}));

function versionLabel(value) {
  const text = String(value ?? '').trim();
  return text ? text.replace(/^v?/i, 'V') : '';
}

// 与模型列表共用状态字典，未配置的状态才使用内置选项。取申请快照而非当前的“审批中”状态。
const statusOptions = computed(() => [...model_status.value, ...MODEL_STATUS_OPTIONS]);
const snapshotStatus = computed(() => statusOptions.value.find(
    option => String(option.value) === String(props.snapshot.versionStatus),
));
const snapshotVersion = computed(() => versionLabel(props.snapshot.versionNo));
const snapshotVersionTagType = computed(() => {
  const tagType = snapshotStatus.value?.elTagType;
  return tagType && tagType !== 'default' ? tagType : 'info';
});
const datasourceIcon = computed(() =>
  getDatasourceIcon(String(props.snapshot.datasourceType || datasourceType.value || '').trim()) || defaultDatasourceIcon,
);

// 历史申请保留提交时的版本。缺少版本时，与整改任务详情一样优先展示已发布版本。
const version = computed(() => {
  const saved = versionLabel(props.snapshot.modelVersion || props.snapshot.versionNo);
  const {releaseVersion, version: current} = model.value;
  const released = versionLabel(releaseVersion?.versionNo);
  const label = saved || released || versionLabel(current?.versionNo);
  // 历史版本既非当前版本也非已发布版本时，不能用当前模型状态为它着色。
  const matchesModel = !saved || saved === released || saved === versionLabel(current?.versionNo);
  const status = props.snapshot.versionStatus ?? (matchesModel ? current?.status ?? releaseVersion?.status : null);
  const option = model_status.value.find(item => String(item.value) === String(status));
  return {
    label,
    type: option?.elTagType || 'info',
    source: saved ? '申请时的模型版本' : released ? '当前已发布版本' : '当前模型版本',
  };
});
const location = computed(() => [model.value.projectName, model.value.layers?.at(-1)?.name].filter(Boolean).join(' / '));

function contact(id, userName) {
  return [userName || directory?.getResponsibleName(id), directory?.getResponsiblePhone(id)].filter(Boolean).join(' / ') || '—';
}

// 按模型查询权限补全展示信息。
watch(() => props.snapshot.modelId, async (id, _, onCleanup) => {
  model.value = {};
  modelLoading.value = !!id && checkPermi(['model:base:query']);
  if (!modelLoading.value) return;
  let current = true;
  onCleanup(() => {
    current = false;
  });
  try {
    const {data} = await getBase(id);
    if (current && data) model.value = data;
  } catch {
    // 模型已删除或不可见时仍可核对原始申请。
  } finally {
    if (current) modelLoading.value = false;
  }
}, {immediate: true});

// 历史发布审批快照缺少数据源类型时，按数据源查询权限补全连接图标。
watch(() => [props.snapshot.bizType, props.snapshot.datasourceId, props.snapshot.datasourceType], async ([bizType, id, type], _, onCleanup) => {
  datasourceType.value = '';
  datasourceLoading.value = bizType === 'MODEL_PUBLISH' && !!id && !String(type || '').trim() && checkPermi(['ingest:datasource:query']);
  if (!datasourceLoading.value) return;
  let current = true;
  onCleanup(() => {
    current = false;
  });
  try {
    const {data} = await getDaDatasource(id);
    if (current && data?.datasourceType) datasourceType.value = data.datasourceType;
  } catch {
    // 数据连接已删除或无权读取时回退到默认连接图标。
  } finally {
    if (current) datasourceLoading.value = false;
  }
}, {immediate: true});
</script>

<template>
  <section
      v-if="snapshot.bizType === 'MODEL_PUBLISH' && (snapshot.versionStatus != null || snapshot.versionNo || snapshot.datasourceName)"
      class="model-info"
  >
    <h3 class="h2-titles mb15">发布信息</h3>
    <el-descriptions border :column="columns" class="app-container m0">
      <el-descriptions-item label="当前状态">
        <dict-tag v-if="snapshotStatus" :options="statusOptions" :value="snapshotStatus.value"/>
        <span v-else>—</span>
      </el-descriptions-item>
      <el-descriptions-item label="待发布版本">
        <dict-tag v-if="snapshotVersion" :type="snapshotVersionTagType" :class-name="snapshotStatus?.elTagClass">{{ snapshotVersion }}</dict-tag>
        <span v-else>—</span>
      </el-descriptions-item>
      <el-descriptions-item v-if="snapshot.datasourceName" label="数据连接">
        <div class="datasource-label">
          <img :src="datasourceIcon" alt=""/>
          <span class="text-ellipsis" :title="snapshot.datasourceName">{{ snapshot.datasourceName }}</span>
        </div>
      </el-descriptions-item>
    </el-descriptions>
  </section>
  <section v-else-if="snapshot.bizType === 'MODEL_DISABLE'" class="model-info">
    <h3 class="h2-titles mb15">停用信息</h3>
    <el-descriptions border :column="columns" class="app-container m0">
      <el-descriptions-item label="当前状态">
        <dict-tag v-if="snapshotStatus" :options="statusOptions" :value="snapshotStatus.value"/>
        <span v-else>—</span>
      </el-descriptions-item>
      <el-descriptions-item label="当前版本">{{ versionLabel(snapshot.versionNo) || '—' }}</el-descriptions-item>
      <el-descriptions-item label="目标状态" :span="columns === 2 ? 2 : 1">
        <dict-tag :options="statusOptions" :value="MODEL_STATUS.SEALED" label="停用"/>
      </el-descriptions-item>
      <el-descriptions-item label="申请原因" :span="columns">{{
          snapshot.applyReason?.trim() || '—'
        }}
      </el-descriptions-item>
    </el-descriptions>
    <div class="mt5">
      <el-text type="info" size="small">以上为申请提交时的状态与目标状态；审批通过后执行模型停用，申请未通过则不执行。
      </el-text>
    </div>
  </section>
  <section class="model-info">
    <h3 class="h2-titles mb15">模型信息</h3>
    <el-descriptions border :column="columns">
      <el-descriptions-item label="主数据模型">
        <div class="app-container qt-table-info model-label">
          <img :src="icon" alt=""/>
          <span class="info-title text-ellipsis" :title="modelTitle">{{ modelTitle }}</span>
          <el-tag v-if="modelType" :type="typeOption?.elTagType || 'primary'" size="small">
            {{ typeOption?.label || modelType }}
          </el-tag>
          <el-tag v-if="version.label" :type="version.type" :title="version.source" size="small">
            {{ version.label }}
          </el-tag>
        </div>
      </el-descriptions-item>
      <el-descriptions-item label="归属位置">
        <div v-if="location" class="model-label">
          <img :src="getProjectIcon(model.projectIcon)" alt=""/>
          <span class="text-ellipsis" :title="location">{{ location }}</span>
        </div>
        <span v-else>—</span>
      </el-descriptions-item>
      <el-descriptions-item label="负责人">{{ contact(model.responsibleUserId) }}</el-descriptions-item>
      <el-descriptions-item label="创建人">{{ contact(model.creatorId, model.createBy) }}</el-descriptions-item>
      <el-descriptions-item label="创建时间">{{ parseTime(model.createTime) || '—' }}</el-descriptions-item>
      <el-descriptions-item label="更新时间">{{ parseTime(model.updateTime) || '—' }}</el-descriptions-item>
      <el-descriptions-item label="描述" :span="columns">{{
          (snapshot.description ?? model.description) || '—'
        }}
      </el-descriptions-item>
    </el-descriptions>
  </section>
</template>

<style scoped>
.model-info + .model-info {
  margin-top: 28px;
}

.model-info :deep(.el-descriptions.app-container) {
  min-height: 0;
  background: transparent;
}

.datasource-label {
  display: flex;
  align-items: center;
  gap: 6px;
  min-width: 0;
}

.datasource-label img {
  width: 16px;
  height: 16px;
  flex-shrink: 0;
  object-fit: contain;
}

.datasource-label .text-ellipsis {
  min-width: 0;
}

.model-label {
  container-type: inline-size;
  display: flex;
  flex-direction: row;
  flex-wrap: nowrap;
  align-items: center;
  gap: 6px;
  width: 100%;
  min-width: 0;
  min-height: 0;
  margin: 0;
  background: transparent;
  white-space: nowrap;
}

.model-label img {
  width: 16px;
  height: 16px;
  flex-shrink: 0;
  object-fit: contain;
}

.model-label .text-ellipsis {
  flex: 0 1 auto;
  min-width: 0;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.model-label :deep(.el-tag) {
  flex-shrink: 0;
  white-space: nowrap;
}

.model-label :deep(.el-tag__content) {
  font-size: 10px;
}

@container (max-width: 180px) {
  .model-label :deep(.el-tag) {
    padding-inline: 3px;
  }
}
</style>
