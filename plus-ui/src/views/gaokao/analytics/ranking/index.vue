<template>
  <div class="p-2">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>高校排名分析</span>
        </div>
      </template>

      <el-form :model="queryForm" :inline="true" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="科类">
              <el-select v-model="queryForm.category" placeholder="请选择科类">
                <el-option label="历史类" value="历史" />
                <el-option label="物理类" value="物理" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="年份">
              <el-select v-model="queryForm.year" placeholder="请选择年份">
                <el-option v-for="y in [2024, 2023, 2022, 2021]" :key="y" :label="y" :value="y" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="显示数量">
              <el-select v-model="queryForm.limit" placeholder="显示数量">
                <el-option :label="20" :value="20" />
                <el-option :label="50" :value="50" />
                <el-option :label="100" :value="100" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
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
            <span class="text-lg font-bold">高校排行榜</span>
          </template>
          <el-table :data="rankingData" border stripe max-height="600">
          <template #empty>
            <div class="py-8">
              <el-empty description="">
                <p class="text-gray-500">请在上方选择<strong>科类</strong>和<strong>年份</strong>，然后点击<strong>"查询"</strong>按钮查看院校排名</p>
              </el-empty>
            </div>
          </template>
            <el-table-column type="index" label="排名" min-width="80" align="center">
              <template #default="{ $index }">
                <el-tag v-if="$index < 3" :type="['danger', 'warning', 'success'][$index]" size="large">
                  {{ $index + 1 }}
                </el-tag>
                <span v-else>{{ $index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column label="院校代码" prop="university_code" min-width="100" align="center" />
            <el-table-column label="院校名称" prop="university_name" min-width="180" show-overflow-tooltip />
            <el-table-column label="层次" min-width="120">
              <template #default="{ row }">
                <el-tag v-if="row.is_985" type="danger" size="small">985</el-tag>
                <el-tag v-if="row.is_211" type="warning" size="small" class="ml-1">211</el-tag>
                <el-tag v-if="row.is_double_first_class" type="success" size="small" class="ml-1">双一流</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="类型" prop="type" min-width="80" align="center" />
            <el-table-column label="平均分" min-width="100" align="center">
              <template #default="{ row }">
                <span class="font-bold text-blue-600">{{ Number(row.avg_score).toFixed(1) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="最低分" prop="min_score" min-width="100" align="center" />
            <el-table-column label="最高分" prop="max_score" min-width="100" align="center" />
            <el-table-column label="数据量" prop="record_count" min-width="80" align="center" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <span class="text-lg font-bold">TOP 20 平均分分布图</span>
          </template>
          <div ref="chartRef" style="height: 600px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup name="UniversityRanking" lang="ts">
import * as echarts from 'echarts';
import { getUniversityRanking } from '@/api/gaokao/analytics';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const loading = ref(false);
const rankingData = ref<any[]>([]);
const chartRef = ref<HTMLElement>();
let chartInstance: echarts.ECharts | null = null;

const queryForm = reactive({
  category: '物理',
  year: 2024,
  limit: 50
});

const handleQuery = async () => {
  loading.value = true;
  try {
    const res = await getUniversityRanking(queryForm.category, queryForm.year, queryForm.limit);
    rankingData.value = res.data || [];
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
  
  const topData = rankingData.value.slice(0, 20).reverse();
  const names = topData.map(item => item.university_name);
  const scores = topData.map(item => Number(item.avg_score));

  const option = {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value', boundaryGap: [0, 0.01] },
    yAxis: { type: 'category', data: names },
    series: [
      {
        name: '平均分',
        type: 'bar',
        data: scores,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#83bff6' },
            { offset: 0.5, color: '#188df0' },
            { offset: 1, color: '#188df0' }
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
