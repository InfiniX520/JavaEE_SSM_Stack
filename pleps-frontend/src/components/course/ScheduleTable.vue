<script setup>
import { computed } from 'vue'

const props = defineProps({
  schedule: {
    type: Array,
    default: () => []
  },
  currentWeek: {
    type: Number,
    default: 1
  }
})

const emit = defineEmits(['click-course', 'click-cell'])

// 星期标题
const weekDays = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']

// 所有12节课的时间配置
const allSections = [
  { section: 1, time: '08:00-08:40', period: 1, periodName: '第一大节', isFirst: true },
  { section: 2, time: '08:45-09:25', period: 1, periodName: '第一大节', isLast: true },
  { section: 3, time: '09:45-10:25', period: 2, periodName: '第二大节', isFirst: true },
  { section: 4, time: '10:30-11:10', period: 2, periodName: '第二大节' },
  { section: 5, time: '11:15-11:55', period: 2, periodName: '第二大节', isLast: true },
  { section: 6, time: '14:00-14:40', period: 3, periodName: '第三大节', isFirst: true },
  { section: 7, time: '14:45-15:25', period: 3, periodName: '第三大节', isLast: true },
  { section: 8, time: '15:45-16:25', period: 4, periodName: '第四大节', isFirst: true },
  { section: 9, time: '16:30-17:10', period: 4, periodName: '第四大节', isLast: true },
  { section: 10, time: '19:00-19:40', period: 5, periodName: '第五大节', isFirst: true },
  { section: 11, time: '19:45-20:25', period: 5, periodName: '第五大节' },
  { section: 12, time: '20:30-21:10', period: 5, periodName: '第五大节', isLast: true },
]

// 将课程数据转换为表格格式
const scheduleMap = computed(() => {
  const map = {}
  props.schedule.forEach(item => {
    // 检查当前周是否有课
    if (item.weeks && !item.weeks.includes(props.currentWeek)) {
      return
    }
    const key = `${item.dayOfWeek}-${item.startSection}`
    map[key] = item
  })
  return map
})

// 获取某个格子的课程（起始节次）
const getCourse = (dayOfWeek, section) => {
  return scheduleMap.value[`${dayOfWeek}-${section}`]
}

// 判断某个格子是否被课程占用（非起始节次）
const isOccupiedByOther = (dayOfWeek, section) => {
  for (const [key, course] of Object.entries(scheduleMap.value)) {
    const [day] = key.split('-').map(Number)
    if (day === dayOfWeek && 
        course.startSection < section && 
        course.endSection >= section) {
      return true
    }
  }
  return false
}

// 计算课程块跨越的行数
const getCourseRowSpan = (course) => {
  return course.endSection - course.startSection + 1
}

// 点击课程
const handleClickCourse = (course, event) => {
  event.stopPropagation()
  emit('click-course', course)
}

// 点击空白格子
const handleClickCell = (dayOfWeek, section) => {
  if (!getCourse(dayOfWeek, section) && !isOccupiedByOther(dayOfWeek, section)) {
    emit('click-cell', { dayOfWeek, startSection: section })
  }
}
</script>

<template>
  <div class="schedule-table">
    <table>
      <thead>
        <tr>
          <th class="time-col">节次</th>
          <th class="time-col">时间</th>
          <th v-for="(day, index) in weekDays" :key="index">{{ day }}</th>
        </tr>
      </thead>
      <tbody>
        <tr 
          v-for="slot in allSections" 
          :key="slot.section"
          :class="{ 
            'period-first': slot.isFirst,
            'period-last': slot.isLast 
          }"
        >
          <!-- 节次列 -->
          <td class="section-col">
            <span class="section-num">{{ slot.section }}</span>
          </td>
          <!-- 时间列 -->
          <td class="time-col">
            <span class="time-text">{{ slot.time }}</span>
          </td>
          <!-- 课程格子 -->
          <td 
            v-for="dayIndex in 7" 
            :key="dayIndex"
            class="course-cell"
            @click="handleClickCell(dayIndex, slot.section)"
          >
            <!-- 课程块：只在起始节次渲染 -->
            <template v-if="getCourse(dayIndex, slot.section)">
              <div 
                class="course-block"
                :style="{
                  backgroundColor: getCourse(dayIndex, slot.section).color,
                  height: `calc(${getCourseRowSpan(getCourse(dayIndex, slot.section))} * 100% + ${getCourseRowSpan(getCourse(dayIndex, slot.section)) - 1} * 1px)`
                }"
                @click="handleClickCourse(getCourse(dayIndex, slot.section), $event)"
              >
                <div class="course-name">
                  {{ getCourse(dayIndex, slot.section).courseName }}
                </div>
                <div class="course-location">
                  {{ getCourse(dayIndex, slot.section).location }}
                </div>
                <div class="course-section">
                  {{ getCourse(dayIndex, slot.section).startSection }}-{{ getCourse(dayIndex, slot.section).endSection }}节
                </div>
              </div>
            </template>
            <!-- 被占用的格子显示为空但不可点击 -->
            <template v-else-if="isOccupiedByOther(dayIndex, slot.section)">
              <div class="occupied-cell"></div>
            </template>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.schedule-table {
  overflow-x: auto;
  
  table {
    width: 100%;
    min-width: 900px;
    border-collapse: collapse;
    table-layout: fixed;
  }
  
  th, td {
    border: 1px solid var(--border-color);
    text-align: center;
    vertical-align: middle;
  }
  
  th {
    background: var(--paper-warm);
    padding: 10px 6px;
    font-weight: 500;
    color: var(--ink-black);
    font-size: 13px;
  }
  
  // 节次列
  .section-col {
    width: 45px;
    background: var(--paper-cream);
    padding: 0;
    
    .section-num {
      display: block;
      font-weight: 500;
      color: var(--ink-black);
      font-size: 14px;
    }
  }
  
  // 时间列
  .time-col {
    width: 90px;
    background: var(--paper-cream);
    padding: 4px;
    
    .time-text {
      font-size: 11px;
      color: var(--ink-light);
      white-space: nowrap;
    }
  }
  
  // 大节分隔样式
  tr.period-first td {
    border-top: 2px solid #d0ccc4;
  }
  
  tr.period-last td {
    border-bottom: 2px solid #d0ccc4;
  }
  
  // 课程格子
  .course-cell {
    height: 42px;
    padding: 2px;
    position: relative;
    cursor: pointer;
    transition: background 0.2s;
    
    &:hover {
      background: rgba(74, 111, 165, 0.05);
    }
  }
  
  // 被占用的格子
  .occupied-cell {
    width: 100%;
    height: 100%;
  }
  
  // 课程块
  .course-block {
    position: absolute;
    top: 2px;
    left: 2px;
    right: 2px;
    border-radius: $border-radius-small;
    padding: 4px 6px;
    color: white;
    cursor: pointer;
    overflow: hidden;
    z-index: 2;
    transition: transform 0.2s, box-shadow 0.2s;
    display: flex;
    flex-direction: column;
    justify-content: center;
    
    &:hover {
      transform: scale(1.02);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
      z-index: 10;
    }
    
    .course-name {
      font-size: 12px;
      font-weight: 500;
      line-height: 1.2;
      margin-bottom: 2px;
      overflow: hidden;
      text-overflow: ellipsis;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
    }
    
    .course-location {
      font-size: 10px;
      opacity: 0.9;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
    
    .course-section {
      font-size: 10px;
      opacity: 0.8;
      margin-top: 2px;
    }
  }
}

// 响应式：小屏幕隐藏时间列
@media (max-width: 768px) {
  .schedule-table {
    .time-col {
      display: none;
    }
    
    table {
      min-width: 700px;
    }
  }
}
</style>
