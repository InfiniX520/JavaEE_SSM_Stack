<script setup>
defineProps({
  courses: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['edit', 'delete'])

// 星期映射
const weekDayMap = {
  1: '周一', 2: '周二', 3: '周三', 4: '周四',
  5: '周五', 6: '周六', 7: '周日'
}

// 格式化时间安排
const formatSchedule = (schedule) => {
  return `${weekDayMap[schedule.dayOfWeek]} 第${schedule.startSection}-${schedule.endSection}节`
}
</script>

<template>
  <div class="course-list">
    <el-empty v-if="courses.length === 0" description="暂无课程" />
    
    <div v-else class="course-grid">
      <div 
        v-for="course in courses" 
        :key="course.id" 
        class="course-card"
      >
        <div class="card-header" :style="{ backgroundColor: course.color }">
          <span class="course-name">{{ course.name }}</span>
          <el-dropdown trigger="click" @command="(cmd) => cmd === 'edit' ? emit('edit', course) : emit('delete', course)">
            <el-button type="primary" text size="small" class="more-btn">
              <el-icon><MoreFilled /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="edit">
                  <el-icon><Edit /></el-icon> 编辑
                </el-dropdown-item>
                <el-dropdown-item command="delete" divided>
                  <el-icon><Delete /></el-icon> 删除
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
        
        <div class="card-body">
          <div class="info-row" v-if="course.teacher">
            <el-icon><User /></el-icon>
            <span>{{ course.teacher }}</span>
          </div>
          
          <div class="info-row" v-if="course.location">
            <el-icon><Location /></el-icon>
            <span>{{ course.location }}</span>
          </div>
          
          <div class="info-row" v-if="course.credit">
            <el-icon><Medal /></el-icon>
            <span>{{ course.credit }} 学分</span>
          </div>
          
          <div class="schedule-tags" v-if="course.schedules?.length">
            <el-tag 
              v-for="(s, index) in course.schedules" 
              :key="index"
              size="small"
              type="info"
            >
              {{ formatSchedule(s) }}
            </el-tag>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.course-list {
  .course-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 16px;
  }
  
  .course-card {
    background: $paper-cream;
    border-radius: $border-radius;
    overflow: hidden;
    border: 1px solid $border-color;
    transition: box-shadow 0.2s;
    
    &:hover {
      box-shadow: 0 4px 12px $shadow-color;
    }
  }
  
  .card-header {
    padding: 12px 16px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .course-name {
      color: white;
      font-weight: 500;
      font-size: 15px;
    }
    
    .more-btn {
      color: white;
      opacity: 0.8;
      
      &:hover {
        opacity: 1;
      }
    }
  }
  
  .card-body {
    padding: 16px;
    
    .info-row {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 8px;
      color: $ink-gray;
      font-size: $font-size-body;
      
      .el-icon {
        color: $ink-light;
      }
    }
    
    .schedule-tags {
      margin-top: 12px;
      display: flex;
      flex-wrap: wrap;
      gap: 6px;
    }
  }
}
</style>
