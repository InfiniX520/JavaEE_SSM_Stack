<script setup>
import { ref, reactive, watch, computed } from 'vue'
import { ElMessage } from 'element-plus'
import ColorPicker from './ColorPicker.vue'

const props = defineProps({
  visible: Boolean,
  course: Object, // 编辑时传入
  currentTerm: String
})

const emit = defineEmits(['update:visible', 'submit'])

// 星期选项
const weekDays = [
  { label: '周一', value: 1 },
  { label: '周二', value: 2 },
  { label: '周三', value: 3 },
  { label: '周四', value: 4 },
  { label: '周五', value: 5 },
  { label: '周六', value: 6 },
  { label: '周日', value: 7 },
]

// 节次选项
const sections = Array.from({ length: 12 }, (_, i) => ({
  label: `第${i + 1}节`,
  value: i + 1
}))

// 表单数据
const formData = reactive({
  name: '',
  teacher: '',
  location: '',
  color: '#4a6fa5',
  term: '',
  credit: null,
  schedules: []
})

// 表单引用
const formRef = ref(null)

// 表单验证规则
const rules = {
  name: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  term: [{ required: true, message: '请选择学期', trigger: 'change' }]
}

// 是否编辑模式
const isEdit = computed(() => !!props.course?.id)
const dialogTitle = computed(() => isEdit.value ? '编辑课程' : '添加课程')

// 重置表单 - 必须在 watch 之前定义
const resetForm = () => {
  formData.name = ''
  formData.teacher = ''
  formData.location = ''
  formData.color = '#4a6fa5'
  formData.term = props.currentTerm || ''
  formData.credit = null
  formData.schedules = []
}

// 监听 course 变化，填充表单
watch(() => props.course, (val) => {
  if (val) {
    formData.name = val.name || ''
    formData.teacher = val.teacher || ''
    formData.location = val.location || ''
    formData.color = val.color || '#4a6fa5'
    formData.term = val.term || props.currentTerm || ''
    formData.credit = val.credit || null
    formData.schedules = val.schedules?.map(s => ({
      dayOfWeek: s.dayOfWeek,
      startSection: s.startSection,
      endSection: s.endSection,
      location: s.location || '',
      weeksStr: ''
    })) || []
  } else {
    resetForm()
  }
}, { immediate: true })

// 监听 currentTerm
watch(() => props.currentTerm, (val) => {
  if (!formData.term && val) {
    formData.term = val
  }
})

// 添加时间安排
const addSchedule = () => {
  formData.schedules.push({
    dayOfWeek: 1,
    startSection: 1,
    endSection: 2,
    location: '',
    weeksStr: '1-16周'
  })
}

// 删除时间安排
const removeSchedule = (index) => {
  formData.schedules.splice(index, 1)
}

// 关闭弹窗
const handleClose = () => {
  emit('update:visible', false)
  resetForm()
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    if (formData.schedules.length === 0) {
      ElMessage.warning('请至少添加一个上课时间')
      return
    }
    
    // 验证时间安排
    for (const s of formData.schedules) {
      if (s.startSection > s.endSection) {
        ElMessage.warning('开始节次不能大于结束节次')
        return
      }
      if (!s.weeksStr) {
        ElMessage.warning('请填写周次')
        return
      }
    }
    
    const submitData = {
      ...formData,
      schedules: formData.schedules.map(s => ({
        dayOfWeek: s.dayOfWeek,
        startSection: s.startSection,
        endSection: s.endSection,
        location: s.location || formData.location,
        weeksStr: s.weeksStr
      }))
    }
    
    emit('submit', submitData, isEdit.value ? props.course.id : null)
  })
}
</script>

<template>
  <el-dialog
    :model-value="visible"
    :title="dialogTitle"
    width="600px"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      label-width="80px"
    >
      <el-form-item label="课程名称" prop="name">
        <el-input v-model="formData.name" placeholder="如：高等数学" />
      </el-form-item>
      
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="授课教师">
            <el-input v-model="formData.teacher" placeholder="如：张教授" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="学分">
            <el-input-number 
              v-model="formData.credit" 
              :min="0" 
              :max="10" 
              :precision="1"
              placeholder="学分"
            />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="上课地点">
            <el-input v-model="formData.location" placeholder="如：教学楼A101" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="学期" prop="term">
            <el-select v-model="formData.term" placeholder="选择学期">
              <el-option label="2024年秋季" value="2024-Fall" />
              <el-option label="2025年春季" value="2025-Spring" />
              <el-option label="2025年秋季" value="2025-Fall" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-form-item label="课程颜色">
        <ColorPicker v-model="formData.color" />
      </el-form-item>
      
      <el-divider content-position="left">上课时间</el-divider>
      
      <div class="schedule-list">
        <div 
          v-for="(schedule, index) in formData.schedules" 
          :key="index"
          class="schedule-item"
        >
          <el-row :gutter="8" align="middle">
            <el-col :span="4">
              <el-select v-model="schedule.dayOfWeek" size="small">
                <el-option 
                  v-for="day in weekDays" 
                  :key="day.value" 
                  :label="day.label" 
                  :value="day.value" 
                />
              </el-select>
            </el-col>
            <el-col :span="4">
              <el-select v-model="schedule.startSection" size="small" placeholder="开始">
                <el-option 
                  v-for="s in sections" 
                  :key="s.value" 
                  :label="s.label" 
                  :value="s.value" 
                />
              </el-select>
            </el-col>
            <el-col :span="1" class="text-center">-</el-col>
            <el-col :span="4">
              <el-select v-model="schedule.endSection" size="small" placeholder="结束">
                <el-option 
                  v-for="s in sections" 
                  :key="s.value" 
                  :label="s.label" 
                  :value="s.value" 
                />
              </el-select>
            </el-col>
            <el-col :span="6">
              <el-input 
                v-model="schedule.weeksStr" 
                size="small" 
                placeholder="如：1-16周(双)"
              />
            </el-col>
            <el-col :span="4">
              <el-input 
                v-model="schedule.location" 
                size="small" 
                placeholder="地点(可选)"
              />
            </el-col>
            <el-col :span="1">
              <el-button 
                type="danger" 
                :icon="'Delete'" 
                size="small" 
                text
                @click="removeSchedule(index)"
              />
            </el-col>
          </el-row>
        </div>
        
        <el-button 
          type="primary" 
          text 
          :icon="'Plus'" 
          @click="addSchedule"
        >
          添加上课时间
        </el-button>
      </div>
    </el-form>
    
    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSubmit">
        {{ isEdit ? '保存' : '添加' }}
      </el-button>
    </template>
  </el-dialog>
</template>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.schedule-list {
  .schedule-item {
    margin-bottom: 12px;
    padding: 12px;
    background: $paper-cream;
    border-radius: $border-radius-small;
  }
  
  .text-center {
    text-align: center;
    line-height: 32px;
  }
}
</style>
