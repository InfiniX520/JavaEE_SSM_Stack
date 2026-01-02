<script setup>
/**
 * 复盘页面
 * 左侧日历 + 右侧详情/表单
 */
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useReviewStore } from '@/stores/review'
import ReviewCalendar from '@/components/review/ReviewCalendar.vue'
import ReviewDetail from '@/components/review/ReviewDetail.vue'
import KptForm from '@/components/review/KptForm.vue'
import TryToTaskDialog from '@/components/review/TryToTaskDialog.vue'

// Store
const reviewStore = useReviewStore()

// 组件引用
const reviewDetailRef = ref(null)

// 状态
const loading = ref(false)
const isFormMode = ref(false)
const editingReview = ref(null)

// Try转任务弹窗
const toTaskDialogVisible = ref(false)
const toTaskData = ref({ 
  reviewId: null, 
  tryContent: '',
  tryItems: [],
  convertedItems: [],
  onSuccess: null
})
const toTaskLoading = ref(false)

// 当前复盘
const currentReview = computed(() => reviewStore.currentReview)
const selectedDate = computed(() => reviewStore.selectedDate)
const calendarData = computed(() => reviewStore.calendarData)

// 获取今天日期
function getTodayDate() {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

// 初始化
onMounted(async () => {
  const today = getTodayDate()
  await handleDateSelect(today)
})

// 日历月份变化
async function handleMonthChange({ year, month }) {
  loading.value = true
  try {
    await reviewStore.fetchCalendar(year, month)
  } finally {
    loading.value = false
  }
}

// 选择日期
async function handleDateSelect(date) {
  loading.value = true
  isFormMode.value = false
  editingReview.value = null
  
  try {
    const review = await reviewStore.fetchByDate(date)
    if (!review) {
      isFormMode.value = true
    }
  } catch (e) {
    isFormMode.value = true
  } finally {
    loading.value = false
  }
}

// 新建复盘
function handleNewReview() {
  editingReview.value = null
  isFormMode.value = true
}

// 编辑复盘
function handleEdit(review) {
  editingReview.value = review
  isFormMode.value = true
}

// 取消表单
function handleFormCancel() {
  isFormMode.value = false
  editingReview.value = null
  
  if (currentReview.value) {
    isFormMode.value = false
  }
}

// 提交表单
async function handleFormSubmit(formData) {
  loading.value = true
  try {
    if (formData.id) {
      await reviewStore.updateReview(formData.id, formData)
      ElMessage.success('复盘已更新')
    } else {
      await reviewStore.createReview(formData)
      ElMessage.success('复盘已创建')
    }
    
    isFormMode.value = false
    editingReview.value = null
  } catch (e) {
    if (e.message?.includes('已存在') || e.message?.includes('exist')) {
      ElMessage.error('该日期已有复盘记录，请选择编辑')
    }
  } finally {
    loading.value = false
  }
}

// 单个Try转任务
function handleToTask({ reviewId, tryContent, tryItems, convertedItems, onSuccess }) {
  toTaskData.value = { 
    reviewId, 
    tryContent,
    tryItems: tryItems || [],
    convertedItems: convertedItems || [],
    onSuccess
  }
  toTaskDialogVisible.value = true
}

// 批量转任务
function handleBatchToTask({ reviewId, tryItems, convertedItems, onSuccess }) {
  toTaskData.value = { 
    reviewId, 
    tryContent: '',
    tryItems,
    convertedItems,
    onSuccess
  }
  toTaskDialogVisible.value = true
}

// 提交转任务（支持单个和批量）
async function handleToTaskSubmit(payload) {
  toTaskLoading.value = true
  try {
    if (payload.items) {
      // 批量模式
      const successItems = []
      for (const item of payload.items) {
        try {
          await reviewStore.toTask(payload.reviewId, {
            title: item,
            ...payload.commonData
          })
          successItems.push(item)
        } catch (e) {
          console.error('创建任务失败:', item, e)
        }
      }
      
      if (successItems.length > 0) {
        ElMessage.success(`成功创建 ${successItems.length} 个任务`)
        // 标记为已转换
        if (toTaskData.value.onSuccess) {
          toTaskData.value.onSuccess(successItems)
        }
      }
    } else {
      // 单个模式
      await reviewStore.toTask(payload.reviewId, payload.data)
      ElMessage.success('任务创建成功')
      // 标记为已转换
      if (toTaskData.value.onSuccess) {
        toTaskData.value.onSuccess([payload.data.title])
      }
    }
    
    toTaskDialogVisible.value = false
  } catch (e) {
    ElMessage.error('创建任务失败')
  } finally {
    toTaskLoading.value = false
  }
}
</script>

<template>
  <div class="review-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <h1 class="page-title">每日复盘</h1>
        <p class="page-subtitle">KPT 复盘法，持续改进</p>
      </div>
      <el-button 
        type="primary" 
        :icon="Plus" 
        @click="handleNewReview"
        :disabled="isFormMode && !editingReview"
      >
        新建复盘
      </el-button>
    </div>
    
    <!-- 主体内容 -->
    <div class="page-content">
      <!-- 左侧：日历 -->
      <div class="content-left">
        <ReviewCalendar
          :calendar-data="calendarData"
          :selected-date="selectedDate"
          :loading="loading"
          @select="handleDateSelect"
          @month-change="handleMonthChange"
        />
      </div>
      
      <!-- 右侧：详情/表单 -->
      <div class="content-right">
        <!-- 表单模式 -->
        <KptForm
          v-if="isFormMode"
          :review="editingReview"
          :selected-date="selectedDate"
          :loading="loading"
          @submit="handleFormSubmit"
          @cancel="handleFormCancel"
        />
        
        <!-- 详情模式 -->
        <ReviewDetail
          v-else-if="currentReview"
          ref="reviewDetailRef"
          :review="currentReview"
          @edit="handleEdit"
          @to-task="handleToTask"
          @batch-to-task="handleBatchToTask"
        />
        
        <!-- 空状态 -->
        <div v-else class="empty-state">
          <el-empty description="选择日期查看或创建复盘">
            <el-button type="primary" @click="handleNewReview">
              创建今日复盘
            </el-button>
          </el-empty>
        </div>
      </div>
    </div>
    
    <!-- Try转任务弹窗 -->
    <TryToTaskDialog
      v-model:visible="toTaskDialogVisible"
      :review-id="toTaskData.reviewId"
      :try-content="toTaskData.tryContent"
      :try-items="toTaskData.tryItems"
      :converted-items="toTaskData.convertedItems"
      :loading="toTaskLoading"
      @submit="handleToTaskSubmit"
    />
  </div>
</template>

<style lang="scss" scoped>
.review-page {
  padding: 20px;
  min-height: 100%;
  background: var(--paper-white, #faf8f5);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
}

.header-left {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.page-title {
  font-size: 24px;
  font-weight: 500;
  color: var(--ink-black, #2c2c2c);
  margin: 0;
}

.page-subtitle {
  font-size: 14px;
  color: var(--ink-light, #8c8c8c);
  margin: 0;
}

.page-content {
  display: flex;
  gap: 20px;
  min-height: calc(100vh - 180px);
}

.content-left {
  width: 320px;
  flex-shrink: 0;
}

.content-right {
  flex: 1;
  min-width: 0;
}

.empty-state {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  min-height: 400px;
  background: var(--paper-cream, #f5f2eb);
  border-radius: 8px;
  border: 1px solid var(--border-color, #e8e4dc);
}

@media (max-width: 900px) {
  .page-content {
    flex-direction: column;
  }
  
  .content-left {
    width: 100%;
  }
}
</style>
