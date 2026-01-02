<script setup>
/**
 * 统计页面
 * 可视化学习数据：总览卡片、热力图、趋势图、任务统计
 */
import { ref, onMounted } from 'vue'
import { useStatisticsStore } from '@/stores/statistics'
import OverviewCards from '@/components/statistics/OverviewCards.vue'
import HeatmapChart from '@/components/statistics/HeatmapChart.vue'
import TrendChart from '@/components/statistics/TrendChart.vue'
import TaskStats from '@/components/statistics/TaskStats.vue'
import DailyDetail from '@/components/statistics/DailyDetail.vue'

const statisticsStore = useStatisticsStore()

// 当前年份（热力图用）
const currentYear = ref(new Date().getFullYear())

// 今日日期
const today = new Date().toISOString().split('T')[0]

// 处理年份切换
async function handleYearChange(year) {
  currentYear.value = year
  statisticsStore.setCurrentYear(year)
  await statisticsStore.fetchHeatmap(year)
}

// 处理周期切换
function handlePeriodChange(period) {
  console.log('Period changed:', period)
  // 可以根据周期加载不同的数据
}

// 初始化加载数据
onMounted(async () => {
  await statisticsStore.init()
  await statisticsStore.fetchDailyStats(today)
})
</script>

<template>
  <div class="statistics-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">数据统计</h1>
      <p class="page-subtitle">可视化你的学习数据</p>
    </div>

    <!-- 总览卡片 -->
    <section class="section overview-section">
      <OverviewCards 
        :overview="statisticsStore.overview" 
        :loading="statisticsStore.loading" 
      />
    </section>

    <!-- 热力图 -->
    <section class="section heatmap-section">
      <HeatmapChart 
        :data="statisticsStore.heatmapData"
        :year="currentYear"
        :loading="statisticsStore.loading"
        @year-change="handleYearChange"
      />
    </section>

    <!-- 趋势图和任务统计 -->
    <section class="section charts-section">
      <div class="charts-grid">
        <!-- 趋势图 -->
        <div class="chart-item trend-chart">
          <TrendChart 
            :daily-data="statisticsStore.heatmapData"
            :weekly-data="statisticsStore.weeklyStats"
            :monthly-data="statisticsStore.monthlyStats"
            :loading="statisticsStore.loading"
            @period-change="handlePeriodChange"
          />
        </div>
        
        <!-- 任务统计 -->
        <div class="chart-item task-stats">
          <TaskStats 
            :overview="statisticsStore.overview"
            :loading="statisticsStore.loading"
          />
        </div>
      </div>
    </section>

    <!-- 今日详情 -->
    <section class="section daily-section">
      <DailyDetail 
        :date="today"
        :stats="statisticsStore.dailyStats"
        :loading="statisticsStore.loading"
      />
    </section>
  </div>
</template>

<style lang="scss" scoped>
.statistics-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--ink-black, #2c2c2c);
  font-family: "Source Han Serif SC", "Noto Serif SC", serif;
  margin: 0 0 4px 0;
}

.page-subtitle {
  font-size: 14px;
  color: var(--ink-light, #8c8c8c);
  margin: 0;
}

.section {
  margin-bottom: 20px;
}

.charts-section {
  .charts-grid {
    display: grid;
    grid-template-columns: 2fr 1fr;
    gap: 20px;
  }
}

// 响应式布局
@media (max-width: 992px) {
  .charts-section {
    .charts-grid {
      grid-template-columns: 1fr;
    }
  }
}

@media (max-width: 768px) {
  .statistics-page {
    padding: 16px;
  }
  
  .page-title {
    font-size: 20px;
  }
}
</style>
