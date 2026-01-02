<!--
  用户设置页面
  功能：番茄钟时长、休息时长、白噪音、暗黑模式、学期设置
-->
<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useSettingsStore } from '@/stores/settings'
import { onBeforeRouteLeave } from 'vue-router'

const settingsStore = useSettingsStore()

// ========== 状态 ==========
const loading = computed(() => settingsStore.loading)
const saving = ref(false)

// 原始设置（用于比较是否有修改）
const originalData = ref(null)

// 表单数据（本地副本）
const formData = ref({
  darkMode: false,
  pomodoroDuration: 25,
  shortBreak: 5,
  longBreak: 15,
  whiteNoise: 'none',
  semesterStart: null
})

// 是否有未保存的修改（设置）
const hasChanges = computed(() => {
  if (!originalData.value) return false
  return JSON.stringify(formData.value) !== JSON.stringify(originalData.value)
})

// ========== 配置 ==========

// 白噪音选项（移除茶室环境，添加本地音频）
const whiteNoiseOptions = [
  { value: 'none', label: '无', icon: 'Close' },
  { value: 'rain', label: '雨打芭蕉', icon: 'Drizzling' },
  { value: 'guqin', label: '古琴轻音', icon: 'Headset' },
  { value: 'bamboo', label: '竹林风声', icon: 'Sunrise' },
  { value: 'temple', label: '寺庙钟声', icon: 'Bell' },
  { value: 'local', label: '本地音频', icon: 'FolderOpened' }
]

// ========== 方法 ==========

// 加载设置
const loadSettings = async () => {
  try {
    await settingsStore.fetchSettings()
    // 同步到本地表单
    const data = {
      darkMode: settingsStore.settings.darkMode,
      pomodoroDuration: settingsStore.settings.pomodoroDuration,
      shortBreak: settingsStore.settings.shortBreak,
      longBreak: settingsStore.settings.longBreak,
      whiteNoise: settingsStore.settings.whiteNoise,
      semesterStart: settingsStore.settings.semesterStart
    }
    formData.value = { ...data }
    originalData.value = { ...data }
  } catch (e) {
    ElMessage.error('加载设置失败')
  }
}

// 保存设置
const saveSettings = async () => {
  saving.value = true
  try {
    await settingsStore.updateSettings(formData.value)
    // 更新原始数据
    originalData.value = { ...formData.value }
    ElMessage.success('设置已保存')
  } catch (e) {
    ElMessage.error(e.message || '保存失败')
  } finally {
    saving.value = false
  }
}

// 切换暗黑模式 - 由 el-switch 的 @change 触发，此时 formData.darkMode 已经更新
const handleDarkModeChange = (val) => {
  // 立即应用暗黑模式
  settingsStore.applyDarkMode(val)
}

// 离开页面前检查
onBeforeRouteLeave(async (to, from, next) => {
  if (hasChanges.value) {
    try {
      await ElMessageBox.confirm(
        '你有未保存的设置，确定要离开吗？',
        '未保存的更改',
        {
          confirmButtonText: '保存并离开',
          cancelButtonText: '不保存',
          distinguishCancelAndClose: true,
          type: 'warning'
        }
      )
      // 用户点击"保存并离开"
      await saveSettings()
      next()
    } catch (action) {
      if (action === 'cancel') {
        // 用户点击"不保存"，直接离开
        next()
      } else {
        // 用户点击关闭按钮，取消导航
        next(false)
      }
    }
  } else {
    next()
  }
})

// 初始化
onMounted(() => {
  loadSettings()
})
</script>

<template>
  <div class="page-container settings-page" v-loading="loading">
    <!-- 页面头部（带保存按钮） -->
    <div class="page-header">
      <div class="header-left">
        <h1>个人设置</h1>
        <p class="subtitle">自定义你的学习体验</p>
      </div>
      <div class="header-right">
        <el-button 
          type="primary" 
          :loading="saving"
          :disabled="!hasChanges"
          @click="saveSettings"
        >
          <el-icon><Check /></el-icon>
          保存设置
        </el-button>
      </div>
    </div>
    
    <!-- 未保存提示条 -->
    <transition name="slide-fade">
      <div v-if="hasChanges" class="unsaved-banner">
        <el-icon><Warning /></el-icon>
        <span>你有未保存的更改</span>
        <el-button type="primary" size="small" :loading="saving" @click="saveSettings">
          立即保存
        </el-button>
      </div>
    </transition>
    
    <!-- 设置内容 -->
    <div class="settings-content">
      <!-- 外观设置 -->
      <el-card class="settings-card">
        <template #header>
          <div class="card-header">
            <el-icon><Sunny /></el-icon>
            <span>外观设置</span>
          </div>
        </template>
        
        <div class="setting-item">
          <div class="setting-info">
            <span class="setting-label">暗黑模式</span>
            <span class="setting-desc">切换深色主题，保护眼睛</span>
          </div>
          <el-switch 
            v-model="formData.darkMode"
            @change="handleDarkModeChange"
          />
        </div>
      </el-card>
      
      <!-- 番茄钟设置 - 提示去番茄钟页面设置 -->
      <el-card class="settings-card">
        <template #header>
          <div class="card-header">
            <el-icon><Clock /></el-icon>
            <span>番茄钟设置</span>
          </div>
        </template>
        
        <div class="setting-item">
          <div class="setting-info">
            <span class="setting-label">专注与休息时长</span>
            <span class="setting-desc">番茄钟的时长设置在番茄钟页面进行调整</span>
          </div>
          <el-button type="primary" plain size="small" @click="$router.push('/pomodoro')">
            <el-icon><Clock /></el-icon>
            前往设置
          </el-button>
        </div>
      </el-card>
      
      <!-- 白噪音设置 -->
      <el-card class="settings-card">
        <template #header>
          <div class="card-header">
            <el-icon><Headset /></el-icon>
            <span>白噪音设置</span>
          </div>
        </template>
        
        <div class="setting-item">
          <div class="setting-info">
            <span class="setting-label">默认白噪音</span>
            <span class="setting-desc">专注时播放的背景音效</span>
          </div>
          <el-select v-model="formData.whiteNoise" style="width: 160px;">
            <el-option
              v-for="opt in whiteNoiseOptions"
              :key="opt.value"
              :value="opt.value"
              :label="opt.label"
            >
              <span class="noise-option">
                <el-icon><component :is="opt.icon" /></el-icon>
                {{ opt.label }}
              </span>
            </el-option>
          </el-select>
        </div>
      </el-card>
      
      <!-- 学期设置 -->
      <el-card class="settings-card">
        <template #header>
          <div class="card-header">
            <el-icon><Calendar /></el-icon>
            <span>学期设置</span>
          </div>
        </template>
        
        <div class="setting-item">
          <div class="setting-info">
            <span class="setting-label">学期开始日期</span>
            <span class="setting-desc">用于计算当前周次，课表显示依赖此设置</span>
          </div>
          <el-date-picker
            v-model="formData.semesterStart"
            type="date"
            placeholder="选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 160px;"
          />
        </div>
      </el-card>
    </div>
  </div>
</template>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.settings-page {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 24px;
    
    .header-left {
      h1 {
        font-family: $font-title;
        font-size: $font-size-title;
        color: var(--ink-black);
        margin: 0 0 4px 0;
      }
      
      .subtitle {
        font-size: $font-size-body;
        color: var(--ink-light);
        margin: 0;
      }
    }
    
    .header-right {
      .el-button {
        min-width: 100px;
      }
    }
  }
}

// 未保存提示条
.unsaved-banner {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  margin-bottom: 20px;
  background: rgba(201, 168, 108, 0.15);
  border: 1px solid var(--gold);
  border-radius: $border-radius;
  color: var(--gold);
  
  .el-icon {
    font-size: 18px;
  }
  
  span {
    flex: 1;
    font-weight: 500;
  }
}

// 动画
.slide-fade-enter-active {
  transition: all 0.3s ease-out;
}

.slide-fade-leave-active {
  transition: all 0.2s ease-in;
}

.slide-fade-enter-from,
.slide-fade-leave-to {
  transform: translateY(-10px);
  opacity: 0;
}

.settings-content {
  max-width: 800px;
}

.settings-card {
  margin-bottom: 20px;
  
  .card-header {
    display: flex;
    align-items: center;
    gap: 8px;
    font-weight: 500;
    color: var(--ink-black);
    
    .el-icon {
      color: var(--indigo);
    }
  }
  
  .card-footer {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    padding-top: 16px;
    margin-top: 8px;
    border-top: 1px solid var(--border-color);
  }
}

.setting-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 0;
  border-bottom: 1px solid var(--border-color);
  
  &:last-child {
    border-bottom: none;
    padding-bottom: 0;
  }
  
  &:first-child {
    padding-top: 0;
  }
}

.setting-info {
  flex: 1;
  
  .setting-label {
    display: block;
    font-size: $font-size-body;
    font-weight: 500;
    color: var(--ink-black);
    margin-bottom: 4px;
  }
  
  .setting-desc {
    display: block;
    font-size: $font-size-small;
    color: var(--ink-light);
  }
}

.unit {
  margin-left: 8px;
  font-size: $font-size-small;
  color: var(--ink-light);
}

.noise-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

// 响应式
@media (max-width: 768px) {
  .settings-page .page-header {
    flex-direction: column;
    gap: 16px;
    
    .header-right {
      width: 100%;
      
      .el-button {
        width: 100%;
      }
    }
  }
  
  .setting-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
}
</style>
