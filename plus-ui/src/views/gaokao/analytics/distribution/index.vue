<template>
  <div class="p-2">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>分数分布查询</span>
        </div>
      </template>

      <el-form :model="queryForm" :inline="true" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="年份" prop="year">
              <el-select v-model="queryForm.year" placeholder="请选择年份">
                <el-option label="2021年" :value="2021" />
                <el-option label="2022年" :value="2022" />
                <el-option label="2023年" :value="2023" />
                <el-option label="2024年" :value="2024" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="科类" prop="category">
              <el-select v-model="queryForm.category" placeholder="请选择科类">
                <el-option label="历史类" value="历史" />
                <el-option label="物理类" value="物理" />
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

    <el-card shadow="hover" class="mt-4">
      <template #header>
        <div class="card-header">
          <span>分数分布图表</span>
        </div>
      </template>
      <div ref="chartRef" style="width: 100%; height: 500px;"></div>
    </el-card>

    <el-card shadow="hover" class="mt-4">
      <template #header>
        <div class="flex justify-between">
          <span>分数分布数据</span>
          <el-tag type="info">共 {{ totalCount }} 条数据</el-tag>
        </div>
      </template>
      <el-table v-loading="loading" border :data="distributionData" stripe>
        <template #empty>
          <div class="py-8">
            <el-empty description="">
              <p class="text-gray-500">请在上方选择<strong>年份</strong>和<strong>科类</strong>，然后点击<strong>"查询"</strong>按钮查看分数分布数据</p>
            </el-empty>
          </div>
        </template>
        <el-table-column type="index" label="序号" min-width="60" align="center" />
        <el-table-column label="分数" prop="score" min-width="100" align="center" sortable />
        <el-table-column label="本科人数" prop="bachelorCount" min-width="120" align="center" />
        <el-table-column label="本科累计" prop="bachelorCumulative" min-width="120" align="center" />
        <el-table-column label="专科人数" prop="collegeCount" min-width="120" align="center" />
        <el-table-column label="专科累计" prop="collegeCumulative" min-width="120" align="center" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup name="ScoreDistribution" lang="ts">
import * as echarts from 'echarts';
import { listScore } from '@/api/gaokao/score';
import { ScoreDistributionVO, ScoreDistributionQuery } from '@/api/gaokao/score/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const chartRef = ref<HTMLElement>();
let chartInstance: echarts.ECharts | null = null;

const loading = ref(false);
const distributionData = ref<ScoreDistributionVO[]>([]);
const totalCount = computed(() => distributionData.value.length);

const queryForm = reactive<ScoreDistributionQuery>({
  pageNum: 1,
  pageSize: 1000,
  year: 2024,
  category: '物理'
});

const handleQuery = async () => {
  if (!queryForm.year || !queryForm.category) {
    proxy?.$modal.msgWarning('请选择年份和科类');
    return;
  }

  loading.value = true;
  try {
    const res = await listScore(queryForm);
    distributionData.value = res.rows || [];
    renderChart();
    proxy?.$modal.msgSuccess('查询成功！');
  } catch (error) {
    console.error('查询失败:', error);
  } finally {
    loading.value = false;
  }
};

const renderChart = () => {
  if (!chartRef.value) return;

  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value);
  }

  const scores = distributionData.value.map(item => item.score).reverse();
  const bachelorCounts = distributionData.value.map(item => item.bachelorCount).reverse();
  const bachelorCumulatives = distributionData.value.map(item => item.bachelorCumulative).reverse();

  const option = {
    title: {
      text: `${queryForm.year}年${queryForm.category}类分数分布`,
      left: 'center'
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      }
    },
    legend: {
      data: ['本科人数', '本科累计'],
      top: 30
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: scores,
      name: '分数',
      axisLabel: {
        rotate: 45,
        interval: Math.floor(scores.length / 20)
      }
    },
    yAxis: [
      {
        type: 'value',
        name: '人数',
        position: 'left'
      },
      {
        type: 'value',
        name: '累计人数',
        position: 'right'
      }
    ],
    series: [
      {
        name: '本科人数',
        type: 'bar',
        data: bachelorCounts,
        itemStyle: {
          color: '#409EFF'
        }
      },
      {
        name: '本科累计',
        type: 'line',
        yAxisIndex: 1,
        data: bachelorCumulatives,
        smooth: true,
        itemStyle: {
          color: '#67C23A'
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

onBeforeUnmount(() => {
  chartInstance?.dispose();
  window.removeEventListener('resize', () => {
    chartInstance?.resize();
  });
});
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
