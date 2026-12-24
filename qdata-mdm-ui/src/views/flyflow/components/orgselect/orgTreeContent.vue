<template>
  <el-input v-model="search" clearable :prefix-icon="Search" :placeholder="`搜索${targetLabel}`" :aria-label="`搜索${targetLabel}`" />
  <el-scrollbar height="min(420px, 50vh)" class="mt10" v-loading="busy">
    <el-tree v-if="ready" class="dept-tree" :key="keyword ? 'search' : `browse-${revision}`" :lazy="!keyword" :load="loadChildren"
             :data="keyword ? matches : undefined" :props="treeProps" node-key="key"
             :empty-text="error ? '加载失败' : keyword ? `未找到匹配的${targetLabel}` : `暂无${targetLabel}`">
      <template #default="{ node, data }">
        <span v-if="data.type === 'empty'" class="desc-text">{{ data.name }}</span>
        <span v-else class="custom-tree-node">
          <el-checkbox v-if="type !== 'user' || data.type !== 'dept'" class="node-checkbox" :model-value="stateOf(data) === 'all'" :indeterminate="stateOf(data) === 'some'"
                       :disabled="editing || isDisabled(data)"
                       :aria-label="data.name" @click.stop @change="toggle(data)" />
          <span class="node-icon-wrapper">
            <img v-if="data.type === 'dept'" class="node-icon" :src="node.expanded ? folderOpenIcon : folderCloseIcon" alt="" />
            <el-icon v-else class="node-icon"><User /></el-icon>
          </span>
          <span class="treelabel" :title="data.name">{{ data.name }}</span>
        </span>
      </template>
    </el-tree>
    <el-button v-if="error" link type="primary" @click="initialize">加载失败，重新加载</el-button>
  </el-scrollbar>
</template>

<script setup>
import { computed, onMounted, onScopeDispose, ref, shallowReactive, shallowRef, watch } from 'vue';
import folderOpenIcon from '@/assets/common/icons/tree/folder-open.svg';
import folderCloseIcon from '@/assets/common/icons/tree/folder-close.svg';
import { Search, User } from '@element-plus/icons-vue';
import { listDepts, orgTree, orgTreeSearcheUser } from '../../api/dept';

// Department grants include their direct users, and optionally all descendant departments.
// A partially selected department must never be sent as an inclusive grant.
const keyOf = item => `${item.type}:${item.id}`;
const grant = ({ id, name, type, avatar }, subtree) => type === 'dept'
  ? { id, name, type, avatar, containChildrenDept: subtree }
  : { id, name, type, avatar };

function selectionStates(roots, entries) {
  const explicit = new Map(entries.map(it => [keyOf(it), it]));
  const states = new Map();
  function visit(node, inherited = false) {
    const own = explicit.get(node.key);
    const full = inherited || (node.type === 'dept' && own?.containChildrenDept);
    let all = true, any = false;
    for (const child of node.children || []) {
      const state = visit(child, full || (Boolean(own) && child.type === 'user'));
      if (String(child.status) === '0') continue;
      all &&= state === 'all';
      any ||= state !== 'none';
    }
    const checked = full || (node.type === 'user' ? !!own :
      all && (any || own) && (node.membersLoaded || own));
    const state = checked ? 'all' : any || own ? 'some' : 'none';
    states.set(node.key, state);
    return state;
  }
  roots.forEach(node => visit(node));
  return states;
}

function changeSelection(entries, target, checked, nodes) {
  const above = new Set();
  for (let p = target.parentKey; p; p = nodes.get(p)?.parentKey) above.add(p);
  const inside = new Set();
  function mark(node) { inside.add(node.key); node.children?.forEach(mark); }
  mark(target);
  const next = new Map();
  const put = entry => next.set(keyOf(entry), entry);
  // Split an inherited grant along the excluded path; keep sibling branches compact.
  function exclude(node, recursive) {
    if (node.key === target.key) return;
    if (!above.has(node.key)) { put(grant(node, recursive)); return; }
    if (target.parentKey !== node.key || target.type !== 'user') {
      if (node.children.some(c => c.type === 'user')) put(grant(node, false));
    } else {
      node.children.filter(c => c.type === 'user' && c.key !== target.key)
        .forEach(c => put(grant(c)));
    }
    if (recursive) node.children.filter(c => c.type === 'dept').forEach(c => exclude(c, true));
  }
  for (const entry of entries) {
    const key = keyOf(entry);
    if (inside.has(key)) continue;
    if (!checked && above.has(key) && (entry.containChildrenDept || (target.type === 'user' && target.parentKey === key))) {
      exclude(nodes.get(key), !!entry.containChildrenDept);
    } else put(entry);
  }
  if (checked) put(grant(target, true));
  return [...next.values()];
}

const props = defineProps({
  modelValue: { type: Array, required: true },
  type: { type: String, default: 'org' },
  multiple: { type: Boolean, default: true },
  disableUser: { type: Array, default: () => [] },
});
const targetLabel = computed(() => ({ user: '人员', dept: '部门', org: '部门或人员' })[props.type]);
const emit = defineEmits(['update:modelValue', 'busy']);
const root = shallowReactive({ id: 0, children: [], membersLoaded: false });
const nodes = new Map();
const pending = new Map();
let disposed = false;
onScopeDispose(() => { disposed = true; });
const treeProps = {
  label: 'name', children: 'visibleChildren',
  isLeaf: item => item.type !== 'dept' || (props.type === 'dept' && !item.children.length),
};
// 分支条件和表单字段只记录显式勾选的人员或部门，不继承发起范围的部门授权。
const states = computed(() => props.type === 'org' ? selectionStates(root.children, props.modelValue) : new Map());
const selectedKeys = computed(() => new Set(props.modelValue.map(keyOf)));
function stateOf(item) {
  return states.value.get(item.key) || (selectedKeys.value.has(item.key) ? 'all' : 'none');
}
const disabledUserIds = computed(() => new Set(props.disableUser.map(String)));
function isDisabled(item) {
  return (item.type === 'user' && disabledUserIds.value.has(String(item.id))) ||
    (String(item.status) === '0' && stateOf(item) !== 'all');
}
const search = ref('');
const keyword = computed(() => search.value.trim().toLowerCase());
const matches = shallowRef([]);
const loading = ref(false), searching = ref(false), editing = ref(false), error = ref(false), ready = ref(false);
const busy = computed(() => loading.value || searching.value || editing.value);
watch(editing, value => emit('busy', value), { flush: 'sync' });

function makeNode(item, type, parent) {
  const { id, name, status, avatar } = item;
  const key = keyOf({ type, id });
  const node = shallowReactive({ id, name, status, avatar, type, key, parentKey: parent.key,
    membersLoaded: false, children: [] });
  nodes.set(key, node);
  return node;
}

function departments(items, parent) {
  return (items || []).map(item => {
    const node = makeNode(item, 'dept', parent);
    node.children = departments(item.children, node);
    return node;
  });
}

// Share each department request between browsing, search and restoring a saved range.
function members(parent) {
  if (props.type === 'dept' || parent.membersLoaded) return Promise.resolve();
  if (!pending.has(parent)) {
    pending.set(parent, orgTree('org', parent.id).then(({ data }) => {
      parent.children = [...parent.children, ...(data.employees || []).map(person => makeNode(person, 'user', parent))];
      parent.membersLoaded = true;
    }).finally(() => pending.delete(parent)));
  }
  return pending.get(parent);
}

async function loadMembers(groups, needed = () => true) {
  const queue = groups.filter(d => !d.membersLoaded);
  let i = 0;
  await Promise.all(Array.from({ length: Math.min(4, queue.length) }, async () => {
    while (!disposed && i < queue.length && needed()) await members(queue[i++]);
  }));
}

function ancestors(node) {
  const path = [];
  for (let p = node.parentKey; p; p = nodes.get(p).parentKey) path.push(nodes.get(p));
  return path;
}

async function initialize() {
  if (loading.value) return;
  loading.value = true;
  error.value = false;
  try {
    if (!ready.value && !root.membersLoaded) {
      root.children = departments((await listDepts()).data, root);
      await members(root);
    }
    if (props.type === 'org') await restoreGrants();
    ready.value = true;
    revision.value++;
  } catch { error.value = true; } finally { loading.value = false; }
}

async function restoreGrants() {
  const userKeys = props.modelValue.filter(it => it.type === 'user').map(keyOf);
  if (userKeys.some(k => !nodes.has(k))) {
    await loadMembers([...nodes.values()].filter(n => n.type === 'dept'), () => userKeys.some(k => !nodes.has(k)));
  }
  const groups = new Set();
  for (const item of props.modelValue) {
    const node = nodes.get(keyOf(item));
    if (!node) continue;
    ancestors(node).forEach(n => groups.add(n));
    if (node.type === 'dept' && !item.containChildrenDept) groups.add(node);
  }
  await loadMembers([...groups]);
}

async function loadChildren(node, resolve, reject) {
  try {
    const parent = node.level ? nodes.get(node.data.key) : root;
    await members(parent);
    // 空状态只渲染在树里，让空部门仍可展开收起，并保持授权数据原样。
    resolve(node.level && !parent.children.length
      ? [{ key: `empty:${parent.key}`, type: 'empty', name: '暂无下级部门或人员' }]
      : parent.children);
  } catch { reject?.(); error.value = true; }
}

const revision = ref(0);
watch([keyword, revision], ([term], _, cleanup) => {
  let current = true;
  matches.value = [];
  searching.value = !!term;
  if (!term || !ready.value) return;
  const timer = setTimeout(async () => {
    try {
      const depts = props.type === 'user' ? [] : [...nodes.values()].filter(n =>
        n.type === 'dept' && n.name?.toLowerCase().includes(term));
      if (props.type === 'dept') {
        matches.value = depts;
        return;
      }
      const { data } = await orgTreeSearcheUser({ userName: term, pageNum: 1, pageSize: 30 });
      if (!current) return;
      const people = (data || []).map(p => ({ ...p, type: 'user', key: `user:${p.id}` }));
      if (props.type === 'user') {
        matches.value = people;
        return;
      }
      // Search hits do not include a department ID. Only inspect granted departments
      // to determine inherited checks; ordinary searches do not crawl the directory.
      const covered = new Set();
      function collect(node, recursive) {
        covered.add(node);
        if (recursive) node.children.filter(n => n.type === 'dept').forEach(n => collect(n, true));
      }
      for (const entry of props.modelValue) {
        const node = nodes.get(keyOf(entry));
        if (node?.type === 'dept') collect(node, entry.containChildrenDept);
      }
      await loadMembers([...covered], () => current && people.some(p => !nodes.has(p.key)));
      if (current) matches.value = depts.concat(people.map(p => nodes.get(p.key) || p));
    } catch { if (current) error.value = true; }
    finally { if (current) searching.value = false; }
  }, 250);
  cleanup(() => { current = false; clearTimeout(timer); });
});

async function toggle(item) {
  if (editing.value || isDisabled(item)) return;
  const checked = stateOf(item) !== 'all';
  if (props.type !== 'org') {
    if (item.type !== props.type) return;
    const previous = props.multiple ? props.modelValue : [];
    emit('update:modelValue', checked ? [...previous, grant(item, false)]
      : props.modelValue.filter(entry => keyOf(entry) !== item.key));
    return;
  }
  editing.value = true;
  try {
    // Knowing direct members along the path lets us split an inclusive grant without
    // losing siblings or accidentally retaining a department which grants the excluded user.
    if (!nodes.has(item.key) && item.type === 'user') {
      await loadMembers([...nodes.values()].filter(n => n.type === 'dept'), () => !nodes.has(item.key));
    }
    item = nodes.get(item.key) || item;
    await loadMembers(ancestors(item));
    if (!disposed) emit('update:modelValue', changeSelection(props.modelValue, item, checked, nodes));
  } catch { error.value = true; } finally { if (!disposed) editing.value = false; }
}

onMounted(initialize);
</script>

<style scoped lang="scss">
/* 复用平台部门树的节点样式：展开箭头、行高亮、图标与文字规格 */
@import '@/components/QtTree/tree-common.scss';

.node-checkbox {
  height: 18px;
  margin-right: 8px;
}

.node-icon {
  color: var(--el-color-primary);
}
</style>
