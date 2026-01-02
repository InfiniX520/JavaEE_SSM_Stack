<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  modelValue: {
    type: String,
    default: '#4a6fa5'
  }
})

const emit = defineEmits(['update:modelValue'])

// 新中式预设颜色
const presetColors = [
  { name: '朱砂红', value: '#c45c4a' },
  { name: '青玉绿', value: '#5d9c7c' },
  { name: '靛蓝', value: '#4a6fa5' },
  { name: '琥珀金', value: '#c9a86c' },
  { name: '墨灰', value: '#5a5a5a' },
  { name: '藕粉', value: '#e8b4b8' },
  { name: '松石绿', value: '#57c3c2' },
  { name: '紫檀', value: '#7b5544' },
]

const selectedColor = ref(props.modelValue)

watch(() => props.modelValue, (val) => {
  selectedColor.value = val
})

const selectColor = (color) => {
  selectedColor.value = color
  emit('update:modelValue', color)
}
</script>

<template>
  <div class="color-picker">
    <div class="color-grid">
      <div
        v-for="color in presetColors"
        :key="color.value"
        class="color-item"
        :class="{ active: selectedColor === color.value }"
        :style="{ backgroundColor: color.value }"
        :title="color.name"
        @click="selectColor(color.value)"
      >
        <el-icon v-if="selectedColor === color.value" class="check-icon">
          <Check />
        </el-icon>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.color-picker {
  .color-grid {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }
  
  .color-item {
    width: 32px;
    height: 32px;
    border-radius: $border-radius-small;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: transform 0.2s, box-shadow 0.2s;
    border: 2px solid transparent;
    
    &:hover {
      transform: scale(1.1);
    }
    
    &.active {
      border-color: $ink-black;
      box-shadow: 0 0 0 2px rgba(0, 0, 0, 0.1);
    }
    
    .check-icon {
      color: white;
      font-size: 16px;
      text-shadow: 0 1px 2px rgba(0, 0, 0, 0.3);
    }
  }
}
</style>
