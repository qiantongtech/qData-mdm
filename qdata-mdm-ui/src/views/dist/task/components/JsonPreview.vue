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
  <!-- 分发请求体只展示根据字段映射生成的示例 JSON，不允许在预览区修改协议。 -->
  <pre class="json-preview"><code class="language-json" v-html="highlighted" /></pre>
</template>

<script setup>
import { computed } from 'vue';
import hljs from 'highlight.js/lib/core';
import json from 'highlight.js/lib/languages/json';

hljs.registerLanguage('json', json);

const props = defineProps({
  value: { type: String, default: '{}' }
});

/** 复用项目已有的 highlight.js 依赖，为只读示例请求体提供 JSON 语法着色。 */
const highlighted = computed(() => hljs.highlight(props.value, { language: 'json', ignoreIllegals: true }).value);
</script>

<style scoped>
/* 参照 Pro2 的深色代码区域，保持固定高度内滚动和可读的等宽字体。 */
.json-preview {
  margin: 0;
  min-height: 110px;
  max-height: 230px;
  overflow: auto;
  padding: var(--qt-space-4);
  background: #182537;
  border-radius: 3px;
  color: #dceafd;
  font: var(--qt-font-size-secondary)/1.7 Consolas, Monaco, monospace;
  white-space: pre;
}

.json-preview code {
  font: inherit;
}

.json-preview :deep(.hljs-attr) {
  color: #85c1ff;
}

.json-preview :deep(.hljs-string) {
  color: #b6e3a0;
}

.json-preview :deep(.hljs-number),
.json-preview :deep(.hljs-literal) {
  color: #f5bb82;
}
</style>
