<template>
  <div class="p-2">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>专业热度分析</span>
        </div>
      </template>

      <el-form :model="queryForm" :inline="true" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="科类">
              <el-select v-model="queryForm.category" placeholder="请选择科类">
                <el-option label="历史类" value="历史" />
                <el-option label="物理类" value="物理" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="年份">
              <el-select v-model="queryForm.year" placeholder="请选择年份">
                <el-option v-for="y in [2024, 2023, 2022, 2021]" :key="y" :label="y" :value="y" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item>
              <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <el-row :gutter="20" class="mt-4">
      <el-col :span="16">
        <el-card shadow="hover" v-loading="loading">
          <template #header>
            <span class="text-lg font-bold">热门专业TOP 50</span>
          </template>
          <el-table :data="hotspotData" border stripe max-height="600">
            <template #empty>
              <div class="py-8">
                <el-empty description="">
                  <p class="text-gray-500">请在上方选择<strong>科类</strong>和<strong>年份</strong>，然后点击<strong>"查询"</strong>按钮查看热门专业排行</p>
                </el-empty>
              </div>
            </template>
            <el-table-column type="index" label="热度排名" min-width="100" align="center">
              <template #default="{ $index }">
                <el-tag v-if="$index < 5" :type="['danger', 'warning', 'success', 'info', 'primary'][$index]" size="large">
                  {{ $index + 1 }}
                </el-tag>
                <span v-else>{{ $index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column label="院校名称" prop="university_name" min-width="200" show-overflow-tooltip />
            <el-table-column label="专业组代码" prop="major_group_code" min-width="140" align="center" />
            <el-table-column label="报考次数" min-width="120" align="center">
              <template #default="{ row }">
                <span class="font-bold text-orange-600">{{ row.apply_count }}</span>
              </template>
            </el-table-column>
            <el-table-column label="平均分" min-width="120" align="center">
              <template #default="{ row }">
                <span v-if="row.avg_score">{{ Number(row.avg_score).toFixed(1) }}</span>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column label="平均计划数" min-width="120" align="center">
              <template #default="{ row }">
                <span v-if="row.avg_plan">{{ Number(row.avg_plan).toFixed(0) }}</span>
                <span v-else>-</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <span class="text-lg font-bold">TOP 20 专业热度分布</span>
          </template>
          <div ref="chartRef" style="height: 600px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup name="MajorHotspot" lang="ts">
import * as echarts from 'echarts';
import { getMajorHotspot } from '@/api/gaokao/analytics';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const loading = ref(false);
const hotspotData = ref<any[]>([]);
const chartRef = ref<HTMLElement>();
let chartInstance: echarts.ECharts | null = null;

const queryForm = reactive({
  category: '物理',
  year: 2024
});

const handleQuery = async () => {
  loading.value = true;
  try {
    const res = await getMajorHotspot(queryForm.category, queryForm.year);
    hotspotData.value = res.data || [];
    nextTick(() => {
      renderChart();
    });
  } catch (error) {
    console.error('查询失败:', error);
  } finally {
    loading.value = false;
  }
};

const renderChart = () => {
  if (!chartRef.value) return;
  
  if (chartInstance) {
    chartInstance.dispose();
  }
  
  chartInstance = echarts.init(chartRef.value);
  
  const topData = hotspotData.value.slice(0, 20).reverse();
  const names = topData.map(item => `${item.university_name} (${item.major_group_code})`);
  const counts = topData.map(item => item.apply_count);

  const option = {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value', boundaryGap: [0, 0.01] },
    yAxis: { 
      type: 'category', 
      data: names,
      axisLabel: {
        interval: 0,
        rotate: 0,
        width: 180,
        overflow: 'truncate'
      }
    },
    series: [
      {
        name: '报考次数',
        type: 'bar',
        data: counts,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#f093fb' },
            { offset: 0.5, color: '#f5576c' },
            { offset: 1, color: '#f5576c' }
          ])
        }
      }
    ]
  };

  chartInstance.setOption(option);
};

onMounted(() => {
  handleQuery();
  window.addEventListener('resize', () => {
    chartInstance?.resize();
  });
});

onUnmounted(() => {
  chartInstance?.dispose();
  window.removeEventListener('resize', () => {});
});
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
