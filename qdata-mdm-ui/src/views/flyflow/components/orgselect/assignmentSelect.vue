<template>
  <el-select v-model="selection" class="assignment-picker" :aria-label="label" :placeholder="placeholder || `请${label}`"
             :multiple="!single" clearable filterable collapse-tags collapse-tags-tooltip value-key="key"
             :loading="loading" :reserve-keyword="false" @visible-change="open = $event"
             :no-data-text="failed ? '加载失败，请重新展开' : '暂无选项'">
    <el-option v-for="item in options" :key="item.key" :label="item.label" :value="item"
               :disabled="String(item.entry.status) === '0'" />
  </el-select>
</template>

<script setup>
import { computed, ref, shallowRef, watch } from 'vue';
import { orgTree, orgTreeSearcheUser } from '../../api/dept';

const props = defineProps({ modelValue: { type: Array, default: () => [] }, role: Boolean, single: Boolean, label: String, placeholder: String });
const emit = defineEmits(['update:modelValue']);
const label = computed(() => props.label || (props.role ? '选择角色' : '选择成员'));
const wrap = entry => ({ key: `${entry.type}:${entry.id}`, label: entry.name, entry });
const selection = computed({
  get: () => {
    const selected = (props.modelValue || []).map(wrap);
    return props.single ? selected[0] : selected;
  },
  set: value => {
    const items = props.single ? (value ? [value] : []) : value;
    emit('update:modelValue', items.map(({entry: { id, name, type, avatar, containChildrenDept }}) =>
      type === 'dept' ? { id, name, type, avatar, containChildrenDept: !!containChildrenDept } : { id, name, type, avatar }));
  },
});

const open = ref(false), loading = ref(false), failed = ref(false);
const options = shallowRef([]);
let loadedRole;
watch([open, () => props.role], async ([visible, role], _, onCleanup) => {
  if (!visible || loadedRole === role) return;
  let current = true;
  onCleanup(() => { current = false; });
  loadedRole = undefined;
  options.value = [];
  loading.value = true;
  failed.value = false;
  try {
    const entries = role ? (await orgTree('role', 0)).data.roleList
                         : (await orgTreeSearcheUser({ userName: '' })).data;
    if (current) {
      options.value = (entries || []).map(wrap);
      loadedRole = role;
    }
  } catch {
    if (current) failed.value = true;
  } finally {
    if (current) loading.value = false;
  }
});
</script>

<style scoped>
.assignment-picker { width: 100%; }
</style>
