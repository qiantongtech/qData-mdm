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

<script setup lang="ts">
import { computed } from 'vue';
import { Delete } from '@element-plus/icons-vue';
import draggable from 'vuedraggable';
import { useFlowStore } from '../../../../stores/flow';
import widgets from '../../../../utils/getFormWidget';
import type { FormVO } from '../../../../api/form/types';

defineProps<{ selectedId?: FormVO['id'] }>();
const emit = defineEmits(['select']);
const store = useFlowStore();
const fields = computed({
  get: () => store.step2Form,
  set: list => store.setStep2Form(list),
});

function removeField(id: FormVO['id']) {
  fields.value = fields.value.filter(field => field.id !== id);
}
</script>

<template>
  <el-scrollbar class="flex-1" view-class="flex-column" :view-style="{ minHeight: '100%' }">
    <el-form class="column-form flex-1 preview-form" label-width="var(--preview-label-width)">
      <div class="h2-titles row-full">表单预览</div>
      <draggable v-model="fields" class="column-form row-full preview-fields" item-key="id" group="flow-fields" :animation="150"
                 @change="$event.added && emit('select', $event.added.element.id)">
        <template #footer>
          <el-empty v-if="!fields.length" class="row-full" description="点击或拖入左侧组件添加表单字段" :image-size="100" />
        </template>
        <template #item="{ element, index }">
          <div class="okcomponent row-full" :class="{ 'active-component': selectedId === element.id }"
               @click="emit('select', element.id)" @focusin="emit('select', element.id)" tabindex="0">
            <el-row align="middle" :gutter="8">
              <el-col :span="21">
                <el-form-item :label="element.name" :required="element.required"
                              :class="{ 'description-field': element.type === 'Description' }">
                  <component :is="widgets[element.type]" :form="element" :id="element.id" :index="index" :from="1" class="flex-1" />
                </el-form-item>
              </el-col>
              <el-col :span="3">
                <el-button v-if="selectedId === element.id" class="field-delete-button" link type="danger" :icon="Delete"
                           :aria-label="'删除' + element.name" @click.stop="removeField(element.id)" />
              </el-col>
            </el-row>
          </div>
        </template>
      </draggable>
    </el-form>
  </el-scrollbar>
</template>


<style scoped lang="less">
.preview-form {
	--preview-label-width: 100px;
	grid-template-rows: auto 1fr;
}

.preview-fields {
	--selection-gap: var(--qt-space-1);
	--selection-gap-block: var(--qt-space-2);
	align-self: stretch;
	align-content: start;
	padding: var(--selection-gap-block) var(--selection-gap);
	padding-inline-end: calc(var(--qt-space-3) + var(--selection-gap));
}

.okcomponent {
	border-radius: 2px;
	position: relative;

	.el-form-item{
		margin-bottom: 0 !important;
	}

	::v-deep(.el-form-item__label){
		font-family: PingFang SC, PingFang SC;
		font-size: 14px;
		color: #000;
	}

	::v-deep(.is-required:not(.el-form-item--label-top)){
		.el-form-item__label::before{
			position: absolute;
			left: 12px;
			top: 4px;
		}
	}
}

.description-field {
	display: grid;
	grid-template-columns: var(--preview-label-width) minmax(0, 1fr);

	:deep(.el-form-item__content) {
		grid-area: 2 / 2;
		overflow-wrap: anywhere;
	}
}

.field-delete-button {
	width: 32px;
	height: 32px;
	padding: 7px;
	font-size: 18px;
}

.active-component {
	isolation: isolate;
}

.active-component::before {
	content: '';
	position: absolute;
	inset: calc(0px - var(--selection-gap-block)) calc(0px - var(--selection-gap));
	z-index: -1;
	pointer-events: none;
	border-radius: inherit;
	background: var(--qt-element-fixed-primary-light-9);
	outline: 1px dashed var(--qt-element-fixed-primary-light-7);
	outline-offset: -1px;
}

</style>
