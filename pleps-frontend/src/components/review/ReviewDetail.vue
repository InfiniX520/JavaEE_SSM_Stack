<script setup>
/**
 * 复盘详情展示组件
 * 显示KPT内容，支持Try转任务（含批量和防重复）
 */
import { ref, computed, watch } from 'vue'
import { Check, Warning, Promotion, Edit, Plus, List } from '@element-plus/icons-vue'

// Props
const props = defineProps({
  review: {
    type: Object,
    required: true
  }
})

// Emits
const emit = defineEmits(['edit', 'toTask', 'batchToTask'])

// 本地存储key（记录已转换的Try项）
const CONVERTED_STORAGE_KEY = 'kpt_converted_tries'

// 已转换的Try项（从localStorage读取）
const convertedTries = ref([])

// 心情配置
const moodConfig = {
  1: { emoji: '😞', label: '很差', color: '#c45c4a' },
  2: { emoji: '😕', label: '较差', color: '#c9a86c' },
  3: { emoji: '😐', label: '一般', color: '#8c8c8c' },
  4: { emoji: '🙂', label: '不错', color: '#4a6fa5' },
  5: { emoji: '😊', label: '很好', color: '#5d9c7c' }
}

// KPT配置
const kptConfig = {
  keep: { 
    label: 'Keep · 保持', 
    color: '#5d9c7c',
    bgColor: 'rgba(93, 156, 124, 0.1)',
    icon: Check,
    field: 'keepContent'
  },
  problem: { 
    label: 'Problem · 问题', 
    color: '#c45c4a',
    bgColor: 'rgba(196, 92, 74, 0.1)',
    icon: Warning,
    field: 'problemContent'
  },
  try: { 
    label: 'Try · 尝试', 
    color: '#4a6fa5',
    bgColor: 'rgba(74, 111, 165, 0.1)',
    icon: Promotion,
    field: 'tryContent',
    showToTask: true
  }
}

// 当前心情
const currentMood = computed(() => {
  return moodConfig[props.review.mood] || moodConfig[3]
})

// 解析内容为数组（按换行分割）
function parseContent(content) {
  if (!content) return []
  return content.split('\n').filter(line => line.trim())
}

// Try项列表
const tryItems = computed(() => parseContent(props.review.tryContent))

// 当前复盘的已转换项
const currentConvertedItems = computed(() => {
  const key = `${props.review.id}`
  const stored = convertedTries.value.find(item => item.reviewId === key)
  return stored?.items || []
})

// 判断Try项是否已转换
function isConverted(item) {
  return currentConvertedItems.value.includes(item)
}

// 未转换的Try项数量
const unconvertedCount = computed(() => {
  return tryItems.value.filter(item => !isConverted(item)).length
})

// 加载已转换记录
function loadConvertedTries() {
  try {
    const stored = localStorage.getItem(CONVERTED_STORAGE_KEY)
    convertedTries.value = stored ? JSON.parse(stored) : []
  } catch (e) {
    convertedTries.value = []
  }
}

// 保存已转换记录
function saveConvertedTries() {
  localStorage.setItem(CONVERTED_STORAGE_KEY, JSON.stringify(convertedTries.value))
}

// 标记Try项为已转换
function markAsConverted(items) {
  const key = `${props.review.id}`
  const existing = convertedTries.value.find(item => item.reviewId === key)
  
  if (existing) {
    // 合并新项
    items.forEach(item => {
      if (!existing.items.includes(item)) {
        existing.items.push(item)
      }
    })
  } else {
    convertedTries.value.push({
      reviewId: key,
      items: [...items]
    })
  }
  
  saveConvertedTries()
}

// 初始化加载
loadConvertedTries()

// 监听review变化，重新加载
watch(() => props.review.id, () => {
  loadConvertedTries()
})

// 编辑
function handleEdit() {
  emit('edit', props.review)
}

// 单个Try转任务
function handleToTask(tryItem) {
  if (isConverted(tryItem)) {
    return // 已转换，不处理
  }
  
  emit('toTask', {
    reviewId: props.review.id,
    tryContent: tryItem,
    tryItems: tryItems.value,
    convertedItems: currentConvertedItems.value,
    onSuccess: (items) => markAsConverted(items)
  })
}

// 批量转任务
function handleBatchToTask() {
  emit('batchToTask', {
    reviewId: props.review.id,
    tryItems: tryItems.value,
    convertedItems: currentConvertedItems.value,
    onSuccess: (items) => markAsConverted(items)
  })
}

// 暴露方法给父组件
defineExpose({
  markAsConverted
})
</script>

<template>
  <div class="review-detail">
    <!-- 头部：日期和心情 -->
    <div class="detail-header">
      <div class="header-left">
        <h3 class="review-date">{{ review.reviewDate }}</h3>
        <div class="review-mood" :style="{ color: currentMood.color }">
          <span class="mood-emoji">{{ currentMood.emoji }}</span>
          <span class="mood-label">{{ currentMood.label }}</span>
        </div>
      </div>
      <el-button :icon="Edit" @click="handleEdit">编辑</el-button>
    </div>
    
    <!-- KPT内容 -->
    <div class="kpt-content">
      <div 
        v-for="(config, key) in kptConfig" 
        :key="key" 
        class="kpt-block"
        :style="{ '--block-color': config.color, '--block-bg': config.bgColor }"
      >
        <div class="block-header">
          <div class="header-title">
            <el-icon :size="16"><component :is="config.icon" /></el-icon>
            <span class="block-label">{{ config.label }}</span>
          </div>
          
          <!-- Try区块显示批量转任务按钮 -->
          <el-button 
            v-if="config.showToTask && tryItems.length > 1 && unconvertedCount > 0"
            class="batch-btn"
            size="small"
            text
            :icon="List"
            @click="handleBatchToTask"
          >
            批量转任务 ({{ unconvertedCount }})
          </el-button>
        </div>
        
        <div class="block-content">
          <template v-if="parseContent(review[config.field]).length">
            <div 
              v-for="(item, index) in parseContent(review[config.field])" 
              :key="index"
              class="content-item"
              :class="{ 'is-converted': config.showToTask && isConverted(item) }"
            >
              <span class="item-bullet">•</span>
              <span class="item-text">{{ item }}</span>
              
              <!-- Try项显示转任务按钮 -->
              <template v-if="config.showToTask">
                <el-tag v-if="isConverted(item)" size="small" type="success" class="converted-tag">
                  已转换
                </el-tag>
                <el-button 
                  v-else
                  class="to-task-btn"
                  size="small"
                  text
                  :icon="Plus"
                  @click="handleToTask(item)"
                >
                  转任务
                </el-button>
              </template>
            </div>
          </template>
          <div v-else class="empty-content">暂无内容</div>
        </div>
      </div>
    </div>
    
    <!-- 今日总结 -->
    <div v-if="review.summary" class="review-summary">
      <div class="summary-label">今日总结</div>
      <div class="summary-content">{{ review.summary }}</div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.review-detail {
  background: var(--paper-white, #faf8f5);
  border-radius: 8px;
  padding: 20px;
  border: 1px solid var(--border-color, #e8e4dc);
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border-color, #e8e4dc);
}

.header-left {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.review-date {
  font-size: 20px;
  font-weight: 500;
  color: var(--ink-black, #2c2c2c);
  margin: 0;
}

.review-mood {
  display: flex;
  align-items: center;
  gap: 6px;
}

.mood-emoji {
  font-size: 20px;
}

.mood-label {
  font-size: 14px;
}

.kpt-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.kpt-block {
  background: var(--block-bg);
  border-radius: 8px;
  padding: 16px;
  border-left: 3px solid var(--block-color);
}

.block-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
  
  .header-title {
    display: flex;
    align-items: center;
    gap: 6px;
    color: var(--block-color);
  }
}

.block-label {
  font-size: 14px;
  font-weight: 500;
}

.batch-btn {
  color: var(--indigo, #4a6fa5);
  font-size: 12px;
}

.block-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.content-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 4px 0;
  
  &.is-converted {
    opacity: 0.7;
    
    .item-text {
      text-decoration: line-through;
      color: var(--ink-light, #8c8c8c);
    }
  }
}

.item-bullet {
  color: var(--block-color);
  font-weight: bold;
  flex-shrink: 0;
}

.item-text {
  flex: 1;
  font-size: 14px;
  color: var(--ink-gray, #5a5a5a);
  line-height: 1.5;
}

.to-task-btn {
  flex-shrink: 0;
  color: var(--indigo, #4a6fa5);
  
  &:hover {
    color: var(--indigo, #4a6fa5);
    background: rgba(74, 111, 165, 0.1);
  }
}

.converted-tag {
  flex-shrink: 0;
}

.empty-content {
  font-size: 14px;
  color: var(--ink-light, #8c8c8c);
  font-style: italic;
}

.review-summary {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid var(--border-color, #e8e4dc);
}

.summary-label {
  font-size: 14px;
  font-weight: 500;
  color: var(--ink-gray, #5a5a5a);
  margin-bottom: 8px;
}

.summary-content {
  font-size: 14px;
  color: var(--ink-gray, #5a5a5a);
  line-height: 1.6;
  background: var(--paper-cream, #f5f2eb);
  padding: 12px;
  border-radius: 6px;
}
</style>
