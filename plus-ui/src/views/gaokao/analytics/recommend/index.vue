<template>
  <div class="p-2">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>志愿智能推荐</span>
        </div>
      </template>

      <el-form :model="queryForm" :inline="true" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="高考分数" prop="score">
              <el-input-number v-model="queryForm.score" :min="0" :max="750" :step="1" placeholder="请输入分数" />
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
            <el-form-item label="批次" prop="batch">
              <el-select v-model="queryForm.batch" placeholder="请选择批次">
                <el-option label="本科" value="本科" />
                <el-option label="专科" value="专科" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item>
              <el-button type="primary" icon="Search" @click="handleRecommend">开始推荐</el-button>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="偏好985">
              <el-switch v-model="queryForm.prefer985" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="偏好211">
              <el-switch v-model="queryForm.prefer211" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="偏好双一流">
              <el-switch v-model="queryForm.preferDoubleFirstClass" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="分数下限">
              <el-input-number v-model="queryForm.scoreRangeMin" :min="0" :max="750" placeholder="分数下限" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="分数上限">
              <el-input-number v-model="queryForm.scoreRangeMax" :min="0" :max="750" placeholder="分数上限" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <el-card shadow="hover" class="mt-4">
      <template #header>
        <div class="flex justify-between">
          <span class="text-lg font-bold">推荐结果</span>
          <el-tag type="success">共 {{ totalCount }} 个推荐</el-tag>
        </div>
      </template>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="冲一冲 (综合评分 ＜ 50)" name="冲">
          <el-table :data="recommendData['冲']" border stripe v-loading="loading">
            <template #empty>
              <div class="py-8">
                <el-empty description="">
                  <p class="text-gray-500">请在上方输入<strong>高考分数</strong>和选择<strong>科类</strong>，然后点击<strong>"查询"</strong>按钮获取志愿推荐</p>
                </el-empty>
              </div>
            </template>
            <el-table-column type="index" label="序号" min-width="60" align="center" />
            <el-table-column label="院校名称" prop="universityName" min-width="180" show-overflow-tooltip>
              <template #default="{ row }">
                <div class="font-bold">{{ row.universityName }}</div>
                <div class="text-xs text-gray-500">{{ row.universityCode }}</div>
              </template>
            </el-table-column>
            <el-table-column label="专业组代码" prop="majorGroupCode" min-width="120" align="center" />
            <el-table-column label="录取分数" prop="admissionScore" min-width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="getScoreTagType(row.admissionScore, queryForm.score)">
                  {{ row.admissionScore }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="分差" prop="scoreDiff" min-width="80" align="center">
              <template #default="{ row }">
                <span :class="row.scoreDiff >= 0 ? 'text-green-600' : 'text-red-600'">
                  {{ row.scoreDiff >= 0 ? '+' : '' }}{{ row.scoreDiff }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="综合评分" prop="admissionProbability" min-width="120" align="center">
              <template #default="{ row }">
                <el-popover placement="top" :width="240" trigger="hover">
                  <template #reference>
                    <el-progress
                      :percentage="Math.round(row.admissionProbability || 0)"
                      :color="getProbabilityColor(row.admissionProbability)"
                      :stroke-width="8"
                    />
                  </template>
                  <div class="text-sm">
                    <div class="font-bold mb-2">评分明细</div>
                    <div v-for="(val, key) in row.scoreBreakdown" :key="key" class="flex justify-between py-0.5">
                      <span class="text-gray-500">{{ key }}</span>
                      <span class="font-bold">{{ val }}</span>
                    </div>
                    <el-divider class="my-2" />
                    <div class="flex justify-between font-bold text-base">
                      <span>综合评分</span>
                      <span class="text-blue-600">{{ row.weightedScore }}</span>
                    </div>
                  </div>
                </el-popover>
              </template>
            </el-table-column>
            <el-table-column label="院校层次" min-width="180">
              <template #default="{ row }">
                <el-tag v-if="row.is985" type="danger" size="small">985</el-tag>
                <el-tag v-else-if="row.is211" type="warning" size="small">211</el-tag>
                <el-tag v-else-if="row.isDoubleFirstClass" type="success" size="small">双一流</el-tag>
                <el-tag v-else type="info" size="small">普通</el-tag>
                <span class="ml-2">{{ row.level }}</span>
              </template>
            </el-table-column>
            <el-table-column label="年份" prop="year" min-width="80" align="center" />
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="稳一稳 (综合评分 50-80)" name="稳">
          <el-table :data="recommendData['稳']" border stripe v-loading="loading">
            <template #empty>
              <div class="py-8">
                <el-empty description="">
                  <p class="text-gray-500">请在上方输入<strong>高考分数</strong>和选择<strong>科类</strong>，然后点击<strong>"查询"</strong>按钮获取志愿推荐</p>
                </el-empty>
              </div>
            </template>
            <el-table-column type="index" label="序号" min-width="60" align="center" />
            <el-table-column label="院校名称" prop="universityName" min-width="180" show-overflow-tooltip>
              <template #default="{ row }">
                <div class="font-bold">{{ row.universityName }}</div>
                <div class="text-xs text-gray-500">{{ row.universityCode }}</div>
              </template>
            </el-table-column>
            <el-table-column label="专业组代码" prop="majorGroupCode" min-width="120" align="center" />
            <el-table-column label="录取分数" prop="admissionScore" min-width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="getScoreTagType(row.admissionScore, queryForm.score)">
                  {{ row.admissionScore }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="分差" prop="scoreDiff" min-width="80" align="center">
              <template #default="{ row }">
                <span :class="row.scoreDiff >= 0 ? 'text-green-600' : 'text-red-600'">
                  {{ row.scoreDiff >= 0 ? '+' : '' }}{{ row.scoreDiff }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="综合评分" prop="admissionProbability" min-width="120" align="center">
              <template #default="{ row }">
                <el-popover placement="top" :width="240" trigger="hover">
                  <template #reference>
                    <el-progress
                      :percentage="Math.round(row.admissionProbability || 0)"
                      :color="getProbabilityColor(row.admissionProbability)"
                      :stroke-width="8"
                    />
                  </template>
                  <div class="text-sm">
                    <div class="font-bold mb-2">评分明细</div>
                    <div v-for="(val, key) in row.scoreBreakdown" :key="key" class="flex justify-between py-0.5">
                      <span class="text-gray-500">{{ key }}</span>
                      <span class="font-bold">{{ val }}</span>
                    </div>
                    <el-divider class="my-2" />
                    <div class="flex justify-between font-bold text-base">
                      <span>综合评分</span>
                      <span class="text-blue-600">{{ row.weightedScore }}</span>
                    </div>
                  </div>
                </el-popover>
              </template>
            </el-table-column>
            <el-table-column label="院校层次" min-width="180">
              <template #default="{ row }">
                <el-tag v-if="row.is985" type="danger" size="small">985</el-tag>
                <el-tag v-else-if="row.is211" type="warning" size="small">211</el-tag>
                <el-tag v-else-if="row.isDoubleFirstClass" type="success" size="small">双一流</el-tag>
                <el-tag v-else type="info" size="small">普通</el-tag>
                <span class="ml-2">{{ row.level }}</span>
              </template>
            </el-table-column>
            <el-table-column label="年份" prop="year" min-width="80" align="center" />
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="保一保 (综合评分 ≥ 80)" name="保">
          <el-table :data="recommendData['保']" border stripe v-loading="loading">
            <template #empty>
              <div class="py-8">
                <el-empty description="">
                  <p class="text-gray-500">请在上方输入<strong>高考分数</strong>和选择<strong>科类</strong>，然后点击<strong>"查询"</strong>按钮获取志愿推荐</p>
                </el-empty>
              </div>
            </template>
            <el-table-column type="index" label="序号" min-width="60" align="center" />
            <el-table-column label="院校名称" prop="universityName" min-width="180" show-overflow-tooltip>
              <template #default="{ row }">
                <div class="font-bold">{{ row.universityName }}</div>
                <div class="text-xs text-gray-500">{{ row.universityCode }}</div>
              </template>
            </el-table-column>
            <el-table-column label="专业组代码" prop="majorGroupCode" min-width="120" align="center" />
            <el-table-column label="录取分数" prop="admissionScore" min-width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="getScoreTagType(row.admissionScore, queryForm.score)">
                  {{ row.admissionScore }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="分差" prop="scoreDiff" min-width="80" align="center">
              <template #default="{ row }">
                <span :class="row.scoreDiff >= 0 ? 'text-green-600' : 'text-red-600'">
                  {{ row.scoreDiff >= 0 ? '+' : '' }}{{ row.scoreDiff }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="综合评分" prop="admissionProbability" min-width="120" align="center">
              <template #default="{ row }">
                <el-popover placement="top" :width="240" trigger="hover">
                  <template #reference>
                    <el-progress
                      :percentage="Math.round(row.admissionProbability || 0)"
                      :color="getProbabilityColor(row.admissionProbability)"
                      :stroke-width="8"
                    />
                  </template>
                  <div class="text-sm">
                    <div class="font-bold mb-2">评分明细</div>
                    <div v-for="(val, key) in row.scoreBreakdown" :key="key" class="flex justify-between py-0.5">
                      <span class="text-gray-500">{{ key }}</span>
                      <span class="font-bold">{{ val }}</span>
                    </div>
                    <el-divider class="my-2" />
                    <div class="flex justify-between font-bold text-base">
                      <span>综合评分</span>
                      <span class="text-blue-600">{{ row.weightedScore }}</span>
                    </div>
                  </div>
                </el-popover>
              </template>
            </el-table-column>
            <el-table-column label="院校层次" min-width="180">
              <template #default="{ row }">
                <el-tag v-if="row.is985" type="danger" size="small">985</el-tag>
                <el-tag v-else-if="row.is211" type="warning" size="small">211</el-tag>
                <el-tag v-else-if="row.isDoubleFirstClass" type="success" size="small">双一流</el-tag>
                <el-tag v-else type="info" size="small">普通</el-tag>
                <span class="ml-2">{{ row.level }}</span>
              </template>
            </el-table-column>
            <el-table-column label="年份" prop="year" min-width="80" align="center" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup name="VolunteerRecommend" lang="ts">
import { getVolunteerRecommend } from '@/api/gaokao/analytics';
import { VolunteerRecommendBo, VolunteerRecommendVo } from '@/api/gaokao/analytics/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const loading = ref(false);
const activeTab = ref('冲');
const recommendData = ref<Record<string, VolunteerRecommendVo[]>>({
  '冲': [],
  '稳': [],
  '保': []
});
const totalCount = computed(() => {
  return (recommendData.value['冲']?.length || 0) +
         (recommendData.value['稳']?.length || 0) +
         (recommendData.value['保']?.length || 0);
});

const initQueryForm: VolunteerRecommendBo = {
  score: 550,
  category: '物理',
  batch: '本科',
  prefer985: false,
  prefer211: false,
  preferDoubleFirstClass: false,
  scoreRangeMin: 520,
  scoreRangeMax: 570
};

const queryForm = reactive<VolunteerRecommendBo>({ ...initQueryForm });

const getScoreTagType = (admissionScore: number, userScore: number) => {
  const diff = userScore - admissionScore;
  if (diff >= 0) return 'success';
  if (diff >= -15) return 'warning';
  return 'danger';
};

const getProbabilityColor = (percentage: number) => {
  if (percentage >= 80) return '#67C23A';
  if (percentage >= 50) return '#E6A23C';
  return '#F56C6C';
};

const handleRecommend = async () => {
  if (!queryForm.score) {
    proxy?.$modal.msgWarning('请输入高考分数');
    return;
  }
  if (!queryForm.category) {
    proxy?.$modal.msgWarning('请选择科类');
    return;
  }

  loading.value = true;
  try {
    const res = await getVolunteerRecommend(queryForm);
    recommendData.value = res.data || { '冲': [], '稳': [], '保': [] };
    activeTab.value = '冲';
    proxy?.$modal.msgSuccess('推荐完成！');
  } catch (error) {
    console.error('推荐失败:', error);
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  // 不自动触发查询，等待用户点击"开始推荐"按钮
});
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
