<template>
  <span>
    <i v-if="iconType == 'fa'" class="fa" :class="[iconName, props.className]" :style="props.style"></i>
    <i v-if="iconType == 'far'" class="far" :class="[iconName, props.className]" :style="props.style"></i>
    <component v-if="iconType == 'tinyvue'" :is="renderIcon(iconName)" fill="currentColor"
      :class="[iconName, props.className]" :style="props.style"></component>
  </span>
</template>

<script setup>
import * as vue from 'vue'
import * as icons from '@opentiny/vue-icon'
import { defineProps, defineEmits, computed, watch, ref } from 'vue'
import { I18nInjectionKey } from 'vue-i18n'
const props = defineProps({
  icon: {
    type: String,
    default: ''
  },
  className: {
    type: String,
    default: ''
  },
  style: {
    type: Object,
    default: () => ({})
  }
})
const iconType = ref('');
const iconName = ref('');
watch(
  () => props.icon,
  (n, o) => {
    let icon = n
    if (!icon) {
      return ''
    }

    let iconArr = icon.split(':');
    if (iconArr.length > 1) {
      iconType.value = iconArr[0],
        iconName.value = iconArr[1];
    } else {
      iconName.value = iconArr[0];
      iconType.value = 'tinyvue';
    }
  },
  { immediate: true }
);

const renderIcon = (icon) => {
  if (!icon) {
    return ''
  }
  let iconArr = icon.split('-'),
    iconName = '';
  iconArr.forEach(e => {
    iconName += e.charAt(0).toUpperCase() + e.slice(1)
  });
  if (typeof icons[`Icon${iconName}`] === 'function') {
    return icons[`Icon${iconName}`]()
  }
  return ''
}

const emit = defineEmits([])
</script>
<style scoped>
.iframe-container {
  width: 100%;
  height: 100%;
  padding: 0;
  margin: 0;
}

.block-base-style {
  margin: 0px;
}
</style>