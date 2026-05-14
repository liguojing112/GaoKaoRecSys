<template>
  <div class="app-container home">
    <!-- 数据概览卡片 -->
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="data-card" shadow="hover">
          <div class="card-icon blue">
            <el-icon><School /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">高校数量</div>
            <div class="card-number">{{ statistics.universityCount }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="data-card" shadow="hover">
          <div class="card-icon green">
            <el-icon><Collection /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">专业数量</div>
            <div class="card-number">{{ statistics.majorCount }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="data-card" shadow="hover">
          <div class="card-icon orange">
            <el-icon><Document /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">投档数据</div>
            <div class="card-number">{{ statistics.admissionCount }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="data-card" shadow="hover">
          <div class="card-icon purple">
            <el-icon><User /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">用户数量</div>
            <div class="card-number">{{ statistics.userCount }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>高校类型分布</span>
            </div>
          </template>
          <div ref="universityTypeChart" style="height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>历年录取分数趋势</span>
              <el-input
                v-model="selectedUniversityName"
                placeholder="点击选择院校"
                readonly
                size="small"
                style="width: 200px; cursor: pointer;"
                @click="openUniversityDialog"
              >
                <template #suffix>
                  <el-icon class="cursor-pointer" @click="openUniversityDialog"><Search /></el-icon>
                </template>
              </el-input>
            </div>
          </template>
          <div ref="scoreTrendChart" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 最新数据和快捷入口 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>热门高校Top10</span>
            </div>
          </template>
          <el-table :data="hotUniversities" stripe style="width: 100%">
            <el-table-column type="index" label="排名" width="60" align="center" />
            <el-table-column prop="universityName" label="高校名称" show-overflow-tooltip />
            <el-table-column prop="level" label="层次" width="100" />
            <el-table-column prop="type" label="类型" width="100" />
            <el-table-column prop="minScore" label="最低分" width="100" align="center" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>快捷入口</span>
            </div>
          </template>
          <div class="quick-links">
            <el-button type="primary" plain @click="$router.push('/gaokao/data/admission')">
              <el-icon><Document /></el-icon>投档数据
            </el-button>
            <el-button type="success" plain @click="$router.push('/gaokao/data/university')">
              <el-icon><School /></el-icon>高校信息
            </el-button>
            <el-button type="warning" plain @click="$router.push('/gaokao/analytics/recommend')">
              <el-icon><MagicStick /></el-icon>智能推荐
            </el-button>
            <el-button type="info" plain @click="$router.push('/gaokao/plan')">
              <el-icon><List /></el-icon>志愿方案
            </el-button>
            <el-button type="primary" plain @click="$router.push('/gaokao/analytics/distribution')">
              <el-icon><Histogram /></el-icon>一分一段
            </el-button>
            <el-button type="success" plain @click="$router.push('/gaokao/analytics/ranking')">
              <el-icon><Trophy /></el-icon>高校排名
            </el-button>
            <el-button type="warning" plain @click="$router.push('/gaokao/analytics/hotspot')">
              <el-icon><Odometer /></el-icon>专业热度
            </el-button>
            <el-button type="danger" plain @click="$router.push('/gaokao/analytics/scorerank')">
              <el-icon><Aim /></el-icon>位次查询
            </el-button>
            <el-button type="info" plain @click="$router.push('/gaokao/data/featured')">
              <el-icon><Medal /></el-icon>特色专业
            </el-button>
            <el-button type="primary" plain @click="$router.push('/gaokao/data/major')">
              <el-icon><Notebook /></el-icon>专业信息
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 院校选择弹窗 -->
    <el-dialog v-model="universityDialogVisible" title="选择院校" width="800px" append-to-body>
      <el-form :inline="true" class="mb-4">
        <el-form-item label="院校名称">
          <el-input v-model="universityQuery.universityName" placeholder="请输入院校名称" clearable @keyup.enter="searchUniversity" />
        </el-form-item>
        <el-form-item label="省份">
          <el-select v-model="universityQuery.province" placeholder="请选择省份" clearable filterable style="width: 150px;">
            <el-option v-for="p in provinces" :key="p" :label="p" :value="p" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="searchUniversity">搜索</el-button>
        </el-form-item>
      </el-form>

      <el-table
        :data="universityList"
        v-loading="universityLoading"
        border
        stripe
        highlight-current-row
        @current-change="handleUniversitySelect"
        style="height: 350px; overflow: auto;"
      >
        <el-table-column label="" width="55" align="center">
          <template #default="{ row }">
            <el-radio v-model="tempSelectedId" :value="row.id">&nbsp;</el-radio>
          </template>
        </el-table-column>
        <el-table-column label="院校代码" prop="universityCode" width="100" align="center" />
        <el-table-column label="院校名称" prop="universityName" show-overflow-tooltip />
        <el-table-column label="省份" prop="province" width="100" align="center" />
        <el-table-column label="层次" prop="level" width="80" align="center" />
        <el-table-column label="标签" width="150" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.is985" type="danger" size="small" class="mr-1">985</el-tag>
            <el-tag v-if="row.is211" type="warning" size="small" class="mr-1">211</el-tag>
            <el-tag v-if="row.isDoubleFirstClass" type="success" size="small">双一流</el-tag>
          </template>
        </el-table-column>
      </el-table>

      <div class="flex justify-between items-center mt-4">
        <div class="text-gray-500" v-if="tempSelectedUniversity">
          已选择：{{ tempSelectedUniversity.universityCode }} - {{ tempSelectedUniversity.universityName }}
        </div>
        <div v-else></div>
        <el-pagination
          v-model:current-page="universityQuery.pageNum"
          v-model:page-size="universityQuery.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="universityTotal"
          layout="total, sizes, prev, pager, next"
          @size-change="searchUniversity"
          @current-change="searchUniversity"
        />
      </div>

      <template #footer>
        <el-button @click="universityDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSelectUniversity" :disabled="!tempSelectedUniversity">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Index" lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue';
import * as echarts from 'echarts';
import { School, Collection, Document, User, MagicStick, List, Search, Histogram, Trophy, Odometer, Aim, Medal, Notebook } from '@element-plus/icons-vue';
import request from '@/utils/request';
import { getAdmissionTrend } from '@/api/gaokao/analytics';
import { getTypeDistribution } from '@/api/gaokao/dashboard';

// 统计数据
const statistics = ref({
  universityCount: 0,
  majorCount: 0,
  admissionCount: 0,
  userCount: 0
});

// 热门高校数据
const hotUniversities = ref([]);

// 院校选择相关
const universityDialogVisible = ref(false);
const universityLoading = ref(false);
const universityList = ref<any[]>([]);
const universityTotal = ref(0);
const selectedUniversityCode = ref('');
const selectedUniversityName = ref('');
const selectedUniversityLevel = ref('');
const tempSelectedUniversity = ref<any>(null);
const tempSelectedId = ref('');

const universityQuery = reactive({
  pageNum: 1,
  pageSize: 20,
  universityName: '',
  province: ''
});

const provinces = [
  '北京市', '天津市', '河北省', '山西省', '内蒙古自治区',
  '辽宁省', '吉林省', '黑龙江省', '上海市', '江苏省',
  '浙江省', '安徽省', '福建省', '江西省', '山东省',
  '河南省', '湖北省', '湖南省', '广东省', '广西壮族自治区',
  '海南省', '重庆市', '四川省', '贵州省', '云南省',
  '西藏自治区', '陕西省', '甘肃省', '青海省', '宁夏回族自治区',
  '新疆维吾尔自治区'
];

// 图表引用
const universityTypeChart = ref<HTMLElement | null>(null);
const scoreTrendChart = ref<HTMLElement | null>(null);
let typeChartInstance: echarts.ECharts | null = null;
let trendChartInstance: echarts.ECharts | null = null;

// 获取统计数据
const fetchStatistics = async () => {
  try {
    const res = await request({
      url: '/gaokao/dashboard/statistics',
      method: 'get'
    });
    if (res.code === 200) {
      statistics.value = res.data;
    }
  } catch (error) {
    console.error('获取统计数据失败:', error);
  }
};

// 获取热门高校数据
const fetchHotUniversities = async () => {
  try {
    const res = await request({
      url: '/gaokao/dashboard/hotUniversities',
      method: 'get'
    });
    if (res.code === 200) {
      hotUniversities.value = res.data;
    }
  } catch (error) {
    console.error('获取热门高校数据失败:', error);
  }
};

// 颜色板
const typeColors: Record<string, string> = {
  '综合类': '#5470c6',
  '理工类': '#91cc75',
  '师范类': '#fac858',
  '医药类': '#ee6666',
  '财经类': '#73c0de',
  '农林类': '#3ba272',
  '政法类': '#fc8452',
  '语言类': '#9a60b4',
  '体育类': '#ea7ccc',
  '艺术类': '#48b8d0',
  '民族类': '#a3a3a3',
  '军事类': '#d48265',
  '其他': '#c0c0c0'
};

// 初始化高校类型分布图表
const initTypeChart = async () => {
  await nextTick();
  if (!universityTypeChart.value) return;
  if (typeChartInstance) {
    typeChartInstance.dispose();
    typeChartInstance = null;
  }
  typeChartInstance = echarts.init(universityTypeChart.value);
  try {
    const res = await getTypeDistribution();
    const data = (res && res.data) ? res.data : [];
    const chartData = data.map((item: any) => ({
      value: item.value,
      name: item.name,
      itemStyle: { color: typeColors[item.name] || '#c0c0c0' }
    }));
    typeChartInstance.setOption({
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        right: '10%',
        top: 'center'
      },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: { show: false },
        emphasis: {
          label: {
            show: true,
            fontSize: 16,
            fontWeight: 'bold'
          }
        },
        data: chartData
      }]
    });
  } catch (error) {
    console.error('获取高校类型分布失败:', error);
  }
};

// 初始化分数趋势图表
const initTrendChart = async () => {
  await nextTick();
  if (!scoreTrendChart.value) return;

  if (trendChartInstance) {
    trendChartInstance.dispose();
    trendChartInstance = null;
  }
  trendChartInstance = echarts.init(scoreTrendChart.value);

  if (!selectedUniversityCode.value) {
    trendChartInstance.setOption({
      title: { text: '请选择院校查看趋势', left: 'center', top: 'center', textStyle: { color: '#909399' } }
    });
    return;
  }

  trendChartInstance.showLoading({ text: '加载中...' });

  try {
    // 同时获取物理类和历史类数据
    const [physicsRes, historyRes] = await Promise.all([
      getAdmissionTrend(selectedUniversityCode.value, undefined, '物理'),
      getAdmissionTrend(selectedUniversityCode.value, undefined, '历史')
    ]);

    const physicsData = (physicsRes && physicsRes.data) ? physicsRes.data : [];
    const historyData = (historyRes && historyRes.data) ? historyRes.data : [];

    if (physicsData.length === 0 && historyData.length === 0) {
      trendChartInstance.hideLoading();
      const noDataText = selectedUniversityLevel.value === '专科'
        ? '专科院校采用单独招生批次，暂无本科物理类/历史类录取数据'
        : '该院校暂无本科批次录取数据';
      trendChartInstance.setOption({
        title: { text: noDataText, left: 'center', top: 'center', textStyle: { color: '#909399' } }
      });
      return;
    }

    // 合并年份并排序
    const yearsSet = new Set<number>();
    physicsData.forEach((d: any) => yearsSet.add(d.year));
    historyData.forEach((d: any) => yearsSet.add(d.year));
    const years = Array.from(yearsSet).sort((a, b) => a - b);

    // 按年份组织数据（取每年最低分）
    const groupMin = (data: any[]) => {
      const map = new Map<number, number>();
      data.forEach((d: any) => {
        const score = Number(d.admissionScore);
        if (!map.has(d.year) || score < map.get(d.year)!) {
          map.set(d.year, score);
        }
      });
      return map;
    };
    const physicsMap = groupMin(physicsData);
    const historyMap = groupMin(historyData);

    const physicsScores = years.map(y => physicsMap.get(y) ?? null);
    const historyScores = years.map(y => historyMap.get(y) ?? null);

    // 计算Y轴范围
    const allScores = [...physicsScores, ...historyScores].filter(s => s !== null) as number[];
    const minScore = allScores.length > 0 ? Math.min(...allScores) - 20 : 400;
    const maxScore = allScores.length > 0 ? Math.max(...allScores) + 10 : 700;

    trendChartInstance.hideLoading();
    const option = {
      title: { text: `${selectedUniversityName.value} 录取分数趋势`, left: 'center', textStyle: { fontSize: 14 } },
      tooltip: { trigger: 'axis' },
      legend: { data: ['物理类', '历史类'], bottom: 0 },
      grid: { left: '3%', right: '4%', bottom: '15%', top: '15%', containLabel: true },
      xAxis: { type: 'category', boundaryGap: false, data: years.map(String) },
      yAxis: { type: 'value', min: minScore, max: maxScore },
      series: [
        {
          name: '物理类',
          type: 'line',
          smooth: true,
          data: physicsScores,
          itemStyle: { color: '#5470c6' },
          connectNulls: true,
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(84, 112, 198, 0.3)' },
              { offset: 1, color: 'rgba(84, 112, 198, 0.05)' }
            ])
          }
        },
        {
          name: '历史类',
          type: 'line',
          smooth: true,
          data: historyScores,
          itemStyle: { color: '#91cc75' },
          connectNulls: true,
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(145, 204, 117, 0.3)' },
              { offset: 1, color: 'rgba(145, 204, 117, 0.05)' }
            ])
          }
        }
      ]
    };
    trendChartInstance.setOption(option);
  } catch (error) {
    console.error('获取趋势数据失败:', error);
    trendChartInstance.hideLoading();
    trendChartInstance.setOption({
      title: { text: '获取数据失败', left: 'center', top: 'center', textStyle: { color: '#F56C6C' } }
    });
  }
};

// 打开院校选择弹窗
const openUniversityDialog = async () => {
  tempSelectedUniversity.value = null;
  tempSelectedId.value = '';
  universityDialogVisible.value = true;
  await searchUniversity();
};

// 搜索院校
const searchUniversity = async () => {
  universityLoading.value = true;
  try {
    const params: any = { pageNum: universityQuery.pageNum, pageSize: universityQuery.pageSize };
    if (universityQuery.universityName) params.universityName = universityQuery.universityName;
    if (universityQuery.province) params.province = universityQuery.province;
    const res = await request({ url: '/gaokao/university/list', method: 'get', params });
    universityList.value = res.rows || [];
    universityTotal.value = res.total || 0;
  } catch (error) {
    console.error('查询院校失败:', error);
  } finally {
    universityLoading.value = false;
  }
};

// 选择院校
const handleUniversitySelect = (row: any) => {
  if (row) {
    tempSelectedUniversity.value = row;
    tempSelectedId.value = row.id;
  }
};

// 确认选择院校
const confirmSelectUniversity = async () => {
  if (tempSelectedUniversity.value) {
    selectedUniversityCode.value = tempSelectedUniversity.value.universityCode;
    selectedUniversityName.value = tempSelectedUniversity.value.universityName;
    selectedUniversityLevel.value = tempSelectedUniversity.value.level || '';
    universityDialogVisible.value = false;
    await nextTick();
    await initTrendChart();
  }
};

// 窗口大小改变时重新调整图表
const handleResize = () => {
  typeChartInstance?.resize();
  trendChartInstance?.resize();
};

onMounted(() => {
  fetchStatistics();
  fetchHotUniversities();
  initTypeChart();
  initTrendChart();
  window.addEventListener('resize', handleResize);
});

onUnmounted(() => {
  window.removeEventListener('resize', handleResize);
  typeChartInstance?.dispose();
  trendChartInstance?.dispose();
});
</script>

<style lang="scss" scoped>
.home {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 84px);
}

// 数据卡片样式
.data-card {
  display: flex;
  align-items: center;
  padding: 20px;
  
  :deep(.el-card__body) {
    display: flex;
    align-items: center;
    width: 100%;
    padding: 0;
  }
  
  .card-icon {
    width: 60px;
    height: 60px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 15px;
    
    .el-icon {
      font-size: 32px;
      color: #fff;
    }
    
    &.blue {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    }
    
    &.green {
      background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
    }
    
    &.orange {
      background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
    }
    
    &.purple {
      background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
    }
  }
  
  .card-info {
    flex: 1;
    
    .card-title {
      font-size: 14px;
      color: #909399;
      margin-bottom: 8px;
    }
    
    .card-number {
      font-size: 28px;
      font-weight: bold;
      color: #303133;
    }
  }
}

// 卡片头部样式
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}

.cursor-pointer {
  cursor: pointer;
}

.mr-1 {
  margin-right: 4px;
}

// 快捷入口样式
.quick-links {
  display: flex;
  flex-direction: column;
  gap: 12px;

  .el-button {
    justify-content: flex-start;
    padding: 13px 18px;
    font-size: 14px;
    
    .el-icon {
      margin-right: 10px;
      font-size: 18px;
    }
  }
}

// 表格样式优化
:deep(.el-table) {
  th {
    background-color: #f5f7fa;
    font-weight: bold;
  }
}
</style>
