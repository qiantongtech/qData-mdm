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
  <section class="flex-column flex-1 overflow-hidden">
    <el-container class="design-panels flex-1 overflow-hidden">
      <el-aside width="clamp(195px, 16%, 300px)" class="pagecont-top flex-column">
        <el-scrollbar class="flex-1" view-class="column-form">
          <div class="h2-titles row-full">表单组件</div>
          <el-collapse v-model="openGroups" class="component-palette row-full">
            <el-collapse-item v-for="group in palette" :key="group.name" :name="group.name" :title="group.name">
              <template #title>
                <el-icon class="palette-group-icon"><svg-icon :icon-class="group.icon" /></el-icon>
                <span>{{ group.name }}</span>
              </template>
              <draggable :list="group.fields" item-key="type" tag="el-row" :component-data="{ gutter: 8, style: { rowGap: '8px' } }" :sort="false"
                         :group="{ name: 'flow-fields', pull: 'clone', put: false }" :clone="cloneField">
                <template #item="{ element }">
                  <el-col :span="12" class="flex-column">
                    <el-button size="small" style="width: 100%" :icon="fieldIcons[element.type] ? undefined : $icon[element.icon]"
                               @click="addField(element)">
                      <template v-if="fieldIcons[element.type]" #icon><svg-icon :icon-class="fieldIcons[element.type]" /></template>
                      {{ element.name }}
                    </el-button>
                  </el-col>
                </template>
              </draggable>
            </el-collapse-item>
          </el-collapse>
        </el-scrollbar>
      </el-aside>
      <el-main class="pagecont-top">
        <pc :selected-id="currentForm?.id" @select="selectedId = $event" />
      </el-main>
      <el-aside width="clamp(420px, 28%, 520px)" class="pagecont-top flex-column">
        <el-scrollbar class="flex-1">
          <el-form class="column-form field-properties" label-width="auto">
            <div class="h2-titles row-full">字段属性</div>
            <template v-if="currentForm" :key="currentForm.id">
              <el-form-item class="row-full" label="标题" required>
                <el-input v-model="currentForm.name" maxlength="10" placeholder="请输入标题" />
              </el-form-item>
              <el-form-item class="row-full" label="提示词" :required="currentForm.type === 'Description'">
                <el-input v-model="currentForm.placeholder" maxlength="50" placeholder="请输入提示词" />
              </el-form-item>
              <component :is="configWidgets[currentForm.type]" :id="currentForm.id" :key="currentForm.id"
                         v-show="currentForm.type !== 'Description'" class="row-full flex-column" style="row-gap: inherit" />
              <el-form-item class="row-full" label="排序">
                <el-input-number style="width: 100%" placeholder="请输入排序序号" :model-value="selectedIndex + 1" :min="1" :max="fields.length" :precision="0"
                                 controls-position="right" @change="moveField" />
              </el-form-item>
              <el-form-item class="row-full" label="是否必填" required>
                <el-radio-group v-model="currentForm.required">
                  <el-radio :value="true">是</el-radio><el-radio :value="false">否</el-radio>
                </el-radio-group>
              </el-form-item>
            </template>
            <el-empty v-else class="row-full" description="请选择表单字段" :image-size="100" />
          </el-form>
        </el-scrollbar>
      </el-aside>
    </el-container>
    <el-card class="design-actions" shadow="never">
      <div class="justify-end">
        <el-button class="action-btn" type="primary" @click="$emit('back')">返回列表</el-button>
        <el-button class="action-btn" type="primary" plain @click="$emit('previous')">上一步</el-button>
        <el-button class="action-btn" type="primary" plain @click="$emit('next')">下一步</el-button>
      </div>
    </el-card>
  </section>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from 'vue';
import draggable from 'vuedraggable';
import { formValidateDict } from '../../utils/formValidate';
import { useFlowStore } from '../../stores/flow';
import configWidgets from '../../utils/getFormConfigWidget';
import { formGroupConfig } from '../../api/form/data';
import type { FormVO } from '../../api/form/types';
import * as util from '../../utils/objutil';
import Pc from './components/design/pc.vue';

defineEmits(['back', 'previous', 'next']);
const flowStore = useFlowStore();
const fields = computed(() => flowStore.step2Form);
const selectedId = ref<FormVO['id']>();
const selectedIndex = computed(() => fields.value.findIndex(field => field.id === selectedId.value));
const currentForm = computed(() => fields.value[selectedIndex.value]);
/** 字段类型优先使用流程模块图标，未配置的类型沿用原图标。 */
const fieldIcons: Partial<Record<FormVO['type'], string>> = {
  Input: 'form-text',
  Textarea: 'form-textarea',
  Description: 'form-description',
  Number: 'form-number',
  Money: 'form-money',
  Date: 'form-date',
  DateTime: 'form-datetime',
  Time: 'form-time',
  SingleSelect: 'form-single-select',
  MultiSelect: 'form-multi-select',
  SelectUser: 'form-single-user',
  SelectMultiUser: 'form-multi-user',
  SelectDept: 'form-single-dept',
  SelectMultiDept: 'form-multi-dept',
  UploadImage: 'form-image',
  UploadFile: 'form-file',
};
const palette = [
  { name: '基础组件', icon: 'form-basic', fields: formGroupConfig.filter(group => ['文本', '数值', '日期-时间'].includes(group.name)).flatMap(group => group.formList) },
  ...formGroupConfig.filter(group => !['文本', '数值', '日期-时间'].includes(group.name)).map(group => ({
    name: group.name === '选项' ? '选择组件' : group.name === '其他' ? '上传组件' : group.name,
    icon: group.name === '选项' ? 'form-selection' : group.name === '其他' ? 'form-upload' : 'form-organization',
    fields: group.formList,
  })),
];
const openGroups = ref(palette.map(group => group.name));

function cloneField(template: FormVO) {
  const field = util.deepCopy(template);
  field.id = util.getRandomId();
  return field;
}

function addField(template: FormVO) {
  const field = cloneField(template);
  flowStore.setStep2Form([...fields.value, field]);
  selectedId.value = field.id;
}

function moveField(position?: number) {
  if (!position || position < 1 || position > fields.value.length) return;
  const ordered = fields.value.slice();
  const [field] = ordered.splice(selectedIndex.value, 1);
  ordered.splice(position - 1, 0, field);
  flowStore.setStep2Form(ordered);
}

watch(fields, list => {
  flowStore.setStep2Pc(list);
  flowStore.setStep2([...list]);
  if (!list.some(field => field.id === selectedId.value)) selectedId.value = list[0]?.id;
}, { immediate: true });


const validate = (f) => {

	var err = []

	let formList = fields.value;
	if (formList.length == 0) {
		err.push("表单不能为空")
	}

	var cIndex = 0;
	var indexObj = {};
	for (var form of formList) {
		indexObj[form.id] = cIndex
		cIndex++;
	}
	for (var form of formList) {


		let formValidateDictElement = formValidateDict[form.type];
		if (formValidateDictElement) {
			let result = formValidateDictElement(form);

			if (!result.valid) {
				err.push(result.msg)
			}
		}

		//计算每个表单的顺序


		//检查动态表单配置

		{
			let dynamicFormConfig = form.dynamicFormConfig;
			if (!dynamicFormConfig) {
				dynamicFormConfig = [];
			}
			for (var it of dynamicFormConfig) {
				let list = it.list;
				let conditionList = it?.condition?.conditionList;
				if (conditionList?.length > 0) {
					//判断条件里的顺序
					for (var c of conditionList) {
						console.log(c)
						for (var t of c.conditionList) {
							let key = t.key;
							let indexObjElement = indexObj[key];
							if (indexObjElement) {
								if (indexObjElement >= indexObj[form.id]) {
									err.push("请检查表单[" + form.name + "]的动态表单条件中引用的条件顺序不能在当前表单之下")

								}
							}
						}
					}

					//有条件
					if (list?.length < 1) {
						err.push("请设置表单[" + form.name + "]的动态表单值")

					} else {
						for (var l of list) {
							if (util.isBlank(l.value) || util.isBlank(l.contentConfig)) {
								err.push("请完善表单[" + form.name + "]的动态表单值")
							}
						}
						let arr = list.map(r => r.contentConfig);
						if (util.distinct(arr).length != arr.length) {
							err.push("表单[" + form.name + "]的动态表单不能重复配置")
						}
					}
				}
			}

		}


	}

	//表单唯一名字集合
	let uniqueFormNameList = Array.from(new Set(formList.map(res => res.name)))


	if (uniqueFormNameList.length < formList.length) {

		for(var formName of uniqueFormNameList){
			let length = formList.filter(res=>res.name===formName).length;
			if(length>1){
				err.push("表单名称【"+formName+"】不能重复");
			}
		}

	}

	f(err.length == 0, err);
};
defineExpose({validate});
</script>

<style scoped>
.design-panels {
  column-gap: 15px;
}

.field-properties :deep(input:placeholder-shown),
.field-properties :deep(textarea:placeholder-shown),
.field-properties :deep(.el-select__placeholder.is-transparent) {
  text-align: left;
}

.field-properties :deep(.el-form-item__label) {
  white-space: nowrap;
}

.component-palette {
  --el-collapse-header-height: 24px;
  display: grid;
  row-gap: 15px;
}

.component-palette :deep(.el-collapse-item__content) {
  padding-top: 15px;
  padding-bottom: 0;
}

.palette-group-icon {
  margin-right: var(--qt-space-2);
  flex-shrink: 0;
}

.component-palette :deep(.el-collapse-item__arrow) {
  order: -1;
  margin: 0 var(--qt-space-2) 0 0;
}

.component-palette,
.component-palette :deep(.el-collapse-item__header),
.component-palette :deep(.el-collapse-item__wrap) {
  border-width: 0px;
}
</style>
