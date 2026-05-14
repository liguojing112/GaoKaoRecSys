<template>
  <div class="p-2">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>分数排位查询</span>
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

    <el-card shadow="hover" class="mt-4" v-if="resultData">
      <template #header>
        <div class="card-header">
          <span>查询结果</span>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="输入分数">
          <el-tag type="primary" size="large">{{ queryForm.score }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="年份/科类">
          <span>{{ queryForm.year }}年 {{ queryForm.category }}类</span>
        </el-descriptions-item>
        <el-descriptions-item label="本科排名">
          <el-tag type="success" size="large">{{ resultData.bachelorRank?.toLocaleString() || '-' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="专科排名">
          <el-tag type="warning" size="large">{{ resultData.collegeRank?.toLocaleString() || '-' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="本科同分数人数">
          <el-tag type="info">{{ resultData.bachelorCount || 0 }} 人</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="专科同分数人数">
          <el-tag type="info">{{ resultData.collegeCount || 0 }} 人</el-tag>
        </el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">排名说明</el-divider>
      <el-alert
        type="info"
        :closable="false"
        description="排名是根据该分数及以上的累计人数计算得出，供志愿填报参考使用。"
      />
    </el-card>

    <el-card shadow="hover" class="mt-4" v-if="nearbyScores.length > 0">
      <template #header>
        <div class="flex justify-between">
          <span>附近分数分布</span>
          <el-tag type="info">±10分范围</el-tag>
        </div>
      </template>
      <el-table v-loading="loading" border :data="nearbyScores" stripe>
        <template #empty>
          <div class="py-8">
            <el-empty description="">
              <p class="text-gray-500">请在上方输入<strong>分数</strong>和选择<strong>年份</strong>，然后点击<strong>"查询"</strong>按钮查看位次信息</p>
            </el-empty>
          </div>
        </template>
        <el-table-column type="index" label="序号" min-width="60" align="center" />
        <el-table-column label="分数" prop="score" min-width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.score === queryForm.score ? 'danger' : 'primary'">
              {{ row.score }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="本科人数" prop="bachelorCount" min-width="120" align="center" />
        <el-table-column label="本科累计" prop="bachelorCumulative" min-width="120" align="center" />
        <el-table-column label="专科人数" prop="collegeCount" min-width="120" align="center" />
        <el-table-column label="专科累计" prop="collegeCumulative" min-width="120" align="center" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup name="ScoreRank" lang="ts">
import { listScore } from '@/api/gaokao/score';
import { ScoreDistributionVO, ScoreDistributionQuery } from '@/api/gaokao/score/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const loading = ref(false);
const resultData = ref<{
  bachelorRank?: number;
  collegeRank?: number;
  bachelorCount?: number;
  collegeCount?: number;
} | null>(null);
const nearbyScores = ref<ScoreDistributionVO[]>([]);

const queryForm = reactive({
  score: 550,
  year: 2024,
  category: '物理'
});

const handleQuery = async () => {
  if (!queryForm.score || !queryForm.year || !queryForm.category) {
    proxy?.$modal.msgWarning('请填写完整查询条件');
    return;
  }

  loading.value = true;
  try {
    const query: ScoreDistributionQuery = {
      pageNum: 1,
      pageSize: 1000,
      year: queryForm.year,
      category: queryForm.category
    };
    const res = await listScore(query);
    const allData = res.rows || [];
    
    const targetScore = allData.find(item => item.score === queryForm.score);
    if (targetScore) {
      resultData.value = {
        bachelorRank: targetScore.bachelorCumulative,
        collegeRank: targetScore.collegeCumulative,
        bachelorCount: targetScore.bachelorCount,
        collegeCount: targetScore.collegeCount
      };
    } else {
      resultData.value = null;
      proxy?.$modal.msgWarning('未找到该分数的数据');
    }

    const minScore = Math.max(0, queryForm.score - 10);
    const maxScore = queryForm.score + 10;
    nearbyScores.value = allData.filter(item => item.score! >= minScore && item.score! <= maxScore);
    
  } catch (error) {
    console.error('查询失败:', error);
    proxy?.$modal.msgError('查询失败，请稍后重试');
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  handleQuery();
});
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
