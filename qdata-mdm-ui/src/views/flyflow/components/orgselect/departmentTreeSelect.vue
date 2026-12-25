<script setup>
import { computed, ref, shallowRef } from 'vue';
import { listDepts } from '../../api/dept';

const props = defineProps({
  modelValue: { type: Array, default: () => [] },
  multiple: Boolean,
  placeholder: { type: String, default: '请选择部门' }
});
const emit = defineEmits(['update:modelValue']);

const tree = shallowRef([]);
const departments = new Map();
const loading = ref(false);
const failed = ref(false);
let loaded = false;
const treeProps = { value: 'id', label: 'name', children: 'children', disabled: 'disabled' };
const savedDepartments = computed(() => (props.modelValue ?? []).map(item => ({ ...item, id: String(item.id) })));

const selection = computed({
  get() {
    const ids = savedDepartments.value.map(item => item.id);
    return props.multiple ? ids : ids[0];
  },
  set(value) {
    const ids = props.multiple ? (value ?? []) : (value ? [value] : []);
    const saved = new Map((props.modelValue ?? []).map(item => [String(item.id), item]));
    emit('update:modelValue', ids.flatMap(id => {
      if (saved.has(id)) return [saved.get(id)];
      const department = departments.get(id);
      return department ? [{ id, name: department.name, type: 'dept', containChildrenDept: false }] : [];
    }));
  }
});

function normalize(items) {
  return items.map(item => {
    const id = String(item.id);
    const department = { id, name: item.name, disabled: String(item.status) === '0',
      children: normalize(item.children ?? []) };
    departments.set(id, department);
    return department;
  });
}

async function loadDepartments(visible) {
  if (!visible || loaded || loading.value) return;
  loading.value = true;
  failed.value = false;
  try {
    tree.value = normalize((await listDepts()).data ?? []);
    loaded = true;
  } catch {
    failed.value = true;
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <el-tree-select
    v-model="selection"
    class="department-picker"
    :data="tree"
    :cache-data="savedDepartments"
    :props="treeProps"
    value-key="id"
    :placeholder="placeholder || '请选择部门'"
    :multiple="multiple"
    :show-checkbox="multiple"
    :loading="loading"
    :empty-text="failed ? '加载失败，请重新展开' : '暂无部门'"
    filterable
    clearable
    check-strictly
    collapse-tags
    collapse-tags-tooltip
    @visible-change="loadDepartments"
  />
</template>

<style scoped>
.department-picker {
  width: 100%;
}
</style>
