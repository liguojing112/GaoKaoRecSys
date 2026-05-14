<template>
  <div class="p-2">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>历年录取趋势分析</span>
        </div>
      </template>

      <el-form :model="queryForm" :inline="true" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="7">
            <el-form-item label="院校">
              <el-input v-model="queryForm.universityCode" placeholder="请选择院校" readonly @click="openUniversityDialog">
                <template #suffix>
                  <el-icon class="cursor-pointer" @click="openUniversityDialog"><Search /></el-icon>
                </template>
              </el-input>
              <div v-if="selectedUniversity" class="text-xs text-gray-500 mt-1">{{ selectedUniversity.universityName }}</div>
            </el-form-item>
          </el-col>
          <el-col :span="5">
            <el-form-item label="专业组代码">
              <el-input v-model="queryForm.majorGroupCode" placeholder="请输入专业组代码" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="科类">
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

    <el-card shadow="hover" class="mt-4" v-loading="loading">
      <template #header>
        <div class="flex justify-between">
          <span class="text-lg font-bold">趋势数据</span>
        </div>
      </template>

      <el-table :data="trendData" border stripe>
        <template #empty>
          <div class="py-10">
            <el-empty description="">
              <div class="text-gray-500 text-base mt-2">
                <p class="mb-2">请在上方选择<strong>院校</strong>和<strong>科类</strong>，然后点击<strong>"查询"</strong>按钮查看数据</p>
                <p class="text-sm text-gray-400">例如：选择"北京大学"、"物理类"，点击查询即可查看该校历年录取趋势</p>
              </div>
            </el-empty>
          </div>
        </template>
        <el-table-column label="年份" prop="year" min-width="100" align="center" />
        <el-table-column label="院校名称" prop="universityName" min-width="200" show-overflow-tooltip />
        <el-table-column label="专业组代码" prop="majorGroupCode" min-width="140" align="center" />
        <el-table-column label="录取分数" prop="admissionScore" min-width="120" align="center">
          <template #default="{ row }">
            <span class="font-bold text-blue-600">{{ row.admissionScore }}</span>
          </template>
        </el-table-column>
        <el-table-column label="2年均值" prop="avg2YearScore" min-width="120" align="center">
          <template #default="{ row }">
            <span v-if="row.avg2YearScore !== null && row.avg2YearScore !== undefined" class="text-orange-600">{{ Number(row.avg2YearScore).toFixed(1) }}</span>
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="3年均值" prop="avg3YearScore" min-width="120" align="center">
          <template #default="{ row }">
            <span v-if="row.avg3YearScore !== null && row.avg3YearScore !== undefined" class="text-green-600">{{ Number(row.avg3YearScore).toFixed(1) }}</span>
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="分数变化" prop="scoreChange" min-width="120" align="center">
          <template #default="{ row }">
            <span v-if="row.scoreChange !== null && row.scoreChange !== undefined && row.scoreChange !== ''">
              <el-tag :type="Number(row.scoreChange) >= 0 ? 'danger' : 'success'" size="small">
                {{ Number(row.scoreChange) >= 0 ? '↑' : '↓' }}{{ Math.abs(Number(row.scoreChange)) }}
              </el-tag>
            </span>
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="录取排位" prop="admissionRank" min-width="120" align="center" />
        <el-table-column label="排位变化" prop="rankChange" min-width="120" align="center">
          <template #default="{ row }">
            <span v-if="row.rankChange !== null && row.rankChange !== undefined && row.rankChange !== ''">
              <el-tag :type="Number(row.rankChange) <= 0 ? 'success' : 'danger'" size="small">
                {{ Number(row.rankChange) <= 0 ? '↑' : '↓' }}{{ Math.abs(Number(row.rankChange)) }}
              </el-tag>
            </span>
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card shadow="hover" class="mt-4" v-if="trendData.length > 0">
      <template #header>
        <div class="flex justify-between items-center">
          <span class="text-lg font-bold">分数线趋势图</span>
          <el-select v-model="selectedMajorGroup" placeholder="选择专业组" size="small" style="width: 150px;">
            <el-option label="全部专业组" value="" />
            <el-option v-for="group in majorGroups" :key="group" :label="group" :value="group" />
          </el-select>
        </div>
      </template>
      <div ref="chartRef" style="height: 400px;"></div>
    </el-card>

    <el-dialog v-model="universityDialogVisible" title="选择院校" width="900px" append-to-body>
      <el-form :model="universityQuery" :inline="true" class="mb-4">
        <el-form-item label="院校名称">
          <el-input v-model="universityQuery.universityName" placeholder="请输入院校名称" clearable @keyup.enter="searchUniversity" />
        </el-form-item>
        <el-form-item label="院校代码">
          <el-input v-model="universityQuery.universityCode" placeholder="请输入院校代码" clearable @keyup.enter="searchUniversity" />
        </el-form-item>
        <el-form-item label="省份">
          <el-select v-model="universityQuery.province" placeholder="请选择省份" clearable filterable>
            <el-option v-for="p in provinces" :key="p" :label="p" :value="p" />
          </el-select>
        </el-form-item>
        <el-form-item label="办学层次">
          <el-select v-model="universityQuery.level" placeholder="请选择" clearable>
            <el-option label="本科" value="本科" />
            <el-option label="专科" value="专科" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="searchUniversity">搜索</el-button>
          <el-button icon="Refresh" @click="resetUniversityQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table
        ref="universityTableRef"
        :data="universityList"
        v-loading="universityLoading"
        border
        stripe
        highlight-current-row
        @current-change="handleUniversitySelect"
        style="height: 400px; overflow: auto;"
      >
        <el-table-column label="" min-width="55" align="center">
          <template #default="{ row }">
            <el-radio v-model="selectedUniversityId" :value="row.id">&nbsp;</el-radio>
          </template>
        </el-table-column>
        <el-table-column label="院校代码" prop="universityCode" min-width="120" align="center" />
        <el-table-column label="院校名称" prop="universityName" min-width="200" show-overflow-tooltip />
        <el-table-column label="省份" prop="province" min-width="100" align="center" />
        <el-table-column label="城市" prop="city" min-width="100" align="center" />
        <el-table-column label="层次" prop="level" min-width="80" align="center" />
        <el-table-column label="类型" prop="type" min-width="80" align="center" />
        <el-table-column label="标签" min-width="150" align="center">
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
          :page-sizes="[10, 20, 50, 100]"
          :total="universityTotal"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="searchUniversity"
          @current-change="searchUniversity"
        />
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="universityDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmSelectUniversity" :disabled="!tempSelectedUniversity">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="AdmissionTrend" lang="ts">
import * as echarts from 'echarts';
import { Search } from '@element-plus/icons-vue';
import { getAdmissionTrend } from '@/api/gaokao/analytics';
import { AdmissionTrendVo } from '@/api/gaokao/analytics/types';
import { listUniversity } from '@/api/gaokao/university';
import { UniversityInfoVO, UniversityInfoQuery } from '@/api/gaokao/university/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const loading = ref(false);
const trendData = ref<AdmissionTrendVo[]>([]);
const selectedMajorGroup = ref('');
const chartRef = ref<HTMLElement>();
let chartInstance: echarts.ECharts | null = null;

const majorGroups = computed(() => {
  const groups = new Set(trendData.value.map(item => item.majorGroupCode));
  return Array.from(groups).sort();
});

const filteredTrendData = computed(() => {
  if (!selectedMajorGroup.value) {
    return trendData.value;
  }
  return trendData.value.filter(item => item.majorGroupCode === selectedMajorGroup.value);
});

const queryForm = reactive({
  universityCode: '',
  majorGroupCode: '',
  category: '物理'
});

const selectedUniversity = ref<UniversityInfoVO | null>(null);
const selectedUniversityId = ref<string | number>('');
const tempSelectedUniversity = ref<UniversityInfoVO | null>(null);

const universityDialogVisible = ref(false);
const universityLoading = ref(false);
const universityList = ref<UniversityInfoVO[]>([]);
const universityTotal = ref(0);

const provinces = [
  '北京市', '天津市', '河北省', '山西省', '内蒙古自治区',
  '辽宁省', '吉林省', '黑龙江省', '上海市', '江苏省',
  '浙江省', '安徽省', '福建省', '江西省', '山东省',
  '河南省', '湖北省', '湖南省', '广东省', '广西壮族自治区',
  '海南省', '重庆市', '四川省', '贵州省', '云南省',
  '西藏自治区', '陕西省', '甘肃省', '青海省', '宁夏回族自治区',
  '新疆维吾尔自治区', '台湾省', '香港特别行政区', '澳门特别行政区'
];

const universityQuery = reactive<UniversityInfoQuery>({
  pageNum: 1,
  pageSize: 20,
  universityCode: undefined,
  universityName: undefined,
  province: undefined,
  level: undefined,
  city: undefined,
  type: undefined
});

const openUniversityDialog = () => {
  tempSelectedUniversity.value = selectedUniversity.value;
  selectedUniversityId.value = selectedUniversity.value?.id || '';
  universityDialogVisible.value = true;
  searchUniversity();
};

const searchUniversity = async () => {
  universityLoading.value = true;
  try {
    const res = await listUniversity(universityQuery);
    universityList.value = res.rows || [];
    universityTotal.value = res.total || 0;
  } catch (error) {
    console.error('查询院校失败:', error);
  } finally {
    universityLoading.value = false;
  }
};

const resetUniversityQuery = () => {
  universityQuery.pageNum = 1;
  universityQuery.universityCode = undefined;
  universityQuery.universityName = undefined;
  universityQuery.province = undefined;
  universityQuery.level = undefined;
  searchUniversity();
};

const handleUniversitySelect = (row: UniversityInfoVO | null) => {
  if (row) {
    tempSelectedUniversity.value = row;
    selectedUniversityId.value = row.id;
  }
};

const confirmSelectUniversity = () => {
  if (tempSelectedUniversity.value) {
    selectedUniversity.value = tempSelectedUniversity.value;
    queryForm.universityCode = tempSelectedUniversity.value.universityCode;
    universityDialogVisible.value = false;
  }
};

const handleQuery = async () => {
  if (!queryForm.universityCode) {
    proxy?.$modal.msgWarning('请选择院校');
    return;
  }
  if (!queryForm.category) {
    proxy?.$modal.msgWarning('请选择科类');
    return;
  }

  loading.value = true;
  try {
    const res = await getAdmissionTrend(
      queryForm.universityCode,
      queryForm.majorGroupCode || undefined,
      queryForm.category
    );
    trendData.value = res.data || [];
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
  
  const dataToRender = filteredTrendData.value;
  if (dataToRender.length === 0) {
    chartInstance.setOption({
      title: { text: '暂无数据', left: 'center', top: 'center' }
    });
    return;
  }
  
  const sortedData = [...dataToRender].sort((a, b) => a.year - b.year);
  const years = sortedData.map(item => item.year);
  const scores = sortedData.map(item => Number(item.admissionScore));
  const avg3Scores = sortedData.map(item => item.avg3YearScore ? Number(item.avg3YearScore) : null);
  const avg2Scores = sortedData.map(item => item.avg2YearScore ? Number(item.avg2YearScore) : null);

  const minScore = Math.min(...scores.filter(s => s !== null));
  const maxScore = Math.max(...scores.filter(s => s !== null));

  const option = {
    title: { 
      text: selectedMajorGroup.value 
        ? `专业组 ${selectedMajorGroup.value} 历年录取分数线趋势` 
        : '历年录取分数线趋势（全部专业组）'
    },
    tooltip: { trigger: 'axis' },
    legend: { data: ['录取分数', '3年均值', '2年均值'] },
    xAxis: { type: 'category', data: years },
    yAxis: { type: 'value', min: minScore - 20, max: maxScore + 20 },
    series: [
      {
        name: '录取分数',
        type: 'line',
        data: scores,
        smooth: true,
        itemStyle: { color: '#409EFF' },
        lineStyle: { width: 3 }
      },
      {
        name: '3年均值',
        type: 'line',
        data: avg3Scores,
        smooth: true,
        itemStyle: { color: '#67C23A' },
        lineStyle: { type: 'dashed' }
      },
      {
        name: '2年均值',
        type: 'line',
        data: avg2Scores,
        smooth: true,
        itemStyle: { color: '#E6A23C' },
        lineStyle: { type: 'dotted' }
      }
    ]
  };

  chartInstance.setOption(option);
};

watch(selectedMajorGroup, () => {
  nextTick(() => {
    renderChart();
  });
});

onMounted(() => {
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
