<script setup>
/**
 * 心情选择器组件
 * 5个心情等级，使用表情图标
 */
import { computed } from 'vue'

// Props
const props = defineProps({
  modelValue: {
    type: Number,
    default: null
  },
  disabled: {
    type: Boolean,
    default: false
  },
  size: {
    type: String,
    default: 'default', // small / default / large
    validator: (val) => ['small', 'default', 'large'].includes(val)
  }
})

// Emits
const emit = defineEmits(['update:modelValue'])

// 心情配置
const moodConfig = {
  1: { emoji: '😞', label: '很差', color: '#c45c4a' },
  2: { emoji: '😕', label: '较差', color: '#c9a86c' },
  3: { emoji: '😐', label: '一般', color: '#8c8c8c' },
  4: { emoji: '🙂', label: '不错', color: '#4a6fa5' },
  5: { emoji: '😊', label: '很好', color: '#5d9c7c' }
}

// 心情列表
const moodList = computed(() => {
  return Object.entries(moodConfig).map(([value, config]) => ({
    value: Number(value),
    ...config
  }))
})

// 选中的心情
const selectedMood = computed(() => {
  if (!props.modelValue) return null
  return moodConfig[props.modelValue]
})

// 选择心情
function selectMood(value) {
  if (props.disabled) return
  emit('update:modelValue', value)
}
</script>

<template>
  <div class="mood-picker" :class="[`mood-picker--${size}`, { 'is-disabled': disabled }]">
    <div class="mood-list">
      <div
        v-for="mood in moodList"
        :key="mood.value"
        class="mood-item"
        :class="{ 'is-active': modelValue === mood.value }"
        :style="{ '--mood-color': mood.color }"
        :title="mood.label"
        @click="selectMood(mood.value)"
      >
        <span class="mood-emoji">{{ mood.emoji }}</span>
        <span v-if="size !== 'small'" class="mood-label">{{ mood.label }}</span>
      </div>
    </div>
    
    <!-- 选中提示 -->
    <div v-if="selectedMood && size === 'large'" class="mood-hint">
      当前心情：<span :style="{ color: selectedMood.color }">{{ selectedMood.label }}</span>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.mood-picker {
  &.is-disabled {
    opacity: 0.6;
    pointer-events: none;
  }
}

.mood-list {
  display: flex;
  gap: 8px;
}

.mood-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 8px 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  border: 2px solid transparent;
  background: var(--paper-cream, #f5f2eb);

  &:hover {
    background: var(--paper-warm, #ebe6db);
    transform: translateY(-2px);
  }

  &.is-active {
    border-color: var(--mood-color);
    background: rgba(var(--mood-color), 0.1);
    
    .mood-emoji {
      transform: scale(1.2);
    }
  }
}

.mood-emoji {
  font-size: 24px;
  line-height: 1;
  transition: transform 0.2s ease;
}

.mood-label {
  margin-top: 4px;
  font-size: 12px;
  color: var(--ink-light, #8c8c8c);
}

.mood-hint {
  margin-top: 8px;
  font-size: 13px;
  color: var(--ink-gray, #5a5a5a);
}

// 尺寸变体
.mood-picker--small {
  .mood-list {
    gap: 4px;
  }
  
  .mood-item {
    padding: 4px 8px;
  }
  
  .mood-emoji {
    font-size: 18px;
  }
}

.mood-picker--large {
  .mood-list {
    gap: 12px;
  }
  
  .mood-item {
    padding: 12px 16px;
  }
  
  .mood-emoji {
    font-size: 32px;
  }
  
  .mood-label {
    font-size: 14px;
  }
}
</style>
