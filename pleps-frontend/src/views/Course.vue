<script setup>
import { ref, onMounted, watch, computed } from 'vue'
import { useCourseStore } from '@/stores/course'
import { useSettingsStore } from '@/stores/settings'
import { ElMessage, ElMessageBox } from 'element-plus'
import ScheduleTable from '@/components/course/ScheduleTable.vue'
import CourseList from '@/components/course/CourseList.vue'
import CourseForm from '@/components/course/CourseForm.vue'

const courseStore = useCourseStore()
const settingsStore = useSettingsStore()

// 视图模式：schedule 课表 / list 列表
const viewMode = ref('schedule')

// 学期选项
const termOptions = [
  { label: '2024年秋季', value: '2024-Fall' },
  { label: '2025年春季', value: '2025-Spring' },
  { label: '2024-2025-2', value: '2024-2025-2' },
  { label: '2025年秋季', value: '2025-Fall' },
]

// 周次选项（1-20周）
const weekOptions = Array.from({ length: 20 }, (_, i) => ({
  label: `第${i + 1}周`,
  value: i + 1
}))

// 当前选择
const currentTerm = ref('2024-2025-2')
const currentWeek = ref(1)

// 计算当前周次（基于学期开始日期）
const calculatedWeek = computed(() => settingsStore.getCurrentWeek())

// 表单弹窗
const formVisible = ref(false)
const editingCourse = ref(null)

// 导入相关状态
const uploadRef = ref(null)
const importing = ref(false)
const importResultVisible = ref(false)
const importResult = ref({
  totalRows: 0,
  successCount: 0,
  failCount: 0,
  term: '',
  courses: [],
  errors: []
})

// 加载数据
const loadData = async () => {
  if (viewMode.value === 'schedule') {
    await courseStore.fetchSchedule(currentTerm.value, currentWeek.value)
  } else {
    await courseStore.fetchCourses(currentTerm.value)
  }
}

// 监听筛选条件变化
watch([currentTerm, currentWeek, viewMode], () => {
  loadData()
})

// 监听学期开始日期变化，自动更新当前周次
watch(() => settingsStore.settings.semesterStart, (newVal) => {
  if (newVal) {
    currentWeek.value = settingsStore.getCurrentWeek()
  }
})

// 初始化
onMounted(async () => {
  // 先加载设置，获取学期开始日期
  if (!settingsStore.initialized) {
    await settingsStore.fetchSettings()
  }
  // 根据学期开始日期计算当前周次
  currentWeek.value = settingsStore.getCurrentWeek()
  
  loadData()
  // 同时加载课程列表（用于表单选择等）
  courseStore.fetchCourses(currentTerm.value)
})

// 打开添加弹窗
const handleAdd = () => {
  editingCourse.value = null
  formVisible.value = true
}

// 点击课表中的课程
const handleClickCourse = (course) => {
  // 找到完整的课程数据
  const fullCourse = courseStore.courses.find(c => c.id === course.courseId)
  if (fullCourse) {
    editingCourse.value = fullCourse
    formVisible.value = true
  }
}

// 点击课表空白格子
const handleClickCell = ({ dayOfWeek, startSection }) => {
  editingCourse.value = {
    schedules: [{
      dayOfWeek,
      startSection,
      endSection: startSection + 1,
      weeksStr: '1-16周'
    }]
  }
  formVisible.value = true
}

// 编辑课程
const handleEdit = (course) => {
  editingCourse.value = course
  formVisible.value = true
}

// 删除课程
const handleDelete = async (course) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除课程「${course.name}」吗？`,
      '删除确认',
      { type: 'warning' }
    )
    await courseStore.deleteCourse(course.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 提交表单
const handleSubmit = async (data, id) => {
  try {
    if (id) {
      await courseStore.updateCourse(id, data)
      ElMessage.success('更新成功')
    } else {
      await courseStore.createCourse(data)
      ElMessage.success('添加成功')
    }
    formVisible.value = false
    loadData()
  } catch (e) {
    // 错误已在拦截器处理
  }
}

// 处理文件选择（导入课表）
const handleFileChange = async (uploadFile) => {
  if (!uploadFile.raw) return
  
  const file = uploadFile.raw
  const filename = file.name.toLowerCase()
  
  // 验证文件类型
  if (!filename.endsWith('.xls') && !filename.endsWith('.xlsx')) {
    ElMessage.error('仅支持 .xls 或 .xlsx 格式文件')
    return
  }
  
  // 验证文件大小（5MB）
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过5MB')
    return
  }
  
  // 确认导入
  try {
    await ElMessageBox.confirm(
      `确定要导入课表文件「${file.name}」吗？\n导入后将添加到当前学期（${currentTerm.value}）`,
      '导入确认',
      { type: 'info' }
    )
  } catch {
    return
  }
  
  // 执行导入
  importing.value = true
  try {
    const result = await courseStore.importCourses(file, currentTerm.value)
    importResult.value = result
    importResultVisible.value = true
    
    // 刷新课表
    loadData()
    
    if (result.failCount === 0) {
      ElMessage.success(`成功导入 ${result.successCount} 门课程`)
    } else {
      ElMessage.warning(`导入完成，${result.failCount} 条记录失败`)
    }
  } catch (e) {
    ElMessage.error(e.message || '导入失败')
  } finally {
    importing.value = false
    // 清空上传组件
    uploadRef.value?.clearFiles()
  }
}
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-left">
        <h1>课程管理</h1>
        <p class="subtitle">管理你的课程表</p>
      </div>
      <div class="header-buttons">
        <el-upload
          ref="uploadRef"
          action=""
          :auto-upload="false"
          :on-change="handleFileChange"
          :show-file-list="false"
          accept=".xls,.xlsx"
        >
          <el-button type="success" :loading="importing">
            <el-icon><Upload /></el-icon>
            导入课表
          </el-button>
        </el-upload>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          添加课程
        </el-button>
      </div>
    </div>
    
    <!-- 筛选栏 -->
    <div class="filter-bar">
      <div class="filter-left">
        <el-select v-model="currentTerm" placeholder="选择学期" style="width: 140px">
          <el-option 
            v-for="opt in termOptions" 
            :key="opt.value" 
            :label="opt.label" 
            :value="opt.value" 
          />
        </el-select>
        
        <el-select 
          v-if="viewMode === 'schedule'"
          v-model="currentWeek" 
          placeholder="选择周次" 
          style="width: 120px"
        >
          <el-option 
            v-for="opt in weekOptions" 
            :key="opt.value" 
            :label="opt.label" 
            :value="opt.value" 
          />
        </el-select>
      </div>
      
      <div class="filter-right">
        <el-radio-group v-model="viewMode" size="small">
          <el-radio-button label="schedule">
            <el-icon><Calendar /></el-icon> 课表
          </el-radio-button>
          <el-radio-button label="list">
            <el-icon><Tickets /></el-icon> 列表
          </el-radio-button>
        </el-radio-group>
      </div>
    </div>
    
    <!-- 内容区 -->
    <div class="content-area" v-loading="courseStore.loading">
      <!-- 课表视图 -->
      <ScheduleTable 
        v-if="viewMode === 'schedule'"
        :schedule="courseStore.schedule"
        :current-week="currentWeek"
        @click-course="handleClickCourse"
        @click-cell="handleClickCell"
      />
      
      <!-- 列表视图 -->
      <CourseList 
        v-else
        :courses="courseStore.courses"
        @edit="handleEdit"
        @delete="handleDelete"
      />
    </div>
    
    <!-- 课程表单弹窗 -->
    <CourseForm 
      v-model:visible="formVisible"
      :course="editingCourse"
      :current-term="currentTerm"
      @submit="handleSubmit"
    />
    
    <!-- 导入结果弹窗 -->
    <el-dialog v-model="importResultVisible" title="导入结果" width="500px">
      <div class="import-result">
        <el-result 
          :icon="importResult.failCount === 0 ? 'success' : 'warning'"
          :title="importResult.failCount === 0 ? '导入成功' : '部分导入成功'"
        >
          <template #sub-title>
            <p>学期：{{ importResult.term }}</p>
            <p>成功导入 <strong>{{ importResult.successCount }}</strong> 门课程</p>
            <p v-if="importResult.failCount > 0" class="error-text">
              {{ importResult.failCount }} 条记录导入失败
            </p>
          </template>
        </el-result>
        
        <!-- 错误列表 -->
        <div v-if="importResult.errors?.length > 0" class="error-list">
          <p class="error-title">错误详情：</p>
          <ul>
            <li v-for="err in importResult.errors" :key="err.row">
              第{{ err.row }}行：{{ err.message }}
            </li>
          </ul>
        </div>
      </div>
      
      <template #footer>
        <el-button type="primary" @click="importResultVisible = false">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
  
  .header-left {
    h1 {
      font-size: $font-size-title;
      margin-bottom: 4px;
    }
    
    .subtitle {
      color: var(--ink-light);
      font-size: $font-size-small;
    }
  }
  
  .header-buttons {
    display: flex;
    gap: 12px;
  }
}

.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 16px;
  background: var(--paper-cream);
  border-radius: $border-radius;
  
  .filter-left {
    display: flex;
    gap: 12px;
  }
}

.content-area {
  background: var(--paper-cream);
  border-radius: $border-radius;
  padding: 16px;
  min-height: 500px;
}

// 导入结果弹窗样式
.import-result {
  .error-text {
    color: var(--cinnabar);
  }
  
  strong {
    color: var(--jade-green);
    font-size: 18px;
  }
  
  .error-list {
    margin-top: 16px;
    padding: 12px;
    background: var(--paper-warm);
    border-radius: $border-radius;
    
    .error-title {
      font-weight: 500;
      margin-bottom: 8px;
      color: var(--cinnabar);
    }
    
    ul {
      margin: 0;
      padding-left: 20px;
      
      li {
        font-size: $font-size-small;
        color: var(--ink-gray);
        margin-bottom: 4px;
      }
    }
  }
}
</style>
