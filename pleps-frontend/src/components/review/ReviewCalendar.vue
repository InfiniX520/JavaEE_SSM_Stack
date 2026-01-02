<script setup>
/**
 * 复盘日历组件
 * 月历展示，显示有复盘的日期和心情
 */
import { ref, computed, watch, onMounted } from 'vue'
import { ArrowLeft, ArrowRight } from '@element-plus/icons-vue'

// Props
const props = defineProps({
  calendarData: {
    type: Array,
    default: () => []
  },
  selectedDate: {
    type: String,
    default: ''
  },
  loading: {
    type: Boolean,
    default: false
  }
})

// Emits
const emit = defineEmits(['select', 'monthChange'])

// 心情配置
const moodConfig = {
  1: { emoji: '😞', color: '#c45c4a' },
  2: { emoji: '😕', color: '#c9a86c' },
  3: { emoji: '😐', color: '#8c8c8c' },
  4: { emoji: '🙂', color: '#4a6fa5' },
  5: { emoji: '😊', color: '#5d9c7c' }
}

// 当前显示的年月
const currentYear = ref(new Date().getFullYear())
const currentMonth = ref(new Date().getMonth() + 1)

// 星期标题
const weekDays = ['日', '一', '二', '三', '四', '五', '六']

// 今天的日期字符串
const today = computed(() => {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
})

// 日历数据Map
const calendarMap = computed(() => {
  const map = {}
  props.calendarData.forEach(item => {
    map[item.date] = item
  })
  return map
})

// 生成日历格子
const calendarDays = computed(() => {
  const year = currentYear.value
  const month = currentMonth.value
  
  // 当月第一天
  const firstDay = new Date(year, month - 1, 1)
  // 当月最后一天
  const lastDay = new Date(year, month, 0)
  // 第一天是星期几
  const firstDayOfWeek = firstDay.getDay()
  // 当月天数
  const daysInMonth = lastDay.getDate()
  
  const days = []
  
  // 上月填充
  const prevMonthLastDay = new Date(year, month - 1, 0).getDate()
  for (let i = firstDayOfWeek - 1; i >= 0; i--) {
    const day = prevMonthLastDay - i
    const prevMonth = month === 1 ? 12 : month - 1
    const prevYear = month === 1 ? year - 1 : year
    days.push({
      day,
      date: `${prevYear}-${String(prevMonth).padStart(2, '0')}-${String(day).padStart(2, '0')}`,
      isCurrentMonth: false
    })
  }
  
  // 当月日期
  for (let day = 1; day <= daysInMonth; day++) {
    const date = `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`
    days.push({
      day,
      date,
      isCurrentMonth: true
    })
  }
  
  // 下月填充（补满6行）
  const remainingDays = 42 - days.length
  for (let day = 1; day <= remainingDays; day++) {
    const nextMonth = month === 12 ? 1 : month + 1
    const nextYear = month === 12 ? year + 1 : year
    days.push({
      day,
      date: `${nextYear}-${String(nextMonth).padStart(2, '0')}-${String(day).padStart(2, '0')}`,
      isCurrentMonth: false
    })
  }
  
  return days
})

// 获取日期的复盘数据
function getReviewData(date) {
  return calendarMap.value[date]
}

// 判断是否是今天
function isToday(date) {
  return date === today.value
}

// 判断是否选中
function isSelected(date) {
  return date === props.selectedDate
}

// 切换月份
function changeMonth(delta) {
  let newMonth = currentMonth.value + delta
  let newYear = currentYear.value
  
  if (newMonth < 1) {
    newMonth = 12
    newYear--
  } else if (newMonth > 12) {
    newMonth = 1
    newYear++
  }
  
  currentYear.value = newYear
  currentMonth.value = newMonth
  
  emit('monthChange', { year: newYear, month: newMonth })
}

// 选择日期
function selectDate(day) {
  if (!day.isCurrentMonth) return
  emit('select', day.date)
}

// 回到今天
function goToToday() {
  const now = new Date()
  currentYear.value = now.getFullYear()
  currentMonth.value = now.getMonth() + 1
  emit('monthChange', { year: currentYear.value, month: currentMonth.value })
  emit('select', today.value)
}

// 初始化时触发月份变化
onMounted(() => {
  emit('monthChange', { year: currentYear.value, month: currentMonth.value })
})
</script>

<template>
  <div class="review-calendar" v-loading="loading">
    <!-- 头部：年月切换 -->
    <div class="calendar-header">
      <el-button :icon="ArrowLeft" text @click="changeMonth(-1)" />
      <span class="calendar-title">{{ currentYear }}年{{ currentMonth }}月</span>
      <el-button :icon="ArrowRight" text @click="changeMonth(1)" />
      <el-button class="today-btn" size="small" @click="goToToday">今天</el-button>
    </div>
    
    <!-- 星期标题 -->
    <div class="calendar-weekdays">
      <div v-for="day in weekDays" :key="day" class="weekday">{{ day }}</div>
    </div>
    
    <!-- 日期格子 -->
    <div class="calendar-days">
      <div
        v-for="(day, index) in calendarDays"
        :key="index"
        class="calendar-day"
        :class="{
          'is-other-month': !day.isCurrentMonth,
          'is-today': isToday(day.date),
          'is-selected': isSelected(day.date),
          'has-review': getReviewData(day.date)?.hasMood
        }"
        @click="selectDate(day)"
      >
        <span class="day-number">{{ day.day }}</span>
        
        <!-- 心情标记 -->
        <span 
          v-if="getReviewData(day.date)?.hasMood" 
          class="mood-dot"
          :style="{ backgroundColor: moodConfig[getReviewData(day.date).mood]?.color }"
          :title="moodConfig[getReviewData(day.date).mood]?.emoji"
        ></span>
      </div>
    </div>
    
    <!-- 图例 -->
    <div class="calendar-legend">
      <span class="legend-item">
        <span class="legend-dot today-dot"></span>
        今天
      </span>
      <span class="legend-item">
        <span class="legend-dot review-dot"></span>
        有复盘
      </span>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.review-calendar {
  background: var(--paper-cream, #f5f2eb);
  border-radius: 8px;
  padding: 16px;
  border: 1px solid var(--border-color, #e8e4dc);
}

.calendar-header {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-bottom: 16px;
}

.calendar-title {
  font-size: 16px;
  font-weight: 500;
  color: var(--ink-black, #2c2c2c);
  min-width: 100px;
  text-align: center;
}

.today-btn {
  margin-left: 8px;
}

.calendar-weekdays {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 4px;
  margin-bottom: 8px;
}

.weekday {
  text-align: center;
  font-size: 12px;
  color: var(--ink-light, #8c8c8c);
  padding: 4px 0;
}

.calendar-days {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 4px;
}

.calendar-day {
  position: relative;
  aspect-ratio: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s ease;
  background: var(--paper-white, #faf8f5);

  &:hover:not(.is-other-month) {
    background: var(--paper-warm, #ebe6db);
  }

  &.is-other-month {
    opacity: 0.3;
    cursor: default;
  }

  &.is-today {
    border: 2px solid var(--indigo, #4a6fa5);
    
    .day-number {
      color: var(--indigo, #4a6fa5);
      font-weight: 600;
    }
  }

  &.is-selected {
    background: var(--indigo, #4a6fa5);
    
    .day-number {
      color: #fff;
    }
    
    .mood-dot {
      border-color: #fff;
    }
  }

  &.has-review:not(.is-selected) {
    background: rgba(93, 156, 124, 0.1);
  }
}

.day-number {
  font-size: 14px;
  color: var(--ink-black, #2c2c2c);
}

.mood-dot {
  position: absolute;
  bottom: 4px;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  border: 1px solid var(--paper-white, #faf8f5);
}

.calendar-legend {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--border-color, #e8e4dc);
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--ink-light, #8c8c8c);
}

.legend-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.today-dot {
  border: 2px solid var(--indigo, #4a6fa5);
  background: transparent;
}

.review-dot {
  background: var(--jade-green, #5d9c7c);
}
</style>
