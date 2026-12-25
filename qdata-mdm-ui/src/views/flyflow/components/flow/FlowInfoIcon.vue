<script setup>
import { computed } from 'vue';
import defaultFlowIcon from '@/assets/modules/flow/icons/group/flow-default.png';

const props = defineProps({ src: String });
const iconUrl = computed(() => {
  const url = props.src?.trim();
  return !url || /^\/flow-default\.(svg|png)$/.test(url) ? defaultFlowIcon : url;
});

function showDefaultIcon(event) {
  const image = event.currentTarget;
  if (image.getAttribute('src') !== defaultFlowIcon) image.src = defaultFlowIcon;
}
</script>

<template>
  <img class="info-icon" :src="iconUrl" alt="" @error="showDefaultIcon" />
</template>
